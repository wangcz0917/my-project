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
          justify="start">
          <Button type="primary"
                  :disabled="endSelectData.length==0"
                  @click="setMeetingMdm"
                  class="meetingListDelete"
                  icon="navigate">保存</Button>
        </Row>
      </div>

      <!-- 配置 -->
       <div v-show="currentIndex == 'meet'">
        <configuration></configuration>
      </div>
    </div>
  </div>
</template>
<script>
import configuration from "../../wzhsystem/configuration/configuration.vue" 
export default {
  components: {
    configuration,
  },
  data() {
    return {
      currentIndex:'meet',      // 菜单绑定
      groupingData:[],          // mdm分组
      endSelectData:[],         // 选择的分组
      tableData:[],             // 表格分组
      isDisabled:false,         // 是否禁用激活按钮
      isDisabledIdList:[],      // 已保存过的分组id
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
          title: "操作",
          key: "action",
          width: 250,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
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
                          jump:"meetingTypeConfig",
                        },
                      });
                    },
                  },
                },"详情"),
                // h("Button", {
                //   props: {
                //     type: "success",
                //     icon: "flash",
                //     size: "small",
                //     disabled: this.setDisabledFun(params.row),
                //   },
                //   style: {
                //     margin: "0 2px",
                //   },
                //   on: {
                //     click: () => {

                //       if (this.isDisabledIdList.indexOf(params.row.id) == -1) {
                //         this.$Message.error("请先保存此项分组")
                //         return
                //       }

                //       this.setActivation(params.row.id,true);
                //       this.tableData.map((item)=>{
                //         item.isActive = true;
                //         if (item.id == params.row.id) {
                //           item.isActive = false;
                //         }
                //       })
                //     },
                //   },
                // },"激活"),
                // h("Button", {
                //   props: {
                //     icon: "minus-circled",
                //     type: "warning",
                //     size: "small",
                //     disabled: !params.row.isActive
                //   },
                //   style: {
                //     margin: "0 2px",
                //   },
                //   on: {
                //     click: () => {
                //       this.setActivation(params.row.id,false);
                //     },
                //   },
                // },"取消激活"),
              ]);
          },
        },
      ],
    };
  },
  mounted() {
    this.currentIndex = "meet";
    if (this.$route.query.currentIndex) {
      this.currentIndex = this.$route.query.currentIndex;
    }
  },
  
  methods: {
    setDisabledFun(data,isActive){
      if (this.endSelectData.indexOf(data.id) != -1) {
        if (data.isActive || this.isDisabled) {
          this.isDisabled = true;
          return true
        } else{
          return false
        }
      }else{
        return true
      }
      
    },
    changeChose(val){
      this.endSelectData = [];
      val.map((item)=>{
        this.endSelectData.push(item.id);
      })
    },
    // 激活选择的mdm分组
    setActivation(id,active){
      this.$app
        .post("/meeting/mdm/updateCollectActive",{ meetingId: this.$route.query.id, collectId:id, active: active })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success(active?"激活成功":"关闭成功");
            this.getMeetingMdm();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 保存选择的mdm分组
    setMeetingMdm(){
      if (this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }

      this.$app
        .post("/meeting/mdm/saveSelectedCollect",{ meetingId: this.$route.query.id, collectIds:this.endSelectData })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.getMeetingMdm();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 获取会议类型选择的mdm分组
    getMeetingMdm(){
      this.$app
        .post("/meeting/mdm/findSelectedCollect",{ meetingId: this.$route.query.id })
        .then((res) => {
          if (res.data.code == 0) {
            this.endSelectData = [];
            this.tableData = [];
            this.isDisabledIdList = [];
            this.isDisabled = false;
            this.groupingData.map((item)=>{
              item._checked = false;
              item.isActive = false;
              res.data.data.map((list)=>{
                if (item.id == list.collectId) {
                  // 激活状态
                  item.isActive = list.isActive;
                  // 已保存过的id判断是否可以激活
                  this.isDisabledIdList.push(list.collectId);
                  if (item.isActive) {
                    // 是否全部禁用激活按钮
                    this.isDisabled = true;
                  }
                  // 选择状态
                  item._checked = true;
                  // 双休绑定已选择过的分组id
                  this.endSelectData.push(list.collectId);
                }
              })
            })

            setTimeout(() => {
              this.tableData = this.groupingData;
            });

            this.$forceUpdate();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 切换菜单
    changeMenu(val) {
      this.currentIndex = val;

      if(val == "mdm"){
        this.getGroupList();
      }
    },
    // 请求mdm分组
    getGroupList() {
      this.$app
        .post("/mdmcontrol/group/list",{})
        .then((res) => {
          if (res.data.code == 0) {
            this.groupingData = res.data.data;

            this.getMeetingMdm();
          } else{
            this.$Message.error(res.data.msg);
          }
        });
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
</style>
