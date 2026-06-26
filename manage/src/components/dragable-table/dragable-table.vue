<template>
  <div>
    <Table
      :height="tableHeight"
      ref="dragable"
      :columns="columnsList"
      :data="value"
      highlight-row
      stripe
      @on-selection-change="onSelectionChange"
      @on-select-all="onSelectAll"
      @on-select="onSelect"
      :row-class-name="rowClassName"></Table>
  </div>
</template>

<script>
import Sortable from "sortablejs";

export default {
  name: "DragableTable",
  props: {
    columnsList: Array,
    value: Array,
    nodragable:{
      type:Boolean,
      default:true
    },
    tableHeight:{
      type:String,
      default: ""
    }
  },
  methods: {
    startFunc(e) {
      this.$emit("on-start", e.oldIndex);
    },
    endFunc(e) {
      let movedRow = this.value[e.oldIndex];
      this.value.splice(e.oldIndex, 1);
      this.value.splice(e.newIndex, 0, movedRow);
      this.$emit("on-end", {
        value: this.value,
        from: e.oldIndex,
        to: e.newIndex
      });
    },
    chooseFunc(e) {
      this.$emit("on-choose", e.oldIndex);
    },
    onSelectionChange(data) {
      this.$emit("on-selection-change", data);
    },
    onSelectAll(selection) {
      this.$emit("on-select-all", selection);
    },
    onSelect(selection,row) {
      this.$emit("on-select", selection,row);
    },
    rowClassName(){
        return this.nodragable ? 'move-table-info-row' :""
    }
  },
  mounted() {
    if (this.nodragable){
      var el = this.$refs.dragable.$children[1].$el.children[1];
      let vm = this;
      Sortable.create(el, {
        onStart: vm.startFunc,
        onEnd: vm.endFunc,
        onChoose: vm.chooseFunc
      });
    }
  }
};
</script>
<style>
 .move-table-info-row{
       cursor: move;
    }
</style>


