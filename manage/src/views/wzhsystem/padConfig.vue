<template>
  <div class="base-config styleChanges">
     <!--终端领用资源，标准版不显示-->
     <BorrowConfig v-if="!isStandard"></BorrowConfig>

  </div>
</template>

<script>
import BorrowConfig from "./configComponents/BorrowConfig";
export default {
  components: {
    BorrowConfig,
  },
  data() {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard
    };
  },
  methods: {},
  created() {
  }
};
</script>
<style lang="less">
.base-config.styleChanges {
  display: flex;
  flex-shrink: 0;
  flex-wrap: wrap;

  & > div {
    margin-top: 0px !important;
    display: flex;
    width: 50%;
    align-items: center;
    justify-content: space-evenly;

    & > div {
      width: 100%;
    }
  }

  .alone {
    width: 100%;
    display: block;
  }

  .ivu-card {
    border-radius: 1px;
  }
}

</style>
