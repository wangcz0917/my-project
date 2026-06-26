<template>
<div>
  <node :title="config.name" :content="content" :error-info="errorInfo"
        @selected="$emit('selected')" @delNode="$emit('delNode')" @insertNode="type => $emit('insertNode', type)"
        placeholder="请设置知会人" header-bgc="#3296fa" header-icon="el-icon-s-promotion"/>
</div>
</template>

<script>
import Node from './Node'

export default {
  name: "CcNode",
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
