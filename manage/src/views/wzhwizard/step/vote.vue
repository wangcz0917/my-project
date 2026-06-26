<template>
  <div class="step-div">
    <div class="step-header-con">
      <Button type="primary"
              icon="plus"
              @click="addvote">添加</Button>
      <Button type="primary" style="margin: 14px 15px 0 15px;" @click="importVote">导入投票</Button>
      <Button type="success" @click="importScore">导入评分</Button>
      <!--<h2>会议投票</h2>-->
      <!--搜索-->
      <Input v-model.trim="voteSearch"
             placeholder="请输入名称查询"
             @on-change="mockTableData"
             clearable
             style="width: 200px" />
    </div>
    <div class="wizardMain">
      <Table :data="data"
             :columns="tableColumns"
             @on-end="changeList"
             @on-selection-change="changeChose"></Table>

      <div class="wizardBottom">
        <Button @click="handleSubmit('prev')"
                type="primary">上一步</Button>
        <Button @click="handleSubmit('next')"
                style="float: right"
                type="primary">下一步</Button>
      </div>
      <!--底部功能栏-->
      <Row class="mainFooter"
           type="flex"
           align="middle"
           justify="center">
        <Col span="7">
        <Row type="flex"
             justify="start"
             class="mainFooterL">
          <Poptip confirm
                  placement="top-start"
                  title="是否删除所选投票？"
                  @on-ok="del"
                  @on-cancel="cancel">
            <Button type="error"
                    icon="trash-a">删除</Button>
          </Poptip>
        </Row>
        </Col>
        <Col span="10">
        <Row type="flex"
             justify="center"
             class="mainFooterC">
          <!-- 文字描述 -->
        </Row>
        </Col>
        <Col span="7">
        <Row type="flex"
             justify="end"
             class="mainFooterR"> </Row>
        </Col>
      </Row>
      <!--编辑框-->
      <Modal :mask-closable="false"
             v-model.trim="modal1"
             width="520"
             class="voteEditMod"
             @on-cancel="cancelModal">
        <p slot="header"
           style="color: #2d8cf0">
          <span>{{ voteFromTitle }}</span>
        </p>
        <div class="overY voteEditModDiv"
             style="padding-left: 50px">
          <Form class="step-form"
                ref="vote"
                :model="vote"
                :rules="voteRules"
                :label-width="100">
            <FormItem label="会议议题：" prop="topicId">
              <Select v-model.trim="vote.topicId" @on-change="switchTopicAndDatum" style="width:80%">
                <Option
                  v-for="item in selectTopics"
                  :value="item.value"
                  :key="item.value"
                >{{ item.label }}</Option>
              </Select>
            </FormItem>
            <FormItem label="投票标题："
                      prop="vTitle">
              <Input v-model.trim="vote.vTitle"
                     type="text"
                     placeholder="请输入投票标题"
                     style="width: 80%" />
            </FormItem>

            <FormItem label="投票类型：">
              <RadioGroup v-model.trim="vote.vItemType">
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

            <div v-if="vote.vItemType == '2' || vote.vItemType == '3'"
                 style="
                border: 1px #2d8cf0 dashed;
                padding-top: 25px;
                width: 340px;
                margin: 0 auto;
                margin-bottom: 10px;
                margin-left: 27px;
              ">
              <template v-for="(item, sort) in vote.voteItems">
                <FormItem v-if="item.isDelete == false"
                          :key="sort"
                          :label="'选项 ' + item.sort + '：'"
                          :prop="'voteItems.' + sort + '.itemName'"
                          :rules="voteNameRule">
                  <Row>
                    <Col span="16">
                    <Input type="text"
                           v-model.trim="item.itemName"
                           placeholder="请输入名称"
                           :maxlength="20"></Input>
                    </Col>

                    <!-- <Col span="3" offset="1">
                                <Radio v-model="item.isDefault" @on-change="v=>{changeOp(v,sort)}">默认项</Radio>
                                </Col> -->

                    <Col span="4"
                         offset="1">
                    <Button type="ghost"
                            @click="handleRemove(sort)">删除</Button>
                    </Col>
                  </Row>
                </FormItem>
              </template>
              <Row type="flex"
                   justify="center"
                   style="margin-bottom: 16px">
                <Col>
                <Button type="dashed"
                        long
                        @click="handleAdd"
                        icon="plus-round">添加选项</Button>
                </Col>
              </Row>
            </div>

            <transition-group name="fade">
              <div v-show="advOption"
                   :key="0">
                <div v-if="vote.vItemType != '3'">
                  <FormItem label="选择排除人员：">
                    <Select
                      v-model="vote.excludeUserIds"
                      multiple
                      style="width: 200px"
                    >
                      <Option
                        v-for="item in topicDataCrew"
                        :key="item.userId"
                        :value="item.userId"
                      >{{ item.nickName }}</Option
                      >
                    </Select>
                  </FormItem>
                  <FormItem label="选项模式："
                            v-if="vote.vItemType == '2'">
                    <RadioGroup v-model.trim="vote.isMultiple">
                      <Radio :label="0">
                        <span>单选投票</span>
                      </Radio>
                      <Radio :label="1">
                        <span>多选投票</span>
                      </Radio>
                      <!--标准版显示的打分投票-->
                      <template v-if="isStandard">
                        <Radio :label="2">
                          <span>打分投票</span>
                        </Radio>
                      </template>
                    </RadioGroup>
                  </FormItem>

                  <FormItem label="未投票默认："
                            :key="1"
                            v-if="vote.isMultiple == 0">
                    <RadioGroup v-model.trim="vote.AMethod">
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
                    <Select v-model="vote.defaultItemName"
                            style="width: 200px"
                            clearable
                            v-if="vote.AMethod == 3 && vote.vItemType == '1'"
                            placeholder="请选择项">
                      <Option value="赞成">赞成</Option>
                      <Option value="反对">反对</Option>
                      <Option value="弃权">弃权</Option>
                    </Select>
                    <Select v-model="vote.defaultItemName"
                            style="width: 200px"
                            clearable
                            v-if="vote.AMethod == 3 && vote.vItemType == '2'"
                            placeholder="请选择参会身份">
                      <template v-for="item in vote.voteItems">
                        <Option v-if="
                            item.itemName.trim() != '' && item.isDelete == false
                          "
                                :key="item.itemName"
                                :value="item.itemName">{{ item.itemName }}</Option>
                      </template>
                    </Select>
                  </FormItem>
                </div>
                <!--标准版才出现的投票选项-->
                <template v-if="isStandard">
                  <FormItem label="每人可投票数："
                            :key="5"
                            v-if="vote.isMultiple=='1'">
                    <InputNumber v-model.trim="vote.ext1"
                                 :min="1"
                                 :max="this.vote.voteItems.length"></InputNumber>
                  </FormItem>
                  <FormItem label="投票分值："
                            :key="6"
                            v-if="vote.isMultiple=='2'">
                    <RadioGroup v-model.trim="vote.ext2">
                      <Radio :label="0">
                        <span>0-10分</span>
                      </Radio>
                      <Radio :label="1">
                        <span>0-100分</span>
                      </Radio>
                    </RadioGroup>
                  </FormItem>
                  <FormItem label="求分模式："
                            :key="7"
                            v-if="vote.isMultiple=='2'">
                    <RadioGroup v-model.trim="vote.ext3">
                      <Radio :label="0">
                        <span>正常模式</span>
                      </Radio>
                      <Radio :label="1">
                        <span>去掉高低分求平均值</span>
                      </Radio>
                    </RadioGroup>
                  </FormItem>
                </template>

                <FormItem label="投票有效类型：">
                  <RadioGroup v-model.trim="vote.doneType">
                    <Radio :label="0">
                      <span>首次有效</span>
                    </Radio>
                    <Radio :label="1">
                      <span>末次有效</span>
                    </Radio>
                  </RadioGroup>
                </FormItem>

                <FormItem label="投票模式：">
                  <RadioGroup v-model.trim="vote.isAnonymous">
                    <Radio :label="0">
                      <span>实名投票</span>
                    </Radio>
                    <Radio :label="1">
                      <span>匿名投票</span>
                    </Radio>
                  </RadioGroup>
                </FormItem>

                <FormItem label="定时设置：">
                  <Select :transfer="true"
                          v-model.trim="timing"
                          placeholder="请选择设定时间"
                          clearable
                          @on-change="setTiming"
                          style="width: 120px; margin-left: 10px">
                    <Option v-for="item in timingOptions"
                            :value="item.value"
                            :key="item.value">{{ item.name }}</Option>
                  </Select>
                  <span v-show="timing == 0">
                    <InputNumber
                          v-model.trim="vote.timing"
                          :min="0"></InputNumber> 秒
                  </span>
                </FormItem>

                <!--<FormItem label="排序：">
                        <InputNumber v-model.trim="vote.sort"></InputNumber>
                    </FormItem>-->
              </div>
            </transition-group>
            <div class="advOpation"
                 @click="toggleAdv">
              <span>高级</span>
              <Icon :type="advOption
                    ? 'android-arrow-dropup-circle'
                    : 'android-arrow-dropdown-circle'"
                    size="24"
                    color="#2097f3"></Icon>
            </div>
          </Form>
        </div>
        <div slot="footer">
          <Button type="primary"
                  size="large"
                  :loading="modal_loading"
                  @click="savevote">保存</Button>
        </div>
      </Modal>
      <!--删除提示框-->
      <Modal :mask-closable="false"
             v-model.trim="modal2"
             width="360">
        <p slot="header"
           style="color: #f60; text-align: center">
          <Icon type="information-circled"></Icon>
          <span>确认删除</span>
        </p>
        <div style="text-align: center">
          <p>删除后投票将无法恢复</p>
        </div>
        <div slot="footer">
          <Button type="primary"
                  size="large"
                  :loading="modal_loading"
                  @click="del">删除</Button>
        </div>
      </Modal>
      <!-- 导入评分提示框 -->
      <Modal 
        :mask-closable="false" 
        v-model="scoreModal" 
        width="600" 
        :title="importText"
        class="scoreModalBox"
        >
        <div>
          <Form
            class="step-form"
            ref="step"
            :model="step"
            :label-width="75"
          >
          <FormItem label="所属议题：">
            <Select v-model.trim="scoreTopicId">
              <Option v-for="item in selectTopics" :value="item.value" :key="item.value">{{ item.label }}
              </Option>
            </Select>
          </FormItem>
          <FormItem label="选择文件：">
            <upload-files
              ref="upload"
              :formatArr="[]"
              :accept="'image/*'"
              :multiple="false"
              @beforeUpload="beforeUpload"
              :boxHeight="145"
              :fileWidth="300"
              :fileHeight="78"
              @onRemove="removeFile"
              :formatData="formatData"
              :editData="editData"
              :isInitDefaultList="false"
            ></upload-files>
          </FormItem>
          </Form>
        </div>
        <div slot="footer">
          <div class="templateBox" @click="downloadTemplate">
            <Icon type="android-download"></Icon>
            下载模板
          </div>
          <Button type="text"  @click="scoreModal=false">取消
          </Button>
          <Button type="primary" @click="scoreSubmit">确认
          </Button>
        </div>
      </Modal>

    </div>
  </div>
</template>

<script>
// 议题选择验证
const validateMeetingTopicId = (rule, value, callback) => {
  if (value == null || value == "") {
    callback(new Error("请选择议题"));
  } else {
    callback();
  }
};
import UploadFiles from "@/components/upload-files/upload-files";
export default {
  components: {
    UploadFiles,
  },
  props: ["stepNum"],
  data () {
    return {
      isImportVote: false,      // 是否导入投票
      editData:{
        src:"",
      },
      step:{
        meetingID: "",
        scoreTopicId: "",

      },
      formatData:{
        accept: ".xlsx",
        format: "xlsx"
      },
      scoreTopicId:"",      // 导入投票议题id
      scoreModal:false,     // 导入投票/评分弹框
      importText:"导入评分",
      // 是否是标准版的
      isStandard: this.$misc.isStandard,
      voteSearch: "",
      modal1: false,
      modal2: false,
      modal_loading: false,
      meetingVoteIds: new Array(),
      voteFromTitle: "添加投票",
      data: new Array(),
      advOption: false, //高级选项显示隐藏
      tableColumns: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "投票名称",
          key: "title",
        },
        {
          title: "类型",
          key: "type",
        },
        {
          title: "操作",
          key: "action",
          width: 120,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改投票",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.vote.pkid = params.row.pkid;
                        this.editvote();
                      },
                    },
                  }),
                ]
              ),
              /*h('Tooltip', {
                                props: {
                                    content: "删除投票",
                                    placement: 'top'
                                }
                            }, [
                                h('Button', {
                                    props: {
                                        type: 'error',
                                        icon:'trash-a',
                                        size: 'small',
                                        shape:'circle'
                                    },
                                    style: {
                                        margin: '0 2px'
                                    },
                                    on: {
                                        click: () => {

                                            this.meetingVoteIds.push(params.row.pkid.toString());
                                            this.modal2 = true
                                        }
                                    }
                                }),
                            ])*/
            ]);
          },
        },
      ],
      meetingId: "",
      selectTopics: new Array(),// 议题集合数据
      vote: {
        pkid: "",
        topicId: 0,// 议题id
        vTitle: "",
        type: "",
        vItemType: 1,
        isMultiple: 0,
        isAnonymous: 0,
        timing: 0,
        sort: 99,
        meetingId: this.meetingId,
        defaultItemName: "",
        voteItems: [],
        ext1: 0, // 每人可投票数
        ext2: 0, // 打分投票分值 0代表0-10分，1代表0-100分
        ext3: 0, // 求分模式 0代表正常模式，1去掉高低分求平均值
        excludeUserIds: [], // 排除人员
      },
      // 当前选中的会议议题的人员
      topicDataCrew: [],
      voteRules: {
        vTitle: [
          { required: true, message: "请输入投票名称", trigger: "blur" },
          { type: "string", max: 50, message: "最多50字", trigger: "blur" },
          { trigger: "blur", validator: this.$misc.validateInput },
        ],
        topicId: [
          {required: true, trigger: "change", validator: validateMeetingTopicId},
        ],
      },
      voteNameRule: {
        validator: (rule, value, callback) => {
          if (value === "") {
            callback(new Error("投票选项不能为空"));
          } else {
            let ident = 0;
            this.vote.voteItems.map((item, index) => {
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
      sort: 0,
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
    // 下载模板
    downloadTemplate(){
      // 评分接口路径
      let voteUrl = "/vote/scoringVoteTemplate";
      let voteText = "投票评分模板";
      // 投票接口路径
      if (this.isImportVote) {
        voteUrl = "/vote/customVoteTemplate";
        voteText = "投票模板";
      }
      this.$Message.info('下载' + voteText);
      let url = ajaxUrl + voteUrl;
      this.$app.postFiles(url, {}, voteText + '.xlsx');
    },
    // 点击导入投票
    importVote(){
      this.scoreTopicId = this.selectTopics[0].value;
      this.isImportVote = true;
      this.uploadPFile = null;
      this.scoreModal = true;
      this.importText = "导入自定义投票";
      this.$refs.upload.clearFiles();
    },
    removeFile(){
      this.uploadPFile = null;
    },
    beforeUpload(file) {
      this.uploadPFile = file;
    },
    // 点击导入评分按钮
    importScore(){
      this.isImportVote = false;
      this.scoreTopicId = this.selectTopics[0].value;
      this.uploadPFile = null;
      this.scoreModal = true;
      this.importText = "导入评分";
      this.$refs.upload.clearFiles();
    },
    // 导入评分
    scoreSubmit(){
      if (!this.uploadPFile) {
        this.$Message.error("请上传文件！");
        return
      }
      let formData = new FormData();
      formData.append('file', this.uploadPFile);
      formData.append('topicId', this.scoreTopicId);
      // 导入类型
      formData.append('itemType', this.isImportVote? 2: 3);
      this.scoreModal = false;
      this.$store.commit("changeShowLoading", {
        status: true,
        text: "正在导入，请等待"
      });
      this.$app
        .post("/vote/importExcel", formData)
        .then((res) => {
          if (res.data.code == 0) {
            this.mockTableData();
          } else{
            this.$Message.error(res.data.msg);
          }
          this.$store.commit("changeShowLoading", { status: false, text: "" });
        });
    },
    //获取当前会议下所有人员
    getTopicDataCrew() {
      if (!this.vote.topicId) {
        return
      }
      this.$app
        .post("/meetingTopicUser/list", { topicIds: [this.vote.topicId] })
        .then(res => {
          if (res.data.code == 0) {
            if (res.data.data) {
              this.topicDataCrew = res.data.data;
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    /**切换议题**/
    switchTopicAndDatum(topicId) {
      // 给议题赋值
      this.vote.topicId = topicId;
      this.getTopicDataCrew();
      this.vote.excludeUserIds = [];
    },
    /**得到议题信息*/
    getTopicList() {
      this.$app.post("/meeting-appoint/topic-list", {meetingId: this.meetingId,}).then(res => {
          if (res.data.code == 0) {
            var selectTopicsTemp = new Array();
            for (let i of res.data.data) {
              var selectTopic = {
                value: i.pkid,
                label: i.title
              };
              selectTopicsTemp.push(selectTopic);
            }
            this.selectTopics = selectTopicsTemp;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // changeOp(list,index){
    //     this.vote.voteItems.forEach(item =>{
    //         this.$set(item,"isDefault",false);
    //     });
    //     this.vote.voteItems[index].isDefault = list;
    // },
    cancelModal () {
      // this.topicDataCrew =topicDataCrew [];
      this.$refs["vote"].resetFields();
      this.modal1 = false;
    },
    handleSubmit (num) {
      //跳转到指定位置
      let stepTemp = this.$store.state.app.wizardStepNumTemp;
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    mockTableData () {
      this.$app
        .post("/navigation/vote/list", {
          meetingId: this.meetingId,
          title: this.voteSearch,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.data = res.data.data;
            //console.log(this.data,"-------------");
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //删除提示
    del () {
      if (this.meetingVoteIds == null || this.meetingVoteIds.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return;
      }

      this.modal_loading = true;

      this.$app
        .post("/navigation/vote/del", { meetingVoteIds: this.meetingVoteIds })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;

          if (res.data.code == 0) {
            //重新加载列表
            this.mockTableData();
            this.$Message.success("删除成功");
            this.meetingVoteIds = new Array();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //删除取消
    cancel () {
      //this.$Message.info('取消操作');
    },
    //添加
    addvote () {
      this.voteFromTitle = "添加投票";
      this.modal1 = true;

      //获取排序最大值
      this.$misc.getMaxSort(
        this,
        "/vote/findVoteMaxSort",
        { meetingId: this.meetingId },
        (res) => {
          this.vote = {
            pkid: "",
            topicId: this.selectTopics[0].value,
            vTitle: "",
            type: "",
            vItemType: 1,
            doneType: 1,
            isMultiple: 0,
            isAnonymous: 0,
            sort: res,
            timing: 0,
            AMethod: 2,
            defaultItem: "",
            defaultItemName: "",
            meetingId: this.meetingId,
            voteItems: [],
            ext1: 0, // 每人可投票数
            ext2: 0, // 打分投票分值 0代表0-10分，1代表0-100分
            ext3: 0, // 求分模式 0代表正常模式，1去掉高低分求平均值
          };
          this.getTopicDataCrew();
        }
      );
    },
    //添加
    editvote () {
      this.voteFromTitle = "编辑投票";

      this.$app
        .post("/navigation/vote/info", { voteId: this.vote.pkid })
        .then((res) => {
          if (res.data.code == 0) {
            this.vote = res.data.data;
            this.vote.isAnonymous = res.data.data.isAnonymous?1:0;
            // 倒计时自定义验证
            for (var i = 0; i < this.timingOptions.length; i++) {
              if (this.timingOptions[i].value == res.data.data.timing) {
                this.timing = res.data.data.timing;
              }
            }
            this.sort = res.data.data.voteItems.length;
            this.modal1 = true;
            // 判断选项模式不是单选模式
            if (this.vote.isMultiple !== 0) {
              // 则打开高级选项的内容模态框
              this.advOption = true;
            }
            // 投票模式为支持反对时清空数据展示
            if (this.vote.vItemType == "1") {
              this.vote.voteItems = [];
            } else{
              for (var i = 0; i < res.data.data.voteItems.length; i++) {
                if (res.data.data.voteItems[i].isDefault == true) {
                  this.vote.defaultItemName = res.data.data.voteItems[i].itemName;
                }
              }
            }
            this.getTopicDataCrew();
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //提交
    savevote () {
      let newVoteItems = this.vote.voteItems.filter(function (item) {
        return item.isDelete == 0;
      });
      if (newVoteItems.length == 0 && (this.vote.vItemType == 2 || this.vote.vItemType == 3)) {
        this.$Message.error("请填写投票选项");
        this.vote.voteItems = newVoteItems;
        return false;
      }
      this.$refs["vote"].validate((valid) => {
        if (valid) {
          this.modal_loading = true;
          //console.log(this.meetingId,"-----------------'");
          if (!this.vote.timing && this.vote.timing !== 0) {
            this.vote.timing = 0
          }
          this.$app.post("/navigation/vote/save", this.vote).then((res) => {
            this.sort = 0;

            this.modal_loading = false;
            this.modal1 = false;

            if (res.data.code == 0) {
              //重新加载列表
              this.mockTableData();

              this.$Message.success("保存成功");
              this.meetingVoteIds = new Array();
            } else {
              this.$Message.error(res.data.msg);
            }
          });
        }
      });
    },
    //排序
    changeList (e) {
      alert(e.value[e.to].title + "从" + e.from + "到" + e.to);
    },

    changeChose (data) {
      this.meetingVoteIds = [];

      for (let i of data) {
        this.meetingVoteIds.push(i.pkid);
      }
    },
    //投票项添加
    handleAdd () {
      var index = 1;

      //是否有默认投票
      var isDefault = false;

      this.vote.voteItems.forEach((item) => {
        if (item.isDelete == 0) {
          var tempIndex = index++;

          item.index = tempIndex;
          isDefault = isDefault;
        }
      });

      this.vote.voteItems.push({
        itemName: "",
        index: index,
        isDelete: 0,
        sort: index,
        pkid: null,
        isDefault: isDefault,
      });
      // 判断是多选模式下
      if (this.vote.isMultiple === 1) {
        // 是则添加选项时设置每人可投票数据值
        this.vote.ext1 = index;
      } else {
        // 否则设置为默认值
        this.vote.ext1 = 0;
      }
    },
    //投票项删除
    handleRemove (index) {
      // 判断是多选模式下
      if (this.vote.isMultiple === 1) {
        // 是则添加选项时设置每人可投票数据值
        this.vote.ext1 = index--;
      } else {
        // 否则设置为默认值
        this.vote.ext1 = 0;
      }
      this.vote.voteItems[index].isDelete = 1;

      //重置索引
      index = 1;

      //是否有默认投票
      var isDefault = false;

      this.vote.voteItems.forEach((item) => {
        if (item.isDelete == 0) {
          var tempIndex = index++;

          item.index = tempIndex;
          item.sort = tempIndex;

          isDefault = isDefault ? isDefault : item.isDefault;
        }
      });

      //如果没有默认投票则去第一个未删除的为默认投票
      if (!isDefault && this.vote.voteItems.length > 0) {
        for (let i = 0, len = this.vote.voteItems.length; i < len; i++) {
          if (this.vote.voteItems[i].isDelete == 0) {
            this.vote.voteItems[i].isDefault = true;
            break;
          }
        }
        //this.vote.voteItems.splice(index-1);
      }
    },
    // 选项模式触发事件
    radioCheck (item) {
      // 判断是多选模式下
      if (item === 1) {
        // 是则添加选项时设置每人可投票数据值
        this.vote.ext1 = this.vote.voteItems.length;
      } else {
        // 否则设置为默认值
        this.vote.ext1 = 0;
      }
    },
    //展开折叠高级选项
    toggleAdv () {
      this.advOption = !this.advOption;
    },
    // 设置投票计时
    setTiming () {
      if (this.timing != undefined && this.timing != 0) {
        this.vote.timing = this.timing;
      } else {
        this.vote.timing = 0;
      }
    },
  },
  mounted () {
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.meetingId = this.$route.query.meetingId;
    }
    this.mockTableData();
    // 查询会议下议题信息
    this.getTopicList();
  },
};
</script>
<style lang="less" >

.scoreModalBox{
  .templateBox{
    color: #2d8cf0;
    position: absolute;
    bottom: 19px;
    cursor: pointer;
  }
}

.voteEditMod {
  .advOpation {
    text-align: right;
    cursor: pointer;
    margin-right: 15px;
    span {
      color: #2097f3;
      font-size: 16px;
      vertical-align: middle;
    }
    i {
      vertical-align: middle;
    }
  }
  .voteEditModDiv {
    max-height: 590px;
    // overflow-y: auto;
  }
}
</style>
<style scoped>
.ivu-radio-wrapper {
  width: 80px;
}
</style>
