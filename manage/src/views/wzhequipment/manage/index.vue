<!-- 设备管理页面 -->
<template>

  <div class="equipment">
    <Card shadow="">
      <p slot="title"
         style="height:34px; line-height:34px;">
        <Button type="primary"
                icon="plus"
                @click="handleAdd">添加设备</Button>
        <Button type="primary"
                icon="plus"
                @click="handleGroupAdd">添加组合设备</Button>
        <Button type="primary"
                icon="plus"
                @click="handleMatrixAdd">添加矩阵设备</Button>
        <!--搜索-->

      </p>

      <!--表格-->
      <Row justify="center"
           align="middle"
           class="advanced-router">
        <Tabs type="card">
          <TabPane label="单个设备">
            <Table ref="treeTable1"
                   :data="facility1"
                   :columns="tableColumns1"
                   stripe></Table>
          </TabPane>
          <TabPane label="组合设备">
            <tree-table :data="facility2"
                        :columns="columns"
                        :selection-type="false"
                        is-fold
                        :expand-type="false">
              <template slot="combination"
                        slot-scope="{row}">
                <Tag>{{ row.children !== undefined && row.children.length > 0 ? '组合设备' : '单个设备' }}</Tag>
              </template>
              <template slot="equipmentopt"
                        slot-scope="{row}">
                <Row>
                  <Button type="primary"
                          style="margin:0 2px;"
                          size="small"
                          v-for="(item,index) in row.deviceCommands"
                          :key="index+'-opt'"
                          @click="handleEquipOpt(item.id)">
                    {{ item.actionName }}
                  </Button>
                  <Button type="primary"
                          disabled
                          style="margin:0 2px;"
                          size="small"
                          v-for="(item,index) in row.commandTypeGroupDTO.buttonNameList"
                          :key="index+'-opt'">
                    {{ item }}
                  </Button>
                </Row>
              </template>
              <template slot="manipulate"
                        slot-scope="{row}">
                <Row>
                  <Button type="primary"
                          icon="edit"
                          size='small'
                          v-show="row.children && row.children.length>0"
                          v-if="row.isParent == true"
                          @click="handleEdit(row)">编辑
                  </Button>
                  <Button type="error"
                          icon="trash-a"
                          size='small'
                          v-show="row.children && row.children.length>0"
                          v-if="row.isParent == true"
                          @click="handleDelete(row.id)">删除
                  </Button>
                </Row>
              </template>
            </tree-table>
          </TabPane>
          <TabPane label="矩阵设备">
            <Table ref="treeTable1"
                   :data="facility3"
                   :columns="tableColumns2"
                   stripe></Table>
          </TabPane>
        </Tabs>

        <!--底部功能栏-->
        <!-- <div style="margin: 10px 0;overflow: hidden">

          <div style="float: right;">
            <Page :total="dataTotal" :page-size="pageSize" :current="currentPage" @on-change="changePage"></Page>
          </div>

        </div> -->

        <!-- 新增矩阵设备-->
        <Modal width="40%"
               v-model="dialogMatrixVisible"
               @on-visible-change="editFlagChange"
               :title="!dataForm.id ? '添加矩阵设备' : '修改矩阵设备'">
          <Form :label-width="120">
            <FormItem label="设备协议类型"
                      prop="controlDeviceId">
              <Select v-model="dataForm.controlDeviceId"
                      placeholder="请选择设备协议"
                      style="width:100%"
                      @on-change="chooseDeviceProtocol">
                <Option v-for="(item,index) in devoceProtocolList"
                        :key="index"
                        :value="item.id"
                        :label="item.description"></Option>
              </Select>
            </FormItem>

            <FormItem label="设备名称描述"
                      prop="description">
              <Input type="text"
                     v-model="dataForm.description"
                     placeholder="请输入设备描述信息" />
            </FormItem>

            <FormItem label="会议室名称"
                      prop="boardroomId">
              <Select v-model="dataForm.boardroomId"
                      placeholder="请选择会议室"
                      style="width: 100%">
                <Option v-for="(item, index) in meettingArr"
                        :key="index"
                        :value="item.pkid"
                        :label="item.roomName"></Option>
              </Select>
            </FormItem>
            <FormItem label="中控口号"
                      prop="port">
              <Select v-model="dataForm.port"
                      placeholder="请选择中控口号"
                      style="width: 100%">
                <Option v-for="(item, index) in portList"
                        :key="index"
                        :value="item.value"
                        :label="item.name"></Option>
              </Select>
            </FormItem>

            <FormItem label="输入/输出端口号"
                      prop="matrixPort">
              <Select v-model="dataForm.matrixPort"
                      placeholder="请选择输入/输出口号"
                      style="width: 100%">
                <Option v-for="(item, index) in matrixPortList"
                        :key="index"
                        :value="item.value"
                        :label="item.name"></Option>
              </Select>
            </FormItem>

          </Form>
          <div slot="footer">
            <Button class="cancel"
                    @click="dialogMatrixVisible = false">取消</Button>
            <Button :loading="editLoading"
                    type="primary"
                    @click="submitMatrixForm">确定</Button>
          </div>
        </Modal>
        <!--        矩阵弹窗-->
        <Modal width="40%"
               v-model="dialogVisible"
               @on-visible-change="editFlagChange"
               :title="!dataForm.id ? '添加设备' : '修改设备'">
          <Form :label-width="120"
                ref="dataForm"
                :model="dataForm"
                :rules="dataRule">
            <FormItem label="设备协议类型"
                      prop="controlDeviceId">
              <Select v-model="dataForm.controlDeviceId"
                      placeholder="请选择设备协议"
                      style="width:100%"
                      @on-change="chooseDeviceProtocol">
                <Option v-for="(item,index) in devoceProtocolList"
                        :key="index"
                        :value="item.id"
                        :label="item.description"></Option>
              </Select>
            </FormItem>
            <FormItem label="设备名称描述"
                      prop="description">
              <Input type="text"
                     v-model="dataForm.description"
                     placeholder="请输入设备描述信息" />
            </FormItem>
            <FormItem label="设备MAC"
                      prop="mac"
                      v-if="showMac">
              <Input type="text"
                     v-model="dataForm.mac"
                     placeholder="请输入Mac地址" />
            </FormItem>

            <FormItem label="会议室名称"
                      prop="boardroomId">
              <Select v-model="dataForm.boardroomId"
                      placeholder="请选择会议室"
                      style="width: 100%">
                <Option v-for="(item, index) in meettingArr"
                        :key="index"
                        :value="item.pkid"
                        :label="item.roomName"></Option>
              </Select>
            </FormItem>

            <FormItem label="是否为长连接"
                      prop="isLongConnection">
              <RadioGroup v-model="dataForm.isLongConnection">
                <Radio :label="1">是</Radio>
                <Radio :label="0">否</Radio>
              </RadioGroup>
            </FormItem>

            <FormItem label="设备是否展示"
                      prop="isLongConnection">
              <RadioGroup v-model="dataForm.isShow">
                <Radio :label="1">是</Radio>
                <Radio :label="0">否</Radio>
              </RadioGroup>
            </FormItem>

            <FormItem label="中控口号"
                      prop="port">
              <Select v-model="dataForm.port"
                      placeholder="请选择中控口号"
                      style="width: 100%">
                <Option v-for="(item, index) in portList"
                        :key="index"
                        :value="item.value"
                        :label="item.name"></Option>
              </Select>
            </FormItem>

            <FormItem label="十六进制">
              <input type="checkbox"
                     v-model="dataForm.isHex"></input>
            </FormItem>

            <FormItem label="设备动作命令"
                      prop="ment">
              <Select multiple
                      v-model="dataForm.ment"
                      placeholder="请选择"
                      style="width:100%"
                      @on-change="downChange">
                <Option v-for="(item,index) in options"
                        :key="index"
                        :value="item.id"
                        :label="item.description"></Option>
              </Select>
            </FormItem>
            <FormItem v-show="ments.length!=0"
                      v-for="items in ments"
                      :key="items.id"
                      :label="text(items.id)">
              <Input type="text"
                     v-model="items.devtion"
                     placeholder="请输入设备的命令" />
            </FormItem>
            <FormItem label="附件"
                      prop="file">
              <upload-files ref="upload"
                            name="图片"
                            :formatArr="[4]"
                            :multiple="false"
                            @beforeUpload="beforeUpload"
                            :editData="editData"
                            @onRemove="editRembeFile"
                            :max-size="512"></upload-files>
            </FormItem>

          </Form>
          <div slot="footer">
            <Button class="cancel"
                    @click="dialogVisible = false">取消</Button>
            <Button :loading="editLoading"
                    type="primary"
                    @click="submitEditForm">确定</Button>
          </div>
        </Modal>

        <!-- 新增编辑组合设备界面 -->
        <Modal width="60%"
               v-model="groupDialogVisible"
               @on-visible-change="groupDialogFlagChange"
               :title="!groupEquip.id ? '添加组合设备' : '修改组合设备'">
          <Form :label-width="80"
                ref="groupDataForm"
                :model="groupEquip"
                :rules="groupDataRule">
            <FormItem label="会议室名称"
                      prop="boardroomId">
              <Select v-model="groupEquip.boardroomId"
                      placeholder="请选择会议室"
                      style="width: 100%">
                <Option v-for="(item, index) in meettingArr"
                        :key="index"
                        :value="item.pkid"
                        :label="item.roomName"></Option>
              </Select>
            </FormItem>
            <FormItem label="附件"
                      prop="file">
              <upload-files ref="upload"
                            name="图片"
                            :formatArr="[4]"
                            :multiple="false"
                            @beforeUpload="beforeUpload"
                            :editData="editGroupData"
                            @onRemove="editRembeFile"
                            :max-size="512"></upload-files>
            </FormItem>
            <Row style="margin-bottom:30px">
              <Button type="primary"
                      icon="plus"
                      :span="4"
                      @click="groupAddAction"
                      style="display: inline-block; text-align: center; cursor: pointer;">添加动作
              </Button>
              <Button type="primary"
                      icon="plus"
                      :span="4"
                      @click="groupAddEquip(!groupEquip.id)"
                      style="display: inline-block; text-align: center; cursor: pointer;">添加设备
              </Button>
            </Row>
            <div>
              <Row style="border-bottom:1px solid #ddd;">
                <Col :span="6">
                <FormItem label="设备描述">
                  <Input type="text"
                         v-model="groupEquip.title"
                         placeholder="请输入信息" />
                </FormItem>
                </Col>
                <Col :span="6"
                     v-for="(item,pIndex) in groupEquip.pCommont"
                     :key="pIndex">
                <FormItem label="设备动作">
                  <Select v-model="groupEquip.pCommont[pIndex]"
                          placeholder="请选择"
                          @on-change="pChangeEquip($event)">
                    <Option v-for="(iit,index) in options"
                            :key="index"
                            :value="iit.id"
                            :disabled="iit.disabled"
                            :label="iit.description"></Option>
                  </Select>
                </FormItem>
                </Col>
              </Row>
              <div v-for="(cItem,cIndex) in groupEquip.childEquip"
                   :key="`valRank${cIndex}`">
                <Row style="margin-top: 20px">
                  <Col :span="6">
                  <FormItem label="子设备">
                    <Select v-model="groupEquip.childEquip[cIndex]"
                            @on-change="groupChangeEquip($event,cIndex,!groupEquip.id)"
                            placeholder="请选择">
                      <Option v-for="(item1,index1) in deviceList"
                              :key="index1"
                              :value="item1.id"
                              :disabled="item1.disabled"
                              :label="item1.title"></Option>
                    </Select>
                  </FormItem>
                  </Col>

                  <Col :span="6"
                       v-for="(itemAction,indexAction) in groupEquip.commmand[cIndex]"
                       :key="indexAction">
                  <FormItem label="设备动作">
                    <Select v-model="groupEquip.commmand[cIndex][indexAction]"
                            placeholder="请选择"
                            @on-change="groupChangeAction($event,indexAction,cIndex)">
                      <!--                        v-for="(item1,index1) in childEquipMap.get(groupEquip.childEquip[cIndex])"-->
                      <Option v-for="(item1,index1) in groupEquip.optionMap[cIndex][indexAction]"
                              :key="index1.id"
                              :value="item1.id"
                              :disabled="item1.disabled"
                              :label="item1.title"></Option>
                    </Select>
                  </FormItem>
                  </Col>

                </Row>
              </div>

            </div>
          </Form>
          <div slot="footer">
            <Button :loading="groupEditLoading"
                    type="primary"
                    @click="submitGroupEditForm(!groupEquip.id)">确定</Button>
          </div>

        </Modal>

      </Row>
    </Card>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";

export default {
  components: {
    UploadFiles
  },
  data () {

    return {
      portList: [],
      matrixPortList: [],
      equipment: "", //判断是添加设备还是编辑设备  0是添加 1是编辑
      isEditForm: false,
      isEditGroupForm: false,
      getting: [], //在添加设备中储存临时的数据
      dialogVisible: false, //新建编辑弹出层控制
      dialogMatrixVisible: false,//矩阵设备弹窗
      groupDialogVisible: false,//组合设备弹出层展示
      groupEditLoading: false,//组合设备加载状态
      editLoading: false,
      num: "",
      showMac: false,//是否显示mac地址
      entryConditions: "", //判断是编辑单个设备中的复选全内容还是一部分内容  0是复选选中全内容 1是复选选中部分内容
      // 表单校验
      dataRule: {
        description: [{ required: true, message: '设备描述不能为空', trigger: 'blur' }],
        mac: [{ required: true, message: '设备Mac地址不能为空', trigger: 'blur' }],
        controlDeviceId: [{ required: true, message: '设备协议不能为空' }],
        deviceOn: [{ required: true, message: '设备打开命令不能为空', trigger: 'blur' }],
        deviceOff: [{ required: true, message: '设备关闭命令不能为空', trigger: 'blur' }],
        ment: [{ type: 'array', required: true, message: '设备打开命令不能为空', trigger: 'blur' }],
      },
      tableData: [],  // 总设备的的数据
      facility1: [],   // 单个设备的数据
      facility2: [],   // 组合设备的数据
      facility3: [],   // 矩阵设备的数据
      dataForm: {
        description: '',
        mac: '',
        commandId: '',
        controlDeviceId: '',
        deviceOn: '',
        deviceOff: '',
        createTime: '',
        tenantId: '',
        boardroomId: '',
        ment: [],    //获取设备动作的数据
        isLongConnection: 0,
        isShow: 1,
        isHex: true,
        matrixPort: '',
        port: ''
      },
      fileData: '',
      meettingArr: [],
      editData: {},
      editGroupData: {},
      groupEquip: {
        id: '',
        boardroomId: '',
        title: '',
        pCommont: [],//主设备命令
        childEquip: [],//子设备描述
        commmand: [],//子设备命令
        optionMap: [[[]]],//子设备设备动作select选择
      },//用来储存组合设备选中的数据
      deviceList: [],//子设备命令
      maxAddLimit: 3,//设备动作最大添加上线
      childEquipMap: '',//子设备命令Map对象
      childEquipMapCopy: '',//copy对象
      options: [],//添加编辑设备协议设备命令
      // 组合设备弹出层数据
      groupDataForm: {
        id: '',
        description: '',
        deviceArray: [],
        groupDeviceArray: [],
      },
      groupDataRule: {
        description: [{ required: true, message: '组合设备描述不能为空', trigger: 'blur' }],
      },
      devoceProtocolList: [],//设备协议类型
      ments: [],  //对获取设备动作的数据进行处理
      menters: [],
      rowsed: '', //储存获取的单个设备的数据

      // 编辑表单数据
      columns: [
        {
          label: '设备描述',
          prop: 'description',
          width: 250,
        },
        {
          label: '会议室名称',
          prop: 'boardroomName',
          width: 250,
        },
        {
          label: '设备类型',
          type: 'template',
          template: 'combination'
        },
        {
          label: '设备操作',
          type: 'template',
          template: 'equipmentopt'
        },
        {
          label: '操作',
          type: 'template',
          template: 'manipulate'
        }
      ],
      tableColumns1: [
        {
          title: "设备描述",
          width: 350,
          key: "description"
        },
        {
          title: "会议室名称",
          width: 350,
          key: "boardroomName"
        },
        {
          title: "设备类型",
          render: (h, params) => {
            return h("div", [
              h('Tag', {
                props: {
                  // type: "primary",
                },
              }, params.row.children !== undefined && params.row.children.length > 0 ? '组合设备' : '单个设备')
            ])
          }
        },
        {
          title: "设备操作",
          render: (h, params) => {
            let arr = []
            let flag = ''
            params.row.deviceCommands.map(item => {
              // console.log(item.actionId == 1, item.actionId, item.id)
              flag = item.actionName
              arr.push(h(
                "Button",
                {
                  props: {
                    type: "primary",
                    size: "small",
                  },
                  style: {
                    margin: "2px"
                  },
                  on: {
                    click: async () => {
                      // console.log('ooooo')
                      let res = await this.$app.get('/device-protocol/sendCommand', { id: item.id })
                      if (res.data.code === 200) {
                        this.$Message.success('操作成功')
                      } else {
                        this.$Message.error(res.data.msg)
                      }

                    }
                  }
                }, flag)
              )
            })
            // console.log(arr, 'arr')

            return h("div", arr)
          }
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Button",
                {
                  props: {
                    type: "primary",
                    icon: "edit",
                    size: "small"
                  },
                  style: {
                    margin: "0 2px"
                  },
                  on: {
                    click: () => {
                      let row = JSON.parse(JSON.stringify(params.row))
                      // console.log(row, 'rowrowrowrow')
                      this.getDeviceProtocolList();
                      this.getOtherFormData();
                      if (row.controlDeviceId > 0) {
                        this.equipment = 1;
                        this.rowsed = row
                        this.getDeviceActions();
                        // 初始化data中填入的数据
                        this.dataForm.ment = this.$options.data().dataForm.ment;
                        this.ments = this.$options.data().ments;
                        this.ments = []
                        this.isEditForm = true
                        this.dialogVisible = true
                        this.dataForm = row;
                        this.dataForm.isLongConnection = row.isLongConnection ? 1 : 0
                        this.dataForm.isShow = row.isShow ? 1 : 0
                        //判断是否是zigbee网关 是的话显示Mac地址输入框
                        if (this.dataForm.deviceProtocol.type == 2) {
                          this.showMac = true;
                        } else {
                          this.showMac = false;
                          this.dataForm.mac = '';
                        }

                        var gain = [];
                        for (var i = 0; i < row.deviceCommands.length; i++) {
                          gain.push(row.deviceCommands[i].actionId)
                          this.ments.push({ id: row.deviceCommands[i].actionId, devtion: row.deviceCommands[i].command })
                        }
                        this.editData = {
                          name: '',
                          src: row.imageUrl
                        }
                        // console.log(gain, 'this.ments', this.ments)
                        this.dataForm.ment = gain
                        // console.log(gain)

                        if (this.rowsed.deviceCommands.length != this.options.length) {
                          this.entryConditions = 1
                        } else {
                          this.entryConditions = 0
                        }

                      } else {
                        //判断控制组合设备是否大于1 大于1是单个设备 否则是组合设备
                        this.getCommandTypeOneLoad(row.id);

                        //得到组合设备控制列表
                        this.getDeviceActions();
                        this.isEditGroupForm = true
                        this.groupDialogVisible = true
                        this.groupDataForm.id = row.id;
                        this.groupDataForm.description = row.description;

                        //alert(1)

                      }
                    }
                  }
                },
                "编辑"
              ),
              h(
                "Button",
                {
                  props: {
                    type: "error",
                    icon: "trash-a",
                    size: "small"
                  },
                  style: {
                    margin: "0 2px",
                    display: this.$_has("M_Notic_Delete")
                      ? "inline-block"
                      : "none"
                  },
                  on: {
                    click: () => {
                      this.delModelFlag = true;
                      const that = this;
                      this.$Modal.confirm({
                        title: '提示',
                        content: '此操作将该条数据删除, 是否继续?',
                        onOk: async () => {
                          let response = await this.$app.post('/command-type/' + params.row.id);
                          if (response.data.code === 200) {
                            that.$Message.success('操作成功')
                            that.getCommandTypePage();//得到设备分页列表
                          } else {
                            that.$Message.error(response.data.msg)
                          }
                        },
                        onCancel: () => {
                          this.$Message.info('已取消删除')
                        }
                      })
                    }
                  }
                },
                "删除"
              )
            ]);
          }
        }
      ],
      tableColumns2: [
        {
          title: "设备描述",
          width: 350,
          key: "description"
        },
        {
          title: "会议室名称",
          width: 350,
          key: "boardroomName"
        },
        {
          title: "输入/输出口",
          render: (h, params) => {
            return h("div", [
              h('div', {
                props: {
                  // type: "primary",
                },
              }, params.row.matrixPort > 0 ? "输入" + params.row.matrixPort + "口" : "输出" + -params.row.matrixPort + "口")
            ])
          }
        },
        {
          title: "设备类型",
          render: (h, params) => {
            return h("div", [
              h('Tag', {
                props: {
                  // type: "primary",
                },
              }, '矩阵设备')
            ])
          }
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Button",
                {
                  props: {
                    type: "primary",
                    icon: "edit",
                    size: "small"
                  },
                  style: {
                    margin: "0 2px"
                  },
                  on: {
                    click: () => {
                      let row = JSON.parse(JSON.stringify(params.row))
                      this.dataForm.matrixPort = ''
                      this.getMatrixPortList()
                      this.getDeviceProtocolList()
                      this.getOtherFormData()
                      this.dialogMatrixVisible = true
                      this.isEditForm = true
                      this.dataForm = row
                    }
                  }
                },
                "编辑"
              ),
              h(
                "Button",
                {
                  props: {
                    type: "error",
                    icon: "trash-a",
                    size: "small"
                  },
                  style: {
                    margin: "0 2px",
                    display: this.$_has("M_Notic_Delete")
                      ? "inline-block"
                      : "none"
                  },
                  on: {
                    click: () => {
                      this.delModelFlag = true;
                      const that = this;
                      this.$Modal.confirm({
                        title: '提示',
                        content: '此操作将该条数据删除, 是否继续?',
                        onOk: async () => {
                          let response = await this.$app.post('/command-type/' + params.row.id);
                          if (response.data.code === 200) {
                            that.$Message.success('操作成功')
                            that.getCommandTypePage();//得到设备分页列表
                          } else {
                            that.$Message.error(response.data.msg)
                          }
                        },
                        onCancel: () => {
                          this.$Message.info('已取消删除')
                        }
                      })
                    }
                  }
                },
                "删除"
              )
            ]);
          }
        }
      ]

    }
  },
  created () {
    //获取设备分页列表
    this.getCommandTypePage();
    //应该添加添加是查询
    this.getDeviceActionList();
    // 获取后台传递过来的选项内容
    this.getDeviceActions();

  },
  //定义过滤器
  filters: {
    setTitle (num, list) {
      let titleMap = { 283: '打开', 284: '关闭' };
      if (num > 0) {
        console.log(titleMap[num])
        return titleMap[num]
      } else {
        return '无'
      }
    }
  },
  mounted () {
    this.getMeettingArr()
  },
  methods: {
    beforeUpload (file) {
      this.fileData = file
    },
    editRembeFile () {
      this.editData = {};
      this.fileData = null;
    },
    //获取会议数组
    getMeettingArr () {
      this.$app.post('/boardroom/findBoardRoomList', {}).then((res) => {
        const { data, code, msg } = res.data
        if (code === 0) {
          this.meettingArr = data
        }
      })
    },
    // 获取输入口号
    getOtherFormData () {
      this.$app.get("/device-protocol/portEnum").then((response) => {
        this.portList = response.data.data.portList;
      });
    },
    // 获取矩阵端口号
    getMatrixPortList () {
      this.$app.get("/command-type/matrixPortEnum").then((response) => {
        this.matrixPortList = response.data.data.matrixPortList;
      });
    },

    // get
    // 显示新增界面
    handleAdd () {
      this.isEditForm = false;
      this.equipment = 0;
      this.getting = this.$options.data().getting;
      // this.dataForm.ment = this.$options.data().dataForm.ment;
      this.ments = this.$options.data().ments;
      this.menters = this.$options.data().menters;

      this.getDeviceProtocolList();
      this.getOtherFormData();
      this.dialogVisible = true
      this.dataForm = this.$options.data().dataForm;
      this.getDeviceActions();
    },
    //添加矩阵设备
    handleMatrixAdd () {
      this.dataForm.matrixPort = ''
      this.getMatrixPortList()
      this.getDeviceProtocolList()
      this.getOtherFormData()
      this.dialogMatrixVisible = true
    },

    // 弹出层控制改变
    editFlagChange (flag) {
      if (!flag) {
        this.initGroup()
        this.$refs["dataForm"].resetFields();
      }
    },
    groupDialogFlagChange (flag) {
      if (!flag) {
        this.$refs["groupDataForm"].resetFields();
        this.initGroup()
      }
    },
    //获取设备协议列表
    getDeviceProtocolList () {
      this.$app.get('/device-protocol/list').then(response => {
        this.devoceProtocolList = response.data.data;
      });
    },
    // 获取组合设备动作列表
    getDeviceActions () {
      this.$app.get('/command-type/device-action-list').then(response => {
        this.options = response.data.data;
      });
    },

    //得到单个设备动作列表
    getDeviceActionList () {
      this.childEquipMap = {}
      this.$app.get('/command-type/device-group-list', null).then(response => {
        this.deviceList = response.data.data;
        this.childEquipMap = {}
        response.data.data.map(item => {
          this.childEquipMap[item.id] = item.deviceCommandDTOList
        })
        // console.log(this.childEquipMap, 'childEquipMap')
      });
    },
    //初始化组合设备的数据
    initGroup () {
      this.groupEquip.id = ''
      this.groupEquip.boardroomId = ''
      this.groupEquip.title = ''
      this.groupEquip.childEquip = ['']
      this.groupEquip.commmand = [['']]
      this.groupEquip.pCommont = ['']
      this.groupEquip.optionMap = [[[]]]
      // console.log(this.childEquipMap, 'this.childEquipMap')
    },
    //组合设备添加
    handleGroupAdd () {
      this.editGroupData = {}
      this.groupDialogVisible = true
      this.initGroup()
    },
    //组合设备添加动作
    groupAddAction () {
      //判断最大限度添加动作
      if (this.groupEquip.pCommont.length < this.maxAddLimit) {
        //判断最大限度添加动作判断
        this.groupEquip.pCommont.push('')
        this.groupEquip.commmand.map(item => {
          item.push('')
        })
        //添加下拉选择数组

        this.groupEquip.optionMap.map((item, index) => {
          //判断当前有选中的内容
          if (this.groupEquip.childEquip[index] !== '') {
            item.push(this.childEquipMap[this.groupEquip.childEquip[index]])
            // console.log(this.childEquipMap[this.groupEquip.childEquip[index]], 'this.childEquipMap.get(this.groupEquip.childEquip[index])')
          } else {
            item.push([])
          }
        })
        // console.log(this.groupEquip.optionMap, 'this.groupEquip.optionMapgroupAddAction')
      }

    },
    //组合设备添加设备
    groupAddEquip (flag) {
      let temp = []
      let tempOption = []
      this.groupEquip.commmand[0].map(item => {
        temp.push('')
        tempOption.push([])
      })
      this.groupEquip.commmand.push(temp)
      this.groupEquip.optionMap.push(tempOption)
      this.groupEquip.childEquip.push('')
    },
    //主设备设备动作改变的监听事件
    pChangeEquip (val) {
      // console.log(val, this.options, 'asfdsa')
      this.options.map(item => {
        item.disabled = this.groupEquip.pCommont.indexOf(item.id) !== -1 ? true : false
      })
    },
    //子设备设备动作改变事件
    groupChangeAction (val, x, y) {
      // console.log(val, x, y)
      //判断规避子设备更换清空的问题
      if (val) {
        let tempDisabled = []
        let tempIndex = []//重复子设备y轴坐标
        //遍历子设备检查y轴是否有重复的，取当前x轴是否有值，并遍历当前位置的选择项添加disabled属性
        this.groupEquip.childEquip.map((item, index) => {
          //
          if (item == this.groupEquip.childEquip[y]) {
            tempIndex.push(index)
            if (this.groupEquip.commmand[index][x] !== '') {
              tempDisabled.push(this.groupEquip.commmand[index][x])
            }
          }
        })
        if (tempIndex.length > 0) {
          let tempObject = []
          this.groupEquip.optionMap[tempIndex[0]][x].map(item => {
            let flag = tempDisabled.indexOf(item.id) !== -1 ? true : false
            tempObject.push({
              ...item,
              disabled: flag
            })
          })
          tempIndex.map(item => {
            this.$set(this.groupEquip.optionMap[item], x, tempObject)
            // console.log(this.groupEquip.optionMap[item][x], item, x)
          })
        }

        // console.log(this.groupEquip.optionMap, 'this.groupEquip.optionMap', y, x, tempDisabled, tempIndex)
      }
    },
    //子设备切换设备
    groupChangeEquip (val, index, flag) {
      this.deviceList.map(item => {
        item.disabled = this.groupEquip.childEquip.indexOf(item.id) !== -1 ? true : false
      })
      let temp = []
      let tempOption = []
      this.groupEquip.commmand[index].map(item => {
        temp.push('')
      })
      //暂存重复子设备的index
      let tempEquip = []
      this.groupEquip.childEquip.map((itemChild, indexChild) => {
        if (indexChild !== index && itemChild == val) {
          tempEquip.push(indexChild)
        }
      })
      //获取optionId 数组
      let tempY = []
      let tempDisabled = []//disabled 二维数组
      if (tempEquip.length > 0) {
        tempEquip.map(item => {
          tempY.push(this.groupEquip.commmand[item])
        })

        tempY[0].map(item => {
          tempDisabled.push([])
        })

        tempY.map((item, index) => {
          item.map((citem, cindex) => {
            tempDisabled[cindex][index] = tempY[index][cindex]
          })
        })
        this.groupEquip.optionMap[index].map((item, yIndex) => {
          //判断每一列是否重复
          let tempselect = this.childEquipMap[val]
          tempselect.map((itemselect) => {
            itemselect.disabled = tempDisabled[yIndex].indexOf(itemselect.id) !== -1 ? true : false
            // console.log(itemselect.disabled, 'itemselect.disabled')
          })
          tempOption.push(tempselect)
        })

      } else {
        //更改当前子设备下的设备动作选择
        this.groupEquip.optionMap[index].map(item => {
          tempOption.push(this.childEquipMap[val])
        })
      }

      this.$set(this.groupEquip.optionMap, index, tempOption)
      this.$set(this.groupEquip.commmand, index, temp)
      // console.log(this.groupEquip, 'this.groupEquip', tempY, tempDisabled, tempOption)
    },
    //组合设备提交
    submitGroupEditForm (flag) {
      if (this.groupEquip.title == "") {
        return this.$Notice.error({ title: '错误', desc: '设备信息不能为空' });
      }
      let urlPath = flag ? '/command-type/save-group' : '/command-type/update-group'
      this.$Modal.confirm({
        title: '提示',
        content: '确认提交吗？',
        onOk: async () => {
          this.groupEditLoading = true
          let params = this.handleGroupParams()
          let formDate = new FormData()
          formDate.append('commandTypeGroupDTO', new Blob([JSON.stringify(params)], { type: "application/json" }));
          formDate.append('file', this.fileData)
          let res = await this.$app.post(urlPath, formDate)
          if (res.data.code === 200) {
            this.$Message.success("操作成功");
            this.getCommandTypePage();//得到设备分页列表
          } else {
            this.$Message.error(res.data.msg);
          }
          this.groupEditLoading = false
          this.$refs['groupDataForm'].resetFields()
          this.initGroup()
          this.groupDialogVisible = false
        }
      })

    },
    //组合设备提交传参处理
    handleGroupParams () {
      let res = {
        title: this.groupEquip.title,
        childrenNodes: [],
        deviceActionIds: this.groupEquip.pCommont,
        id: this.groupEquip.id,
        boardroomId: this.groupEquip.boardroomId
      }
      this.groupEquip.childEquip.map((item, index) => {
        res.childrenNodes.push({
          deviceActionIds: this.groupEquip.commmand[index],
          id: item
        })
      })

      return res
    },


    // 组合设备编辑点击
    handleEdit (row) {
      const params = new URLSearchParams();
      params.append('id', row.id);
      this.$app.get('/command-type/load', params).then(res => {
        const { code, data, msg } = res.data
        if (code == 200) {
          this.groupEquip.childEquip = []
          this.groupEquip.commmand = []
          this.groupEquip.optionMap = []
          this.groupEquip.title = data.title
          this.groupEquip.id = data.id
          this.groupEquip.pCommont = data.deviceActionIds
          data.childrenNodes.map((item, index) => {
            this.groupEquip.boardroomId = row.boardroomId
            this.groupEquip.childEquip.push(item.id)
            this.groupEquip.commmand.push(item.deviceActionIds)
            this.groupEquip.optionMap.push([])
            item.deviceActionIds.map(option => {
              this.groupEquip.optionMap[index].push(item.deviceCommandDTOS)
            })
          })
          this.editGroupData = {
            name: '',
            src: row.imageUrl
          }
          // console.log(this.groupEquip, 'asfdsafds')
          //当前主设备禁止选择
          this.deviceList.map(item => {
            if (this.groupEquip.childEquip.indexOf(item.id) !== -1 || item.id == row.id) {
              item.disabled = true
            } else {
              item.disabled = false
            }
            /*item.disabled = this.groupEquip.childEquip.indexOf(item.id) !== -1 ? true : false
            item.disabled = item.id == row.id ? true : false*/
          })
          this.groupDialogVisible = true
        } else {
          this.$Message.error(msg)
        }
      })
    },
    handleDelete (id) {
      this.$Modal.confirm({
        title: '提示',
        content: '此操作将该条数据删除, 是否继续?',
        onOk: async () => {
          let response = await this.$app.post('/command-type/' + id)
          if (response.data.code === 200) {
            this.$Message.success('操作成功')
            this.getCommandTypePage();//得到设备分页列表
          } else {
            this.$Message.error(response.data.msg)
          }
        },
        onCancel: () => {
          this.$Message.info('已取消删除')
        }
      })
    },
    // 设备操作（组合设备点击事件）
    async handleEquipOpt (id) {
      let res = await this.$app.get('/device-protocol/sendCommand', { id })
      if (res.data.code === 200) {
        this.$Message.success('操作成功')
      } else {
        this.$Message.error(res.data.msg)
      }
    },

    //判断是否显示Mac输入框
    chooseDeviceProtocol (paramId) {
      for (let item of this.devoceProtocolList) {
        if (paramId == item.id && item.type == 2) {
          this.showMac = true;
          return false;
        } else {
          this.showMac = false;
          this.dataForm.mac = '';
        }
      }
    },
    // 设备动作命令下拉框改变
    downChange () {
      this.ments = this.$options.data().ments;
      this.menters = this.$options.data().menters;
      var ment = JSON.parse(JSON.stringify(this.dataForm.ment))
      var rowsed = this.rowsed
      // console.log(rowsed)
      if (this.equipment == 0) {
        for (var i = 0; i < this.dataForm.ment.length; i++) {
          if (this.getting.length == 0) {
            this.ments.push({ id: this.dataForm.ment[i], devtion: "" })
          } else {
            if (this.dataForm.ment.length > this.getting.length) {
              this.ments.push({ id: this.dataForm.ment[i], devtion: "" })
              // console.log(this.dataForm.ment)
              // console.log(this.getting)
              // console.log(this.ments)
              for (var q = 0; q < this.getting.length; q++) {
                for (var w = 0; w < this.ments.length; w++) {
                  if (this.ments[w].id == this.getting[q].id) {
                    this.ments.splice(w, 1)
                    this.ments.push({ id: this.getting[q].id, devtion: this.getting[q].devtion })
                  }
                }
              }

            } else {
              for (var j = 0; j < this.getting.length; j++) {
                if (this.getting[j].id == this.dataForm.ment[i]) {
                  this.ments.push({ id: this.getting[j].id, devtion: this.getting[j].devtion })
                }
              }
            }

          }
        }
      } else if (this.equipment == 1) {
        let tempArr = rowsed.deviceCommands.map(item => item.actionId)
        ment.map(item => {
          if (tempArr.indexOf(item) !== -1) {
            this.ments.push({
              id: rowsed.deviceCommands[tempArr.indexOf(item)].actionId,
              devtion: rowsed.deviceCommands[tempArr.indexOf(item)].command
            })
          } else {
            this.ments.push({ id: item, devtion: "" })
          }
        })
        // console.log(this.ments, 'mentssssss')
      }
    },
    // 获取表格数据
    getCommandTypePage () {
      this.$app.get('/command-type/tree-list', null).then(response => {
        this.tableData = response.data.data;
        // 初始化数据
        this.facility1 = this.$options.data().facility1;
        this.facility2 = this.$options.data().facility2;
        this.facility3 = this.$options.data().facility3;
        for (var i = 0; i < this.tableData.length; i++) {
          if (this.tableData[i].deviceType == 1) {
            this.facility1.push(this.tableData[i])
          } else if (this.tableData[i].deviceType == 2) {
            this.facility2.push(this.tableData[i])
          } else if (this.tableData[i].deviceType == 3) {
            this.facility3.push(this.tableData[i])
          }
        }

      });
    },
    // 处理设备动作命令动态添加输入项
    text (id) {
      // 根据数据来显示设备命令
      for (var i = 0; i < this.options.length; i++) {
        if (this.options[i].id == id) {
          return this.options[i].description + "设备"
        }
      }
    },
    // 设备添加编辑提交事件
    submitMatrixForm () {
      // 清空data中的menters数据
      this.menters = this.$options.data().menters;
      // 根据ments中的数据改变格式加入到menters中
      for (var i = 0; i < this.ments.length; i++) {
        this.menters.push(this.ments[i].id + "$#$" + this.ments[i].devtion)
      }
      this.dataForm.deviceActionAlias = this.menters;
      this.dataForm.isLongConnection = this.dataForm.isLongConnection ? true : false
      if (this.isEditForm) {
        this.$Modal.confirm({
          title: '提示',
          content: '确认提交吗？',
          onOk: async () => {
            this.editLoading = true;
            let formDate = new FormData()
            formDate.append('commandType', new Blob([JSON.stringify(this.dataForm)], { type: "application/json" }));
            formDate.append('file', this.fileData)
            let res = await this.$app.post('/command-type/update', formDate);
            if (res.data.code === 200) {
              this.$Message.success("操作成功");
            } else {
              this.$Message.error(res.data.msg);
            }
            this.editLoading = false;
            this.$refs["dataForm"].resetFields();
            this.dialogVisible = false;
            this.dialogMatrixVisible = false
            this.getCommandTypePage();
          }
        })
      } else {
        this.$Modal.confirm({
          title: '提示',
          content: '确认提交吗？',
          onOk: async () => {
            this.editLoading = true;
            let formDate = new FormData()
            formDate.append('commandType', new Blob([JSON.stringify(this.dataForm)], { type: "application/json" }));
            formDate.append('file', this.fileData)
            let res = await this.$app.post('/command-type/save', formDate);
            if (res.data.code === 200) {
              this.$Message.success("操作成功");
            } else {
              this.$Message.error(res.data.msg);
            }
            this.editLoading = false;
            this.$refs["dataForm"].resetFields();
            this.dialogVisible = false;
            this.dialogMatrixVisible = false
            this.getCommandTypePage();
          }
        })
      }

    },
    // 设备添加编辑提交事件
    submitEditForm () {
      // 清空data中的menters数据
      this.menters = this.$options.data().menters;
      // 根据ments中的数据改变格式加入到menters中
      for (var i = 0; i < this.ments.length; i++) {
        this.menters.push(this.ments[i].id + "$#$" + this.ments[i].devtion)
      }
      this.dataForm.deviceActionAlias = this.menters;
      this.dataForm.isLongConnection = this.dataForm.isLongConnection ? true : false
      if (this.isEditForm) {
        this.$refs["dataForm"].validate(valid => {
          if (valid) {
            this.$Modal.confirm({
              title: '提示',
              content: '确认提交吗？',
              onOk: async () => {
                this.editLoading = true;
                let formDate = new FormData()
                formDate.append('commandType', new Blob([JSON.stringify(this.dataForm)], { type: "application/json" }));
                formDate.append('file', this.fileData)
                let res = await this.$app.post('/command-type/update', formDate);
                if (res.data.code === 200) {
                  this.$Message.success("操作成功");
                } else {
                  this.$Message.error(res.data.msg);
                }
                this.editLoading = false;
                this.$refs["dataForm"].resetFields();
                this.dialogVisible = false;
                this.getCommandTypePage();
              }
            })
          }
        });
      } else {
        this.$refs["dataForm"].validate(valid => {
          if (valid) {
            this.$Modal.confirm({
              title: '提示',
              content: '确认提交吗？',
              onOk: async () => {
                this.editLoading = true;
                let formDate = new FormData()
                formDate.append('commandType', new Blob([JSON.stringify(this.dataForm)], { type: "application/json" }));
                formDate.append('file', this.fileData)
                let res = await this.$app.post('/command-type/save', formDate);
                if (res.data.code === 200) {
                  this.$Message.success("操作成功");
                } else {
                  this.$Message.error(res.data.msg);
                }
                this.editLoading = false;
                this.$refs["dataForm"].resetFields();
                this.dialogVisible = false;
                this.getCommandTypePage();
              }
            })
          }
        });
      }

    },
  }
}
</script>

<style lang="less" scoped>
.cancel {
  background-color: transparent;
  border: none;
}

.equipment {
  width: 100%;
  height: 100%;
}
</style>
