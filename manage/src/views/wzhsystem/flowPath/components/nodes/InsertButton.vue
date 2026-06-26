<template>
  <Poptip placement="bottom-start" title="添加流程节点" width="320">
    <div class="node-select" slot="content">
      <div @click="addApprovalNode">
        <i class="el-icon-s-check" style="color:rgb(255, 148, 60);"></i>
        <span>审批人</span>
      </div>
      <!-- <div @click="addConditionsNode" v-if="isShowBranch">
        <i class="el-icon-share" style="color:rgb(21, 188, 131);"></i>
        <span>条件分支</span>
      </div> -->
      <div @click="addCcNode">
        <i class="el-icon-s-promotion" style="color:rgb(50, 150, 250);"></i>
        <span>知会人</span>
      </div>
    </div>
    <Button icon="android-add" :class="isShowBranch?'isShowAdd':''" type="primary" size="small" shape="circle"></Button>
  </Poptip>
</template>

<script>
export default {
  name: "InsertButton",
  components: {},
  data() {
    return {
      isShowBranch: false,
    }
  },
  computed:{
    
  },
  methods: {
    addApprovalNode(){
      this.$emit('insertNode', "APPROVAL")
    },
    addCcNode(){
      this.$emit('insertNode', "CC")
    },
    addDelayNode(){
      this.$emit('insertNode', "DELAY")
    },
    addConditionsNode(){
      this.$emit('insertNode', "CONDITIONS")
    },
    addConcurrentsNode(){
      this.$emit('insertNode', "CONCURRENTS")
    },
    addTriggerNode(){
      this.$emit('insertNode', "TRIGGER")
    },
  },
  mounted(){
    let isShowBranch = localStorage.getItem("isShowBranch");
    this.isShowBranch = isShowBranch? JSON.parse(isShowBranch): isShowBranch;
    if (!this.$route.query.workflowNodeEncryptLevel) {
      this.isShowBranch = false;
    }
  },
}
</script>

<style lang="less" scoped>
.node-select{
  display: flex;
  flex-wrap: wrap;
  
  div{
    display: inline-block;
    margin: 5px 5px;
    cursor: pointer;
    padding: 10px 15px;
    border: 1px solid #F8F9F9;
    background-color: #F8F9F9;
    border-radius: 10px;
    width: 130px;
    position: relative;
    span{
      position: absolute;
      left: 65px;
      top: 18px;
    }
    &:hover{
      background-color: #fff;
      box-shadow: 0 0 8px 2px #d6d6d6;
    }
    i{
      font-size: 25px;
      padding: 5px;
      border: 1px solid #dedfdf;
      border-radius: 14px;
    }
  }
}

.isShowAdd{
  display: none;
}
</style>
