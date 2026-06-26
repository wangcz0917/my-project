<template>
  <node :title="config.name" :content="content" :error-info="errorInfo"
        @selected="$emit('selected')" @delNode="$emit('delNode')" @insertNode="type => $emit('insertNode', type)"
        placeholder="请设置审批人" header-bgc="#ff943e" header-icon="el-icon-s-check"/>
</template>

<script>
import Node from './Node'

export default {
  name: "ApprovalNode",
  props:{
    config:{
      type: Object,
      default: () => {
        return {}
      }
    }
  },
  components: {Node},
  data() {
    return {
      errorInfo: '',
      content:"",
    }
  },
  computed:{
  },
  methods: {
    setNodeName(data){
      this.content = data;
    }
  }
}
</script>

<style scoped>

</style>
