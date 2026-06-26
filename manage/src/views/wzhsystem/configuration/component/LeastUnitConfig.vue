<template>
  <Card :shadow="false" :bordered="false" :dis-hover="true">
    <Card class="cardCon">
      <p slot="title">会议最小单位配置</p>
      <div slot="extra" class="extra" >
        <div @click="editMode"><Icon type="edit"></Icon> 编辑</div>
      </div>
      <p class="cardTitle">会议单位：会议模式、议题模式</p>
    </Card>

    <Modal
        v-model="openModal"
        title="会议最小单位配置"
        :mask-closable="false"
        @on-cancel="openModal = false"
        width="420">
        <Form ref="dataForm" :label-width="120">
          <FormItem label="会议最小单位配置：">
             <Select v-model.trim="boardroomConfiguration.configValue" placeholder="请选择会议类别" class="base-config-content">
              <Option v-for="item in meetingSource" :value="item.value" :key="item.value">{{item.name}}</Option>
            </Select>
          </FormItem>
        </Form>
        <div slot="footer">
          <Button type="text" @click="openModal = false">取消</Button>
          <Button type="primary" @click="meetingHandleSubmit" :disabled="isMeeting">确定</Button>        
        </div>
    </Modal>
  </Card>
</template>

<script>
  export default {
    name: "LeastUnitConfig",
    data() {
      return {
        openModal:false,
        meetingSource:[
          {
            value:"meeting",
            name:"会议模式"
          },
          {
            value:"topic",
            name:"议题议题"
          }
        ],
        boardroomConfiguration: {// 会议配置对象数据
          configId: "",// 会议配置对象id
          businessId: "",// 会议id
          businessType: JSON.parse(sessionStorage.getItem('emums')).paramConfigBusinessType.meeting, //业务类型
          configNo: "",// 配置编号
          configName: "设置会议最小单位配置",// 配置名称
          configValue: "meeting",// 配置内容
          configDataType: 0,// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
          configDescription: 0// 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
        },
      }
    },
    props: {
      isMeeting:{
        type: Boolean,
        default:false,
      }
    },
    methods: {
      editMode(){
        this.getLeastUnit();
      },
      meetingHandleSubmit() {
        this.$app.post("/paramBusiness/updateConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
          this.openModal = false;
        });
      },
      getLeastUnit(){
        // 会议最小单位
        this.$app.post("/paramBusiness/getConfig", this.boardroomConfiguration).then(res => {
          if (res.data.code == 0) {
            if(res.data.data && res.data.data.configValue){
              this.boardroomConfiguration = res.data.data;
            }else{
              this.boardroomConfiguration.configValue = "meeting";
            }
            this.openModal = true;
          }
        });
      },
    },
    created() {
      this.boardroomConfiguration.businessId = this.$route.query.id;
      this.boardroomConfiguration.configNo = this.$store.state.configNos.meetingConfigNos.meeting_unit;
      let emums = JSON.parse(sessionStorage.getItem('emums'));

      this.meetingSource = [
        {
          value: emums.meetingSource.MEETING,
          name:"会议模式"
        },
        {
          value: emums.meetingSource.TOPIC,
          name:"议题模式"
        }
      ]
    },
  }
</script>

<style scoped lang="less">
  @import "./configuration.less";
</style>
