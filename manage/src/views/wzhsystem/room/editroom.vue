<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>{{ pagetitle }}
        </p>

        <Form class="step-form"
              ref="step"
              :model="step"
              :rules="stepRules"
              :label-width="110">
          <!--<FormItem label="会议室编号："
                    prop="roomNo">
            <Input v-model.trim="step.roomNo"
                   type="text"
                   placeholder="请输入会议室编号"
                   :disabled="pagetitle.trim() === '编辑会议室'"></Input>
          </FormItem>-->

          <FormItem label="会议室名称："
                    prop="roomName">
            <Input v-model.trim="step.roomName"
                   type="text"
                   placeholder="请输入会议室名称"></Input>
          </FormItem>
          <!-- yangbo -->
          <FormItem label="容纳人数："
                    prop="maxUserNum">
            <Select class="show-select"
                    v-model="step.maxUserNum"
                    placeholder="请选择人数">
              <Option :value="10">10</Option>
              <Option :value="20">20</Option>
              <Option :value="30">30</Option>
              <Option :value="50">50</Option>
              <Option :value="100">100</Option>
              <Option :value="150">150</Option>
              <Option :value="200">200</Option>
            </Select>
          </FormItem>
          <FormItem prop="areaId"
                    label="楼层：">
            <span v-show="areaTitle" style="margin-right: 10px;">{{ areaTitle }}</span>
            <Button type="primary" @click="changearea">选择楼层</Button>
          </FormItem>

          <FormItem label="管理人员：">
            <userSeletModal
              @multiple-end="saveAdmin"
              componentType="multiple"
              :modelUserData="adminData"
              @getUserData="getUserData"
              :selectDelUser="SelectedAdminData"
              :isdelUser="true"
              @handleClose2="delAdmin">
            </userSeletModal>
            <p style="color:#ff9900;"><Icon type="information-circled"></Icon> 会务人员需要选择管理的会议室，否则无法处理会议室信息</p>
          </FormItem>
          <FormItem label="是否审核：">
            <i-switch v-model.trim="step.canAudit"
                      :true-value="true"
                      :false-value="false">
              <span slot="open">是</span>
              <span slot="close">否</span>
            </i-switch>
          </FormItem>

          <FormItem label="会议室类型："
                    prop="rType">
            <Select class="show-select"
                    v-model="step.type"
                    :disabled="editKey"
                    placeholder="请选择类型">
              <Option value="1">普通会议室</Option>
              <Option value="2">智能会议室</Option>
            </Select>
          </FormItem>
          <FormItem prop="detailedAddress"
                    label="详细地址：">
            <Input class="show-ipt"
                   type="text"
                   v-model="step.detailedAddress"
                   placeholder="请输入详细地址" />
          </FormItem>
          <FormItem label="基础设施：">
            <Checkbox-group v-model="checkAllGroup"
                            @on-change="checkboxGrouFc">
              <template v-for="(item,index) of publicNodeList">
                <Checkbox size="large"
                          :label="item.pkid"
                          :key="item.pkid+index">
                  <Avatar shape="square"
                          :src="item.uploadUrl+item.img"
                          size="small" />
                  <span class="nodeNameTxt">{{ item.nodeName }}</span>
                </Checkbox>
              </template>
            </Checkbox-group>
          </FormItem>
          <!-- 结束 -->
          <!--
                    <FormItem label="排序：">
                    <InputNumber v-model="step.sort" :min="1"></InputNumber>
                    </FormItem>
                -->
          <FormItem label="状态："
                    prop="roomStatus">
            <Select v-model="step.rStatus"
                    filterable
                    placeholder="请选择状态">
              <Option v-for="item in groupList"
                      :value="item.value"
                      :key="item.value">{{ item.label }}</Option>
            </Select>
          </FormItem>

          <FormItem label="使用说明：">
            <Input v-model="step.directionForUse"
                   type="textarea"
                   :autosize="{ minRows: 4 }"
                   placeholder="请输入使用说明"></Input>
          </FormItem>

          <FormItem label="" class="last-item-btn">
            <Button @click="handleBack"
                    style="width: 100px">返回</Button>
            <Button @click="handleSubmit"
                    style="width: 100px; margin-left: 20px"
                    type="primary"
                    :loading="loading">保存</Button>
          </FormItem>
        </Form>
      </Card>
    </Row>
    <!--选择楼层弹框-->
    <Modal
      :mask-closable="false"
      title="楼层"
      v-model.trim="areaMode"
      width="550"
    >
      <DepartmentMode
        v-if="isAreaMode"
        height="535"
        ref="areaMode"
        :isShowBtn="false"
        :isBtnType="true"
        :isArea="true"
        :isSignSelect="true"
        :areaIds="step.areaIds"
        :areaId="step.areaId"
        @changeAreaTitle="changeAreaTitle"
      ></DepartmentMode>
      <div slot="footer">
        <Button type="text" @click="cancelAreaMode">关闭</Button>
        <Button type="primary" @click="confirmArea">确定</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
// 人员选择器组件
// import PersonSelector from "../../../components/person-selector/PersonSelector";
// 人员选择弹框
import userSeletModal from "@/components/userSelet-modal/userSeletModal";
import DepartmentMode from "@/components/department-mode/department-mode";
export default {
  components: {
    // PersonSelector
    userSeletModal,
    DepartmentMode
  },
  data () {
    return {
      isAreaMode:false,
      areaParentId:0,        // 父级楼层id
      areaMode:false,         // 楼层选择弹框
      areaTitle:"",           // 楼层名称
      selectedAdminData:[],   // 选择的会议室管理人员
      roomAdminIds:[],// 会议室管理人员集合
      userIdList: [],// 审核人员集合
      meetingTopicId: "",// 会议议题id
      userValue: [],// 选择人员数据
      topicUserTotal: "",// 议题人员
      pagetitle: " 编辑会议室",
      loading: false,
      publicNodeList: [],//基础设施数据对象
      editKey: false,
      checkAllGroup: [],
      //   结束
      step: {
        // yangbo
        type: '2',//会议室类型，默认为智能会议室
        userIds: '',// 选择的审核人员id集合
        maxUserNum: 0, //人数
        detailedAddress: '',
        publicNodeIds: "",//会议设备集合
        canAudit: false,//审核
        // 结束
        roomNo: "",
        roomName: "",
        sort: 1,
        rStatus: 1,
        directionForUse: "",
        rtmpPushFlow: "",
        wifiInfo:"",
        managementIds:"", // 会议室管理人员
        auditUserIds:[],
        areaIds:[],             // 楼层id列表
      },
      remoteSwitch: {
        type: "2",
        url: "rtmp://192.168.88.6:1935/live/live200"
      },
      // rtmp推流默认配置
      rtmpPushFlowSwitch: {
        isOpen: "false",
        url: "rtmp://192.168.88.6:1935/live/"
      },
      //wifi信息
      wifiInfo:{
        wifiName:"",
        password:""
      },
      isOneLode: true,         // 第一次加载部门数据


      adminData:[],           // 会议室管理员全部人员
      SelectedAdminData:[],   // 已经选择的会议室管理人员
      pageNo:1,
      pageSize:200,

      stepRules: {
        roomNo: [
          { required: true, trigger: "change", validator: this.validateRoomNo },
        ],
        userIds: [
          { required: true, trigger: "change", validator: this.auditPersonnelCheck },
        ],
        maxUserNum: [
          { required: true, trigger: 'change', validator: this.maxUserNumCheck },
        ],
        // canAudit: [
        //     {  required: true,  trigger: 'blur',validator:  this.reviewCheck},
        // ],
        //结束
        roomName: [
          { required: true, trigger: "change", message: "请输入会议室名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "change",
          },
        ],
      },
      groupList: [
        /*{
                    value: 0,
                    label: '未启用'
                },*/
        {
          value: 1,
          label: "启用",
        },
        /*{
                    value: 2,
                    label: '使用中'
                },*/
        {
          value: 3,
          label: "禁用",
        },
      ],
    };
  },
  methods: {
    changeAreaTitle(title){
      this.areaTitle = title;
    },
    cancelAreaMode(){
      this.areaMode = false;
      this.$refs.areaMode.radioId = this.step.areaId;
    },
    // 楼层弹框点击确认
    confirmArea(){
      this.step.areaId = this.$refs.areaMode.radioId;
      this.areaTitle = this.$refs.areaMode.areaTitle;
      this.areaMode = false;
    },
    // 点击选择楼层
    changearea(){
      this.areaMode = true;
    },
    // 删除会议室管理人员
    delAdmin(id){
      this.SelectedAdminData = this.SelectedAdminData.filter((item) => item.id != id);
      let managementIds = [];
      this.SelectedAdminData.map((item)=>{
        managementIds.push(item.id)
      })
      this.step.managementIds = managementIds.join(",");
      this.$Message.success("删除成功");
    },
    // 保存选择的会议室管理人员
    saveAdmin(users,userData){
      this.step.managementIds = users.join(",");
      if (users.length == 0) {
        this.$Message.warning("暂无选择人员");
      } else{
        this.$Message.success("人员已更新");
      }
      this.SelectedAdminData = userData;
    },
    // 根据部门、搜索名称获取人员
    getUserData(data,searchVal){
      if (!data) {
        data = [ { id:null } ];
      }

      if(data[0].type){
        this.pageNo++
      }else if(data[0].type==undefined){
        this.pageNo=1
        this.adminData=[]
      }
      let userData = [];
      let userType = JSON.parse(sessionStorage.getItem("emums")).userType;
      this.$app
        .post("/meeting-appoint/selector-users?a=" + Math.random(), {
          "departmentId": data[0].id,
          "search": searchVal,
          "pageNo":this.pageNo,
          "pageSize":this.pageSize,
          "onlyMeetingServiceUser":true,     // 查询会务人员
          "userTypes": [userType.normal, userType.work, userType.clerk],   // 查询人员类型
        },false,true)
        .then((response) => {
          if (response.data.code == 0) {
            var data={}
            data.total=response.data.data.total
            data.userList=[]
            response.data.data.records.map((item,index)=>{
              data.userList.push({
                nickname:item.nickname,
                id:item.pkid,
                pkid:item.pkid,
                encryptLevel:item.encryptLevel,
                encryptLevelText:item.encryptLevelText
              })
            })

            userData.push(data);

            if(this.adminData.length>0){
              var userList=JSON.parse(JSON.stringify(this.adminData[0]))
              var newUserList =  JSON.parse(JSON.stringify(userData[0]));
              for(var i=0;i<newUserList.userList.length;i++){
                userList.userList.push(newUserList.userList[i])
              }
              userData[0].userList= userList.userList;
              this.$nextTick(()=>{
                this.adminData = JSON.parse(JSON.stringify(userData));
              })
            }else{
              this.adminData = userData;
            }

          } else {
            //console.log(response.data.msg);
          }
        });
    },

    // 获取会议室管理人员
    getRoomAdmin(){
      this.$app
        .post("/user/getRoomAdmin?a=" + Math.random(), { roomNo: this.step.roomNo })
        .then((res)=>{
          if (res.data.code == 0) {
            let managementIds = [];
            this.SelectedAdminData = [];
            res.data.data.map((item)=>{
              managementIds.push(item.pkid);
              this.SelectedAdminData.push({
                id: item.pkid,
                nickname: item.nickname,
                sort: item.sort
              })
            })
            this.step.managementIds = managementIds.join(",")
          }
        })
    },
    getDateFc () {//获取初始化数据函数集合
      //   获取设备信息
      this.$app.get("/admin/publicNode/getAll").then(res => {
        if (res.data.code === 0) {
          this.publicNodeList = res.data.data;
        }
      });
      // this.publicNodeList = [{"id":1,"img":"/file/2020/04/22/d65fdcdb-4bf3-4eba-aad0-1d91630f1db7.png","smallImg":"/file/2020/04/22/d65fdcdb-4bf3-4eba-aad0-1d91630f1db7_small.png","nodeName":"投影仪","sort":99,"isDel":0},{"id":2,"img":"/file/2020/04/22/5ab36b11-9968-40ef-b115-ff8d3672efc4.png","smallImg":"/file/2020/04/22/5ab36b11-9968-40ef-b115-ff8d3672efc4_small.png","nodeName":"显示器","sort":99,"isDel":0},{"id":3,"img":"/file/2020/04/22/10b03943-2901-4a45-b1e4-6cd92339284c.png","smallImg":"/file/2020/04/22/10b03943-2901-4a45-b1e4-6cd92339284c_small.png","nodeName":"空调","sort":99,"isDel":0},{"id":4,"img":"/file/2020/04/22/da9fe0ae-4541-4083-9ba1-173cfa65e01c.png","smallImg":"/file/2020/04/22/da9fe0ae-4541-4083-9ba1-173cfa65e01c_small.png","nodeName":"电子白板","sort":99,"isDel":0},{"id":5,"img":"/file/2020/04/22/5e684e67-29c4-4fca-b074-eea6feb30f48.png","smallImg":"/file/2020/04/22/5e684e67-29c4-4fca-b074-eea6feb30f48_small.png","nodeName":"WiFi","sort":99,"isDel":0},{"id":6,"img":"/file/2020/04/22/56cdfc65-be21-4578-90be-e87c3786b622.png","smallImg":"/file/2020/04/22/56cdfc65-be21-4578-90be-e87c3786b622_small.png","nodeName":"笔记本","sort":99,"isDel":0},{"id":7,"img":"/file/2020/04/22/ebca16ab-47a8-41b8-829b-b94360961540.png","smallImg":"/file/2020/04/22/ebca16ab-47a8-41b8-829b-b94360961540_small.png","nodeName":"大屏","sort":99,"isDel":0},{"id":8,"img":"/file/2020/04/22/51f50477-f3dd-4666-88a1-1dde0049d6d4.png","smallImg":"/file/2020/04/22/51f50477-f3dd-4666-88a1-1dde0049d6d4_small.png","nodeName":"电脑笔记本","sort":99,"isDel":0},{"id":9,"img":"/file/2020/04/22/0b1f4e2b-7419-4e15-ac3f-aa9ed285bd35.png","smallImg":"/file/2020/04/22/0b1f4e2b-7419-4e15-ac3f-aa9ed285bd35_small.png","nodeName":"激光笔","sort":99,"isDel":0}];
    },
    checkboxGrouFc (val) {//选择设备触发事件、
      this.step.publicNodeIds = val.join(",");
    },
    // 审核人员校验
    auditPersonnelCheck (rule, value, callback) {
      // 判断选择的审核人员无数据
      if (this.step.userIds == "" || this.step.userIds.length == 0) {
        return callback(new Error("请选择审核人员"));
      } else {
        callback();
      }
    },
    maxUserNumCheck (rule, value, callback) {// 人数校验
      if (value < 1) {
        return callback(new Error("请选择人数"));
      } else {
        callback()
      }
    },
    reviewCheck (rule, value, callback) { //是否审核
      if (!value && value !== 0) {
        return callback(new Error("请确认是否审核"));
      } else {
        callback()
      }
    },
    // 结束
    change() {
      // 选择远程信号配置类型配置不同的地址
      switch (this.remoteSwitch.type) {
        case "0": {
          this.remoteSwitch.url = "live100";
          break;
        }
        case "1": {
          this.remoteSwitch.url = "udp://@232.0.0.1:6268";
          break;
        }
        case "2": {
          this.remoteSwitch.url = "rtmp://192.168.88.6:1935/live/live200";
          break;
        }
        default:
          break;
      }
    },
    // rtmp推流配置选择
    rtmpPushFlowChange() {
      // 判断是否选择的开启
      if (this.rtmpPushFlowSwitch.isOpen == "true") {
        // 是开启则判断是否没有填写数据
        if (this.rtmpPushFlowSwitch.url == "") {
          // 是则设置默认的值
          this.rtmpPushFlowSwitch.url = "rtmp://192.168.88.6:1935/live/";
        }
      }
    },
    validateRoomNo (rule, value, callback) {

      var retest = /.*[\u4e00-\u9fa5]+.*$/
      if (retest.test(value)) {
        return callback(new Error("会议室编号不能含有中文"));
      }
      if (!value) {
        return callback(new Error("请输入会议室编号"));
      }
      this.$app
        .post("/boardroom/checkRoomNo", {
          roomNo: value,
          pkid: this.step.pkid,
        })
        .then((res) => {
          if (res.data.data.status == 1) {
            return callback(new Error("会议室编号已存在"));
          } else {
            callback();
          }
        });
    },
    handleSubmit () {
      var that = this;
      this.$refs["step"].validate((valid) => {
        if (valid) {
          that.loading = true;
          that.step.runningPadVersion = 0
          that.step.ext2 = JSON.stringify(that.remoteSwitch);
          // rtmp推流配置字符串化
          that.step.rtmpPushFlow = JSON.stringify(that.rtmpPushFlowSwitch);
          that.step.wifiInfo = JSON.stringify(that.wifiInfo);
          // that.step.auditUserIds = this.step.userIds.split(',');
          that.$app.post("/boardroom/saveroom?a=" + Math.random(), that.step)
            .then((res) => {
              if (res.data.code == 0) {
                that.$Message.success("保存成功！");
                //重新加载会议室列表
                that.$store.dispatch("getMeetingRoomList", that);
                that.handleBack();
              } else {
                that.loading = false;
                that.$Message.warning(res.data.msg);
              }
            });
        }
      });
    },
    handleBack () {
      this.$router.push({
        name: "system-room",
      });
    },
  },
  // 运行系统赋值
  computed:{
    // 运行系统赋值
    runningSysVer(){
      return this.$store.state.app.runningSysVer
    }
  },
  created () {
    // yangbo
    this.getDateFc()
    // Jieshu
    var pkid = this.$route.query.id;
    let self = this
    if (pkid != null && pkid != "") {
      // 修改赋值
      this.$app
        .post("/boardroom/getroominfobyid", { pkid: pkid })
        .then((res) => {
          if (res.data.code == 0) {
            self.step = res.data.data;
            self.step.canAudit = res.data.data.canAudit == true? true : false;
            self.step.type = res.data.data.type + ''? res.data.data.type + '' : '2';
            self.step.publicNodeIds = res.data.data.publicNodeIds
            self.step.maxUserNum = res.data.data.maxUserNum * 1
            if (self.step.publicNodeIds) {
              self.checkAllGroup = self.step.publicNodeIds.split(',');
            } else {
              self.checkAllGroup = []
            }
            self.step.areaIds = res.data.data.areaIds?res.data.data.areaIds:[]
            // self.step.areaIds.push(res.data.data.areaId);
            if (this.step.ext2) {
              this.remoteSwitch = JSON.parse(this.step.ext2);
            }
            // 判断rtmp推流配置是否有效
            if (this.step.rtmpPushFlow) {
              // 配置数据解析
              this.rtmpPushFlowSwitch = JSON.parse(this.step.rtmpPushFlow);
            }
            if(this.step.wifiInfo){
              this.wifiInfo = JSON.parse(this.step.wifiInfo);
            }
            if (res.data.data.userIds) {
              let newArrey = res.data.data.userIds.split(",");
              // 修改查询的已选择的审核人员数据
              self.userValue = newArrey.map(obj => {
                return parseInt(obj);
              });
            }

            // 获取会议室管理人员
            this.getRoomAdmin();
            this.isAreaMode = true;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    } else {
      this.pagetitle = " 新增会议室";
      this.isAreaMode = true;
      //获取排序最大值
      this.$misc.getMaxSort(
        this,
        "/boardroom/findBoardroomMaxSort",
        null,
        (res) => {
          //加载管理员列表
          this.editKey = false;
          this.step.sort = res;
        }
      );
    }

  },
};
</script>
