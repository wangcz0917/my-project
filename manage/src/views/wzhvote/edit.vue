<style lang="less">
.advOpation {
  float: right;
  cursor: pointer;
  span {
    color: #2097f3;
    font-size: 14px;
    vertical-align: middle;
  }
  i {
    vertical-align: middle;
  }
}
</style>

<template>
  <div>
    <Row>
      <Card>
        <p slot="title">
          <Icon type="ios-list"></Icon>
          {{ pagetitle }}
        </p>
        <Row>
          <Form class="step-form"
                ref="step"
                :model="step"
                :rules="stepRules"
                :label-width="100">
            <FormItem label="会议名称："
                      prop="meetingId">
              <Select v-model.trim="step.meetingId"
                      placeholder="请选择会议"
                      @on-change="switchMeeting"
                      filterable>
                <Option v-for="item in meetingList"
                        :value="item.pkid"
                        :key="item.pkid">{{ item.meetingName }}</Option>
              </Select>
            </FormItem>
            <FormItem label="议题名称：" prop="topicId">
              <Select v-model.trim="step.topicId" filterable @on-change="switchTopicAndDatum">
                <Option
                  v-for="item in topicList"
                  :value="item.pkid"
                  :key="item.pkid"
                >{{ item.title }}</Option>
              </Select>
            </FormItem>

            <FormItem label="投票标题："
                      prop="vTitle">
              <Input v-model.trim="step.vTitle"
                     type="text"
                     placeholder="请输入投票标题" />
            </FormItem>

            <FormItem label="投票类型：">
              <RadioGroup v-model.trim="step.vItemType" @on-change="voteCheck(step.vItemType)">
                <Radio :label="1">
                  <span>支持/反对</span>
                </Radio>
                <Radio :label="2">
                  <span>自定义</span>
                </Radio>
                <Radio :label="3">
                  <span>评分</span>
                </Radio>
              </RadioGroup>
            </FormItem>

            <div v-if="step.vItemType == '2' || step.vItemType == '3'"
                 style="
                border: 1px #2d8cf0 dashed;
                padding-top: 25px;
                margin-bottom: 10px;
              ">
              <template v-for="(item, index) in step.voteItems">
                <FormItem v-if="item.isDelete == 0"
                          :key="index"
                          :required="true"
                          :label="'选项 ' + item.index + '：'"
                          :prop="'voteItems.' + index + '.itemName'"
                          :rules="voteNameRule">
                  <Row>
                    <Col span="8">
                    <Input type="text"
                           v-model.trim="item.itemName"
                           placeholder="请输入名称（最多可输入20字）"
                           :maxlength="20"></Input>
                    </Col>
                    <!-- <Col span="1" offset="1">
                                    <Radio v-model="item.isDefault" @on-change="v=>{changeOp(v,index)}">默认项</Radio>
                  </Col>-->
                    <Col span="2"
                         offset="1">
                    <Button type="ghost"
                            @click="handleRemove(index)">删除</Button>
                    </Col>
                  </Row>
                </FormItem>
              </template>
              <FormItem>
                <Row>
                  <Col span="8">
                  <Button type="dashed"
                          long
                          @click="handleAdd"
                          icon="plus-round">添加选项</Button>
                  </Col>
                </Row>
              </FormItem>
            </div>

            <transition-group name="fade">
              <div v-show="advOption"
                   :key="0">
                <div v-if="step.vItemType != '3'">
                  <FormItem label="排除人员：">
                    <template>
                          <Select v-model="step.excludeUserIds" multiple filterable>
                            <Option
                              v-for="user in attendUsers"
                              :value="user.userId"
                              :key="user.userId"
                            >
                              {{ user.nickName }}
                            </Option>
                          </Select>
                    </template>
                  </FormItem>
                  <FormItem label="选项模式："
                            v-if="step.vItemType == '2'">
                    <RadioGroup v-model.trim="step.isMultiple"
                                @on-change="radioCheck">
                      <Radio :label="0">
                        <span>单选投票</span>
                      </Radio>
                      <Radio :label="1">
                        <span>多选投票</span>
                      </Radio>
                    </RadioGroup>
                  </FormItem>
                  <FormItem label="未投票默认："
                            :key="1"
                            v-if="step.isMultiple == 0">
                    <RadioGroup v-model.trim="step.AMethod">
                      <Radio :label="1">
                        <span>不计票</span>
                      </Radio>
                      <Radio :label="2">
                        <span>记弃权</span>
                      </Radio>
                      <Radio :label="3">
                        <span>记默认</span>
                      </Radio>
                    </RadioGroup>
                    <Select v-model="step.defaultItemName"
                            style="width: 200px"
                            v-if="step.AMethod == 3 && step.vItemType == '1'"
                            placeholder="请选择项">
                      <Option value="赞成">赞成</Option>
                      <Option value="反对">反对</Option>
                      <Option value="弃权">弃权</Option>
                    </Select>

                    <Select v-model="step.defaultItemName"
                            style="width: 200px"
                            clearable
                            v-if="step.AMethod == 3 && step.vItemType == '2'"
                            placeholder="请选择项">
                      <template v-for="item in step.voteItems">
                        <Option v-if="item.isDelete != 1 && item.itemName != ''"
                                :key="item.itemName"
                                :value="item.itemName">{{ item.itemName }}</Option>
                      </template>
                    </Select>
                  </FormItem>
                </div>

                <FormItem label="投票有效类型："
                          :key="2">
                  <RadioGroup v-model.trim="step.doneType">
                    <Radio :label="0">
                      <span>首次有效</span>
                    </Radio>
                    <Radio :label="1">
                      <span>末次有效</span>
                    </Radio>
                  </RadioGroup>
                </FormItem>

                <FormItem label="投票模式："
                          :key="3">
                  <RadioGroup v-model.trim="step.isAnonymous">
                    <Radio :label="0">
                      <span>实名投票</span>
                    </Radio>
                    <Radio :label="1">
                      <span>匿名投票</span>
                    </Radio>
                  </RadioGroup>
                </FormItem>

                <FormItem label="定时设置："
                          :key="4">
                  <Select v-model.trim="timing"
                          placeholder="请选择设定时间"
                          transfer
                          clearable
                          @on-change="setTiming"
                          style="width: 120px; margin-left: 10px">
                    <Option v-for="item in timingOptions"
                            :value="item.value"
                            :key="item.value">{{ item.name }}</Option>
                  </Select>
                  <span v-show="timing == 0">
                    <InputNumber
                      v-model.trim="step.timing"
                      :min="0"></InputNumber> 秒
                  </span>
                </FormItem>

                <!-- <FormItem label="排序：" :key="5">
                  <InputNumber v-model.trim="step.sort"></InputNumber>
                </FormItem>-->
              </div>
            </transition-group>
            <div class="advOpation"
                 @click="toggleAdv">
              <span>高级</span>
              <Icon :type="
                  advOption
                    ? 'android-arrow-dropup-circle'
                    : 'android-arrow-dropdown-circle'
                "
                    size="20"
                    color="#2097f3"></Icon>
            </div>
          </Form>
          <div style="clear: both"></div>
          <div class="fr"
               style="float: right; margin-top: 15px">
            <Button @click="handleBack"
                    style="width: 100px">返回</Button>
            <Button @click="handleSubmit" :loading ="isLoading"
                    style="width: 100px; margin-left: 20px"
                    type="primary">保存</Button>
          </div>
        </Row>
      </Card>
    </Row>
  </div>
</template>

<script>
//验证会议
const validateMeetingId = (rule, value, callback) => {
  if (value == null || value == "") {
    callback(new Error("请选择会议"));
  } else {
    callback();
  }
};
// 验证议题
const validateTopicId = (rule, value, callback) => {
  if (value == null || value == "") {
    callback(new Error("请选择议题"));
  } else {
    callback();
  }
};
export default {
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      pagetitle: "编辑投票",
      meetingList: [],
      topicList: [],// 议题集合数据
      //当前议题下人员
      attendUsers: [],
      advOption: false, //高级选项显示隐藏
      index: 1,
      isLoading:false,
      step: {
        pkid: "",
        meetingId: "",
        topicId: 0,
        meetingname: "",
        vTitle: "",
        vItemType: 1,
        doneType: 1,
        isMultiple: 0,
        isAnonymous: 0,
        timing: 0,
        defaultItemValue: -1,
        defaultItemName: "",
        AMethod: 2, //未投票方式
        sort: 99,
        voteItems: [],
        ext1: 0, // 每人可投票数
        ext2: 0, // 打分投票分值 0代表0-10分，1代表0-100分
        ext3: 0, // 记分模式 0代表正常模式，1去掉高低分求平均值
        excludeUserIds: [], // 排除人员
      },
      stepRules: {
        meetingId: [
          {
            required: true,
            message: "请选择会议名称",
            trigger: "change",
            validator: validateMeetingId,
          },
          { trigger: "blur", validator: this.$misc.validateInput },
        ],
        topicId: [
          {required: true, message: '请选择议题名称', trigger: 'change', validator: validateTopicId},
          {trigger: 'blur', validator: this.$misc.validateInput},
        ],
        meeting: [
          {
            required: true,
            message: "请选择会议名称",
            trigger: "change",
            validator: validateMeetingId,
          },
        ],
        vTitle: [
          { required: true, message: "请输入投票名称", trigger: "blur" },
          { type: "string", max: 50, message: "最多50字", trigger: "blur" },
          { trigger: "blur", validator: this.$misc.validateInput },
        ],
      },
      voteNameRule: {
        validator: (rule, value, callback) => {
          if (value === "") {
            callback(new Error("投票选项不能为空"));
          } else {
            let ident = 0;
            this.step.voteItems.map((item, index) => {
              if (item.itemName == value && item.isDelete == false) {
                ident++;
              }
            });
            if (ident != 1) {
              callback(new Error(`当前选项名称重复`));
            } else {
              callback();
            }
          }
        },
        trigger: "blur",
      },
      timing: 0, //定时投票选择框的值
      timingOptions: [
        { name: "30秒", value: 30 },
        { name: "60秒", value: 60 },
        { name: "2分钟", value: 120 },
        { name: "5分钟", value: 300 },
        { name: "10分钟", value: 600 },
        { name: "自定义", value: 0 },
      ],
    };
  },
  methods: {
    /**切换议题**/
    switchTopicAndDatum(topicId){
      // 给议题赋值
      this.step.topicId = topicId;
      //切换议题清空排除人员
      this.step.excludeUserIds=[];
      //初始化参会人员
      this.initTopicUser();
    },
    //初始化参会人员
    initTopicUser() {
      let that = this;

      this.$app
        .post("/meetingTopicUser/list", { topicIds: [this.step.topicId] })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              that.attendUsers = res.data.data;
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // changeOp(list, index) {
    //   this.step.voteItems.forEach(item => {
    //     this.$set(item, "isDefault", false);
    //   });
    //   this.step.voteItems[index].isDefault = list;
    // },
    handleSubmit () {

      //如果人员全部被排除后
      if (this.attendUsers.length == this.step.excludeUserIds.length){
        this.$Message.success("当前投票下不存在投票人员");
        return false;
      }

      console.log(this.step.excludeUserIds)
      let newVoteItems = this.step.voteItems.filter(function (item) {
        return item.isDelete == 0;
      });
      if (newVoteItems.length == 0 && (this.step.vItemType == 2 || this.step.vItemType == 3)) {
        this.$Message.error("请填写投票选项");
        this.step.voteItems = newVoteItems;
        return false;
      }

      //根据记默认的选项去找到默认的name
      this.step.voteItems.forEach((item) => {
        item.index == this.step.defaultItemValue &&
          (this.step.defaultItemName = item.itemName);
      });
      const clientType = this.$store.state.app.enums.clientType;
      this.$refs["step"].validate((valid) => {
        if (valid) {
          this.isLoading = true
          if (!this.step.timing && this.step.timing !== 0) {
            this.step.timing = 0
          }
          this.$app.post("/vote/save", this.step).then((res) => {
            if (res.data.code == 0) {
              this.$_commSocket.sendTo_Meeting_Client(
                "voteReload",
                null,
                this.step.meetingId,
                [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN,clientType.ELEVATOR_BIG_SCREEN]
              );

              this.$Message.success("保存成功");

              this.$router.push({
                name: "vote-list",
                query: { meetingId: this.step.meetingId },
              });
            } else {
              this.$Message.error(res.data.msg);
            }
            this.isLoading = false
          });
        }
      });
    },
    //可重置
    handleReset () {
      this.$refs["step"].resetFields();
    },
    handleBack () {
      this.$router.push({
        name: "vote-list",
        query: { meetingId: this.step.meetingId },
      });
    },
    //投票项添加
    handleAdd () {
      var index = 1;

      //是否有默认投票
      var isDefault = false;

      this.step.voteItems.forEach((item) => {
        if (item.isDelete == 0) {
          item.index = index++;
          item.sort = item.index;
          isDefault = isDefault;
        }
      });
      
      if (this.step.voteItems.length >= 100) {
        this.$Message.error("添加不可超过100项！");
        return
      }

      this.step.voteItems.push({
        itemName: "",
        index: index,
        isDelete: 0,
        sort: index,
        pkid: null,
        isDefault: isDefault,
      });
      // 判断是多选模式下
      if (this.step.isMultiple === 1) {
        // 是则添加选项时设置每人可投票数据值
        this.step.ext1 = index;
      } else {
        // 否则设置为默认值
        this.step.ext1 = 0;
      }
    },
    //投票项删除
    handleRemove (index) {
      this.step.voteItems[index].isDelete = 1;

      //重置索引
      index = 1;

      //是否有默认投票
      var isDefault = false;

      this.step.voteItems.forEach((item) => {
        if (item.isDelete == 0) {
          item.index = index++;
          item.sort = item.index;
          isDefault = isDefault ? isDefault : item.isDefault;
        }
      });

      //如果没有默认投票则去第一个未删除的为默认投票
      if (!isDefault && this.step.voteItems.length > 0) {
        for (let i = 0, len = this.step.voteItems.length; i < len; i++) {
          if (this.step.voteItems[i].isDelete == 0) {
            this.step.voteItems[i].isDefault = true;
            break;
          }
        }
      }
    },
    //投票类型触发时间
    voteCheck(item){
      // 判断是支持/反对类型
      if (item === 1) {
        // 变更为单选投票模式
        this.step.isMultiple = 0;
      }
    },
    // 选项模式触发事件
    radioCheck (item) {
      // 判断是多选模式下
      if (item === 1) {
        // 是则添加选项时设置每人可投票数据值
        this.step.ext1 = this.step.voteItems.length;
      } else {
        // 否则设置为默认值
        this.step.ext1 = 0;
      }
    },
    switchMeeting (meetingID) {
      this.step.meetingId = meetingID;
      // 根据会议id查询当前下面的议题集合数据
      this.$app.post('/meetingTopic/getCurentTopicList', {meetingID: meetingID})
        .then(res => {
          // 判断数据有效
          if (res.data.code == 0) {
            // 赋值议题集合
            this.topicList = res.data.data;
            let isThisTopic = false;
            // 切换会议后默认选择第一个
            for (let item of this.topicList) {
              if (this.step.topicId === item.pkid) {
                isThisTopic = true;
                break;
              }
            }
            if (!isThisTopic) {
              if (res.data.data && res.data.data.length > 0 ) {
                this.step.topicId = res.data.data[0].pkid;
              }
            }
            //初始化参会人员
            this.initTopicUser();
          }
        });
    },
    //展开折叠高级选项
    toggleAdv () {
      this.advOption = !this.advOption;
    },
    // 设置投票计时
    setTiming () {
      if (this.timing != undefined && this.timing != 0) {
        this.step.timing = this.timing;
      } else {
        this.step.timing = 0;
      }
    },
  },
  created () {
    this.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then((res) => {
      if (res.data.code == 0) {
        this.meetingList = res.data.data;
      }
    });
  },
  mounted () {
    this.step.meetingId = this.$route.query.id;
    this.step.pkid = this.$route.query.voteId;

    if (this.step.pkid != "" && typeof this.step.pkid != "undefined") {
      this.$app
        .post("/vote/get", {
          voteId: this.step.pkid,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.step.meetingId = res.data.data.meetingId;
            this.step.topicId = res.data.data.topicId;
            this.step.vTitle = res.data.data.vTitle;
            this.step.vItemType = res.data.data.vItemType;
            this.step.doneType = res.data.data.doneType;
            this.step.isAnonymous = res.data.data.isAnonymous?1:0;
            this.step.isMultiple = res.data.data.isMultiple;
            this.step.timing = res.data.data.timing;
            this.step.sort = res.data.data.sort;
            this.step.AMethod = res.data.data.AMethod;
            this.step.ext1 = res.data.data.ext1;
            this.step.ext2 = res.data.data.ext2;
            this.step.ext3 = res.data.data.ext3;
            this.step.excludeUserIds = res.data.data.excludeUserIds;
            // 判断选项模式不是单选模式
            if (this.step.isMultiple !== 0) {
              // 则打开高级选项的内容模态框
              this.advOption = true;
            }
            // 倒计时自定义验证
            for (var i = 0; i < this.timingOptions.length; i++) {
              if (this.timingOptions[i].value == res.data.data.timing) {
                this.timing = res.data.data.timing;
              }
            }

            for (var i = 0; i < res.data.data.voteItems.length; i++) {
              if (res.data.data.voteItems[i].isDefault == true) {
                this.step.defaultItemName = res.data.data.voteItems[i].itemName;
              }
            }

            if (res.data.data.voteItems.length > 0);
            {
              this.step.voteItems = new Array();
              for (let i = 0; i < res.data.data.voteItems.length; i++) {
                this.step.voteItems.push({
                  itemName: res.data.data.voteItems[i].itemName,
                  index: res.data.data.voteItems[i].sort,
                  sort: res.data.data.voteItems[i].sort,
                  isDefault: res.data.data.voteItems[i].isDefault,
                  isDelete: 0,
                  pkid: res.data.data.voteItems[i].pkid,
                });
              }

              this.index = this.step.voteItems.length;
            }
            //初始化数据
            this.switchMeeting(this.step.meetingId);
          }
        });
    } else {
      this.pagetitle = "新增投票";

      //获取排序最大值
      this.$misc.getMaxSort(
        this,
        "/vote/findVoteMaxSort",
        { meetingId: this.step.meetingId },
        (res) => {
          this.step.sort = res;
        }
      );
      //初始化数据
      this.switchMeeting(this.step.meetingId);
    }
  },
};
</script>
