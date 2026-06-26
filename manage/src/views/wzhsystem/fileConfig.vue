<template>
  <div class="base-config styleChanges" v-if="isShow">
    <!-- 文件是否切图 -->
    <SlicingMethod :configObject="configObject"></SlicingMethod>
  </div>
</template>

<script>
import SlicingMethod from "./configComponents/SlicingMethod";

export default {
  components: {
    SlicingMethod,
  },
  data() {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      configObject:{},
      isShow:false,
    };
  },
  methods: {
    getSystemConfig(){
      this.$app
        .post("/paramSystem/getConfigList", 
          {
            configNos: [ 
              // pdf切图方式
              this.$store.state.configNos.systemConfigNos.pdf_conver_image_method,
            ]
          }
        )
        .then(res => {
          if (res.data.code == 0) {
            this.configObject = res.data.data.reduce((acc, item) => {  
              acc[item.configNo] = item;  
              return acc;  
            }, {});
            this.isShow = true;
          }
        })
    }
  },
  created() {

  },
  mounted(){
    this.getSystemConfig();
  },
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
