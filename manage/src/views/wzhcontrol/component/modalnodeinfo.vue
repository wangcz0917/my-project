<template>
  <div>
    <Modal
      :mask-closable="false"
      v-model.trim="nodeInfoModalStatus"
      id="nodeInfoModal"
      width="400"
      class-name="vertical-center-modal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="information-circled"></Icon>
        <span>终端信息</span>
      </p>
      <Form :model="nodeInfo" :label-width="100">
        <FormItem label="终端编号：">
          <span>{{ nodeInfo.nodeNo }}</span>
        </FormItem>
        <FormItem label="升降编号：">
          <span>{{ nodeInfo.eqNo }}</span>
        </FormItem>
        <FormItem label="终端IP：">
          <span>{{ nodeInfo.nodeIp }}</span>
        </FormItem>
        <FormItem label="终端ID：">
          <span>{{ nodeInfo.nodeId }}</span>
        </FormItem>
        <FormItem label="MAC地址：">
          <span>{{ nodeInfo.mac }}</span>
        </FormItem>
        <FormItem label="终端状态：">
          <span>{{ nodeStatusStr(nodeInfo.nodeStatus) }}</span>
        </FormItem>
        <FormItem label="终端类型：">
          <span>{{ nodeTypeStr(nodeInfo.nodeType) }}</span>
        </FormItem>
        <FormItem label="操作系统：">
          <span>{{ setSystemType(nodeInfo.systemType) }}</span>
        </FormItem>
        <div class="extraProp" v-show="nodeInfo.nodeType == 1 || nodeInfo.nodeType == 3">
          <FormItem label="同屏模式：">
            <span>{{ signalTypeStr(nodeInfo.nodeDetailInfo?nodeInfo.nodeDetailInfo.signalType:"") }}</span>
          </FormItem>
          <FormItem
            label="流媒体别名："
            v-show="nodeInfo.SignalType.indexOf('1') >= 0"
          >
            <span>{{ nodeInfo.nodeDetailInfo?nodeInfo.nodeDetailInfo.live:"" }}</span>
          </FormItem>
          <FormItem
            label="VGA输入口："
            v-show="nodeInfo.SignalType.indexOf('2') >= 0"
          >
            <span>{{ nodeInfo.nodeDetailInfo?nodeInfo.nodeDetailInfo.vgaPort1:"" }}</span>
          </FormItem>
          <FormItem
            label="VGA输出口："
            v-show="nodeInfo.SignalType.indexOf('2') >= 0"
          >
            <span>{{ nodeInfo.nodeDetailInfo?nodeInfo.nodeDetailInfo.vgaPort2:"" }}</span>
          </FormItem>
        </div>
        <!-- <FormItem label="排序号：">
          <span>{{ nodeInfo.sort }}</span>
        </FormItem> -->
        <FormItem label="终端图标：" prop="nodeLayoutID">
          <div :class="nodeInfo.layoutNodeStyle"></div>
        </FormItem>
        <FormItem label="座位图标：" v-show="isSeat(nodeInfo.nodeType)">
          <div :class="nodeInfo.layoutChairStyle"></div>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="nodeInfoModalStatus=false">关闭</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 框-终端信息
  name: "modalnodeinfo",
  props: {
    nodeInfoModal: {
      type: Boolean,
      default: false
    },
    nodeInfo: {
      default: {}
    },
    nodeSystemList: {
      type:Array,
      nodeSystemList: ()=>[]
    }
    
  },
  computed: {
    isSeat(){
      return (type)=>{
        // pad、升降机、WiFi墨水屏有座位的显示座位图表
        if (type == 3 || type == 1 || type == 13) {
          return true
        } else{
          return false
        }
      }
    },
    // 终端类型名称
    nodeTypeStr(){
      return (type)=>{
        for (let index = 0; index < this.nodeTypeList.length; index++) {
          if (this.nodeTypeList[index].id == type) {
            return this.nodeTypeList[index].name
          }
        }
      }
    },
    // 终端状态名称
    nodeStatusStr(){
      return (status)=>{
        for (let index = 0; index < this.nodeStatusList.length; index++) {
          if (this.nodeStatusList[index].value == status) {
            return this.nodeStatusList[index].name
          }
        }
      }
    },
    // 同屏名称
    signalTypeStr(){
      return (signalType)=>{
        switch (signalType) {
          case 1:
            return "流媒体"
            break;

          case 2:
            return "矩阵"
            break;

          case 3:
            return "流媒体,矩阵"
            break;
        
          default:
            break;
        }
      }
    },
  },
  data () {
    return {
      // 弹框状态
      nodeInfoModalStatus: false,
      // 终端类型
      nodeTypeList:[],
      nodeStatusList:[
        {
          value:0,
          name:"未启用"
        },
        {
          value:1,
          name:"正常"
        },
        {
          value:2,
          name:"运行中"
        },
        {
          value:3,
          name:"故障中"
        },
        {
          value:4,
          name:"禁用"
        },
      ],
    }
  },
  mounted(){
    // 获取终端类型
    this.$app
      .post("/node/typeList?a=" + Math.random(), {})
      .then((response) => {
        if (response.data.code == 0) {
          this.nodeTypeList = response.data.data;
        }
      });
  },
  methods: {
    setSystemType(type){
      let str = "";
      this.nodeSystemList.map((item)=>{
        if (item.value == type) {
          str = item.name;
        }
      })
      return str
    },
    // 显示弹框
    nodeInfoOpen() {
      this.nodeInfoModalStatus=true;
    }
  },
  watch:{
    // 父级激活
    nodeInfoModal:{
      deep:false,
      handler() {
        this.nodeInfoOpen()
      }
    }
  }
};
</script>

<style lang="less">

  #nodeInfoModal {
    .ivu-modal-body {
      height: 600px;
      overflow: auto;

      &::-webkit-scrollbar-track {
        background: #eee;
        border-radius: 5px;
      }

      &::-webkit-scrollbar {
        width: 10px;
        height: 10px;
        border-radius: 5px;
      }

      &::-webkit-scrollbar-thumb {
        background: #ccc;
        border-radius: 5px;
      }
    }
    .extraProp {
      // padding-top: 24px;
      // border: dashed 1px #6fb3e0;
      // padding-right: 5px;
      // margin-bottom: 24px;
    }
  }
  </style>
