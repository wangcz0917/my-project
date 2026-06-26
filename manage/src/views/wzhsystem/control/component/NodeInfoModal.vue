<template>
  <div>
    <!--终端信息弹框-->
    <Modal
      :mask-closable="false"
      v-model.trim="nodeInfoModal"
      id="nodeInfoModal"
      width="645"
      cancel-text="关闭"
      class-name="vertical-center-modal"
      @on-cancel="closeNodeInfo"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>{{ nodeInfoModalTitle }}</span>
      </p>
      <!-- <Tabs type="card" v-model="currentTab">
        <TabPane :label="tabpaneval.tab1" name="name1">

        </TabPane>
        <TabPane
          :label="tabpaneval.tab2"
          class="chekboxlayout"
          name="name2"
          :style="{ display: currentTab === 'name2' ? 'block' : 'none' }"
          :disabled="selectDisabled"
        >
        </TabPane>
      </Tabs> -->
      <div v-if="!isRoomNode || isRoomEditNode">
        <Form
          :model="nodeInfo"
          :label-width="100"
          :rules="nodeInfoValidate"
          ref="nodeInfo-form"
          class="mytest"
        >
          <FormItem label="终端类型：" prop="nodeType">
            <Select
              v-model.trim="nodeInfo.nodeType"
              placeholder="请选择终端类型"
              @on-change="checkNodeType"
            >
              <Option
                v-for="(item, index) in nodeTypeList"
                :value="item.id"
                :key="index"
                >{{ item.name }}</Option
              >
            </Select>
          </FormItem>
          <FormItem label="终端编号：" prop="nodeNo" v-show="nodeInfo.nodeType!=20">
            <Input
              v-model.trim="nodeInfo.nodeNo"
              placeholder="请输入终端编号"
            ></Input>
          </FormItem>
          <FormItem
            label="频道："
            prop="channel"
            v-show="isShowInkScreenContent && isRoomNode"
          >
            <Input
              v-model.trim="nodeInfo.channel"
              placeholder="请输入墨水屏的频道"
            ></Input>
          </FormItem>
          <!-- <FormItem
            label="终端名称："
            prop="relName"
            v-show="nodeInfo.nodeType==2"
          >
            <Input
              v-model.trim="nodeInfo.relName"
              placeholder="请输入终端名称"
            ></Input>
          </FormItem> -->
          <FormItem
            :label="isShowInkScreenContent ? '墨水屏ID：' : '升降编号：'"
            prop="eqNo"
            v-show="nodeInfo.nodeType!=20"
          >
            <Input
              v-model.trim="nodeInfo.eqNo"
              :placeholder="
                isShowInkScreenContent ? '请输入墨水屏ID' : '请输入升降编号'
              "
            ></Input>
          </FormItem>
          <FormItem label="终端IP：" v-show="nodeInfo.nodeType!=13" prop="nodeIp">
            <Input
              v-model.trim="nodeInfo.nodeIp"
              placeholder="请输入终端IP"
              @on-blur="setLiveId()"
            ></Input>
          </FormItem>
          <FormItem
            label="端口："
            prop="nodePort"
            v-show="isShowInkScreenContent && isRoomNode || isTableCard"
          >
            <Input
              v-model.trim="nodeInfo.nodePort"
              placeholder="请输入端口"
            ></Input>
          </FormItem>
          <FormItem
            label="MAC地址："
            prop="mac"
            v-show="
              !nodeInfo.nodeType ||
              showMacList.indexOf(nodeInfo.nodeType) > -1
            "
          >
            <Input
              v-model.trim="nodeInfo.mac"
              placeholder="请输入MAC地址"
            ></Input>
          </FormItem>

          <FormItem label="终端状态：" prop="nodeStatus">
            <RadioGroup v-model.trim="nodeInfo.nodeStatus">
              <Radio :label="1">正常</Radio>
              <Radio :label="2">使用中</Radio>
              <Radio :label="3">故障</Radio>
              <Radio :label="4">禁用</Radio>
            </RadioGroup>
          </FormItem>
          <FormItem
            label="操作系统："
            prop="systemType"
            v-show="
              !nodeInfo.nodeType ||
              showMacList.indexOf(nodeInfo.nodeType) > -1
            "
          >
            <Select
              v-model.trim="nodeInfo.systemType"
              placeholder="请选择操作系统"
              style="width:150px"
            >
              <Option
                v-for="(item, index) in nodeSystemList"
                :value="item.value"
                :key="index"
                >{{ item.name }}</Option
              >
            </Select>
          </FormItem>
          <!-- 大屏显示矩阵选项 -->
          <div class="extraProp" v-if="showBigScreenExtraProp">
            <FormItem label="是否矩阵：" prop="isMatrix">
              <i-switch v-model.trim="nodeInfo.isMatrix" :true-value="true" :false-value="false">
                <span slot="open">是</span>
                <span slot="close">否</span>
              </i-switch>
            </FormItem>
            <FormItem label="VGA输入口：" prop="vgaPort1" v-show="nodeInfo.isMatrix">
              <InputNumber v-model.trim="nodeInfo.nodeDetailInfo.vgaPort1"></InputNumber>
            </FormItem>
            <FormItem label="VGA输出口：" prop="vgaPort2" v-show="nodeInfo.isMatrix">
              <InputNumber v-model.trim="nodeInfo.nodeDetailInfo.vgaPort2"></InputNumber>
            </FormItem>
          </div>

          <div class="extraProp" v-if="showExtraProp">
            <FormItem label="同屏模式：" prop="signalType">
              <CheckboxGroup
                v-model.trim="nodeInfo.signalType"
                @on-change="setLiveId"
              >
                <Checkbox :label="1">流媒体</Checkbox>
                <Checkbox :label="2" v-if="showExtraProp && nodeInfo.nodeType != 3">矩阵</Checkbox>
              </CheckboxGroup>
            </FormItem>
            <FormItem
              label="流媒体别名："
              prop="live"
              v-show="nodeInfo.signalType.includes(1) == true"
            >
              <Input
                v-model.trim="nodeInfo.nodeDetailInfo.live"
                placeholder="请输入流媒体别名（live+ip尾号）"
              ></Input>
            </FormItem>

            <FormItem label="麦秆编号：" prop="mikeNo" v-if="showExtraProp && nodeInfo.nodeType != 3">
              <Input
                v-model.trim="nodeInfo.mikeNo"
                placeholder="请输入麦秆编号"
              ></Input>
            </FormItem>
            <FormItem
              label="VGA输入口："
              prop="VgaPort1"
              v-if="nodeInfo.signalType.includes(2) == true"
            >
              <InputNumber v-model.trim="nodeInfo.nodeDetailInfo.vgaPort1"></InputNumber>
            </FormItem>
            <FormItem
              label="VGA输出口："
              prop="VgaPort2"
              v-if="nodeInfo.signalType.includes(2) == true"
            >
              <InputNumber v-model.trim="nodeInfo.nodeDetailInfo.vgaPort2"></InputNumber>
            </FormItem>
          </div>
          <FormItem label="排序号：" prop="sort" v-show="isRoomNode">
            <InputNumber
              v-model.trim="nodeInfo.sort"
              :max="999"
              :min="0"
            ></InputNumber>
          </FormItem>
          <FormItem label="终端图标：" prop="layoutNodeStyle" v-if="isRoomNode">
            <RadioGroup v-model="nodeInfo.layoutNodeStyle">
              <Radio label="0" class="vertical-center" v-show="isShowNoIcon">
                <div>不使用图标</div>
              </Radio>
              <Radio
                v-for="(item, index) in nodeIconList"
                :key="index"
                :label="item.style"
                class="vertical-center"
              >
                <div :class="item.style"></div>
              </Radio>
            </RadioGroup>
          </FormItem>
          <FormItem
            label="座位图标："
            prop="layoutChairStyle"
            v-show="this.showCharList.indexOf(nodeInfo.nodeType) != -1"
            v-if="isRoomNode"
          >
            <RadioGroup v-model.trim="nodeInfo.layoutChairStyle">
              <!--<Radio label="0"  class="vertical-center">
                <div>不使用图标</div>
              </Radio>-->
              <Radio
                v-for="(item, index) in chairIconList"
                :key="index"
                :label="item.style"
                class="vertical-center"
              >
                <div :class="item.style"></div>
              </Radio>
            </RadioGroup>
          </FormItem>
          <FormItem
            label="关联前屏："
            prop="frontTemplateInfo.tempName"
            v-show="isShowTemplate"
            v-if="isRoomNode"
          >
            <Input
              v-model.trim="nodeInfo.frontTemplateInfo.tempName"
              placeholder="请输入关联前屏"
              icon="close-circled"
              @on-click="clickEmptyScreenTemplate()"
              @on-focus="screenTemplateClick()"
            ></Input>
          </FormItem>
          <FormItem
            label="关联终端："
            prop="relevanceRoomNodeInfo.nodeNo"
            v-show="isShowAssociationEnd"
            v-if="isRoomNode"
          >
            <Input
              v-model.trim="nodeInfo.relevanceRoomNodeInfo.nodeNo"
              placeholder="请输入关联终端"
              icon="close-circled"
              @on-click="clickEmptyData()"
              @on-focus="associationEndClick()"
            ></Input>
          </FormItem>
        </Form>
      </div>
      <div v-if="isRoomNode && !isRoomEditNode">
        <div style="display: flex;justify-content: flex-end;">
          <Input
            v-model.trim="termSearch"
            placeholder="终端编号或MAC地址"
            style="width: 200px;margin-right: 15px;"
            @on-change="searchList()"
            clearable
          />

          <Select
            v-model.trim="nodeTypes"
            style="width: 200px;"
            @on-change="searchList"
            placeholder="请选择终端类型"
            clearable
          >
            <Option v-for="item in nodeTypeList" :key="item.id" :value="item.id">{{ item.name }}</Option>
          </Select>
        </div>

        <Table
          class="chekboxlayoutTable"
          id="controlTableNode"
          :columns="nodeColumns"
          @on-selection-change="printItem"
          :data="chooseshowData"
          style="margin-top: 10px"
        ></Table>

        <Page
          style="margin-top: 10px;text-align: right;"
          :total="choosehaveDatanum"
          :page-size="chooseshownum"
          @on-change="pagechange"
          :current.sync="pagenum"
        />
      </div>
      <div slot="footer">
        <Button type="text" @click="closeNodeInfo">关闭</Button>
        <Button type="primary" :loading="saveStatus" @click="addOrUpdateNode"
          >保存</Button
        >
      </div>
    </Modal>
    <!-- 被关联的终端列表 -->
    <Modal
      :mask-closable="false"
      v-model.trim="relevanceNodeListModal"
      width="800"
      @on-cancel="closeRelevanceData()"
      id="relevanceNodeModal"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-circled"></Icon>
        <span>被关联的终端列表</span>
      </p>
      <Table
        stripe
        border
        :columns="relevanceTableColumns"
        :data="relevanceNodeListData"
        :loading="relevanceLoading"
        @on-row-click="clickRelevanceData"
        height="521"
      ></Table>
      <div style="margin: 10px 10px 0; overflow: hidden">
        <div style="float: right">
          <Page
            :total="relevanceDataTotal"
            :current="relevanceCurrentPage"
            :pageSize="relevancePageSize"
            @on-change="relevanceChangePage"
          ></Page>
        </div>
      </div>
      <div slot="footer">
        <Button type="text" @click="closeRelevanceData()">关闭</Button>
      </div>
    </Modal>
    <!-- 被关联的前屏模板列表 -->
    <Modal
      :mask-closable="false"
      v-model.trim="screenTemplateModal"
      width="800"
      @on-cancel="closeScreenTemplateData()"
      id="templateScreenModal"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-circled"></Icon>
        <span>被关联的前屏模板列表</span>
      </p>
      <Table
        stripe
        border
        :columns="screenTemplateTableColumns"
        :data="screenTemplateListData"
        :loading="screenTemplateLoading"
        @on-row-click="clickScreenTemplateData"
        height="521"
      ></Table>
      <div style="margin: 10px 10px 0; overflow: hidden">
        <div style="float: right">
          <Page
            :total="screenTemplateDataTotal"
            :current="screenTemplateCurrentPage"
            :pageSize="screenTemplatePageSize"
            @on-change="screenTemplateChangePage"
          ></Page>
        </div>
      </div>
      <div slot="footer">
        <Button type="text" @click="closeScreenTemplateData()">关闭</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  name: 'CodeNodeInfoModal',
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data() {
    return {
      // 筛选的终端类型
      nodeTypes:"",
      nodeInfoModal:false,
      // 终端保存按钮状态
      saveStatus: false,
      // 操作系统
      nodeSystemList:[],
      // 终端信息弹框标题
      nodeInfoModalTitle: "终端信息",
      // 展示表格/表单
      currentTab: "name1",
      tabpaneval: {
        tab1: "添加终端",
        tab2: "选择终端",
      },
      // 是否可以点击选择已有按钮
      selectDisabled: false,
      // 显示流媒体的终端类型
      showSingleTypeList: [1,3],
      showMacList: [1, 2, 3, 4, 13, 19],
      // 显示椅子的终端类型
      showCharList: [1, 3, 13],
      //是否显示墨水屏的内容
      isShowInkScreenContent: false,
      //是否显示桌牌的内容
      isTableCard: false,
      // 是否显示大屏额外属性
      showBigScreenExtraProp: false,
      // 是否显示升降机额外属性
      showExtraProp: false,
      //是否显示前屏模板选择项
      isShowTemplate: false,
      //是否显示关联终端的选项
      isShowAssociationEnd: false,
      //是否显示无图标
      isShowNoIcon: false,
      //搜索终端名
      termSearch: "",
      // 终端信息
      nodeInfo: {
        nodeId: 0,
        nodeNo: "",
        eqNo: "",
        nodeIp: "",
        mac: "",
        nodeStatus: 1,
        nodeType: "",
        sort: 999,
        nodeDetailInfo:{
          live:"",
          vgaPort1:0,
          vgaPort2:0,
          signalType:[],
        },
        signalType:[],
        layoutNodeStyle: 'layoutNode',
        layoutChairStyle: "layoutChair",
        channel: "", //墨水屏的频道
        showIcon: "false", //是否显示图标
        nodePort: "",
        // 大屏是否开启矩阵选项
        isMatrix: false,
        // 大屏终端名称
        relName:"",
        // 被关联的终端id
        relevanceRoomNodeId:"",
        // 被关联的前屏模板id
        frontTemplateId:"",
        //被关联的终端数据
        relevanceRoomNodeInfo: {
          pkid: "",
          eqNo: "",
          channel: "",
          nodePort: "",
          mac: "",
          nodeIp: "",
          nodeNo: "",
          nodeRelID: "",
          nodeStatus: "",
          nodeType: "",
          nodeTypeStr: "",
          permitStatus: "",
        },
        //被关联的前屏模板数据
        frontTemplateInfo: {
          pkid: "",
          tempName: "",
        },

        //麦秆编号
        mikeNo: "",
        // 操作系统
        systemType:"",
      },
      //被关联的终端列表模态框是否显示
      relevanceNodeListModal: false,
      //被关联的终端列表数据
      relevanceNodeListData: [],
      //被关联的终端列表的loading
      relevanceLoading: false,
      //分页数据
      relevanceDataTotal: 0,
      relevanceCurrentPage: 1,
      relevancePageSize: 12,
      //被关联的终端列表字段
      relevanceTableColumns: [
        {
          title: "终端编号",
          key: "nodeNo",
          align: "center",
          ellipsis: true,
        },
        {
          title: "升降编号/墨水屏ID",
          key: "eqNo",
          align: "center",
          ellipsis: true,
          width: 160,
        },
        {
          title: "频道",
          key: "channel",
          align: "center",
          ellipsis: true,
        },
        {
          title: "IP",
          key: "nodeIp",
          align: "center",
          ellipsis: true,
          width: 160,
        },
        {
          title: "端口",
          key: "nodePort",
          align: "center",
          ellipsis: true,
        },
        {
          title: "终端类型",
          key: "nodeTypeName",
          align: "center",
          ellipsis: true,
        },
      ],
      //被关联的前屏模板列表模态框是否显示
      screenTemplateModal: false,
      //被关联的前屏模板列表数据
      screenTemplateListData: [],
      //被关联的前屏模板列表的loading
      screenTemplateLoading: false,
      //前屏模板分页数据
      screenTemplateDataTotal: 0,
      screenTemplateCurrentPage: 1,
      screenTemplatePageSize: 12,
      //被关联的前屏模板列表字段
      screenTemplateTableColumns: [
        {
          title: "模板名称",
          key: "tempName",
        },
        {
          title: "预览图",
          key: "previewImg",
          width: 80,
          render: (h, params) => {
            let imgSrc = params.row.uploadUrl + params.row.previewImg + "?" + (Math.random() * 10).toFixed(4);
            return h("img", {
              attrs: { src: imgSrc },
              style: {
                width: "30px",
                height: "30px",
                cursor: "pointer",
                marginTop: "6px",
              },
              on: {
                click: () => {
                  this.visible = true;
                  this.previewImg = imgSrc;
                },
                error: (e) => {
                  e.target.src = require("../../../../images/errorImg1.png");
                },
              },
            });
          },
        },
        {
          title: "展现元素",
          key: "showElementColll",
          render: (h, params) => {
            const row = params.row;
            let text = this.showElementColll(row.showElementColll);
            return h("span", text);
          },
        },

        {
          title: "布局类型",
          key: "tempType",
          width: 140,
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.tempType) {
              case 1:
                text = "前屏布局";
                break;
              case 2:
                text = "后屏布局";
                break;
              case 3:
                text = "大屏布局";
                break;
              case 4:
                text = "墨水屏布局";
                break;
              case 13:
                text = "WiFi墨水屏布局";
                break;
              default:
                text = "前屏布局";
                break;
            }
            return h("span", text);
          },
        },
        {
          title: "是否默认",
          key: "isDefault",
          width: 110,
          render: (h, params) => {
            const row = params.row;
            const color = row.isDefault == 1 ? "#2db7f5" : "#d15b47";
            const text = row.isDefault == 1 ? "是" : "否";

            return h(
              "Tag",
              {
                props: {
                  type: "dot",
                  color: color,
                },
                style: {
                  cursor: "default",
                },
              },
              text
            );
          },
        },
      ],

      choosehaveDatanum: 0,
      chooseshownum: 8,
      pagenum: 1,
      chooseshowData: [
        {
          pkid: 1,
          nodeNo: 1,
          mac: "",
        },
      ],
      choosehave: [], //选择已有终端的数组
      endSelectData: [],
      nodeColumns: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.chooseshowData.forEach((item, index) => {
                      if (item._disabled != true) {
                        item._checked = value;
                        if (value) {
                          this.endSelectData.push(item);
                        }
                      }
                  });

                  this.chooseshowData.forEach((item) => {
                    //如果是禁用无法选择

                    if (item._disabled != true) {
                      item._checked = value;
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h(
              "Tooltip",
              {
                props: {
                  transfer: true,
                  content: (params.row.nodeType==20?"手机端无需添加到会议室中":"该终端已经被放置"),
                  placement: "right",
                  disabled: !params.row._disabled,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row._disabled,
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      this.chooseshowData[params.row._index]._checked =
                        params.row._checked;

                      if (value) {
                        this.endSelectData.push(params.row);
                      } else {
                        this.endSelectData.forEach((it, index) => {
                          if (it.pkid == params.row.pkid) {
                            this.endSelectData.splice(index, 1);
                          }
                        });
                      }
                      let flag = true; //默认全部选中
                      //判断全选
                      this.chooseshowData.forEach((item) => {
                        if (!item._checked && !item._disabled) {
                          flag = false;
                        }
                      });
                      this.allCellSec = flag;
                    },
                  },
                }),
              ]
            );
          },
        },
        {
          title: "终端编号",
          key: "nodeNo",
          align: "center",
          width: 130,
        },
        {
          title: "终端类型",
          key: "nodeTypeName",
          align: "center",
          width: 85
        },
        {
          title: "终端IP",
          key: "nodeIp",
          align: "center",
          width: 120,
        },
        {
          title: "MAC地址",
          key: "mac",
          align: "center",
          width: 215,
        },
      ],
      // 终端信息表单验证
      nodeInfoValidate: {
        systemType: [
          {
            required: true,
            trigger: "change",
            type: "number",
            message: '请选择操作系统',
          },
        ],
        nodeNo: [
          {
            required: true,
            trigger: "blur",
            validator: this.validateNodeNo,
          },
        ],
        channel: [
          {
            required: true,
            trigger: "change",
            validator: this.validateChannel,
          },
        ],
        signalType: [
          { required: true, type: 'array', min: 1, message: '请选中指定的一项内容', trigger: 'change' },
        ],
        mac: [
          {
            required: true,
            trigger: "change",
            validator: this.validateNodeMac,
          },
        ],
        nodeIp: [
          {
            required: true,
            trigger: "blur",
            validator: this.validateNodeIp,
          },
        ],
        nodePort: [
          {
            required: false,
            trigger: "blur",
            validator: this.validateNodePort,
          },
        ],
        nodeType: [
          {
            required: true,
            type: "number",
            message: "请选择终端类型",
            trigger: "change",
          },
        ],
        eqNo:[
          {
            trigger: "blur",
            validator: this.validateEqNo,
          }
        ],
        layoutNodeStyle: [
          {
            required: true,
            validator: this.validateNodeLayoutID,
            trigger: "change",
          },
        ],
        layoutChairStyle: [
          {
            required: true,
            validator: this.validateChair,
          },
        ],
        Live: [
          {
            required: true,
            trigger: "blur",
            validator: this.validateLive,
          },
        ],
      },
    };
  },
  props:{
    // 弹框开关
    internalNodeInfoModal:{
      type: Boolean,
      default: false
    },
    // 椅子图标集合
    chairIconList:{
      type:Array,
      default:()=>[]
    },
    // 终端图标集合
    nodeIconList:{
      type:Array,
      default:()=>[]
    },
    // 是否在会议室终端进入
    isRoomNode:{
      type:Boolean,
      default:true
    },
    // 是否在会议室终端进入并修改终端信息
    isRoomEditNode:{
      type:Boolean,
      default:true
    },
    // 终端类型
    nodeTypeList:{
      type:Array,
      default:()=>[]
    }
  },
  watch: {
    internalNodeInfoModal: {
      immediate: true, // 很重要！！
      deep:true,
      handler(val, oldVal) {
        if (val) {
          this.initModeInfo();
        }
      }
    }

  },
  mounted() {
    // 获取终端操作系统
    this.$app
      .post("/node/systemList?a=" + Math.random(), {})
      .then((response) => {
        if (response.data.code == 0) {
          this.nodeSystemList = response.data.data;
        } else {
        }
      });
  },

  methods: {
    // 打开弹框初始化
    initModeInfo(){
      let $vue = this;
      if (this.isRoomNode && !this.isRoomEditNode) {
        $vue.termSearch = "";
        $vue.getNodes();
        $vue.nodeInfoModal = true;
      } else{
        // 重置终端Form信息
        $vue.$nextTick(() => {
          $vue.$refs["nodeInfo-form"].resetFields();
        })
        //清空关联的墨水屏数据
        if ($vue.nodeInfo.relevanceRoomNodeInfo != undefined) {
          $vue.nodeInfo.relevanceRoomNodeInfo.pkid = "";
          $vue.nodeInfo.relevanceRoomNodeInfo.eqNo = "";
          $vue.nodeInfo.relevanceRoomNodeInfo.nodeNo = "";
          $vue.nodeInfo.relevanceRoomNodeInfo.nodeRelID = "";
        }
        $("#nodeInfoModal .ivu-modal-body").animate(
          { scrollTop: 0 },
          100
        );
        $vue.currentTab = "name1";
        $vue.nodeInfoModalTitle = "添加终端";
        $vue.selectDisabled = false;
        // 大屏默认不开启矩阵
        $vue.nodeInfo.isMatrix = false;
        $vue.nodeInfoModal = true;
        $vue.nodeInfo.nodeId = null;
        $vue.nodeInfo.nodePort = null;
        $vue.saveStatus = false;
        $vue.nodeInfo.layoutNodeStyle = '0';

        $vue.getNodeMaxSort();

        setTimeout(() => {
          let emums = JSON.parse(sessionStorage.getItem('emums'));
          $vue.nodeInfo.systemType = emums.nodeSystemEnum.WINDOWS;
        });

        $vue.isTableCard = false;
        //当选择的是墨水屏时则显示墨水屏的内容
        if ($vue.nodeInfo.nodeType == 9) {
          $vue.isShowInkScreenContent = true;
          $vue.isShowNoIcon = true;
          $vue.isShowAssociationEnd = false;
        } else if ($vue.nodeInfo.nodeType == 1) {
          $vue.nodeInfo.nodeIp = "";
          $vue.nodeInfo.nodeStatus = 1;
          $vue.nodeInfo.layoutChairStyle = "layoutChair";
          $vue.nodeInfo.layoutNodeStyle = $vue.nodeTypeList.filter(item => item.id == $vue.nodeInfo.nodeType).defaultLayoutStyle;
          $vue.isShowAssociationEnd = true;
          $vue.isShowInkScreenContent = false;
          $vue.isShowNoIcon = false;
        } else if ($vue.nodeInfo.nodeType == 3) {
          // 选择平板时显示选择终端关联选项
          $vue.isShowAssociationEnd = true;
          // 隐藏管理前屏选项
          $vue.isShowTemplate = false;
        } else {
          if (
            $vue.nodeInfo.nodeType == 6 ||
            $vue.nodeInfo.nodeType == 7 ||
            $vue.nodeInfo.nodeType == 10 ||
            $vue.nodeInfo.nodeType == 18
          ) {
            $vue.isShowNoIcon = true;
            $vue.isTableCard = true;
          } else {
            $vue.isShowNoIcon = false;
            $vue.nodeInfo.layoutNodeStyle = "layoutNode";
          }
          $vue.showExtraProp = false;
          // 默认不显示大屏额外属性
          $vue.showBigScreenExtraProp = false;
          $vue.isShowInkScreenContent = false;
          $vue.isShowAssociationEnd = false;
        }
      }
    },
    //获取未启用终端信息
    getNodes() {
      let nodeTypes = [];
      if (this.nodeTypes) {
        nodeTypes.push(this.nodeTypes)
      }
      this.$app
        .post("/boardroom/node/list?a=" + Math.random(), {
          pageNo: this.pagenum,
          pageSize: this.chooseshownum,
          search:this.termSearch,
          nodeJoinStatus:0,             // 状态未启用
          roomNo: this.getMeetingRoomNo,
          nodeTypes: nodeTypes,          // 终端查询类型
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.choosehaveDatanum = res.data.data.total;
            this.chooseshowData = res.data.data.records;
            this.chooseshowData.map((list) => {

              if(list.nodeType== 20){
                this.$set(list, "_disabled", true);
              }else{
                this.$set(list, "_disabled", false);
              }
              this.$set(list, "_checked", false);
           

              
            });
            this.currentTab = "name2";
            this.nodeInfoModalTitle = "选择终端";
          } else {
            this.$Message.warning("终端列表数据异常！");
          }
        });
    },
    getNodeMaxSort() {
      //获取排序最大值
      this.$misc.getMaxSort(this, "/node/findNodeMaxSort", { roomNo: this.getMeetingRoomNo }, (res) => {
        this.nodeInfo.sort = res;
      });
    },
    checkNodeType(value) {
      let that = this;
      // 判断值是否无效
      if (value == undefined) {
        // 返回false
        return false
      }

      // 获取终端操作系统类型
      this.defaultSystemList = this.nodeTypeList.filter(item => item.id == value);
      this.nodeInfo.systemType = this.defaultSystemList[0].defaultSystem;

      this.showExtraProp = this.showSingleTypeList.indexOf(this.nodeInfo.nodeType) != -1;
      if (this.showSingleTypeList.indexOf(this.nodeInfo.nodeType) != -1) {
        if (this.nodeInfo.signalType.length === 0) {
          this.nodeInfo.signalType = [1];
        }
        this.setLiveId();
      }
      this.isTableCard = false;
      //当选择的是墨水屏时则显示墨水屏的内容
      if (this.nodeInfo.nodeType == 9) {
        this.isShowInkScreenContent = true;
        this.isShowNoIcon = true;
        this.isShowTemplate = true;
        this.isShowAssociationEnd = false;

      // 当选择的是wifi墨水屏时显示终端关联选项
      } else if (this.nodeInfo.nodeType == 13) {
        this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
        this.isShowAssociationEnd = false;
        this.isShowInkScreenContent = false;
        this.isShowNoIcon = false;
        this.isShowTemplate = true;
        //当选择的时升降机时则显示终端关联选项
      } else if (this.nodeInfo.nodeType == 1) {
        this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;;
        this.isShowAssociationEnd = true;
        this.isShowInkScreenContent = false;
        this.isShowNoIcon = false;
        this.isShowTemplate = true;
      }  else if (this.nodeInfo.nodeType == 3) {
        // 选择平板时显示选择终端关联选项
        this.isShowAssociationEnd = true;
        // 隐藏管理前屏选项
        this.isShowTemplate = false;
      } else {
        if (this.nodeInfo.nodeType == 6 || this.nodeInfo.nodeType == 7 || this.nodeInfo.nodeType == 18) {
          this.isShowNoIcon = true;
          this.isShowTemplate = true;
          this.isTableCard = true;
        } else if (this.nodeInfo.nodeType == 10) {
          this.isShowNoIcon = true;
          this.isTableCard = true;
          this.isShowTemplate = false;
        } else {
          this.isShowNoIcon = false;
          this.isShowTemplate = false;
          this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
        }
        if (this.nodeInfo.nodeType != 3){
          this.showExtraProp = false;
        }
        this.isShowInkScreenContent = false;
        this.isShowAssociationEnd = false;
      }
      // 不是桌牌时清除升降编号校验
      if(this.nodeInfo.nodeType != 6 && this.nodeInfo.eqNo!=''){
          this.$refs['nodeInfo-form'].fields.forEach((e) => {
            if (e.prop == 'eqNo') {
              e.resetField()
            }
          })
        }
      // 判断是否选择的大屏类型
      if (value == 2) {
        // 是则显示大屏额外属性
        this.showBigScreenExtraProp = true;
      } else {
        // 否则关闭额外属性
        this.showBigScreenExtraProp = false;
        // 并初始化默认值
        this.nodeInfo.isMatrix = false;
      }
      // 筛选选中的终端类型，设置不同的图标
      var nodeArr = [
        { id: "1", val: "1", txt: "升降机" },
        { id: "2", val: "2", txt: "大屏" },
        { id: "3", val: "3", txt: "PAD" },
        { id: "4", val: "4", txt: "门牌" },
        { id: "5", val: "5", txt: "电视机" },
        { id: "6", val: "6", txt: "桌牌" },
        { id: "7", val: "", txt: "无" },
        { id: "8", val: "7", txt: "升降麦秆" },
        { id: "9", val: "8", txt: "墨水屏" },
        { id: "10", val: "6", txt: "linux桌牌" },
        { id: "13", val: "8", txt: "WiFi墨水屏" },
        { id: "888", val: "9", txt: "固件" },
      ];

      // 默认终端图标
      var nodeT = this.nodeTypeList.filter(function (item) {
        if (parseInt(item.id) == value) {
          return item;
        }
      });
      if (nodeT[0]) {
        this.nodeInfo.layoutNodeStyle = nodeT[0].defaultLayoutStyle || "";
      }
      if (!this.nodeInfo.layoutChairStyle) {
        this.nodeInfo.layoutChairStyle = "layoutChair";
      }
    },
    // 分页点击
    pagechange(value) {
      this.thisNumPag=value
      this.getNodes();
    },
    printItem(selection) {
      const ids = selection
        .map(({ pkid }) => parseInt(pkid))
        .filter((item) => item != "");
      let newArr = JSON.parse(JSON.stringify(this.choosehave));
      this.choosehave = [...newArr, ...ids];
    },
    // 验证终端编号
    validateNodeNo(rule, value, callback) {
      if ( value == "") {
        return callback(new Error("终端编号不能为空"));
      } else {
        return callback();
      }
    },
    validateChannel(rule, value, callback) {
      var reg = /^[0-9]+[0-9]*$/;
      if (this.isShowInkScreenContent && value == "") {
        return callback(new Error("频道不能为空"));
      }if(this.nodeInfo.nodeType == 9 && value!='' && !reg.test(value)){
        return callback(new Error("频道只支持正整数"));
      } else {
        return callback();
      }
    },
    // 验证MAC
    validateNodeMac(rule, value, callback) {
      if (this.showMacList.indexOf(this.nodeInfo.nodeType) > -1) {
        if (value == "") {
          return callback(new Error("mac地址不能为空"));
        } else {
          this.$app
            .post("/node/validationNodeMac", {
              mac: value,
              pkid: this.nodeInfo.nodeId,
            })
            .then((res) => {
              if (res.data.data.status == 1) {
                return callback(new Error("mac地址已存在"));
              } else {
                return callback();
              }
            });
        }
      } else {
        return callback();
      }
    },
    // 类型为桌牌校验升降编号
    validateEqNo(rule,value,callback){
      var reg = /^\d+$/;
      if(value != '' && !reg.test(value) && this.nodeInfo.nodeType == 9){
        return callback(new Error("墨水屏ID只支持正整数"));
      } else {
        return callback();
      }

    },
    //验证图标
    validateNodeLayoutID(rule, value, callback) {
      if (value == "") {
        return callback(new Error("请选择终端图标"));
      } else {
        return callback();
      }
    },
    // 验证座位图标
    validateChair(rule, value, callback) {
      if (this.showCharList.indexOf(this.nodeInfo.nodeType) != -1) {
        if (!this.nodeInfo.layoutChairStyle) {
          return callback(new Error("请选择座位图标"));
        } else{
          return callback();
        }
      } else{
        this.nodeInfo.layoutChairStyle = "";
        return callback();
      }
    },
    validateNodeIp(rule, value, callback) {
      // 只有WiFi墨水屏不需要检验终端ip
      if (
        value == "" &&
        this.nodeInfo.nodeType != 13
      ) {
        return callback(new Error("请输入请输入终端IP"));
      } else {
        return callback();
      }
    },
    validateNodePort(rule, value, callback) {
      if (
        !/^\d+$/.test(Number(value)) && value && (this.nodeInfo.nodeType == 6 || this.nodeInfo.nodeType == 7 || this.nodeInfo.nodeType == 9 || this.nodeInfo.nodeType == 10 || this.nodeInfo.nodeType == 18)
      ) {
        return callback(new Error("端口号只允许正整数"));
      } else {
        return callback();
      }
    },
    validateLive(rule, value, callback) {
      // 只有升降机才需要进行流媒体编号验证
      if (
        this.nodeInfo.signalType.includes(1) &&
        value == "" &&
        this.nodeInfo.nodeType == 1
      ) {
        return callback(new Error("请输入流媒体编号"));
      } else {
        return callback();
      }
    },
    // 关闭终端信息弹框
    closeNodeInfo() {
      this.$emit("closeNodeInfo");
      this.nodeInfoModal = false;
      this.tabpaneval.tab1 = "添加终端";
      this.pagenum = 1;
      $("#nodeInfoModal .ivu-modal-wrap .ivu-modal-body .mytest").scrollTop(0);
      this.termSearch = "";
      this.allCellSec = false;
      this.endSelectData = [];
    },
    // 设置流媒体编号
    setLiveId() {
      if (this.nodeInfo.signalType.includes(1)) {
        let ipArray = this.nodeInfo.nodeIp.split(".");
        if (
          this.nodeInfo.nodeIp != "" &&
          ipArray[3] != undefined &&
          ipArray[3] != ""
        ) {
          this.nodeInfo.nodeDetailInfo.Live = "live" + ipArray[3];
        } else {
          // ip或末段不存在 只填写live
          this.nodeInfo.Live = "";
        }
      } else {
        // 未勾选流媒体
        this.nodeInfo.Live = "";
      }
    },
    // 展现元素
    showElementColll(val) {
      var result = "";
      var listNum = [1, 2, 4, 8, 16, 32];
      var listStr = ["签到按钮",
        "会议名",
        "参会人名",
        "参会人职位",
        "参会人单位",
        "自定义"];
      for (var i = 0; i < listNum.length; i++) {
        if ((val & listNum[i]) == listNum[i]) {
          result += listStr[i] + ",";
        }
      }
      if (result.length > 0) {
        result = result.substr(0, result.length - 1);
      }
      return result;
    },
    //获取被关联的前屏模板数据
    getScreenTemplateList() {
      this.screenTemplateLoading = true;
      this.$app
        .post("/sreen/screenTemplate?a=" + Math.random(), {
          pageNo: this.screenTemplateCurrentPage,
          pageSize: this.screenTemplatePageSize,
          tempTypes: this.nodeInfo.nodeType == 9 ? [4] : this.nodeInfo.nodeType == 13 ? [13] : [1,16],
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.screenTemplateDataTotal = res.data.data.total;
            this.screenTemplateListData = res.data.data.records;

            this.screenTemplateLoading = false;
          } else {
            this.$Message.warning("前屏模板列表数据异常！");
          }
        });
    },
    //点击清空关联前屏模板文本框操作
    clickEmptyScreenTemplate() {
      this.nodeInfo.frontTemplateInfo.pkid = "";
      this.nodeInfo.frontTemplateInfo.tempName = "";
      this.nodeInfo.frontTemplateId = "";
    },
    //选择关联前屏模板
    screenTemplateClick() {
      this.nodeInfoModal = false;
      this.getScreenTemplateList();
      this.screenTemplateModal = true;
    },
    //点击被关联的前屏模板列表数据
    clickScreenTemplateData(index) {
      this.screenTemplateModal = false;
      this.nodeInfoModal = true;
      this.nodeInfo.frontTemplateInfo = index;
      this.nodeInfo.frontTemplateId = index.pkid;
    },
    //前屏模板翻页操作
    screenTemplateChangePage(page) {
      this.screenTemplateCurrentPage = page;
      this.getScreenTemplateList();
    },
    //关闭被关联的前屏模板列表数据
    closeScreenTemplateData() {
      this.screenTemplateModal = false;
      this.nodeInfoModal = true;
    },
    //关闭被关联的终端列表数据
    closeRelevanceData() {
      this.relevanceNodeListModal = false;
      this.nodeInfoModal = true;
    },
    //点击被关联的终端列表数据
    clickRelevanceData(index) {
      this.relevanceNodeListModal = false;
      this.nodeInfoModal = true;
      this.nodeInfo.relevanceRoomNodeInfo = index;
      this.nodeInfo.relevanceRoomNodeId = index.roomNodeRelId;
    },
    relevanceChangePage(page) {
      this.relevanceCurrentPage = page;
      this.getRelevanceNodeList();
    },
    //获取被关联的终端数据
    getRelevanceNodeList() {
      this.relevanceLoading = true;
      this.$app
        .post("/boardroom/node/list?a=" + Math.random(), {
          pageNo: this.relevanceCurrentPage,
          pageSize: this.relevancePageSize,
          nodeJoinStatus:1,             // 状态已启用
          roomNo: this.getMeetingRoomNo,
          nodeTypes: [6, 7, 9, 10, 13, 17, 18],   // 可被关联终端类型：桌牌，升降桌牌，墨水屏，linux桌牌，WiFi墨水屏, 有线墨水屏，新款桌牌
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.relevanceDataTotal = res.data.data.total;
            this.relevanceNodeListData = res.data.data.records;

            this.relevanceLoading = false;
          } else {
            this.$Message.warning("终端列表数据异常！");
          }
        });
    },
    //点击清空文本框操作
    clickEmptyData() {
      this.nodeInfo.relevanceRoomNodeInfo.pkid = "";
      this.nodeInfo.relevanceRoomNodeInfo.eqNo = "";
      this.nodeInfo.relevanceRoomNodeInfo.nodeRelID = "";
      this.nodeInfo.relevanceRoomNodeInfo.nodeNo = "";
      this.nodeInfo.relevanceRoomNodeId = "";
    },
    //选择关联终端
    associationEndClick() {
      this.nodeInfoModal = false;
      this.getRelevanceNodeList();
      this.relevanceNodeListModal = true;
    },
    //搜索终端
    searchList() {
      this.getNodes();
    },
    addOrUpdateNode() {

      if (this.isRoomNode && !this.isRoomEditNode) {
        let that = this;

        if (that.endSelectData.length == 0) {
          that.$Message.error("请选择终端!");
        } else {
          // 选中的终端数据id集合
          var nodeIds = [];
          that.endSelectData.forEach((item) => {
            nodeIds.push(item.pkid);
          });
          this.$emit("updateNodePermit",nodeIds,1,true);
          this.closeNodeInfo();
          this.nodeInfoModal = false;
        }
      } else{
        this.$refs["nodeInfo-form"].validate((valid) => {
          if (valid) {
            this.saveStatus = true;
            if (this.isRoomNode) {
              this.saveRoomNode();
            } else{
              this.saveNode();
            }
          }
        });
      }
    },
    // 会议室中保存终端信息
    saveRoomNode(){
      let RoomNodeSaveDTO = {
        nodeInfo:{
          nodeId: this.nodeInfo.nodeId,
          nodeNo: this.nodeInfo.nodeNo,
          eqNo: this.nodeInfo.eqNo,
          nodeIp: this.nodeInfo.nodeIp,
          mac: this.nodeInfo.mac,
          nodeStatus: this.nodeInfo.nodeStatus,
          nodeType: this.nodeInfo.nodeType,
          systemType: this.nodeInfo.systemType,
          mikeNo: this.nodeInfo.mikeNo,
          nodeName: this.nodeInfo.relName,
          nodeDetailInfo: {
            signalTypes: this.nodeInfo.signalType,
            live: this.nodeInfo.nodeDetailInfo.live,
            vgaPort1: this.nodeInfo.nodeDetailInfo.vgaPort1,
            vgaPort2: this.nodeInfo.nodeDetailInfo.vgaPort2,
          },
        },
        roomNo: this.getMeetingRoomNo,
        sort: this.nodeInfo.sort,
        nodePort: this.nodeInfo.nodePort,
        channel: this.nodeInfo.channel,
        layoutNodeStyle: this.nodeInfo.layoutNodeStyle,
        layoutChairStyle: this.nodeInfo.layoutChairStyle,
        relevanceRoomNodeId: this.nodeInfo.relevanceRoomNodeId,
        frontTemplateId: this.nodeInfo.frontTemplateId,
      }
      // 桌牌类型
      if (this.nodeInfo.nodeType == 6 || this.nodeInfo.nodeType == 7 || this.nodeInfo.nodeType == 9 || this.nodeInfo.nodeType == 18) {
        RoomNodeSaveDTO.nodeInfo.nodeDetailInfo.nodePort = this.nodeInfo.nodePort;
      }
      this.$app.post("/node/saveRoomNode?a=" + Math.random(), RoomNodeSaveDTO).then((res) => {
        if (res.data.code == 0) {
          $("#nodeInfoModal .ivu-modal-wrap .ivu-modal-body .mytest").scrollTop(0);
          this.nodeInfoModal = false;
          this.$emit("addOrUpdateNode",this.nodeInfo.nodeId);
          this.nodeInfo.nodeId = 0;
        } else {
          this.$Message.warning(res.data.msg);
        }
        this.saveStatus = false;
      });
    },
    // 新增保存终端
    saveNode(){
      let NodeSaveDTO = {
        nodeId: this.nodeInfo.nodeId,
        nodeNo: this.nodeInfo.nodeNo,
        eqNo: this.nodeInfo.eqNo,
        nodeIp: this.nodeInfo.nodeIp,
        mac: this.nodeInfo.mac,
        nodeStatus: this.nodeInfo.nodeStatus,
        nodeType: this.nodeInfo.nodeType,
        systemType: this.nodeInfo.systemType,
        mikeNo: this.nodeInfo.mikeNo,
        nodeDetailInfo: {
          signalTypes: this.nodeInfo.signalType,
          live: this.nodeInfo.nodeDetailInfo.live,
          vgaPort1: this.nodeInfo.nodeDetailInfo.vgaPort1,
          vgaPort2: this.nodeInfo.nodeDetailInfo.vgaPort2,
        },
      }
      if (this.nodeInfo.nodeType == 6 || this.nodeInfo.nodeType == 7 || this.nodeInfo.nodeType == 9 || this.nodeInfo.nodeType == 18) {
        NodeSaveDTO.nodeDetailInfo.nodePort = this.nodeInfo.nodePort;
      }
      this.$app.post("/node/saveNode?a=" + Math.random(), NodeSaveDTO).then((res) => {
        if (res.data.code == 0) {
          $("#nodeInfoModal .ivu-modal-wrap .ivu-modal-body .mytest").scrollTop(0);
          this.nodeInfoModal = false;
          this.$emit("addOrUpdateNode",this.nodeInfo.nodeId);
          this.nodeInfo.nodeId = 0;
        } else {
          this.$Message.warning(res.data.msg);
        }
        this.saveStatus = false;
      });
    },
    // 获取终端信息
    getNodeInfo(nodeId, isAuthorize,params){
      let that = this;
      that.currentTab = "name1";
      this.selectDisabled = true;
      this.saveStatus = false;
      let nodeAllData = null;
      this.$app
        .post("/node/getNodeInfo?r=" + Math.random(), { nodeId: nodeId })
        .then( async (response) => {
          if (response.data.code == 0) {
            let nodeData = response.data.data;

            if (!nodeData.nodeDetailInfo) {
              nodeData.nodeDetailInfo = {};
            }

            if (this.isRoomNode) {
              await this.$app
                .post('/node/getRoomNodeInfo?r=' + Math.random(), {
                  nodeId: nodeId,
                  roomNo: this.getMeetingRoomNo
                })
                .then(res => {
                  if (res.data.code == 0) {
                    if (!res.data.data.relevanceRoomNodeInfo) {
                      res.data.data.relevanceRoomNodeInfo = {};
                    } else{
                      res.data.data.relevanceRoomNodeId = res.data.data.relevanceRoomNodeInfo.roomNodeId;
                    }
                    if (!res.data.data.frontTemplateInfo) {
                      res.data.data.frontTemplateInfo = {};
                    } else{
                      res.data.data.frontTemplateId = res.data.data.frontTemplateInfo.id;
                    }
                    nodeData = Object.assign(nodeData,res.data.data);
                    nodeAllData = JSON.parse(JSON.stringify(Object.assign(response.data.data,res.data.data)));
                  }
                })
            }

            if (nodeData.nodeDetailInfo.signalType != undefined && nodeData.nodeDetailInfo.signalType != '' && nodeData.nodeDetailInfo.signalType != null) {
              if (nodeData.nodeDetailInfo.signalType == 0) {
                nodeData.signalType = [];
              } else if (nodeData.nodeDetailInfo.signalType == 3) {
                nodeData.signalType = [1, 2];
              } else {
                nodeData.signalType = [nodeData.nodeDetailInfo.signalType];
              }
            } else {
              nodeData.signalType = [];
            }
            if (nodeData.sort == "") {
              nodeData.sort = 999;
            }
            // 判断终端类型如果是大屏并且是矩阵类型
            if (nodeData.nodeType == 2 && nodeData.signalType.includes(2)) {
              // 设置开启矩阵
              nodeData.isMatrix = true;
            } else {
              // 设置关闭矩阵
              nodeData.isMatrix = false;
            }
            // 操作系统
            let emums = JSON.parse(sessionStorage.getItem('emums'));
            nodeData.systemType = nodeData.systemType?nodeData.systemType:emums.nodeSystemEnum.WINDOWS;
            if (!nodeData.layoutChairStyle) {
              nodeData.layoutChairStyle = "layoutChair";
            }
            // if(that.nodeInfo.nodeType==undefined){debugger;that.nodeInfo.nodeType=''} //处理nodeType为undefined时resetFields()函数报错
            // console.log(that.nodeInfo,'nodeInfo')
            that.$refs["nodeInfo-form"].resetFields();
            that.nodeInfo = nodeData;
            if (nodeData.nodeStatus == 0) {
              that.nodeInfo.nodeStatus = 4;
            } else if (nodeData.nodeStatus == 2) {
              that.nodeInfo.nodeStatus = 1;
            }
            that.nodeInfoModalTitle = "终端信息";
            that.nodeInfoModal = true;
            if (that.nodeInfo.nodeType == 1) {
              //注释掉给终端类型赋数组值，@杨敖迪
              //   that.nodeInfo.signalType=[1];
              //   that.setLiveId();
            }
            //判断默认勾选流媒体标识是否等于true
            if (this.defaultCheckIdentifying) {
              //等于true则勾选流媒体
              that.nodeInfo.signalType = [1];
              //并调用计算ip末尾值的方法自动生成流媒体别名
              that.setLiveId();
              this.defaultCheckIdentifying = false;
            }

            if (that.showSingleTypeList.indexOf(that.nodeInfo.nodeType) != -1) {
              that.showExtraProp = true;
            }
            if((nodeData.nodeType == 6 || nodeData.nodeType == 7 || nodeData.nodeType == 10 || nodeData.nodeType == 18) && nodeData.nodeDetailInfo){
              this.nodeInfo.nodePort = nodeData.nodeDetailInfo.nodePort;
            }
          } else {
            this.$Modal.confirm({
              title: '提示',
              content: response.data.msg,
            })
            // this.ControlCenter.message(response.data.msg, response.data.code);
          }
          this.isTableCard = false;
          //当选择的是墨水屏时则显示墨水屏的内容
          if (this.nodeInfo.nodeType == 9) {
            this.isShowInkScreenContent = true;
            this.isShowNoIcon = true;
            this.isShowAssociationEnd = false;
            this.isShowTemplate = true;
          } else if (this.nodeInfo.nodeType == 1) {
            this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
            this.isShowAssociationEnd = true;
            this.isShowInkScreenContent = false;
            this.isShowNoIcon = false;
            this.isShowTemplate = true;
          } else if (this.nodeInfo.nodeType == 2) {
            // 是则显示大屏额外属性
            this.showBigScreenExtraProp = true;
          } else if (this.nodeInfo.nodeType == 3) {
            // 选择平板时显示选择终端
            this.isShowAssociationEnd = true;
            // 隐藏管理前屏选项
            this.isShowTemplate = false;
            // PAD
          } else if (this.nodeInfo.nodeType == 4) {
            // 门牌
          } else if (this.nodeInfo.nodeType == 5) {
            // 电视机
          } else if (this.nodeInfo.nodeType == 8) {
            // 升降麦秆
          } else if (this.nodeInfo.nodeType == 13) {
            // WiFi墨水屏
          } else if (this.nodeInfo.nodeType == 888) {
            // 固件
          } else {
            if (
              this.nodeInfo.nodeType == 6 ||
              this.nodeInfo.nodeType == 7 ||
              this.nodeInfo.nodeType == 10 ||
              this.nodeInfo.nodeType == 18
            ) {
              this.isShowNoIcon = true;
              this.isShowTemplate = true;
              this.isTableCard = true;
            } else {
              this.isShowNoIcon = false;
              this.isShowTemplate = false;
              // 默认图标类型
              this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
            }
            if (this.nodeInfo.nodeType != 3){
              this.showExtraProp = false;
            }
            this.isShowInkScreenContent = false;
            this.isShowAssociationEnd = false;
          }
          // 刷新类型选择图标
          if (nodeAllData) {
            this.checkNodeLayoutIdIco(nodeAllData.layoutNodeStyle, response.data.data.nodeType, isAuthorize);
          }
        });
    },
    // 根据当前的终端图标id与终端类型数据选择对应的图标
    checkNodeLayoutIdIco(layoutNodeStyle, nodeType, isAuthorize) {
      // 判断值是否无效
      if (nodeType == undefined) {
        // 返回false
        return false
      }
      this.showExtraProp = this.showSingleTypeList.indexOf(this.nodeInfo.nodeType) != -1;
      if (this.showSingleTypeList.indexOf(this.nodeInfo.nodeType) != -1) {
        if (this.nodeInfo.signalType.length === 0) {
          this.nodeInfo.signalType = [1];
        }
        this.setLiveId();
      }
      this.isTableCard = false;
      //当选择的是墨水屏时则显示墨水屏的内容
      if (this.nodeInfo.nodeType == 9) {
        this.isShowInkScreenContent = true;
        this.isShowNoIcon = true;
        this.isShowTemplate = true;
        this.isShowAssociationEnd = false;
      } else if (this.nodeInfo.nodeType == 13) {
        this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
        this.isShowAssociationEnd = false;
        this.isShowInkScreenContent = false;
        this.isShowNoIcon = false;
        this.isShowTemplate = true;
        //当选择的时升降机时则显示终端关联选项
      } else if (this.nodeInfo.nodeType == 1) {
        this.nodeInfo.layoutNodeStyle = this.nodeTypeList.filter(item => item.id == this.nodeInfo.nodeType).defaultLayoutStyle;
        this.isShowAssociationEnd = true;
        this.isShowInkScreenContent = false;
        this.isShowNoIcon = false;
        this.isShowTemplate = true;
      }  else if (this.nodeInfo.nodeType == 2) {
        // 是则显示大屏额外属性
        this.showBigScreenExtraProp = true;
      } else if (this.nodeInfo.nodeType == 3) {
        // 选择平板时显示选择终端关联选项
        this.isShowAssociationEnd = true;
        // 隐藏管理前屏选项
        this.isShowTemplate = false;
      } else {
        if (this.nodeInfo.nodeType == 6 || this.nodeInfo.nodeType == 7 || this.nodeInfo.nodeType == 18) {
          this.isShowNoIcon = true;
          this.isShowTemplate = true;
          this.isTableCard = true;
        } else if (this.nodeInfo.nodeType == 10) {
          this.isShowNoIcon = true;
          this.isTableCard = true;
          this.isShowTemplate = false;
        } else {
          this.isShowNoIcon = false;
          this.isShowTemplate = false;
          this.nodeInfo.layoutNodeStyle = "layoutNode";
        }
        if (this.nodeInfo.nodeType != 3){
          this.showExtraProp = false;
        }
        this.isShowInkScreenContent = false;
        this.isShowAssociationEnd = false;
      }
      // 判断是否选择的大屏类型
      if (nodeType == 2) {
        // 是则显示大屏额外属性
        this.showBigScreenExtraProp = true;
      } else {
        // 否则关闭额外属性
        this.showBigScreenExtraProp = false;
        // 并初始化默认值
        this.nodeInfo.isMatrix = false;
      }

      // 默认终端图标
      var nodeT = this.nodeIconList.filter(function (item) {
        if (item.style == layoutNodeStyle) {
          return item;
        }
      });

      // // 判断是否是否授权的
      // if (isAuthorize) {
      //   // 是授权的则使用终端类型获取图标
      //   nodeT = this.nodeIconList.filter(function (item) {
      //     if (item.id == nodeType) {
      //       return item;
      //     }
      //   });
      // }
      if(nodeT[0]){
        this.nodeInfo.layoutNodeStyle = nodeT[0].style || "";
      }
    },
  },
};
</script>
<style src="@/views/wzhcontrol/center.css"></style>
<style lang="less" scoped>
#templateScreenModal,#relevanceNodeModal{
  /deep/.ivu-modal-mask {
    z-index: 1002;
  }
  /deep/.ivu-modal-wrap {
    z-index: 1002;
  }
}
#nodeInfoModal {
  /deep/.ivu-modal-mask {
    z-index: 1001;
  }
  /deep/.ivu-modal-wrap {
    z-index: 1001;
    .ivu-modal-body {
      height: 560px;

      //新增内部滚动
      .mytest {
        height: 520px;
        padding: 1%;
        overflow-y: auto;
        overflow-x: hidden;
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
      //新增内部滚动结束

      .chekboxlayout {
        height: 520px;
        padding: 1%;
        overflow-y: auto;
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
    }
    .ivu-select-dropdown {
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
    .ivu-form-item {
      &:nth-child(9) {
        display: flex;
        align-items: center;
        .ivu-form-item-label {
          flex: 100px 0 0;
        }
        .ivu-form-item-content {
          margin-left: 0 !important;
          .ivu-radio-group {
            display: flex;
            flex-flow: wrap;
            align-items: center;
            label {
              width: 85px;
              margin: 5px 0;
            }
          }
        }
      }
      .vertical-center {
        & > div {
          display: inline-block;
          vertical-align: middle;
        }
      }
    }

    .extraProp {
      padding-top: 24px;
      border: dashed 1px #6fb3e0;
      padding-right: 5px;
      margin-bottom: 24px;
    }
  }
}
</style>
