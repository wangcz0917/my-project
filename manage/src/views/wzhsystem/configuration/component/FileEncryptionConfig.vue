<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">文件加密配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">配置文件加密相关设置</p>
    </Card>

    <!-- 终端数量 -->
     <Modal
        v-model="openModal"
        title="文件加密配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="450"
        >
        <div>
          <Form
            ref="deptStep"
            :model="wecomApplicationConfig.configValue"
            :rules="deptStepRules"
            :label-width="90"
            label-position="right"
          >
            <FormItem label="加密开关：">
              <i-switch size="large" v-model="wecomApplicationConfig.configValue.enable">
                <span slot="open">开</span>
                <span slot="close">关</span>
              </i-switch>
            </FormItem>
            <div v-if="wecomApplicationConfig.configValue.enable == 1">
              <FormItem label="解密方案：">
                <Select v-model.trim="wecomApplicationConfig.configValue.decryptScheme" placeholder="请选择解密方案">
                  <Option v-for="item in decryptList" :value="item.value" :key="item.value">{{item.name}}</Option>
                </Select>
              </FormItem>
              <FormItem label="全部加密："  prop="allEncryptSize">
                <Input type="text" placeholder="请全部加密长度" v-model="wecomApplicationConfig.configValue.allEncryptSize" />
              </FormItem>
              <FormItem label="块长度：" prop="bodySize">
                <Input type="text" placeholder="请输入块长度" v-model="wecomApplicationConfig.configValue.bodySize" />
              </FormItem>

              <FormItem label="加密长度：" prop="headSize">
                <Input type="text" placeholder="请输入加密长度" v-model="wecomApplicationConfig.configValue.headSize" />
              </FormItem>
            </div>
          </Form>
        </div>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="guestHandleSubmit" :disabled="isMeeting">确定</Button>
        </div>
    </Modal>
  </Card>
</template>

<script>
  export default {
    name: "FileEncryptionConfig",
    props: {
      isMeeting:{
        type: Boolean,
        default:false,
      }
    },
    watch: {
      wecomApplicationConfig: {
        deep: true,  // 启用深度监听
        handler(newVal, oldVal) {
          if (this.isGetData) {
            this.isDataChange = true;
          }
        }
      }
    },
    data() {
      const setHeadSizeValidator = (rule, value, callback) => {
        if (isNaN(value)) {
          callback(new Error("请输入数字！"));
        } else if (Number(value) > Number(this.wecomApplicationConfig.configValue.bodySize)){
          callback(new Error("加密长度大小不能大于块长度大小！"));
        } else{
          callback();
        }
      };

      const setBodySizeValidator = (rule, value, callback) => {
        if (isNaN(value)) {
          callback(new Error("请输入数字！"));
        } else{
          callback();
        }
      };


      const setAllEncryptSizeValidator = (rule, value, callback) => {
        if (isNaN(value)) {
          callback(new Error("请输入数字！"));
        } else{
          callback();
        }
      };
      return {
        isGetData:false,    // 是否已获取数据
        isChange: false,    // 数据是否更改
        openModal:false,
        wecomApplicationConfig: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 组织id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "文件加密配置",// 配置名称
          configValue: {
            enable: false,      // 开关
            allEncryptSize: 0, // 全部加密配置大小
            bodySize: 0,    // 每块大小 
            headSize:0,     // 加密大小
            decryptScheme: 1, // 使用时解密
          },// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
        deptStepRules: {
          bodySize: [
            { trigger: 'blur', validator: setBodySizeValidator },
          ],
          headSize: [
            { trigger: 'blur', validator: setHeadSizeValidator },
          ],
          allEncryptSize: [
            { trigger: 'blur', validator: setAllEncryptSizeValidator },
          ],
        },

        decryptList: [
          { name: "使用时解密", value: 1 },
          { name: "下载时解密", value: 2 },
        ],
      }
    },
    methods: {
      changEdit(){
        this.getConfig();
      },
      getConfig(){
        this.isGetData = false;
        this.isDataChange = false;
        // 文件加密配置
        this.$app.post("/paramBusiness/getConfig",this.wecomApplicationConfig).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.wecomApplicationConfig = res.data.data;
              this.wecomApplicationConfig.configValue = JSON.parse(res.data.data.configValue);
            } else{
              this.wecomApplicationConfig.configValue =  {
                enable: false,      // 开关
                allEncryptSize: 0, // 全部加密配置大小
                bodySize: 0,    // 每块大小 
                headSize:0,     // 加密大小
                decryptScheme: 1, // 使用时解密
              }
            }
            this.openModal = true;
            setTimeout(() => {
              this.isGetData = true;
            });
          }
        });
      },
      guestHandleSubmit() {
        if (this.isDataChange) {
          this.openModal = false;
          this.$Modal.confirm({
            title: '提示',
            content: '<p>修改过后，此会议类型下的文件将被清空，是否确定修改？</p>',
            onOk: () => {
              this.saveDataFun();
            },
            onCancel: () => {
              
            }
          });
        } else{
          this.saveDataFun();
        }
      },
      // 保存接口数据 
      saveDataFun(){
        let wecomApplicationConfig = JSON.parse(JSON.stringify(this.wecomApplicationConfig))
        wecomApplicationConfig.configValue.bodySize = Number(wecomApplicationConfig.configValue.bodySize);
        wecomApplicationConfig.configValue.headSize = Number(wecomApplicationConfig.configValue.headSize);
        wecomApplicationConfig.configValue.allEncryptSize = Number(wecomApplicationConfig.configValue.allEncryptSize);
        wecomApplicationConfig.configValue.decryptScheme = Number(wecomApplicationConfig.configValue.decryptScheme);
        wecomApplicationConfig.configValue = JSON.stringify(wecomApplicationConfig.configValue);
        this.$app.post("/paramBusiness/updateConfig", wecomApplicationConfig).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
    },
    created() {
      this.wecomApplicationConfig.businessId = this.$route.query.id;
      this.wecomApplicationConfig.configNo = this.$store.state.configNos.meetingConfigNos.datum_encrypt_config;
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
