<style lang="less" scoped>
.mdmDiv {
  height: 100%;

  & > .ivu-row {
    height: 100%;
    margin-left: 0 !important;
    margin-right: 0 !important;

    &>.ivu-col{
      height: 100%;
    }
  }
  .ivu-tree {
    width: 100%;
    display: inline-block;
    &.leftMenuTree {
      height: 100%;
      & > .ivu-tree-children {
        max-height: 675px;
        color: #495060 !important;
      }

      .ivu-tree-list{
        cursor: move;
        display: flex;
        align-items: center;
        justify-content: space-between;
      }
    }
    ul {
      li {
        border-bottom: 1px #eee solid;
        margin: 0;
        position: relative;
        & > span:nth-child(2) {
          border-bottom: 1px #eee solid;
        }
      }
    }
    .btn {
      display: inline-block;
      // width: 77%;
      cursor: pointer;
      padding: 4px 0px;
      & > span {
        & > span,
        & > i {
          padding: 10px 0;
        }
      }
    }
    .ivu-tree-arrow {
      color: #495060 !important;
    }
  }

  .mdmAllBox{
    height: 100%;

    &>.ivu-row{
      height: 100%;

      /deep/.ivu-col{
        height: 100%;
      }
    }

    .mdmList{
      border-right: 1px solid #e9eaec;
    }
  }

  .selectedMdmBox,.groupingBox{
    height: 100%;
  }
  .selectedMdmBox{
    .selectedMdmList{
      height: 40px;
      border-bottom: 1px solid #e9eaec;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
  }

  .cardList{
    height: 100%;
    display: flex;
    flex-direction: column;

    /deep/.ivu-card-body{
      flex: 1;
      overflow: auto;
    } 
  }

  .addGrouping{
    position: absolute;
    right: 30px;
    top: 10px;
  }

  .sverMdmBtn{
    margin-top: 15px;
    float: right;
  }


  .mdmListBox{
    height: 100%;
    overflow: auto;
    .params-form .cardCon{
      width: 281px;
      .ivu-card-body{
        padding: 12px;
      }
    }

    .params-form .ivu-card-head{
      display: flex;
      align-items: center;
      justify-content: center;

      p {
        font-size:15px;
        width: 70%;
        white-space: normal;
        height: auto;
        padding-left: 18px;
      }
    }

    .params-form{
      /deep/.ivu-card-head{
        padding: 0;
        display: flex;
        align-items: center;
        padding-left: 16px;
        height: 50px;
      }
    }

    .mdmParams-formCon{
      margin-bottom: 14px;
      display: flex;
      flex-wrap: wrap;
      justify-content: flex-start;

      /deep/.ivu-card-extra{
        top: 7px;
      }

      /deep/.ivu-checkbox{
        position: absolute;
        left: 16px;
        top: 18px;
        z-index: 1;
      }
    }

    .paramsYes span,.paramsNo span{
      margin-right: 5px;
      border-radius: 50%;
      height: 8px;
      width: 8px;
      display: inline-block;
    }

    .paramsYes{
      color:#3399ff ;
    }

    .paramsNo{
      color:#c3cbd6 ;
    }

    .paramsYes span{
      background:#3399ff ;
    }

    .paramsNo span{
      background:#c3cbd6 ;
    }

    .cardTitle{
      height: 3rem;
      display: flex;
      align-items: center;
      line-height: 1.2rem;
      color: #9ea7b4;
    }

    .confidentialityBtn{
      display: flex;
      align-content: center;
    }

    .confidentialityImg{
      margin: 0.6rem 0;
      font-size: 0.8rem;
      color: #ddd;

      i{
          color: #ff9900;
          margin-right: 6px;
      }
    }

    .mdmParams-formCon .ivu-form-item{
      margin-bottom: 37px;
      margin-right: 18px;
      width: 281px;

      // &:nth-child(3n){
      //   margin-right: 0px;
      // }
    }

  }
  
  .inputStyle{
    margin-bottom: 0;

    /deep/.ivu-form-item-error-tip{
      top: 20%;
      left: auto;
      right: 110px;
      white-space: nowrap;
    }
  }
}
</style>
<template>
  <div class="mdmDiv">
    <Row :gutter="10">
      <Col span="5" v-if="!hideGrouping">
        <div class="groupingBox">
          <Card :bordered="true" :dis-hover="true" class="cardList">
            <p slot="title">
              <span>分组管理</span>
              <Button
              type="primary"
              class="addGrouping"
              @click="addGrouping"
              >添加分组</Button>
            </p>
            <div class="leftMenuTree ivu-tree">
              <ul class="ivu-tree-children overY">
                <li
                  v-for="(item, index) in groupingData"
                  :key="item.id"
                  @click="toggleGrouping(item, index)"
                  class="ivu-tree-list"
                  draggable="true"  
                  @dragstart="dragStart(index, $event)"  
                  @dragover.prevent  
                  @drop="dragDrop(index, $event)"  
                >
                  <span class="btn" style="">
                    <span>
                      <Icon
                        type="android-list"
                        style="margin-right: 5px"
                        :color="actiIndex == index ? '#2d8cf0' : '#495060'"
                      />
                      <span
                        style="display: inline-block; padding: 0; font-size: 12px; padding-right: 10px"
                        :style="{
                          color: actiIndex == index ? '#2d8cf0' : '#495060',
                        }"
                        >{{ item.name }}</span
                      >
                    </span>
                  </span>
                  <span>
                    <Button
                      icon="edit"
                      type="success"
                      size="small"
                      @click.stop="editGrouping(item)"

                    ></Button>
                    <Button
                      icon="trash-a"
                      type="error"
                      size="small"
                      @click.stop="delGrouping(item.id)"
                    ></Button>
                  </span>
                </li>
                <div v-if="groupingData.length == 0" style="text-align: center;color: #ccc;">暂无分组</div>
              </ul>
            </div>
            <!--删除提示框-->
            <Modal :mask-closable="false" v-model.trim="errModal" width="360">
              <p slot="header" style="color: #f60; text-align: center">
                <Icon type="information-circled"></Icon>
                <span>确认删除</span>
              </p>
              <div style="text-align: center">
                <p>删除后将无法恢复</p>
              </div>
              <div slot="footer">
                <Button
                  type="error"
                  size="large"
                  long
                  :loading="modal_loading"
                  @click="delitem"
                  >删除</Button
                >
              </div>
            </Modal>
            <!--新增、修改分组-->
            <Modal
              :mask-closable="false"
              v-model.trim="addModal"
              width="360"
              @on-cancel="removeValidate"
            >
              <p slot="header">
                <span>{{ title }}</span>
              </p>
              <div style="text-align:center">
                <Form
                  ref="deptStep"
                  :model="deptStep"
                  :rules="deptStepRules"
                  :label-width="90"
                  label-position="right"
                >
                  <FormItem label="分组名称：" prop="deptName">
                    <Input
                      v-model.trim="deptStep.deptName"
                      placeholder="请输入分组名称"
                    ></Input>
                  </FormItem>
                  <FormItem label="分组序号：" prop="deptSort">
                    <Input
                      v-model.trim="deptStep.deptSort"
                      placeholder="请输入分组序号"
                      :maxlength="4"
                    ></Input>
                  </FormItem>
                </Form>
              </div>
              <div slot="footer">
                <Button type="text" @click="removeValidate">取消</Button>
                <Button type="primary" :loading="confirm_loading" @click="saveGrouping">确认</Button>
              </div>
            </Modal>
          </Card>
        </div>
      </Col>
      <Col :span="hideGrouping?'24':'19'">
        <div class="mdmAllBox">
          <Row>
            <Col span="18" class="mdmList">
              <Card :bordered="false" :dis-hover="true" :shadow="false" class="cardList">
                <p slot="title">
                  MDM配置
                </p>
                <div class="mdmListBox">
                  <Form class="params-form" ref="paramsData" inline>
                    <div class="mdmParams-formCon" >
                      <Form-item v-for="item in mdmcontrolList" :key="item.itemNo">
                        <Checkbox-group @on-change="changeMdm($event,item)" v-model="mdmCheckIds">
                          <Checkbox :label="item.pkid" :disabled="item.isDisable">
                            <Card class="cardCon" >
                              <p slot="title">{{ item.itemName }} </p>
                              <p class="cardTitle">{{ item.description }}</p>
                            </Card>
                          </Checkbox>
                        </Checkbox-group>
                      </Form-item>
                    </div>
                  </Form>
                </div>
              </Card>
            </Col>
            <Col span="6">
              <div class="selectedMdmBox">
                <Card :bordered="false" :dis-hover="true" :shadow="false" class="cardList">
                  <p slot="title">
                    选择项
                  </p>

                  <div class="selectedMdmList" v-for="item in selectedMdmList" :key="item.pkid">
                    <div>
                      <span>{{ item.itemName }}</span>
                    </div>
                    <i-switch slot="extra" size="large" v-if="mdmItemValueTypeEnum.number != item.itemValueType" v-model="item.itemValue" true-value="true" false-value="false">
                      <span slot="open">打开</span>
                      <span slot="close">关闭</span>
                    </i-switch>
                    <div v-else> 
                      <Form ref="paramsData" :model="item" :rules="ruleValidate" :label-width="80" >
                        <Form-item label="" prop="itemValue" class="inputStyle">
                          <Input style="width: 100px;"  v-model="item.itemValue"/>
                        </Form-item>
                      </Form>
                    </div>
                  </div>
                  <div v-if="selectedMdmList.length == 0" style="text-align: center;color: #ccc;">暂无数据</div>
                  <div class="sverMdmBtn">
                    <Button
                      v-if="this.$route.query.id"
                      @click="goPage">
                      返回
                    </Button>
                    <Button
                      v-if="groupingData.length > 0"
                      type="primary"
                      :loading="saveMdm_loading"
                      @click="saveSelectedMdm()">
                      保存
                    </Button>
                  </div>
                </Card>
              </div>
            </Col>
          </Row>
        </div>
      </Col>
    </Row>
  </div>
</template>
<script>
export default {
  components: {},
  data() {
    // 验证分组序号
    const checkGroupingSort = (rule, value, callback) => {
      if (isNaN(value)) {
        callback(new Error("请输入数字"));
      } else  if (value>=0){
        callback();
      }else{
        callback(new Error("分组序号不能小于0！"));
      }
    };
    // 验证闹钟数值
    const alarmVolumeValid = (rule, value,callback) =>{
      var reg= /^(-1|[0-9]{1,2}|100)$/;
      if(value=='' || value == 'undefined'){
        this.isValidFlag = false;
        callback(new Error("闹钟音量不能为空"));
      } else if(!reg.test(value)){
        this.isValidFlag = false;
        callback(new Error("范围：0 - 100, -1不设置音量"));
      } else {
        this.isValidFlag = true;
        callback()
      }
    }
    return {
      hideGrouping:false,     // 是否隐藏分组
      dragStartIndex:"",      // 开始拖动的下标
      dragDropIndex:"",       // 结束拖动的下标
      isValidFlag: true,      // 闹钟验证是否通过
      alarmModal:false,       // 闹钟音量弹框
      paramsData:{
        itemValue:-1,
      },
      mdmItemValueTypeEnum:"",// mdm控制项值类型枚举
      collectId:"",           // 分组id
      actiIndex: -1,          // 点击分组的下标
      errModal: false,        // 删除分组节点时,显示、隐藏删除弹窗
      modal_loading: false,   // 删除分组节点时，开启、关闭按钮加载状态
      saveMdm_loading:false,  // 保存选择mdm按钮加载状态
      confirm_loading:false,  // 添加分组加载状态
      addModal:false,         // 添加分组弹框
      title:"添加分组",        // 添加分组弹框标题 
      groupingData: [],       // 分组列表数据
      selectedMdmList:[],     // 已选择的mdm数据
      mdmcontrolList:[],      // 所有的mdm数据列表
      mdmCheckIds:[],         // 选择的mdm id
      deptStep: {
        deptName:"",              // 分组名称
        deptSort:"",              // 分组序号
        id:""
      },
      delId:"",               // 要删除的分组id
      selectedItems:[],       // 初始已选择的mdm
      deptStepRules: {
        deptName: [
          { required: true, trigger: "blur", message: "分组名称不能为空" },
          {
            type: "string",
            max: 18,
            message: "最多18字",
            trigger: "blur"
          }
        ],
        deptSort: [
          { required: true, trigger: "blur", message: "分组序号不能为空" },
          { trigger: 'blur', validator: checkGroupingSort },
        ]
      },
      ruleValidate: {
        itemValue: [
          { required: true,  validator:alarmVolumeValid, trigger: 'blur' }
        ]
      },
    };
  },
  methods: {
    // 点击添加分组
    addGrouping(){
      this.deptStep.id = "";
      this.addModal = true;
    },
    // 点击编辑框
    changeMode(data){
      this.paramsData = data;
      this.alarmModal = true;
    },
    // 关闭弹框
    closeModal(){
      this.alarmModal = false;
      this.$refs.paramsData.resetFields();
    },
    // 保存闹钟音量
    handleAlarmVolume(){
      this.$refs.paramsData.validate(valid => {
        if(valid){
          this.alarmModal = false;
          this.mdmcontrolList.map((item)=>{
            if (item.pkid == this.paramsData.itemId) {
              item.itemValue = this.paramsData.itemValue;
            }
          })
        } 
      })
    },
    // 开关设置
    changeMdm(data,val){

      if (data.length == 0) {
        this.selectedMdmList = [];
        return
      }
      this.selectedMdmList = this.mdmcontrolList.filter(obj => data.some(id => id == obj.pkid));
      let mdmItemList = this.selectedMdmList.filter(obj => this.mdmItemValueTypeEnum.number == obj.itemValueType);
      
      if (mdmItemList.length == 0) {
        this.isValidFlag = true;
      }

      this.$forceUpdate();
    },
    // 返回上个页面
    goPage(){
      this.$store.commit("setIsMdmSelected", true);
      this.$router.go(-1);
    },
    // 保存选择的mdm数据
    saveSelectedMdm(){
      if (!this.isValidFlag) {
        return
      }
      this.saveMdm_loading = true;
      let selectedMdmList = JSON.parse(JSON.stringify(this.selectedMdmList)); 

      let selectedItems = [];

      selectedMdmList.map((item)=>{

        selectedItems.push({
          itemId: item.pkid,
          itemValue: item.itemValue
        })
      })

      this.$app
        .post("/mdmcontrol/group/saveSelectedItems", { collectId:this.collectId, selectedItems: selectedItems })
        .then((res) => {
          this.saveMdm_loading = false;
          if (res.data.code == 0) {
            // this.getGroupList();
            this.toggleGrouping({ id: this.collectId },this.actiIndex);
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
        });

    },
    // 取消选择的mdm数据
    closeMdm(index){
      this.selectedMdmList.splice(index,1);
    },
    // 清空表单验证关闭模态框
    removeValidate() {
      this.addModal = false;
      this.$refs["deptStep"].resetFields();
    },
    saveGrouping(){
      this.$refs.deptStep.validate(valid => {
        if (valid) {
          this.confirm_loading = true;
          this.$app
            .post("/mdmcontrol/group/save", { name:this.deptStep.deptName, sort: this.deptStep.deptSort, id: this.deptStep.id })
            .then((res) => {
              this.addModal = false;
              if (res.data.code == 0) {
                this.getGroupList();
                this.$Message.success("添加成功");
              } else {
                this.$Message.error(res.data.msg);
              }
              this.removeValidate();
              this.confirm_loading = false;
            });
        }
      })
    },
    // 编辑分组
    editGrouping(data){
      this.deptStep = {
        id: data.id,
        deptName: data.name,
        deptSort: data.sort + "",
      };
      this.addModal = true;
    },
    delGrouping(id){
      this.errModal = true;
      this.delId = id;
    },
    //删除提示
    delitem() {
      this.modal_loading = true;
      this.$app
        .post("/mdmcontrol/group/delete", { collectIds: [this.delId] })
        .then((res) => {
          this.modal_loading = false;
          this.errModal = false;
          if (res.data.code == 0) {
            this.getGroupList();
            this.$Message.success("删除成功");
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 请求mdm分组
    getGroupList(callBack) {
      this.$app
        .post("/mdmcontrol/group/list",{})
        .then((res) => {
          if (res.data.code == 0) {
            this.groupingData = res.data.data;
            if (callBack) {
              callBack();
            } else{
              this.toggleGrouping(this.groupingData[0],0)
            }
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    dragStart(index, $event){
      this.dragStartIndex = index;
    },
    async dragDrop(index, $event){
      this.dragDropIndex = index;
      await this.$app
        .post("/mdmcontrol/group/save", { 
          name:this.groupingData[this.dragStartIndex].name, 
          sort: this.groupingData[this.dragDropIndex].sort, 
          id: this.groupingData[this.dragStartIndex].id 
        })
        .then((res) => {
          if (res.data.code == 0) {

          } else {
            this.$Message.error(res.data.msg);
          }
        });

      await this.$app
        .post("/mdmcontrol/group/save", { 
          name:this.groupingData[this.dragDropIndex].name, 
          sort: this.groupingData[this.dragStartIndex].sort, 
          id: this.groupingData[this.dragDropIndex].id 
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.getGroupList();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 点击分组详情
    toggleGrouping(data, i) {
      if (!data) {
        return
      }
      this.actiIndex = i;
      this.collectId = data.id;

      this.$app
        .post("/mdmcontrol/group/findSelectedItems",{ collectId: data.id })
        .then((res) => {
          if (res.data.code == 0) {
            this.selectedItems = res.data.data;
            let selectedItems = [];
            res.data.data.map((item)=>{
              selectedItems.push(item.itemId);
            })

            // 右侧选择的mdm数据
            this.selectedMdmList = [];
            // 数据选择的双向绑定
            this.mdmCheckIds = [];
            this.mdmcontrolList.map((item)=>{
              // if (item.itemValueType == this.mdmItemValueTypeEnum.number) {
              //   item.itemValue = -1;
              // } else{
              //   item.itemValue = "false";
              // }
              if (selectedItems.indexOf(item.pkid) != -1) {
                item.itemValue = res.data.data[selectedItems.indexOf(item.pkid)].itemValue;
                this.selectedMdmList.push({
                  pkid: item.pkid,
                  itemValue: res.data.data[selectedItems.indexOf(item.pkid)].itemValue,
                  itemName: item.itemName,
                  itemValueType: item.itemValueType
                });
                this.mdmCheckIds.push(item.pkid);
              }
            })
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },

    // 根据id获取是哪个分组详情
    groupingInfo(){
      this.groupingData.map((item,index)=>{
        if (item.id == this.$route.query.id) {
          this.toggleGrouping(item,index)
        }
      })
    },
    // 请求mdm数据列表
    getMdmcontrolList(callBack) {
      this.$app
        .post("/mdmcontrol/item/list")
        .then((res) => {
          if (res.data.code == 0) {
            this.mdmcontrolList = res.data.data;
            if(callBack){
              callBack();
            }
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
  },
  mounted() {
    if (this.$route.query.id) {
      this.hideGrouping = true;
    }
    this.mdmItemValueTypeEnum = JSON.parse(sessionStorage.getItem('emums')).mdmItemValueTypeEnum;
    this.getMdmcontrolList(()=>{
      if (this.$route.query.id) {
        this.toggleGrouping({ id:this.$route.query.id })
      } else{
        this.getGroupList();
      }
    });
  },
};
</script>
