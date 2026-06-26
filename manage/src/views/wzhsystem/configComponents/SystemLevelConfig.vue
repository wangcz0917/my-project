<template>
  <Card
    shadow=""
    class="base-config-card"
    :style="isHead ? 'margin-top:-10px;' : ''"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="system_level_config"
        >{{ levelConfigTitle }}配置</span
      >
      <Button
        type="primary"
        style="width: 100px; float: right"
        @click="getSystemLevelList"
        icon="arrow-right-c"
        >编辑
      </Button>
    </div>
    <Modal
      v-model="openModal"
      :title="levelConfigTitle + '配置'"
      :mask-closable="false"
      @on-cancel="openModal = false"
      width="1150"
    >
      <div style="max-height: 500px; overflow: auto">
        <Form ref="formValidate" :model="systemLevelObj" :label-width="120">
          <div>
            <Form-item :label="levelConfigTitle + '名称：'">
              <Input
                v-model="systemLevelObj.levelConfigName"
                :placeholder="'请输入' + levelConfigTitle + '名称'"
              />
            </Form-item>
            <Form-item
              v-for="(item, index) in systemLevelObj.levelConfigOptinosList"
              :key="index"
              :label="levelConfigTitle + (index + 1) + '.'"
            >
              <Row type="flex">
                <Col span="2">
                  <Form-item
                    :prop="'levelConfigOptinosList.' + index + '.optionName'"
                    :rules="{
                      required: true,
                      message: '请输入'+ levelConfigTitle +'名称',
                      trigger: 'blur',
                    }"
                  >
                    <Input
                      v-model="item.optionName"
                      :placeholder="'请输入' + levelConfigTitle + '名称'"
                    />
                  </Form-item>
                </Col>
                <Col span="6" offset="1">
                  <Form-item 
                    :label="MeetingLevelConfig.levelConfigName+'：'"
                    style="display: flex">
                    <Select transfer multiple v-model="item.allowMeetingValueList" style="width: 160px;">
                      <Option v-for="item in MeetingLevelConfig.levelConfigOptinosList" :value="item.optionValue" :key="item.optionValue">{{ item.optionName }}</Option>
                    </Select>
                  </Form-item>
                </Col>
                <Col span="6" offset="1">
                  <Form-item 
                    :label="userLevelConfig.levelConfigName+'：'"
                    style="display: flex">
                    <Select transfer multiple v-model="item.allowUserValueList" style="width: 160px;">
                      <Option v-for="item in userLevelConfig.levelConfigOptinosList" :value="item.optionValue" :key="item.optionValue">{{ item.optionName }}</Option>
                    </Select>
                  </Form-item>
                </Col>
                <Col span="4" offset="1">
                  <Form-item 
                    label="是否保密："
                    style="display: flex">
                    <Select transfer v-model="item.secret" style="width: 70px;">
                      <Option value="true">开启</Option>
                      <Option value="false">关闭</Option>
                    </Select>
                  </Form-item>
                </Col>
                <Col span="1" offset="1">
                  <Button type="ghost" @click="handleRemove(index)"
                    >删除</Button
                  >
                </Col>
              </Row>
            </Form-item>
            <Form-item>
              <Row>
                <Col span="19">
                  <Button
                    type="dashed"
                    long
                    @click="handleAdd()"
                    icon="plus-round"
                    >新增</Button
                  >
                </Col>
              </Row>
            </Form-item>
          </div>
        </Form>
      </div>
      <div slot="footer">
        <Button type="text" @click="openModal = false">取消</Button>
        <Button type="primary" @click="setSystemLevelList">确定</Button>
      </div>
    </Modal>
  </Card>
</template>

<script>
export default {
  name: "SystemLevelConfig",
  data() {
    return {
      levelConfigTitle: "系统等级配置",
      openModal: false,
      systemLevelObj: {
        levelConfigName: "系统等级配置",
        levelConfigOptinosList: [
          {
            optionName: "非密",
            optionValue: 1,
          }
        ],
      },
      // 用户等级配置
      userLevelConfig:{},
      // 会议等级配置
      MeetingLevelConfig:{},
    };
  },
  props: {
    isHead: {
      type: Boolean,
      default: false,
    },
    configObject: {
      type: Object,
      default: () => ({}),
    },
  },
  methods: {
    // 删除
    handleRemove(index) {
      this.systemLevelObj.levelConfigOptinosList.splice(index, 1);
    },
    handleAdd() {
      this.systemLevelObj.levelConfigOptinosList.push({
        optionName: "",
        optionValue: this.systemLevelObj.levelConfigOptinosList.length + 1,
      });
    },
    setSystemLevelList() {
      let systemLevelObj = JSON.parse(JSON.stringify(this.systemLevelObj));
      systemLevelObj.levelConfigOptinosList.map((item)=>{
        item.allowUserValue = item.allowUserValueList.join(",");
        item.allowMeetingValue = item.allowMeetingValueList.join(",");
        item.secret = JSON.parse(item.secret);
        delete item.allowUserValueList;
        delete item.allowMeetingValueList;
      })
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.system_level_config,
          configValue: JSON.stringify(systemLevelObj),
          configName: $("#system_level_config").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.levelConfigTitle = this.systemLevelObj.levelConfigName;
            this.$Message.success("保存成功");

            this.$store.dispatch("getMeetingConfig",{ vm: this })
          } else {
            this.$Message.error("保存失败");
          }
          this.openModal = false;
        });
    },

    //头部返回按钮
    getSystemLevelList() {
      var param={}
      param.systemConfigList=[this.$store.state.configNos.systemConfigNos.system_level_config]
      this.$app
        .post("/config ", param)
        .then((res) => {
          if (res.data.code == 0) {
            var systemConfigList=res.data.data.systemConfigList
            systemConfigList.map(item=>{
              if(param.systemConfigList.indexOf(item.configNo)>-1){
                if (item.configValue != "") {
                  this.systemLevelObj = JSON.parse(
                    item.configValue
                  );
                  this.systemLevelObj.levelConfigOptinosList.map((item)=>{
                    item.allowUserValueList = item.allowUserValue.split(",").map(Number);
                    item.allowMeetingValueList = item.allowMeetingValue.split(",").map(Number);
                    if (typeof item.secret === 'boolean') {
                      item.secret = String(item.secret);
                    }
                  })
                }
                this.openModal = true;
              }
            }) 
            
          }
        });
    },
  },
  created() {
    if (this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config]) {
      this.systemLevelObj = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.system_level_config].configValue);
      this.levelConfigTitle = this.systemLevelObj.levelConfigName;
      this.systemLevelObj.levelConfigOptinosList.map((item)=>{
        item.allowUserValueList = item.allowUserValue.split(",").map(Number);
        item.allowMeetingValueList = item.allowMeetingValue.split(",").map(Number);
        if (typeof item.secret === 'boolean') {
          item.secret = String(item.secret);
        }
      })
    }
    
    if (this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config]) {
      this.userLevelConfig = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config].configValue);
    }

    if (this.configObject[this.$store.state.configNos.systemConfigNos.meeting_level_config]) {
      this.MeetingLevelConfig = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.meeting_level_config].configValue);
    }
  },
};
</script>

<style scoped lang="less">
@import "config.less";
</style>
