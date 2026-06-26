<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">登录方式配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon>编辑</div>
      </div>
      <p class="cardTitle">登录方式配置</p>
    </Card>

    <Modal
        v-model="openModal"
        title="登录方式配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="420">
        <Form ref="dataForm" :label-width="120">
          <FormItem label="是否开启登录方式：">
            <Select v-model.trim="boardroomConfiguration.configValue.isOpen" placeholder="请选择状态"
                    class="base-config-content">
              <Option value="1">开启</Option>
              <Option value="0">关闭</Option>
            </Select>
          </FormItem>

          <FormItem label="登录方式配置：">
            <CheckboxGroup style="display: inline-block;" v-model="boardroomConfiguration.configValue.value">
              <Checkbox
                size="large"
                :label="item.code"
                v-for="(item, index) in loginMethodContent"
                :key="`remind${index}`">
                  <span>{{item.message}}</span>
              </Checkbox>
            </CheckboxGroup>
          </FormItem>
          
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="loginMannerHandleSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>

</template>

<script>
export default {
  name: "LoginMannerConfig",
  data() {
    return {
      openModal:false,
      loginMethodContent: [],// 登录方式内容
      boardroomConfiguration: {// 会议配置对象数据
        configId: "",// 会议配置对象id
        businessId: "",// 会议id
        businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
        configNo: "",// 配置编号
        configName: "登录方式配置",// 配置名称
        configValue: {
          isOpen: "0", value: []
        },// 配置内容
        configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
      },
    }
  },
  props: {
    
  },
  methods: {
    changEdit(){
      this.getLoginManner();
    },
    // 获取登录方式配置数据
    getLoginManner() {
      // 登录方式
      this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 判断数据值是否有值
          if (res.data.data && res.data.data.configValue) {
            // 有值则使用数据
            this.boardroomConfiguration = res.data.data;
            this.boardroomConfiguration.configValue = JSON.parse(res.data.data.configValue);
          } else{
            this.boardroomConfiguration.configValue = {
              isOpen: "0", value: []
            }
          }
          
          this.openModal = true;
        }
      });
    },
    // 登录方式数据提交数据
    loginMannerHandleSubmit() {
      // 提交修改的数据
      this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
        // 判断获取数据是否成功
        if (res.data.code == 0) {
          // 提示
          this.$Message.success("保存成功");
        } else {
          // 提示
          this.$Message.error(res.data.msg);
        }
      });
    },
  },
  created() {

    this.boardroomConfiguration.businessId = this.$route.query.id;
    this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.login_method;
    // 登录方式赋值
    this.loginMethodContent.push(
      {
        code: 0,
        message: "NFC登录"
      },
      {
        code: 1,
        message: "密码登录"
      },
    );
  },
}
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
