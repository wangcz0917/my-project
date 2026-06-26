<template>
  <div class="congfigBox">
    <!-- <Menu active-name="4" ref="sideMenu" class="configMenu" @on-select="changeMenu">
      <div class="layout-assistant">
        <Menu-item name="4">
          <Icon type="wrench"></Icon>其他配置
        </Menu-item>
      </div>
    </Menu> -->
    <div class="rightContent">
      <!-- 其他配置 -->
      <div v-if="currentIndex == 4">
        <Form class="config-form" ref="othersData" :model="othersData" inline>
          <div class="configcont">
            <Form-item v-if="electricShow">
              <Card class="cardCon">
                <p slot="title">电子围栏版本</p>
                <div slot="extra" class="extra">
                  <div @click="openModal">
                    <Icon type="edit"></Icon> 编辑
                  </div>
                </div>
                <p class="cardTitle">设置电子围栏版本功能</p>
              </Card>
            </Form-item>
            <Form-item>
              <Card class="cardCon">
                <p slot="title">上报时间间隔</p>
                <div slot="extra" class="extra">
                  <div @click="timeModal">
                    <Icon type="edit"></Icon> 编辑
                  </div>
                </div>
                <p class="cardTitle">设备主动上报平板监控状态时间间隔（单位：秒；最小有效值：5）</p>
              </Card>
            </Form-item>
            <Form-item>
              <Card class="cardCon">
                <p slot="title">历史纪录保留时间</p>
                <div slot="extra" class="extra">
                  <div @click="editModal">
                    <Icon type="edit"></Icon> 编辑
                  </div>
                </div>
                <p class="cardTitle">平板监控历史纪录保留时间（单位：天），每天清理一次</p>
              </Card>
            </Form-item>
            <Form-item v-if="electricShow">
              <Card class="cardCon">
                  <p slot="title">电子围栏提示框</p>
                  <i-switch slot="extra" v-model="othersData.setblueToothTip" @on-change="changeBlueToothTip" true-value="1" false-value="0" size="large">
                      <span slot="open">允许</span>
                      <span slot="close">禁止</span>
                  </i-switch>
                  <p class="cardTitle">允许 / 禁止关闭终端电子围栏断开时的提示框</p>
              </Card>
            </Form-item>
            <Form-item>
              <Card class="cardCon">
                <p slot="title">电量提醒阈值</p>
                <div slot="extra" class="extra">
                  <div @click="editElectric">
                    <Icon type="edit"></Icon> 编辑
                  </div>
                </div>
                <p class="cardTitle">设置电量提醒阈值，低于阈值，终端和后台进行提醒</p>
              </Card>
            </Form-item>

            <Form-item>
              <Card class="cardCon">
                <p slot="title">MQTT服务器</p>
                <div slot="extra" class="extra">
                  <div @click="editMqttSever">
                    <Icon type="edit"></Icon> 编辑
                  </div>
                </div>
                <p class="cardTitle">设置MQTT服务器相关配置</p>
              </Card>
            </Form-item>
          </div>

        </Form>
      </div>
    </div>
    <!-- 电子围栏 -->
    <Modal v-model="blueToothModal" :mask-closable="false" title="电子围栏版本" @on-cancel="closeModal">
      <Form ref="formValidate" :label-width="82">
        <Form-item v-for="(items, index) in bluetoothVersionList" :key="'blue' + index"
          :label="'版本' + (index + 1) + '：'">
          <Row>
            <Col span="9">
            <Form-item>
              <Input v-model="items.versionName" placeholder="请输入版本名称" />
            </Form-item>
            </Col>
            <Col span="9" offset="1">
            <Form-item>
              <Input v-model="items.versionValue" placeholder="请输入版本值" />
            </Form-item>
            </Col>
            <Col span="4" offset="1">
            <Button type="ghost" @click="handleRemove(index)">删除</Button>
            </Col>
          </Row>
        </Form-item>
        <Form-item>
          <Row>
            <Col span="19">
            <Button type="dashed" long @click="addVersion()" icon="plus-round">新增</Button>
            </Col>
          </Row>
        </Form-item>
      </Form>
      <div slot="footer">
        <Button type="text" @click="closeModal">取消</Button>
        <Button type="primary" @click="handleVersion">确定</Button>
      </div>
    </Modal>
    <!-- 上报时间间隔 -->
    <Modal v-model="intervalModal" :mask-closable="false" title="上报时间间隔" @on-cancel="intervalModal=false" width="360">
      <Form :label-width="120">
         <Form-item label="上报时间间隔:">
            <InputNumber style="width:90%;margin-right:5px" v-model="timeValue" placeholder="请输入上报时间间隔" /><span>秒</span>
         </Form-item>
      </Form>
      <div slot="footer">
        <Button type="text" @click="intervalModal=false">取消</Button>
        <Button type="primary" @click="handleInterval">确定</Button>
      </div>
    </Modal>
    <!-- 监控历史记录保留时间 -->
    <Modal v-model="historyModal" :mask-closable="false" title="历史记录保留时间" @on-cancel="historyModal=false" width="360">
      <Form :label-width="120">
         <Form-item label="历史记录保留时间:">
            <InputNumber style="width:90%;margin-right:5px" v-model="historyTime" placeholder="请输入历史记录保留时间" /><span>天</span>
         </Form-item>
      </Form>
      <div slot="footer">
        <Button type="text" @click="historyModal=false">取消</Button>
        <Button type="primary" @click="handleHistory">确定</Button>
      </div>
    </Modal>
    <!-- 电量提醒阈值 -->
    <Modal v-model="electricModal" :mask-closable="false" title="电量提醒阈值" @on-cancel="cancelModal" width="360">
      <Form ref="batteryValidate" :model="batteryData" :rules="rules" :label-width="120">
         <Form-item label="电量提醒阈值:" prop="electricValue">
            <Input style="width:90%;margin-right:5px" v-model="batteryData.electricValue" placeholder="请输入电量提醒阈值" ></Input><span>%</span>
         </Form-item>
      </Form>
      <div slot="footer">
        <Button type="text" @click="electricModal=false">取消</Button>
        <Button type="primary" @click="handleElectric('batteryValidate')">确定</Button>
      </div>
    </Modal>
    <!-- MQTT服务器 -->
    <Modal v-model="mqttModal" :mask-closable="false" title="MQTT服务器" @on-cancel="closeMqttModal">
      <Form ref="mqttForm" :model="mqttForm" :rules="mqttValidate" :label-width="92">
        <Form-item label="后端是否开启" prop="mqttServerOpen">
          <i-switch v-model="mqttForm.mqttServerOpen"  size="large">
            <span slot="open">开</span>
            <span slot="close">关</span>
          </i-switch>
        </Form-item>
        <Form-item label="前端是否开启" prop="mqttClientOpen">
          <i-switch v-model="mqttForm.mqttClientOpen"  size="large">
            <span slot="open">开</span>
            <span slot="close">关</span>
          </i-switch>
        </Form-item>
        <Form-item label="服务地址" prop="mqttServerUrl">
            <Input v-model="mqttForm.mqttServerUrl" placeholder="请输入服务地址"></Input>
        </Form-item>
        <Form-item label="服务用户名" prop="mqttServerUserName">
            <Input v-model="mqttForm.mqttServerUserName" placeholder="请输入服务用户名"></Input>
        </Form-item>
        <Form-item label="服务密码" prop="mqttServerPassword">
            <Input v-model="mqttForm.mqttServerPassword" placeholder="请输入服务密码"></Input>
        </Form-item>
        <Form-item label="订阅主题" prop="mqttServerTopics">
            <Input v-model="mqttForm.mqttServerTopics" type="textarea" :autosize="{minRows: 2,maxRows: 5}" placeholder="每个主题最后一位为?代表订阅当前主题下所有子主题，/后面代表子主题"></Input>
        </Form-item>
        <Form-item label="PAD主题" prop="mqttServerPadTopic">
            <Input v-model="mqttForm.mqttServerPadTopic" type="textarea" :autosize="{minRows: 2,maxRows: 5}" placeholder="不能使用通配符，需要明确发送对象"></Input>
        </Form-item>
      </Form>
      <div slot="footer">
        <Button type="text" @click="closeMqttModal">取消</Button>
        <Button type="primary" :loading="isLoading" @click="handleMqttSever">确定</Button>
      </div>
    </Modal>
  </div>

</template>
<script>
export default {
  components: {  },
  props:{
      
  },
  data() {
    const validateBattery = (rule,value,callback) =>{
      let reg =/^([1-9][0-9]{0,1})$/
      if (!reg.test(value)) {
        return callback(new Error("请输入正确电量提醒阈值"));
      } else {
        return callback();
      }
    }
    return {
      // theme2: 'light',
      blueToothModal: false,
      intervalModal:false,
      historyModal:false,
      electricModal:false,
      mqttModal:false,
      harmonyName: 'hemSettingFlag',
      honorName:'honSettingFlag',
      lenovoName:'lenSettingFlag',

      versionName: "",
      intervalName:'',
      historyName:"",
      blueToothName:"",
      electricName:'',
      mqttConfigName:"",

      currentIndex: 4,
      meetData: {},
      othersData: {
        setblueToothTip: "0"
      },
      formValidate: {},
      bluetoothVersionList: [],
      timeValue:10, //默认10s
      historyTime:1, //默认1天
      batteryData:{
        electricValue:20, //默认电量阈值20%  ^([1-9]|[1-9]\\d)$
      },
      rules:{
        electricValue:[
          {validator:validateBattery, trigger: 'blur'}
        ]
      },
      mqttValidate:{
        // mqttServerUrl: [
        //     { required: true, message: '地址不能为空', trigger: 'blur' }
        // ],
      },
      mqttForm:{},
      isLoading:false,
      electricShow:true,
    }
  },
  mounted(){
    // 电子围栏版本
    this.versionName = this.$store.state.configNos.systemConfigNos.electronic_fence_version_list;
    
    // 上报时间间隔
    this.intervalName = this.$store.state.configNos.systemConfigNos.equmonitoring_offline_time;
    
    // 监控历史保留时间
    this.historyName = this.$store.state.configNos.systemConfigNos.equmonitoring_history_time;

    // 电子围栏提示框
    this.blueToothName = this.$store.state.configNos.systemConfigNos.blueTooth_dialog;
    
    // 电量提醒阈值
    this.electricName = this.$store.state.configNos.systemConfigNos.battery_low;

    // MQTT服务配置
    this.mqttConfigName = this.$store.state.configNos.systemConfigNos.mqtt_config;

    this.getblueToothDialog()
  },
  methods: {
    changeMenu(val) {
      this.currentIndex = val
    },
    openModal() {
      this.blueToothModal = true
      this.getblueToothVer()
    },
   timeModal(){
      this.intervalModal = true
      this.getintervalTime()
    },
    editModal(){
      this.historyModal = true
      this.gethistoryTime()
    },
    editElectric(){
      this.electricModal = true
      this.getelectricValue()
    },
    // 新增版本
    addVersion() {
      this.bluetoothVersionList.push({
        versionName: "",
        versionValue: ""
      });
    },
    // 删除版本
    handleRemove(index) {
      this.bluetoothVersionList.splice(index, 1);
    },
     
    // 获取mqtt服务器
    getmqttDatas(){
      // var data = {
      //   configNo: this.mqttConfigName
      // };

      var param={}
      param.systemConfigList=[this.mqttConfigName]
      this.$app.getSourceAndValue(param).then(res=>{
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.mqttForm = JSON.parse(item.configValue);
                }
              }
          }) 
          
        } else {
          this.$Message.error(res.data.msg);
        }

      })
    },
    // 更新mqtt
    handleMqttSever(){
      var data = {
        configNo: this.mqttConfigName,
        configValue: this.mqttForm,
        configName: "MQTT服务配置",
      }
      this.isLoading = true
      this.$app.updateByPNo(data).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          this.mqttModal = false
        } else {
          this.$Message.error(res.data.msg);
        }
        this.isLoading = false
      });
    },
    // 获取电子围栏版本
    getblueToothVer() {
      // var data = {
      //   configNo: this.versionName
      // };
      var param={}
      param.systemConfigList=[this.versionName]
      this.$app.getSourceAndValue(param).then(res=>{
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  let obj = JSON.parse(item.configValue);
                  this.bluetoothVersionList = obj;
                }
              }
          }) 
          
        } else {
          this.$Message.error(res.data.msg);
        }

      })

    },
    // 获取上报时间间隔
    getintervalTime() {
      //   var data = {
      //   configNo: this.intervalName
      // };
      var param={}
      param.systemConfigList=[this.intervalName]
      this.$app.getSourceAndValue(param).then(res => {
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.timeValue = JSON.parse(item.configValue);
                }
              }
          }) 
          
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 获取监控历史保留时间
    gethistoryTime(){
      // var data = {
      //   configNo: this.historyName
      // };
      var param={}
      param.systemConfigList=[this.historyName]
      this.$app.getSourceAndValue(param).then(res => {
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  let obj = JSON.parse(item.configValue);
                  this.historyTime = obj
                }
              }
          }) 
          
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
     // 电子围栏提示框
     getblueToothDialog() {
      //   var data = {
      //   configNo: this.blueToothName
      // };
      var param={}
      param.systemConfigList=[this.blueToothName]
      this.$app.getSourceAndValue(param).then(res => {
        if (res.data.code == 0) {
          var systemConfigList=res.data.data.systemConfigList
          systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  let obj = item.configValue;
                  this.othersData.setblueToothTip = obj;
                }
              }
          }) 
          
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 获取电量提醒阈值
    getelectricValue() {
    //   var data = {
    //   configNo: this.electricName
    // };
    var param={}
    param.systemConfigList=[this.electricName]
    this.$app.getSourceAndValue(param).then(res => {
      if (res.data.code == 0) {
        var systemConfigList=res.data.data.systemConfigList
        systemConfigList.map(item=>{
            if(param.systemConfigList.indexOf(item.configNo)>-1){
              if (item.configValue != "") {
                let obj = JSON.parse(item.configValue);
                this.batteryData.electricValue = obj
              }
            }
        }) 
        
      } else {
        this.$Message.error(res.data.msg);
      }
    });
  },
    handleVersion() {
      var data = {
        configNo: this.versionName,
        configValue: this.bluetoothVersionList,
        configName: "电子围栏版本配置",
      }
      this.$app.updateByPNo(data).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          this.blueToothModal = false
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    closeModal() {
      this.blueToothModal = false,
      this.$refs.formValidate.resetFields()
    },
    cancelModal(){
      this.electricModal = false
      this.$refs.batteryValidate.resetFields()
    },
    editMqttSever(){
      this.mqttModal = true;
      this.getmqttDatas();
    },
    closeMqttModal(){
       this.mqttModal = false
    },
    // 编辑时间间隔
    handleInterval(){
      var data = {
        configNo: this.intervalName,
        configName: "上报时间间隔",
        configValue: this.timeValue,
      }
      this.$app.updateByPNo(data).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          this.intervalModal = false
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 监控历史保留时间
    handleHistory(){
      var data = {
        configNo: this.historyName,
        configName: "监控历史保留时间",
        configValue: this.historyTime,
      }
      this.$app.updateByPNo(data).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
          this.historyModal = false
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    changeBlueToothTip(){
      var data = {
        configNo: this.blueToothName,
        configName: "电子围栏提示框",
        configValue: this.othersData.setblueToothTip,
      }
      this.$app.updateByPNo(data).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("保存成功");
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 修改电量提醒阈值
    handleElectric(name){
      this.$refs[name].validate((valid) => {
          if (valid) {
            var data = {
              configNo: this.electricName,
              configName: "电量提醒阈值",
              configValue: this.batteryData.electricValue,
            }
            this.$app.updateByPNo(data).then(res => {
              if (res.data.code == 0) {
                this.$Message.success("保存成功");
                this.electricModal = false
              } else {
                this.$Message.error(res.data.msg);
              }
            });
          }
      })

    }
  },
}
</script>
<style lang="less" scoped>
.congfigBox {
  box-sizing: border-box;
  border: 1px solid #e5e5e5;
  border-radius: 4px;
  padding: 30px 0;
  width: 100%;
  min-height: 100%;
  background: #fff;
  overflow: hidden;
  vertical-align: top;
  position: relative;
  display: flex;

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

  .wrapperBox {
    height: 630px;
  }

  .configcont {
    padding-left: 30px;
    margin-bottom: 14px;
    min-height: 100%;

    :global(.ivu-card-extra) {
      color: #3399ff;
      top: 7px;
      cursor: pointer;
    }

    .cardCon {
      width: 250px;

    }

    .ivu-card-head {
      display: flex;
      align-items: center;
      justify-content: center;

      p {
        font-size: 16px;
      }
    }

    .cardTitle {
      height: 3rem;
      display: flex;
      align-items: center;
      line-height: 1.2rem;
      color: #9ea7b4;
    }

  }
 .saveBtn{
    width: 100px;
 }
 .inputNum{
  width: 96%;
  margin-right: 5px;
 }
}
</style>
