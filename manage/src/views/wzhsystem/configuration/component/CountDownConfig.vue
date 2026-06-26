<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">计时器配置</p>
      <div slot="extra" class="extra" >
        <div @click="changEdit"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">同屏或者协同的时候是否显示汇报时间倒计时</p>
    </Card>

    <Modal
        v-model="openModal"
        title="计时器配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="420">
        <Form ref="dataForm" :label-width="90">
          <FormItem label="计时器配置:">
            <Select v-model.trim="countDown.switch" placeholder="请选择状态" class="base-config-content">
              <Option value="off">关闭</Option>
              <Option value="on">开启</Option>
            </Select>
          </FormItem>

          <div v-if="countDown.switch === 'on'">
            <FormItem label="顺序:">
              <Select v-model.trim="countDown.type" class="base-config-content">
                <Option value="asc">升序</Option>
                <Option value="desc">降序</Option>
              </Select>
            </FormItem>

            <FormItem label="时间:"  v-if="countDown.type === 'desc'">
              <InputNumber v-model="countDown.allTime" :min="60" style="width: 100px"/>
              <span style="text-align: center; display: inline-block; width: 20px">秒</span>
            </FormItem>

            <FormItem label="时间:">
              <InputNumber v-model="countDown.redTime" :min="1" style="width: 100px;" class="red-num"/>
              <span style="text-align: center; display: inline-block; width: 20px; color: red">秒</span>
            </FormItem>
          </div>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="remoteHandleSubmit">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>

<script>
  export default {
    name: "CountDownConfig",
    data() {
      return {
        openModal:false,
        name: "countDownConfig",
        countDown: {
          switch: "off",
          type: "asc",
          allTime: 300,
          redTime: 60
        },
        boardroomConfiguration: {// 会议室配置对象数据
          configId: "",// 会议室配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "计时器配置",// 配置名称
          configValue: "",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {

    },
    methods: {
      changEdit(){
        this.getConfig();
      },
      remoteHandleSubmit() {
        this.boardroomConfiguration.configValue = JSON.stringify(this.countDown);
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
      getConfig(){
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data  && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
              this.countDown = JSON.parse(this.boardroomConfiguration.configValue);
            } else{
              this.countDown = {
                switch: "off",
                type: "asc",
                allTime: 300,
                redTime: 60
              }
            }
            this.openModal = true;
          }
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.show_timer;
    },
  }
</script>

<style scoped lang="less">
  .red-num /deep/ input {
    color: red;
  }
  @import "./configuration.less";
</style>
