<template>
   <div class="congfigBox">
    <Menu :active-name="currentIndex" class="configMenu" @on-select="changeMenu">
      <div class="layout-assistant">
        <Menu-item name="meet">
          <Icon type="ios-paperplane" size="18"></Icon>会议配置
        </Menu-item>
        <Menu-item name="mdm">
          <Icon type="android-lock" size="16"></Icon>MDM配置
        </Menu-item>
      </div>
    </Menu>
    <div class="rightContent">

      <div v-show="currentIndex == 'mdm'" class="mdmStyle">
        <Table 
          :data="tableData" 
          :columns="tableColumns1" 
          stripe
          @on-selection-change="changeChose">
        </Table>

        <!--底部功能栏-->
        <Row 
          type="flex"
          class="bottomBtn"
          justify="start"
          >
          <Poptip confirm
                    title="是否删除所选配置？"
                    @on-ok="delMdm"
                    @on-cancel="endSelectData = [];"
                    placement="top-start">
                    <Button type="error"
                      :disabled="endSelectData.length == 0"
                      style="margin-right: 10px;"
                      icon="trash-a">删除</Button>
          </Poptip>

          <Button type="primary"
                  @click="clickAddBtn"
                  icon="plus-round">添加</Button>
        </Row>
        <!--底部功能栏-->
        <div style="position:absolute;bottom:30px;right: 20px;">
          <Row class="mainFooter" type="flex" align="middle" justify="space-between">
            <Button style="width: 100px;" @click="back">返回</Button>
          </Row>
        </div>
      </div>

      <!-- 配置 -->
       <div v-show="currentIndex == 'meet'">
        <configuration></configuration>
      </div>
    </div>

    <!--终端列表-->
    <Modal :mask-closable="false" v-model.trim="mdmListModal" class="mdmModalStyle">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-circled"></Icon>
        <span>MDM分组列表</span>
      </p>
      <!--搜索-->
      <div class="">
        <Row slot="title">
          <Col span="24">
            <Row type="flex"
                justify="start">
                <Input
                  v-model.trim="mdmSearch"
                  placeholder="请输入分组名称查询"
                  clearable
                  style="width: 200px;margin-bottom: 15px;"
                  @on-change="searchMdmList"
                />
            </Row>
          </Col>
        </Row>
      </div>

      <Table
        stripe
        border
        :columns="mdmTableColumns"
        :data="allMdmTableData"
        @on-selection-change="changeMdm"
      ></Table>
      <div style="margin: 10px 10px 0; overflow: hidden">
      </div>
      <div slot="footer">
        <Button @click="mdmListModal = false">关闭</Button>
        <Button @click="setMeetingMdm" type="primary">确认</Button>
      </div>
    </Modal>

  </div>
</template>
<script>
import configuration from "../../wzhsystem/configuration/configuration.vue" 
export default {
  components: {
    configuration,
  },
  computed:{
    isMdmSelected() {
      return this.$store.state.app.isMdmSelected;
    },
  },
  data() {
    return {
      currentIndex:'meet',      // 菜单绑定
      endSelectData:[],         // 选择的分组
      tableData:[],             // 表格分组
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "控制组名称",
          key: "name",
          minWidth: 200,
        },
        {
          title: "管控状态",
          key: "isActive",
          minWidth: 100,
          render: (h, params) => {
            let statusObj = { color: "#abbac3", text: "关闭" };
            if (params.row.isActive) {
              statusObj = { color: "#82af6f", text: "开启" };
            }
            
            return h(
              "Tag",
              {
                props: {
                  type: "border",
                  color: statusObj.color,
                },
                style: {
                  cursor: "default",
                },
              },
              statusObj.text
            );
          }
        },
        {
          title: "操作",
          key: "action",
          width: 250,
          align: "center",
          render: (h, params) => {
            return h("div",
              [
                h("Button", {
                  props: {
                    type: "info",
                    icon: "document-text",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.$router.push({
                        name: "system-mdm-management",
                        query: {
                          id: params.row.id,
                          jump: "meetingConfig_edit",
                        },
                      });
                    },
                  },
                },"详情"),
                h("Button", {
                  props: {
                    type: "success",
                    icon: "flash",
                    size: "small",
                    // disabled: this.setDisabledFun(params.row),
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.setActivation(params.row.id,true);
                    },
                  },
                },"管控"),
                h("Button", {
                  props: {
                    icon: "minus-circled",
                    type: "warning",
                    size: "small",
                    // disabled: this.setDisabledFun(params.row),
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      this.setActivation(params.row.id,false);
                    },
                  },
                },"取消管控"),
              ]);
          },
        },
      ],
      mdmEndSelectData:[],
      allMdmTableData:[],       // 弹框中所有以及查询的mdm分组
      mdmListModal:false,       // mdm所有分组弹框
      mdmSearch:"",             // mdm搜索
      mdmTableColumns:[
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "控制组名称",
          key: "name",
        },
      ],
    };
  },
  mounted() {
    this.currentIndex = "meet";
    if (this.isMdmSelected) {
      this.currentIndex = "mdm";
      this.getMdmGroupList(()=>{
        this.getMeetingMdm();
      })
    }
    this.$store.commit("setIsMdmSelected", false);
  },
  
  methods: {
    // 删除mdm分组
    delMdm(){
      this.$app
        .post("/mdmcontrol/meeting/collect/delete",{ meetingId: this.$route.query.id, collectIds: this.endSelectData, })
        .then((res) => {
          if (res.data.code == 0) {
            this.sendMdm("delMdm");
            this.getMeetingMdm();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 点击添加按钮
    clickAddBtn(){
      this.mdmSearch = "";
      this.mdmEndSelectData = [];
      this.mdmListModal = true;
      this.getMdmGroupList();
    },
    // 所有分组中选中的mdm
    changeMdm(val){
      this.mdmEndSelectData = [];
      val.map((item)=>{
        this.mdmEndSelectData.push(item.id);
      })
    },
    // 搜索mdm
    searchMdmList(){
      this.getMdmGroupList();
    },
    // 点击添加获取所有mdm分组
    getMdmGroupList(callBack){
      this.$app
        .post("/mdmcontrol/group/list",{ search: this.mdmSearch })
        .then((res) => {
          if (res.data.code == 0) {
            this.allMdmTableData = res.data.data;
            if (callBack) {
              callBack()
            } else{
              this.getAllDisabled();
            }
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    setDisabledFun(){
      if (this.$route.query.type == "isMeetingtemplate") {
        return true
      }else{
        return false
      }
      
    },
    changeChose(val){
      this.endSelectData = [];
      val.map((item)=>{
        this.endSelectData.push(item.id);
      })
    },
    // 向参会端发送开启关闭mdm
    sendMdm(mdmType){
      if (this.$route.query.type == "isMeetingtemplate") {
        return
      }
      const clientType = this.$store.state.app.enums.clientType;

      let data = {
        type: mdmType,
        data: "",
      }
      this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
        "nodeControl",
        data,
        null,
        [this.$route.query.id],
        null,
        null,
        [
          clientType.ELEVATOR,
          clientType.ELEVATOR_BIG_SCREEN,
          clientType.PAD,
        ],
        "Allow"
      );
    },
    // 激活选择的mdm分组
    setActivation(id,isOpenMdm){
      this.$app
        .post("/mdmcontrol/meeting/collect/active",{ meetingId: this.$route.query.id, collectId:id, active: isOpenMdm })
        .then((res) => {
          if (res.data.code == 0) {
            // 会议类型中点击激活
            if (this.$route.query.type == "isMeetingtemplate") {
              this.$Message.success(isOpenMdm?"开启成功":"关闭成功");
            } else{
              this.$Message.success(isOpenMdm?"发送成功":"关闭成功");
              this.sendMdm(isOpenMdm?"mdmSet":"mdmReset");
            }
            this.getMeetingMdm();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 保存选择的mdm分组
    setMeetingMdm(){
      if (this.mdmEndSelectData.length>0) {
        this.$app
          .post("/mdmcontrol/meeting/collect/selected",{ meetingId: this.$route.query.id, collectIds:this.mdmEndSelectData })
          .then((res) => {
            if (res.data.code == 0) {
              this.mdmListModal = false;
              this.$Message.success("保存成功");
              this.sendMdm("addMdm");
              this.getMeetingMdm();
            } else{
              this.$Message.error(res.data.msg);
            }
          });
      } else{
        this.mdmSearch = "";
        this.mdmListModal = false;
        this.getAllDisabled();
      }
    },
    // 获取会议类型选择的mdm分组
    getMeetingMdm(){
      this.$app
        .post("/mdmcontrol/meeting/collect/list",{ meetingId: this.$route.query.id })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.tableData = [];
            this.tableData = res.data.data;
            this.getAllDisabled();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 设置所有分组的禁选项
    getAllDisabled(){
      let disabledNames = [];
      // 不知道相同的id，暂时用名称代替
      this.tableData.map((item)=>{
        disabledNames.push(item.name);
      })
      this.allMdmTableData.map((item)=>{
        item._disabled = false;
        if (disabledNames.indexOf(item.name) != -1) {
          item._disabled = true;
        }
      })
      this.allMdmTableData = JSON.parse(JSON.stringify(this.allMdmTableData));
    },
    // 切换菜单
    changeMenu(val) {
      this.currentIndex = val;

      if(val == "mdm"){
        this.getMdmGroupList(()=>{
          this.getMeetingMdm();
        })
      }
    },
    // 返回
    back() {
      this.$router.go(-1);
    },
  }
};
</script>
<style lang="less" scoped>
.congfigBox {
  box-sizing: border-box;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  padding: 30px 0;
  width: 100%;
  height: 100%;
  background: #fff;
  overflow: hidden;
  vertical-align: top;
  position: relative;
  display: flex;

  .bottomBtn{
    margin: 15px;
  }

  .configMenu {
    width: 200px !important;
    flex-grow: 0;
    vertical-align: top;
    color: #999999;

    // display: inline-block;
    :global(.ivu-icon) {
      width: 15px;
      font-size: 15px;
    }

    :global(.ivu-menu-item) {
      font-size: 16px;
    }
  }

  .rightContent {
    flex-grow: 1;
    height: 100%;
    width: 100%;
    overflow: auto;
  }
  
}

.mdmModalStyle{
  /deep/.ivu-modal-body{
    max-height: 500px;
    overflow: auto;
  }
}
</style>
