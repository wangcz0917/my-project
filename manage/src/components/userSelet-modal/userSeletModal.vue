<template>
  <div>
    <!-- 不需弹框可删除展示人员 -->
    <div class="selectDelUserBox" v-if="isdelUser">
      <Tag v-for="item in selectDelUser" :key="item.id" :name="item.nickname" closable @on-close="handleClose(item.id,true)">{{ item.nickname }}</Tag>
      <Button icon="ios-plus-empty" type="dashed" size="small" @click="openUserModal">选择人员</Button>
    </div>
    <!-- 选择人员弹框组件 -->
    <Modal
      :mask-closable="false"
      v-model.trim="perPeopleModal"
      :width="componentType === 'multiple'?'1200':'1000'"
      :id="modalId"
      @on-cancel="closeUser"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-round"></Icon>
        <span>选择人员</span>
      </p>
      <seletUser
        ref="refSeletUser"
        :componentType="componentType"
        :modelUserData="modelUserData"
        :notDelUserData="notDelUserData"
        :selectDelUser="selectDelUser"
        :selectRadioUser="selectRadioUser"
        :isShowStyle="isShowStyle"
        :ScrollHeight="485"
        @addPageCon="addPageCon"
        @getUserData="getUsersByDept"
        :peopleModal="perPeopleModal"
        :isShouLeft="isShouLeft"
        :isLevelDisabled="isLevelDisabled"
        :modalId="modalId">
      </seletUser>
      <div slot="footer">
        <Button type="text" @click="closeUser">关闭</Button>
        <Button type="primary" @click="addUserConfirm" :loading="okLoading">确定</Button>
      </div>
    </Modal>
  </div>
</template>
<script>
// import VueEasyTree from "@/components/vue-easy-tree";
import seletUser from "@/components/userSelet-modal/seletUser";
export default {
  name: "userSeletModal",
  components:{
    // VueEasyTree,
    seletUser
  },
  data() {
    return {
      perPeopleModal: false, //控制人员选择框开启关闭
      deptTreeData: [], //选择人员组件的数据
      searchUserVal: "", //人员搜索内容
      delid:-1,     // 弹框外删除人员
      isRefresh: true,      // 当切换单选多选时重新刷新人员数据
      choosePerson:"",      // 单选人员id
      choosePersonRecordData:{},  // 单选人员数据
      selectedData:[],      // 多选人员数据
    };
  },
  props: {
    // 弹框开关
    peopleModal: {
      type: Boolean,
      default: false,
    },
    // 单选/多选
    componentType: {
      type: String,
      default: "radio",
    },
    // 外部传入的人员数组
    modelUserData: {
      type: Array,
      default: () => [],
    },
    // 确定按钮loading
    okLoading: {
      type: Boolean,
      default: false,
    },
    // 多选已选择不可删除的人员
    notDelUserData: {
      type: Array,
      default: () => [],
    },
    // 多选已选择可删除人员集合
    selectDelUser: {
      type: Array,
      default: () => [], 
    },
    // 单选已选择的人员
    selectRadioUser: {
      type: Object,
      default: ()=> {},
    },
    // 是否显示不可删除的原有人员样式
    isShowStyle: {
      type: Boolean,
      default: false
    },
    // 是否在弹框外显示可删除人员
    isdelUser: {
      type: Boolean,
      default: false
    },
    // 是否清空搜索栏
    isClearSearchVal: {
      type: Boolean,
      default: false
    },
    // 是否显示左侧部门
    isShouLeft: {
      type: Boolean,
      default: true,
    },
    // 是否使用人员密级禁用选择
    isLevelDisabled:{
      type: Boolean,
      default: false,
    },
    // 弹框id，用于重复调用组件时，数据初始化
    modalId: {
      type: String,
      default: "choosePeopleModal"
    },
  },
  methods: {
    openUserModal(){
      this.perPeopleModal = true;
      this.$refs.refSeletUser.getUsersByDept({ id: null }, "",true);
    },
    addPageCon(data,searchVal){
      //console.log(data)
      if(data[0].type){
        this.pageNo++
      }else{
        this.pageNo--
      }
      this.getUsersByDept(data,searchVal)
    },
    // 弹框外删除人员
    handleClose(id,userArr){
      this.$refs.refSeletUser.handleClose(id, ()=>{
        this.$emit("handleClose2",id);
      },userArr)
    },
    // 请求数据
    getUsersByDept(data, searchVal) {
      // debugger
      // if(!this.perPeopleModal){
      //   return
      // }
      if (data && data.length > 0) {
        this.deptIdData = data;
      }
      if (searchVal != undefined) {
        this.searchUserVal = searchVal
      }
      // 弹框关闭后再去清空搜索条件 去请求数据
      setTimeout(() => {
        if (this.isClearSearchVal && !this.peopleModal) {
          this.searchUserVal = "";
          this.$refs.refSeletUser.searchUserVal = '';
        }
        this.$emit("getUserData", this.deptIdData, this.searchUserVal)
      });
    },
    // 关闭弹框
    closeUser() {
      this.$refs.refSeletUser.radioClose();
      this.$emit("module-colse");
      if (this.isdelUser) {
        this.perPeopleModal = false
      }
      // this.getUsersByDept(this.deptIdData, this.searchUserVal);
    },
    // 保存选择人员
    addUserConfirm() {
      // 调用子组件方法返回数据
      this.$refs.refSeletUser.emitData((data)=>{
        if (this.componentType === "radio") {
          this.choosePerson = data.id;
          this.choosePersonRecordData = data;
          this.$emit("radio-end", this.choosePerson, this.choosePersonRecordData);
        } else if (this.componentType === "multiple") {
          this.selectedData = data;
          let endSelectData = [];
          this.selectedData.map((item)=>{
            endSelectData.push(item.id);
          })
          // endSelectData = [...new Set(endSelectData)];
          // this.selectedData = this.selectedData.filter((item, index, self) =>  
          //   index === self.findIndex(t => (  
          //     t.id === item.id  
          //   ))  
          // );  
          this.$emit(
            "multiple-end",
            endSelectData,
            this.selectedData,
          );
        }
        if (this.isdelUser) {
          this.perPeopleModal = false
        } 
        // this.$refs.refSeletUser.getUsersByDept({ id: null }, "",true);
        // this.getUsersByDept(this.deptIdData, this.searchUserVal);
      })
    },
  },
  watch: {
    peopleModal: function (val) {
      this.perPeopleModal = val;
      if (val) {
        this.$refs.refSeletUser.getUsersByDept({ id: null }, "",true);
      }
    },
  },
};
</script>
<style lang="less" scoped>
  .selectDelUserBox{
    max-height: 100px;
    overflow: auto;
  }

  #choosePeopleModal{
    /deep/.ivu-modal-wrap{
      z-index: 1001;
    }
  }
</style>
