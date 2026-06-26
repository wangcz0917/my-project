<template>
  <div>
    <Modal :mask-closable="false" v-model.trim="temporaryUserListModal" width="720" id="temporaryUserListModal" @on-cancel="closeTemporaryUser">
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="ios-list"></Icon>
        <span>临时人员授权</span>
      </p>
      <!--搜索-->
      <div class="userModalTop">
        <Row slot="title">
          <Col span="6">
            <Row type="flex"
                justify="start"
                class="mainHeaderL">
              <Button type="primary"
                      icon="plus"
                      v-if="isAddUser"
                      @click="changeTemporaryUser(true)">添加临时人员</Button>
            </Row>
          </Col>
          <Col span="18">
            
          </Col>
        </Row>
      </div>

      <Table
        stripe
        border
        class="controlAuthorization"
        :columns="tableColumns"
        :data="temporaryUserData"
        height="521"
      ></Table>
      <div slot="footer">
        <Button type="text" @click="closeTemporaryUser">关闭</Button>
      </div>
    </Modal>
        <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="userStatusEnums">
    </AuthorizeModal>
  </div>
</template>

<script>
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
export default {
  components: {
    AuthorizeModal
  },
  computed: {
    ControlCenter() {
      return this.$store.state.app.ControlCenter;
    },
  },
  // 临时人员授权
  name: "temporaryUserList",
  props: {
    topicId:{
      type: String,
      default: ""
    },
    topicList:{
      type: Array,
      default: () => []
    },
    meetingInfo:{
      type: Object,
      default: () => {}
    },
  },
  data () {
    return {
      // 是否可以添加临时人员
      isAddUser:false,
      // 点击人员授权得人员id
      userId:"",
      // 临时人员列表
      temporaryUserData:[],
      // 人员状态
      userStatusEnums:{}, 
      // 弹框状态
      temporaryUserListModal: false,
      tableColumns: [
        {
          title: "人员名称",
          key: "nickName",
          width: 100,
          ellipsis: true,
        },
        {
          title: "职务",
          key: "company",
          minWidth: 100,
          ellipsis: true,
        },
        {
          title: "人员密级",
          key: "encryptLevel",
          minWidth: 80,
          ellipsis: true,
          render: (h, params) => {
            var encryptLevel = params.row.encryptLevel;
            var encryptLevelName=''
            this.$store.commit("judgeMeetLevelUser", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
              encryptLevelName=name
            }} );
            return h("div", encryptLevelName);
          },
        },
        {
          title: "人员状态",
          key: "userStatus",
          minWidth: 85,
          render: (h, params) => {
            let text = "";
            let color = "";
            switch (params.row.userStatus) {
              // 正常
              case this.userStatusEnums.normal.value:
                text = this.userStatusEnums.normal.name;
                color = "#19be6b";
                break;

              // 禁用
              case this.userStatusEnums.disable.value:
                text = this.userStatusEnums.disable.name;
                color = "#ed3f14";
                break;

              // 已锁定
              case this.userStatusEnums.lock.value:
                text = this.userStatusEnums.lock.name;
                color = "#ed3f14";
                break;

              // 待授权
              case this.userStatusEnums.authorizing.value:
                text = this.userStatusEnums.authorizing.name;
                color = "#f90";
                break;

              // 授权拒绝
              case this.userStatusEnums.unauthorized.value:
                text = this.userStatusEnums.unauthorized.name;
                color = "#ed3f14";
                return h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: params.row.authorizedRemark,
                      placement: "top",
                    },
                  },
                  [
                    h("span" ,
                      {
                        style: {
                          color: color,
                        },
                      },
                      text
                    ),
                  ]
                )
                break;
            
              default:
                break;
            }

            return h("span",
              {
                style: {
                  color: color,
                },
              },
              text
            );
          }
        },
        {
          title: "操作",
          key: "action",
          width: 160,
          align: "center",
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                  disabled: !this.isAddUser || params.row.userStatus == this.userStatusEnums.authorizing.value,   // 创建人或者发起人可以修改人员
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    this.changeTemporaryUser(true, params.row);
                  },
                },
              },'修改'),
              h("Button", {
                props: {
                  type: "warning",
                  icon: "android-checkbox-outline",
                  size: "small",
                  disabled: !this.$_isSpecialRole().CONFERENCE_COORDINATOR || params.row.userStatus != this.userStatusEnums.authorizing.value,   // 不是待授权则禁用按钮
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    this.userId = params.row.userId;
                    this.$refs.authorizeModal.authModal = true;
                  },
                },
              },'授权'),
            ]);
          },
        },
      ],
    }
  },
  methods: {
    // 点击关闭临时人员管理弹框
    closeTemporaryUser(){
      this.temporaryUserListModal = false;
      this.$emit("closeTemporaryUser");
    },
    // 点击添加临时人员
    changeTemporaryUser(data,userInfo){
      this.$emit("changeTemporaryUser",data,userInfo);
    },
    // 改变人员状态
    handleStatusChange(formValidate){
      let params = {
        userIds: [this.userId],
        status: formValidate.status,
        authorizedRemark: formValidate.authorizedRemark,
      }
      this.$app.post("/user/updateStatus", params).then(res =>{
        if (res.data.code == 0) {
          this.temporaryUserOpen(true);
          this.$Message.success("操作成功");
          if (params.status == this.userStatusEnums.normal.value) {
            let userData = {
              userID: this.userId,
              userStatus: params.status,
            }
            this.ControlCenter.treatData().editUser(userData);
            this.ControlCenter.refresh().person();
          }
        } else {
          this.$Message.error(res.data.msg);
        }
      })
    },
    // 请求临时人员列表 显示弹框
    temporaryUserOpen(isShowModal) {
      
      let userId = sessionStorage.getItem("setUserId");
      this.isAddUser = false;
      
      if (userId == this.meetingInfo.originator || userId == this.meetingInfo.creatorId) {
        this.isAddUser = true;
      }
      
      let topicId = this.topicId;
      if (!this.topicId) {
        topicId = this.topicList[0].id ? this.topicList[0].id : this.topicList[0].topicID;
      }
      this.$app
        .post("/meetingTopicUser/list", { topicIds: [topicId], userType: "64" })
        .then((response) => {
          if (response.data.code == 0) {
            this.temporaryUserData = response.data.data;
            if (!isShowModal) {
              this.temporaryUserListModal=true; 
            }
          } else{
            this.$Message.error(response.data.msg);
          }
        });
    },
    
  },
  watch:{
    
  },
  created () { 
    this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;
  },
};
</script>

<style lang="less" scoped>
  .userModalTop{
    padding-bottom: 1rem;
  }
  #temporaryUserListModal{
    /deep/.ivu-modal-mask{
      z-index: 999;
    }
    /deep/.ivu-modal-wrap{
      z-index: 999;
    }
  }
</style>
