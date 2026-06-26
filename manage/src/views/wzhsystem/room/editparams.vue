<template>
  <div class="roomConfig">
    <Card style="height:100%" shadow>
      <Tabs v-model="currentTab" style="height:100%">
        <TabPane label="串口配置" name="串口配置" :disabled="configDisbled.serialPort">
          <div class="config-card" v-if="serialPorData.length > 0">
            <Card dis-hover class="card-box" :class="{ 'card-box-active': item.isActive }" v-for="item of serialPorData"
              :key="item.pkid" @click.native="checkedCard(item)">
              <Icon class="card-check-icon" type="android-checkmark-circle" size="50" style v-show="item.isActive">
              </Icon>
              <p slot="title" class="card-title">
                <span>{{ item.sUse }}</span>
              </p>
              <p class="card-list">
                <span>串口号</span>
                <span>{{ item.spCode }}</span>
              </p>
              <p class="card-list">
                <span>对象</span>
                <span v-if="item.spType == 1">RS485</span>
                <span v-if="item.spType == 2">RS232</span>
              </p>
              <p class="card-list">
                <span>格式</span>
                <span>{{ item.wEncoding }}</span>
              </p>
              <p class="card-list">
                <span>名称</span>
                <Tooltip :content="item.sName">
                  <span>{{ item.sName }}</span>
                </Tooltip>
              </p>
              <p class="card-list">
                <span>自定义</span>
                <span>{{ item.sCustom }}</span>
              </p>
              <p class="card-list">
                <span>默认</span>
                <span v-if="item.isDefault == 0">否</span>
                <span v-if="item.isDefault == 1">是</span>
              </p>
            </Card>
          </div>
          <div class="config-card noSetting" v-else>
            <img style="width:300px" src="../../../assets/noset.png" />
            <p>暂无配置,如需配置请联系管理员</p>
          </div>
        </TabPane>
        <TabPane label="TCP配置" name="TCP配置" :disabled="configDisbled.tcp">
          <div class="config-card" v-if="tcpData.length > 0">
            <Card dis-hover class="card-box" :class="{ 'card-box-active': item.isActive }" v-for="item of tcpData"
              :key="item.pkid" @click.native="checkedCard(item)">
              <Icon class="card-check-icon" type="android-checkmark-circle" size="50" style v-show="item.isActive">
              </Icon>
              <p slot="title" class="card-title">
                <span>{{ item.tUse }}</span>
              </p>
              <p class="card-list">
                <span>IP地址</span>
                <span>{{ item.tip }}</span>
              </p>
              <p class="card-list">
                <span>端口号</span>
                <span>{{ item.tPort }}</span>
              </p>
              <p class="card-list">
                <span>对象</span>
                <span v-if="item.TType == -1">无</span>
                <span v-if="item.TType == 1">网转串</span>
                <span v-if="item.TType == 2">服务</span>
                <span v-if="item.TType == 3">其它</span>
              </p>
              <p class="card-list">
                <span>格式</span>
                <span>{{ item.wEncoding }}</span>
              </p>
              <p class="card-list">
                <span>名称</span>
                <Tooltip :content="item.tName">
                  <span>{{ item.tName }}</span>
                </Tooltip>
              </p>
              <!--<p class="card-list">
                <span>编号</span>
                <span>{{item.tNo}}</span>
              </p>-->
              <p class="card-list">
                <span>自定义</span>
                <span>{{ item.tCustom }}</span>
              </p>
              <p class="card-list">
                <span>默认</span>
                <span v-if="item.isDefault == 0">否</span>
                <span v-if="item.isDefault == 1">是</span>
              </p>
            </Card>
          </div>
          <div class="config-card noSetting" v-else>
            <img style="width:300px" src="../../../assets/noset.png" />
            <p>暂无配置,如需配置请联系管理员</p>
          </div>
        </TabPane>
        <!-- <TabPane label="WEBSOCKET配置" name="WEBSOCKET配置" :disabled="configDisbled.websocket">
          <div class="config-card">
            <Card dis-hover class="card-box" :class="{ 'card-box-active': item.isActive }" v-for="item of webSocKetData"
              :key="item.wAddress" @click.native="webSocKetDataCheckedCard(item)">
              <Icon class="card-check-icon" type="android-checkmark-circle" size="50" style v-show="item.isActive">
              </Icon>
              <p slot="title" class="card-title">
                <span>{{ item.wUse == 0 ? "业务通" : "其它" }}</span>
              </p>
              <p class="card-list">
                <span>IP地址</span>
                <Tooltip :content="item.wAddress">
                  <span>{{ item.wAddress }}</span>
                </Tooltip>
              </p>
              <p class="card-list">
                <span>格式</span>
                <span>{{ item.wEncoding }}</span>
              </p>
              <p class="card-list">
                <span>名称</span>
                <Tooltip :content="item.wName">
                  <span>{{ item.wName }}</span>
                </Tooltip>
              </p>
              <p class="card-list">
                <span>默认</span>
                <span v-if="item.isDefault == 0">否</span>
                <span v-if="item.isDefault == 1">是</span>
              </p>
            </Card>
          </div>
        </TabPane> -->
        <!-- <TabPane label="桌牌配置" name="桌牌配置" :disabled="configDisbled.tableCard">
          <div class="config-card">
            <Card dis-hover class="card-box" :class="{ 'card-box-active': item.isActive }"
              v-for="item of tablePlateData" :key="item.pkid" @click.native="tablePlateCheckedCard(item)">
              <Icon class="card-check-icon" type="android-checkmark-circle" size="50" style v-show="item.isActive">
              </Icon>
              <p slot="title" class="card-title">
                <span>其它</span>
              </p>
              <p class="card-list">
                <span>网段</span>
                <span>{{ item.tip }}</span>
              </p>
              <p class="card-list">
                <span>端口号</span>
                <span>{{ item.tPort }}</span>
              </p>
              <p class="card-list">
                <span>名称</span>
                <Tooltip :content="item.tName">
                  <span>{{ item.tName }}</span>
                </Tooltip>
              </p>
              <p class="card-list">
                <span>类型</span>
                <span>{{ item.tCustom }}</span>
              </p>
              <p class="card-list">
                <span>默认</span>
                <span v-if="item.isDefault == 0">否</span>
                <span v-if="item.isDefault == 1">是</span>
              </p>
            </Card>
          </div>
        </TabPane> -->
        <TabPane label="基站配置" name="基站配置" :disabled="configDisbled.baseStation">
          <div class="config-card" v-if="baseStationList.length > 0">
            <Card dis-hover class="card-box" id="baseStationBox" :class="{ 'card-box-active': item.isActive }"
              v-for="(item, i) of baseStationList" :key="item.pkid" @click.native="baseStationCheckedCard(item, i)">
              <Icon class="card-check-icon" type="android-checkmark-circle" size="50" style v-show="item.isActive">
              </Icon>
              <p slot="title" class="card-title">
                <span>基站{{ i + 1 }}</span>
              </p>
              <p class="card-list">
                <span>基站id</span>
                <span>{{ item.routerId }}</span>
              </p>
              <p class="card-list">
                <span>基站ip</span>
                <span>{{ item.routerIp }}</span>
              </p>
              <p class="card-list">
                <span>基站状态</span>
                <span>{{ item.state }}</span>
              </p>
              <p class="card-list">
                <span>墨水屏数量</span>
                <span>{{ item.tagQuantity }}</span>
              </p>
              <p class="card-list">
                <span>基站最后心跳时间</span>
                <span>{{ item.lastHeartbeatTime }}</span>
              </p>
              <p class="card-list">
                <span>基站频率</span>
                <span>{{ item.freq }}</span>
              </p>
              <p class="card-list">
                <span>软件版本号</span>
                <span>{{ item.softwareVersion }}</span>
              </p>
              <p class="card-list">
                <span>硬件版本号</span>
                <span>{{ item.hardwareVersion }}</span>
              </p>
            </Card>
          </div>
          <div class="config-card noSetting" v-else>
            <img style="width:300px" src="../../../assets/noset.png" />
            <p>暂无配置,如需配置请联系管理员</p>
          </div>
        </TabPane>
        <TabPane label="参数配置" name="参数配置">
          <configuration></configuration>
        </TabPane>
         <!-- :disabled="configDisbled.harmony" -->
        <TabPane label="安全配置" name="安全配置" v-if="electricShow || ifWiFi">
          <div class="configBox">
            <div class="rightContent">
              <!-- 安全配置 -->
              <div class="hmContent" v-show="(electricShow || ifWiFi)">
                <Form ref="formValidate" :model="formValidate" :label-width="150">
                  <div v-if="ifWiFi">
                    <div>
                    <p class="configtitle">
                    <span class="titWidth">WIFI白名单：</span>
                    <span class="info">配置当前会议室中可用WIFI，高等级会议时，平板只有连接白名单中的WIFI才可入会
                      <Poptip trigger="hover" placement="bottom-start">
                          <Icon type="information-circled"></Icon>
                          <div slot="content">
                            <p>平板断开WIFI时，会震动并弹窗提醒，超过10秒未能重连WIFI</p>
                            <p>平板自动退出当前会议，会议资料自动销毁</p>
                        </div>
                        </Poptip>
                    </span>
                    </p>
                    <Form-item v-for="(item, index) in formValidate.hemAddSsidToTrustList" :key="index"
                      :label="'WIFI白名单.' + (index + 1)">
                      <Row type="flex">
                        <Col span="9">
                        <Form-item :prop="'hemAddSsidToTrustList.' + index + '.wifiName'" :rules="{required: true, message:'请输入WIFI账号', trigger: 'blur'}">
                          <Input v-model="item.wifiName" placeholder="请输入会议室WIFI账号" />
                        </Form-item>
                        </Col>
                        <Col span="9" offset="1">
                        <Form-item :prop="'hemAddSsidToTrustList.' + index + '.wifiPassword'"
                         :rules="{required: true, message:'请输入WIFI密码', trigger: 'blur'}">
                          <Input v-model="item.wifiPassword" placeholder="请输入会议室WIFI密码" />
                        </Form-item>
                        </Col>
                        <Col span="4" offset="1">
                        <Button type="ghost" @click="handleRemove(index, 1)">删除</Button>
                        </Col>
                      </Row>
                      <Row>
                        <Col span="19" style="margin-top:22px">
                        <Form-item :rules="dynamicRules.wifiMac" :prop="'hemAddSsidToTrustList.' + index + '.wifiMac'">
                          <Input v-model="item.wifiMac" type="textarea" placeholder="请输入Mac地址,可输入多个（用逗号隔开）"></Input>
                        </Form-item>
                        </Col>
                      </Row>
                    </Form-item>
                    <Form-item>
                      <Row>
                          <Col span="19">
                          <Button type="dashed" long @click="handleAdd(1)" icon="plus-round">新增</Button>
                          </Col>
                        </Row>
                      </Form-item>
                      <p class="divider"></p>
                    </div>
                  </div>
                 <!-- 电子围栏 -->
                 
                 <template v-if="electricShow">
                  <Form-item label="电子围栏版本:" class="roomSetting">
                    <Select v-model="formValidate.bluetoothDeviceType" style="width:200px">
                      <Option v-for="item in versionList" :value="item.versionValue" :key="item.versionValue">{{
                        item.versionName
                      }}</Option>
                    </Select>
                  </Form-item>
                  <p class="configtitle"><span class="titWidth">电子围栏：</span>
                    <span
                      class="info">配置当前会议室中电子围栏定位器设备
                      <Poptip trigger="hover" placement="bottom-start">
                          <Icon type="information-circled"></Icon>
                          <div slot="content">
                            <p>参会平板被监测脱离电子围栏定位器边界时，会震动并弹窗提醒，超过10秒未能回到会议室</p>
                            <p>平板自动退出当前会议，会议资料自动销毁</p>
                        </div>
                        </Poptip></span>
                  </p>
                    <Form-item v-for="(items,
                    idx) in formValidate.hemAddBluetoothDevicesToTrustList" :key="'blue' + idx"
                      :label="'电子围栏.' + (idx + 1)">
                      <Row>
                        <Col span="9">
                        <Form-item :prop="'hemAddBluetoothDevicesToTrustList.' + idx + '.bluetoothMac'"
                         :rules="{ required: true, message: '请输入电子围栏Mac地址', trigger:'blur' }"
                          >
                          <Input v-model="items.bluetoothMac" placeholder="请输入会议室电子围栏Mac地址" />
                        </Form-item>
                        </Col>
                        <Col span="9" offset="1">
                        <Form-item>
                          <Input v-model="items.bluetoothName" placeholder="请输入会议室电子围栏名称" />
                        </Form-item>
                        </Col>
                        <Col span="4" offset="1">
                        <Button type="ghost" @click="handleRemove(idx, 2)">删除</Button>
                        </Col>
                      </Row>
                    </Form-item>
                    <Form-item>
                      <Row>
                        <Col span="19">
                        <Button type="dashed" long @click="handleAdd(2)" icon="plus-round">新增</Button>
                        </Col>
                      </Row>
                    </Form-item>
                    </template>
                </Form>
              </div>
            </div>
          </div>
        </TabPane>
      </Tabs>
    <!--底部功能栏-->
     <div style="width:98%;position:absolute;bottom:10px">
        <Row class="mainFooter" type="flex" align="middle" justify="space-between">
        <!-- <Col span="7"> -->
        <!-- <Row type="flex" justify="start" class="mainFooterL"> -->
          <Button style="width: 100px;" @click="back">返回</Button>
        <!-- </Row> -->
        <!-- </Col> -->
        <!-- <Col span="7"> -->
        <!-- && currentTab != '鸿蒙配置' -->
        <Row type="flex" v-show="currentTab != '参数配置'" justify="end" class="mainFooterR">
          <Button type="primary" style="width: 100px; margin-left:20px" @click="ok">保存</Button>
        </Row>
        <!-- </Col> -->
      </Row>
    </div>
    </Card>
  </div>
</template>

<script>
import configuration from "@/views/wzhsystem/configuration/configuration.vue"
export default {
  components: {
    configuration,
  },
  data() {
    return {
      currentTab: "串口配置",
      serialPorData: [],
      tcpData: [],
      tablePlateData: [],
      webSocKetData: [],
      baseStationList: [], //基站配置数据
      configEncodingList: "",
      configUseList: "",
      // tab对应页面是否加载完成
      configDisbled:{
        serialPort:true,
        tcp:true,
        websocket:true,
        tableCard:true,
        baseStation:true,
        harmony:true
      },
      // 安全配置（wifi白名单，电子围栏）
      formValidate:{
        hemAddSsidToTrustList: [],
        hemAddBluetoothDevicesToTrustList: [],
        bluetoothDeviceType:"" //版本
      },
      dynamicRules:{
        wifiMac: [
          { validator: this.validWifiMac, trigger: "blur" }
        ],
      },
      rules: {},
      versionList: [],

      electricShow:true,     // 电子围栏配置
      ifWiFi:false,           // wifi控制

      configList:[
        {
          configName:"WiFi白名单",
          configNo:"",
        },
        {
          configName:"电子围栏",
          configNo:"",
        },
        {
          configName:"电子围栏版本",
          configNo:"",
        },
      ],

      boardroomConfiguration: {// 会议室配置对象数据
        configId: "",// 会议室配置对象id
        businessId: "",// 会议室id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.boardroom, //业务类型
        configNo: "",// 配置编号
        configName: "WiFi白名单",// 配置名称
        configValue: "",// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    };
  },
  computed: {
    // 运行系统
    runningSysVer() {
      return JSON.parse(sessionStorage.getItem("runningSysVer"))
    },
    bluetoothRules() {
      return {
        // bluetoothName:[
        // { required: true, message: "请输入电子围栏账号", trigger: "blur" }
        // ],
        bluetoothMac: [
          { required: true, message: "请输入电子围栏Mac地址", trigger: "blur" }
        ],
      };
    },
  },
  methods: {
    findList() {
      //查看当前会议已有的配置
      this.$app
        .post("/boardroom/findRelServer", {
          roomId: this.$route.query.id
        })
        .then(res => {
          if (res.data.code == 0) {
            let chooseData = res.data.data;
            for (let item of this.baseStationList) {
              for (let c_item of chooseData.tableApIds) {
                if (item.pkid == c_item) {
                  item.isActive = true;
                }
              }
            }

            for (let item of this.serialPorData) {
              for (let c_item of chooseData.serialPortIds) {
                if (item.pkid == c_item) {
                  item.isActive = true;
                }
              }
            }
            for (let item of this.tcpData) {
              for (let c_item of chooseData.tcpIds) {
                if (item.pkid == c_item) {
                  item.isActive = true;
                }
              }
            }

            for (let item of this.tablePlateData) {
              for (let c_item of chooseData.tcpIds) {
                if (item.pkid == c_item) {
                  item.isActive = true;
                }
              }
            }

            for (let item of this.webSocKetData) {
              for (let c_item of chooseData.webSocKetIds) {
                if (item.pkid == c_item) {
                  item.isActive = true;
                }
              }
            }
          }
        });
    },
    getSerialPortFindList(){
      this.$app.post("/serialPort/findList").then(res => {
        if (res.data.code == 0) {
          this.serialPorData = res.data.data.serialPortConfigs;
          this.configEncodingList = res.data.data.configEncoding;
          this.configUseList = res.data.data.configUse;
          for (let i = 0; i < this.configEncodingList.length; i++) {
            for (let j = 0; j < this.serialPorData.length; j++) {
              if (
                this.serialPorData[j].wEncoding ==
                this.configEncodingList[i].value
              ) {
                this.serialPorData[j].wEncoding = this.configEncodingList[
                  i
                ].name;
              }
            }
          }
          for (let i = 0; i < this.configUseList.length; i++) {
            for (let j = 0; j < this.serialPorData.length; j++) {
              if (this.serialPorData[j].sUse == this.configUseList[i].value) {
                this.serialPorData[j].sUse = this.configUseList[i].name;
              }
            }
          }
          for (let item of this.serialPorData) {
            this.$set(item, "isActive", false);
          }
        }
        this.configDisbled.serialPort = false
      });
    },
    getTcpConfigFindList(){
      this.$app.post("/tcpConfig/findList").then(res => {
        if (res.data.code == 0) {
          this.tcpData = res.data.data.tcpConfigs;
          this.configEncodingList = res.data.data.configEncoding;
          this.configUseList = res.data.data.configUse;
          for (let i = 0; i < this.configEncodingList.length; i++) {
            for (let j = 0; j < this.tcpData.length; j++) {
              if (
                this.tcpData[j].wEncoding == this.configEncodingList[i].value
              ) {
                this.tcpData[j].wEncoding = this.configEncodingList[i].name;
              }
            }
          }
          for (let i = 0; i < this.configUseList.length; i++) {
            for (let j = 0; j < this.tcpData.length; j++) {
              if (this.tcpData[j].tUse == this.configUseList[i].value) {
                this.tcpData[j].tUse = this.configUseList[i].name;
                // 判断是否是iot按键板配置
                if (this.configUseList[i].value === 10) {
                  // 是则把不用的值设置为空
                  this.tcpData[j].TType = -1;
                  this.tcpData[j].wEncoding = "无";
                }
              }
            }
          }
          for (let item of this.tcpData) {
            this.$set(item, "isActive", false);
          }
        }
        this.configDisbled.tcp = false
      });
    },
    getFindTablePlateList(){
      this.$app.post("/tcpConfig/findTablePlateList").then(res => {
        if (res.data.code == 0) {
          this.tablePlateData = res.data.data;
          for (let item of this.tablePlateData) {
            this.$set(item, "isActive", false);
          }
          this.$app.post("/node/typeList").then(res => {
            if (res.data.code == 0) {
              let nodeTypes = res.data.data;
              for (let item of this.tablePlateData) {
                nodeTypes.forEach(nodeType => {
                  if (nodeType.id == parseInt(item.tCustom)) {
                    item.tCustom = nodeType.name;
                  }
                });
              }
            }
          });
        }
        this.configDisbled.tableCard =  false
      });
    },

    // getWebSocketFindList(){
    //   this.$app.post("/webSocket/findList").then(res => {
    //     if (res.data.code == 0) {
    //       this.webSocKetData = res.data.data.webSocketConfigs;
    //       this.configEncodingList = res.data.data.configEncoding;
    //       for (let i = 0; i < this.configEncodingList.length; i++) {
    //         for (let j = 0; j < this.webSocKetData.length; j++) {
    //           if (
    //             this.webSocKetData[j].wEncoding ==
    //             this.configEncodingList[i].value
    //           ) {
    //             this.webSocKetData[j].wEncoding = this.configEncodingList[
    //               i
    //             ].name;
    //           }
    //         }
    //       }
    //       for (let item of this.webSocKetData) {
    //         this.$set(item, "isActive", false);
    //       }
    //     }
    //     this.configDisbled.websocket =  false
    //   });
    // },

    //渲染数据
    getData() {
      this.$app.post("/apConfig/findList").then(res => {
        if (res.data.code == 0) {
          this.baseStationList = res.data.data;
        }
        this.configDisbled.baseStation = false
      });


      Promise.all([this.getSerialPortFindList(), this.getTcpConfigFindList(), this.getFindTablePlateList()])
        .then(responses => {
          return this.findList();
        })
    },
    checkedCard(item) {
      item.isActive = !item.isActive;
    },
    tablePlateCheckedCard(item) {
      if (!item.isActive) {
        this.tablePlateData.forEach(item => {
          item.isActive = false;
        });
      }
      item.isActive = !item.isActive;
    },
    // 基站配置选项事件
    baseStationCheckedCard(item, i) {
      if (!item.isActive) {
        item["isActive"] = true;
      } else {
        item["isActive"] = false;
      }
      this.$set(this.baseStationList, i, item);
      // debugger
    },
    // webSocKet选择方法
    webSocKetDataCheckedCard(item) {
      this.webSocKetData.forEach(item => {
        item.isActive = false;
      });
      item.isActive = !item.isActive;
    },
    //返回
    back() {
      this.$router.push({
        name: "system-room"
      });
    },
    // 校验wifiMac
    validWifiMac(rule, value, callback) {
      if (value != "") {
        let reg = /[(\u4e00-\u9fa5)(，。（）【】)]+/g;
        if (reg.test(value)) {
          callback(new Error("Mac中不能含有中文或中文符号"));
        } else {
          callback()
        }
      } else {
        callback()
      }
    },

    // 获取电子围栏版本
    getblueToothVer() {
      this.$app.post("/paramSystem/getConfigList", 
        { configNos: [this.$store.state.configNos.systemConfigNos.electronic_fence_version_list] }
      ).then(res => {
        if (res.data.code == 0) {
          res.data.data.map((item)=>{
            switch (item.configNo) {
              case this.$store.state.configNos.systemConfigNos.electronic_fence_version_list:
                let obj = JSON.parse(item.configValue);
                this.versionList = obj
                break;
            
              default:
                break;
            }
          })
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },

    // 获取是否开启电子围栏版本和电子围栏以及WIFI白名单
    getConfig(){
      let tenantId = localStorage.getItem("tenantId");
      var param={}
      param.businessConfigList=[{ 
        businessId:tenantId, 
        configNos: [
          this.$store.state.configNos.tenantonfigNos.enable_wifi_white_list,
          // this.$store.state.configNos.tenantonfigNos.enable_electronic_fence,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 是否开启WIFI白名单
                case this.$store.state.configNos.tenantonfigNos.enable_wifi_white_list:
                    this.ifWiFi = item.configValue == "1";
                  break;

                // // 是否开启电子围栏配置
                // case this.$store.state.configNos.tenantonfigNos.enable_electronic_fence:
                //     this.electricShow = item.configValue == "1";
                //   break;
              
                default:
                  break;
              }
            })
          }
        })
    },

    // 新增Wifi/蓝牙
    handleAdd(type) {
      if (type == 1) {
        this.formValidate.hemAddSsidToTrustList.push({
          wifiName: "",
          wifiPassword: ""
        });
      } else {
        this.formValidate.hemAddBluetoothDevicesToTrustList.push({
          bluetoothName: "",
          bluetoothMac: ""
        });
      }
    },
    // 删除Wifi/蓝牙
    handleRemove(index, type) {
      if (type == 1) {
        this.formValidate.hemAddSsidToTrustList.splice(index, 1);
      } else {
        this.formValidate.hemAddBluetoothDevicesToTrustList.splice(
          index,
          1
        );
      }
    },
    ok(){
      // 鸿蒙页面内容 保存效果
      if (this.currentTab == "安全配置") {
        this.updateConfiguration();
        return
      }
      let serialPortIds = [];
      let tcpIds = [];
      let webSocKetIds = [];
      let tableApIds = [];
      for (let item of this.serialPorData) {
        if (item.isActive) {
          serialPortIds.push(item.pkid);
        }
      }
      for (let item of this.tcpData) {
        if (item.isActive) {
          tcpIds.push(item.pkid);
        }
      }
      for (let item of this.tablePlateData) {
        if (item.isActive) {
          tcpIds.push(item.pkid);
        }
      }
      for (let item of this.webSocKetData) {
        if (item.isActive) {
          webSocKetIds.push(item.pkid);
        }
      }
      for (let item2 of this.baseStationList) {
        if (item2.isActive) {
          tableApIds.push(item2.pkid);
        }
      }
      this.$app
        .post("/boardroom/saveRelServer", {
          serialPortIds: serialPortIds,
          tcpIds: tcpIds,
          webSocKetIds: webSocKetIds,
          tableApIds: tableApIds,
          roomId: this.$route.query.id
        })
        .then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
            this.back();
          }
        });
    },
    updateConfiguration() {
      
      this.boardroomConfiguration.businessId = this.$route.query.id;

      this.configList.map((item,index)=>{
        let boardroomConfigurationCopy = { ...this.boardroomConfiguration }; // 复制对象
        
        switch (item.configNo) {
          case this.$store.state.configNos.boardroomConfigNos.wifi_white_list:
              boardroomConfigurationCopy.configValue = JSON.stringify(this.formValidate.hemAddSsidToTrustList);
              boardroomConfigurationCopy.configNo = item.configNo;
              boardroomConfigurationCopy.configName = item.configName;
            break;

          case this.$store.state.configNos.boardroomConfigNos.electronic_fence_list:
              boardroomConfigurationCopy.configValue = JSON.stringify(this.formValidate.hemAddBluetoothDevicesToTrustList);
              boardroomConfigurationCopy.configNo = item.configNo;
              boardroomConfigurationCopy.configName = item.configName;
            break;

          case this.$store.state.configNos.boardroomConfigNos.electronic_fence_version:
              boardroomConfigurationCopy.configValue = JSON.stringify(this.formValidate.bluetoothDeviceType);
              boardroomConfigurationCopy.configNo = item.configNo;
              boardroomConfigurationCopy.configName = item.configName;
            break;
            
          default:
            break;
        }
        this.$app.post("/paramBusiness/updateConfig", boardroomConfigurationCopy).then(res => {
          // 判断获取数据是否成功
          if (res.data.code == 0) {
            if (index == this.configList.length-1) {
              this.$Message.success("保存成功");
              this.getConfigurationData();
            }
          }
        });
      })
    },
    // 获取配置数据
    getConfigurationData(){
      this.boardroomConfiguration.businessId = this.$route.query.id;
      var param={}
      param.businessConfigList=[{
        businessId: this.boardroomConfiguration.businessId, 
        configNos: [
          this.$store.state.configNos.boardroomConfigNos.wifi_white_list,
          this.$store.state.configNos.boardroomConfigNos.electronic_fence_list,
          this.$store.state.configNos.boardroomConfigNos.electronic_fence_version
        ] 
      }]
      this.$app.post("/config", param).then( res => {
        // 判断获取数据是否成功
          if (res.data.code == 0) {
            var businessConfigList=res.data.data.businessConfigList
            // 判断数据值是否有值
            if (businessConfigList) {
              businessConfigList.map((item)=>{
                switch (item.configNo) {
                  // WIFI白名单
                  case this.$store.state.configNos.boardroomConfigNos.wifi_white_list:
                      if (item.configValue) {
                        this.formValidate.hemAddSsidToTrustList = JSON.parse(item.configValue);
                      }
                    break;
                  // 电子围栏配置
                  case this.$store.state.configNos.boardroomConfigNos.electronic_fence_list:
                    if (item.configValue) {
                      this.formValidate.hemAddBluetoothDevicesToTrustList = JSON.parse(item.configValue);
                    }
                    break;
                  // 电子围栏版本配置
                  case this.$store.state.configNos.boardroomConfigNos.electronic_fence_version:
                    if (item.configValue) {
                      this.formValidate.bluetoothDeviceType = JSON.parse(item.configValue);
                    }
                    break;
                
                  default:
                    break;
                }
              })
            }
          }
      })
    },
  },
  created() {
    this.getConfig()
    this.getData();
    // this.blueToothSwitch() //电子围栏开关
    // this.controlSwitch()   //可立控开关
    this.getblueToothVer()
  },
  mounted(){
    this.configList = [
      {
        configName:"WiFi白名单",
        configNo: this.$store.state.configNos.boardroomConfigNos.wifi_white_list,
      },
      {
        configName:"电子围栏",
        configNo: this.$store.state.configNos.boardroomConfigNos.electronic_fence_list,
      },
      {
        configName:"电子围栏版本配置",
        configNo: this.$store.state.configNos.boardroomConfigNos.electronic_fence_version,
      },
    ]

    this.getConfigurationData();
  }
};
</script>

<style lang="less">
.roomConfig {
  // min-width: 1492px!important;
  height: 100%;
  overflow-x: hidden;
  overflow-y: hidden;

  .ivu-tabs .ivu-tabs-tabpane {
    // max-height: 655px;
    // min-height: 600px;
  }
  .ivu-card-body {
    height: 100%;
  }
  // .hmContent {
  //   height: 100%;
  // }
}
.imgBox{
  display: flex;
  margin-top: 32px;
  .publicStyle{
    width: 720px;
  }
  .padBg{
    display: flex;
    justify-content: space-between;
    .wallpaperBtn{
      width: 135px;
      display: block;
    }
  }
  .noData{
    border: 1px dashed #d7dde4;
    border-radius: 4px;
    margin-top: 15px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    padding:30px 0;
    width: 595px;
    height: 337px;
    box-sizing: border-box;
    img{
      margin:0 auto;
      width: 50px;
      border-radius: 4px
    }
    .text{
      color: #9ea7b4;
    }
  }
}
.startup {
  margin-top: 10px;
}

.table-cell {
  display: table-cell;
}

.titleCon {
  color: #9ea7b4;
  font-size: 14px;
  margin-right: 10px;
  font-weight: normal;
  line-height: 24px;
  padding-top: 5px;
}

.divider {
  width: 97%;
  border-top: 1px solid #F3F3F3;
  padding-top: 15px;
  margin: 0 auto;
}

.config-card {
  display: flex;
  flex-wrap: wrap;

  .ivu-form .ivu-form-item-label {
    font-size: 14px;
  }

  // .ivu-form-item{
  //   margin-bottom: 20px;
  // }
  .card-box {
    float: left;
    width: 214px;
    margin-left: 20px;
    margin-bottom: 20px;
    cursor: pointer;

    .card-check-icon {
      padding-top: 2px;
      position: absolute;
      left: 50%;
      top: 70%;
      transform: translate(-50%);
      color: #2097f3;
      opacity: 0.7;
    }

    .ivu-card-head {
      background: #f8f8f8;
      padding: 10px 16px;
      padding-bottom: 8px;
      border-bottom: none;

      .card-title {
        text-align: center;
        font-size: 16px;
        font-weight: normal;
      }
    }

    .ivu-card-body {
      padding-top: 0;
      .card-list {
        height: 35px;
        line-height: 35px;
        border-bottom: 1px dashed #dfdfdf;

        span {
          display: inline-block;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;

          &:first-child {
            width: 30%;
            text-align: left;
          }

          &:last-child {
            width: 67%;
            text-align: right;
          }
        }

        .ivu-tooltip {
          display: inline;

          .ivu-tooltip-rel {
            display: inline;
          }
        }
      }
    }

  }

  #baseStationBox {
    width: 28%;

    .card-list {
      span {
        &:first-child {
          width: 44%;
        }

        &:last-child {
          width: 53%;
        }
      }
    }
  }

  .card-box-active {
    color: #2097f3;
    box-shadow: 0px 0px 10px #438eb9;

    .ivu-card-head {
      background: #dee8ed;

      .card-title {
        color: #2097f3;
      }
    }
  }

  .card-box-active:hover {
    // box-shadow: 0px 0px 10px RED;
    box-shadow: 0px 0px 20px #438eb9;
  }


}
.configBox{
    display: flex;
    height: 100%;
  .configMenu {
    width: 200px !important;
    height: 620px;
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
    max-height: 575px;
    width: 100%;
    overflow-y: auto;

    .bottomBtn {
      position: absolute;
      bottom: 16px;
      right: 18px;
      padding: 0;
      width: 100%;
      text-align: right;
    }
  }

  .configtitle {
    min-width: 120px;
    text-align: left;
    font-weight: bold;
    margin-bottom: 20px;
    display: table;

    .info {
      color: #9ea7b4;
      font-size: 14px;
      line-height: 24px;
      font-weight: normal;
      display: table-cell;
    }

    .titWidth {
      display: inline-block;
      width: 120px;
      text-align: right;
    }
  }
  .roomSetting .ivu-form-item-label {
    font-size: 14px;
    font-weight: bold;
  }
}
.config-footer {
  //width: calc(~"100% - 32px");
  margin-bottom: -5px;
  overflow: hidden;
}

.demo-upload {
  text-align: center;
  border: 1px solid transparent;
  border-radius: 4px;
  background: #fff;
  position: relative;
  line-height: normal;
  margin-top: 15px;
  height: 337px;
  width: 595px;

  img {
    max-width: 100%;
    max-height: 100%;
    border-radius: 4px;
  }
}

.demo-upload-cover {
  display: none;
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, .6);
}

.demo-upload:hover .demo-upload-cover {
  display: block;
}

.demo-upload-cover i {
  position: absolute;
  top: 50%;
  color: #fff;
  font-size: 25px;
  cursor: pointer;
  margin: 0 2px;
}

.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;

  .ivu-modal {
    top: 0;
  }
}

.textStyle {
  text-align: center;
  margin: 20px auto;
}

.padWallpaper {
  margin-bottom: 24px;
}

.noSetting {
  color: #999;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  text-align: center;
  height: 100%;
  width: 100%;

  p {
    margin-top: 20px
  }
}
</style>
