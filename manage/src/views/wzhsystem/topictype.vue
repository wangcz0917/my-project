<style lang="less">
.single-page-con {
  display: flex;
  flex-direction: column;
  .single-page {
    flex: 1;
  }
}
.topicDiv {
  height: 100%;
  & > .ivu-card {
    height: 100%;
    display: flex;
    flex-direction: column;
    & > .ivu-card-body {
      flex: 1;
      & > .ivu-row {
        height: 100%;
        display: flex;
      }
    }
  }
  .ivu-tree {
    width: 100%;
    display: inline-block;
    &.leftMenuTree {
      height: 100%;
      & > .ivu-tree-children {
        max-height: 675px;
        color: #495060 !important;
      }
    }
    ul {
      li {
        border-bottom: 1px #eee solid;
        margin: 0;
        position: relative;
        & > span:nth-child(2) {
          border-bottom: 1px #eee solid;
        }
      }
    }
    .btn {
      display: inline-block;
      width: 77%;
      cursor: pointer;
      padding: 4px 0px;
      & > span {
        & > span,
        & > i {
          padding: 10px 0;
        }
      }
    }
    .ivu-tree-arrow {
      color: #495060 !important;
    }
  }
  .addButton {
    font-size: 1em;
    margin-top: 8px;
  }

  .topicTabs {
    height: 100%;
    display: flex;
    flex-direction: column;
    .ivu-tabs-bar {
      margin-bottom: 0 !important;
      .ivu-tabs-tab {
        border-radius: 0 !important;
        background: #fff !important;
      }
      .ivu-tabs-tab-active {
        border-top: 1px solid #3399ff !important;
        position: relative;
        &:before {
          content: "";
          display: block;
          width: 100%;
          height: 1px;
          background: #3399ff;
          position: absolute;
          top: 0;
          left: 0;
        }
      }
    }
    .ivu-tabs-content {
      flex: 1;
      border-top: none;
      padding-top: 24px;
      .ivu-tabs-tabpane {
        border: 1px solid #dddee1;
        height: 100%;
        & > .ivu-card {
          height: 100%;
          & > .ivu-card-body {
            height: 100%;
          }
        }
      }
      .selectable {
        display: flex;
        flex-wrap: wrap;
      }
    }
  }
}
</style>
<template>
  <div class="topicDiv">
    <Card shadow="">
      <!--<p slot="title" style="height:34px; line-height:34px;">
                根节点
            </p>-->
      <Row :gutter="10">
        <Col span="5">
          <div class="leftMenuTree ivu-tree">
            <ul class="ivu-tree-children overY">
              <li
                v-for="(item, index) in expandData"
                :key="item.id"
                @click="toggleExpand(item, index)"
                class="ivu-tree-list"
              >
                <span class="btn" style="">
                  <span>
                    <Icon
                      type="android-list"
                      style="margin-right: 5px"
                      :color="actiIndex == index ? '#2d8cf0' : '#495060'"
                    />
                    <span
                      style="display: inline-block; padding: 0; font-size: 12px"
                      :style="{
                        color: actiIndex == index ? '#2d8cf0' : '#495060',
                      }"
                      >{{ item.name }}</span
                    >
                  </span>
                </span>
                <span>
                  <Tooltip trigger="hover" content="删除" placement="bottom">
                    <Button
                      icon="trash-b"
                      type="error"
                      size="small"
                      @click="delExpand(item.id)"
                    ></Button>
                  </Tooltip>
                </span>
              </li>
              <div v-if="expandData.length==0" style="text-align: center; margin-top: 20px;">暂无数据</div>
            </ul>
            <Button
              type="primary"
              style="margin-top: 10px; width: 100%"
              @click="addExpand"
              >添加</Button
            >
          </div>
          <!--删除提示框-->
          <Modal :mask-closable="false" v-model.trim="modal2" width="360">
            <p slot="header" style="color: #f60; text-align: center">
              <Icon type="information-circled"></Icon>
              <span>确认删除</span>
            </p>
            <div style="text-align: center">
              <p>删除后将无法恢复</p>
            </div>
            <div slot="footer">
              <Button
                type="error"
                size="large"
                long
                :loading="modal_loading"
                @click="delitem"
                >删除</Button
              >
            </div>
          </Modal>
        </Col>
        <Col span="19">
          <Tabs
            type="card"
            class="topicTabs"
            :animated="true"
            v-show="numTabs"
            v-model="nameActive"
          >
            <TabPane label="详细信息" name="name1">
              <div v-show="nameActive == 'name1'">
                <Card shadow="" style="width: 100%">
                  <Form
                    class="step-form"
                    ref="step"
                    :model="stepInfo"
                    :rules="stepInfoRules"
                    :label-width="100"
                  >
                    <FormItem label="类型名称：" prop="groupName">
                      <Input
                        placeholder="请输入类型名称"
                        v-model.trim="stepInfo.groupName"
                        type="text"
                      ></Input>
                    </FormItem>

                    <FormItem label="会议模式：" prop="groupUseType">
                      <Select v-model="stepInfo.groupUseType" style="width:200px">
                          <Option v-for="item in groupUseTypeList" :value="item.type" :key="item.type">{{ item.label }}</Option>
                      </Select>
                    </FormItem>

                    <FormItem label="是否默认：">
                      <i-switch v-model.trim="stepInfo.groupIsDefault" size="large">
                        <span :slot="true">是</span>
                        <span :slot="false">否</span>
                      </i-switch>
                    </FormItem>

                    <FormItem label="排序：">
                      <InputNumber :min="1" v-model.trim="stepInfo.groupSort"></InputNumber>
                    </FormItem>

                    <div
                      style="
                        margin: 10px;
                        overflow: hidden;
                        display: flex;
                        justify-content: flex-end;
                      "
                    >
                      <Button
                        style="width: 100px"
                        type="primary"
                        @click="editStepInfo()"
                        >保存</Button
                      >
                    </div>
                  </Form>
                </Card>
              </div>
            </TabPane>
            <TabPane label="字段管理" name="name2" :disabled="!stepInfo.groupId">
              <div v-show="nameActive == 'name2'">
                <Card shadow="" style="width: 100%">
                    <p slot="title" style="height: 34px; line-height: 34px">
                      <Button type="primary" icon="plus" @click="addSyllable"
                        >添加</Button
                      >
                      <!--搜索-->
                      <Input
                        v-model.trim="nameSearch"
                        placeholder="请输入字段名称"
                        style="float: right; width: 200px; top: 0"
                        @on-change="searchList"
                        @on-click="searchList"
                      >
                        <Button
                          slot="append"
                          icon="ios-search"
                          @click="searchList"
                        ></Button>
                      </Input>
                    </p>
                    <Table
                      border
                      :columns="tableColumns1"
                      :data="tableData1"
                      @on-selection-change="changeChose"
                    ></Table>

                    <!--底部功能栏-->
                    <Row
                      class="mainFooter"
                      type="flex"
                      align="middle"
                      justify="center"
                    >
                      <Col span="7">
                        <Row type="flex" justify="start" class="mainFooterL">
                          <Poptip
                            confirm
                            placement="top-start"
                            title="是否删除所选字段？"
                            @on-ok="ok"
                            @on-cancel="cancel"
                          >
                            <Button type="error" icon="trash-a" :disabled="this.endSelectData.length==0">删除</Button>
                          </Poptip>
                        </Row>
                      </Col>
                      <Col span="10">
                        <Row type="flex" justify="center" class="mainFooterC">
                          <!-- 文字描述 -->
                        </Row>
                      </Col>
                      <Col span="7">
                        <Row type="flex" justify="end" class="mainFooterR"> </Row>
                      </Col>
                    </Row>
                  </Card>
              </div>
            </TabPane>
          </Tabs>
          <Tabs
            type="card"
            class="topicTabs"
            :animated="false"
            v-show="numTabs2"
          >
            <TabPane label="添加字段信息">
              <Card shadow="" style="width: 100%">
                <Form
                  class="step-form"
                  ref="stepAdd"
                  :model="stepAdd"
                  :rules="stepAddRules"
                  :label-width="100"
                >
                  <FormItem label="字段名称：" prop="propertyName">
                    <Input
                      v-model.trim="stepAdd.propertyName"
                      type="text"
                      placeholder="请输入字段名称"
                    ></Input>
                  </FormItem>

                  <FormItem label="字段编号：" prop="propertyCode">
                    <Input
                      v-model.trim="stepAdd.propertyCode"
                      type="text"
                      placeholder="请输入字段编号"
                    ></Input>
                  </FormItem>

                  <FormItem label="字段类型：" prop="propertyType">
                    <Select
                      v-model.trim="stepAdd.propertyType"
                      placeholder="请选择类型"
                    >
                      <Option
                        v-for="item in syllableTypeList"
                        :value="item.value"
                        :key="item.value"
                        >{{ item.label }}</Option
                      >
                    </Select>
                  </FormItem>
                  
                  <FormItem label="数据源：">
                    <Input
                      v-model.trim="stepAdd.propertySourceData"
                      type="text"
                      placeholder="请输入数据源"
                    ></Input>
                  </FormItem>
                </Form>
                <div
                  style="
                    margin: 10px;
                    overflow: hidden;
                    display: flex;
                    justify-content: space-between;
                  "
                >
                  <Button @click="back">返回</Button>
                  <Button type="primary" @click="saveSyllable()"
                    >保存</Button
                  >
                </div>
              </Card>
            </TabPane>
          </Tabs>
        </Col>
      </Row>
    </Card>
  </div>
</template>
<script>
export default {
  data() {
    return {
      nameActive:"name1",
      groupUseTypeList:[
        {
          type:1,
          label:"会议模式"
        },
        {
          type:2,
          label:"议题模式"
        }
      ],
      actiIndex: -1,
      modal2: false, //删除树目录节点时,显示、隐藏删除弹窗
      modal_loading: false, //删除树目录节点时，开启、关闭按钮加载状态
      //字段管理
      numTabs: true, //详细信息标签页
      numTabs2: false, //添加字段信息标签页
      selectTree: false, //显示、隐藏添加议题类型中的树目录
      //详细信息表单验证
      stepInfo: {
        groupId: 0,
        groupName: "",
        groupIsDefault: false,
        groupSort: 1,
        groupUseType:1,
      },
      stepInfoRules: {
        groupName: [
          { required: true, trigger: "blur", message: "请输入类型名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
      },
      //添加议题类型表单验证
      stepInfoTopic: {
        pkid: 0,
        parnetID: 0,
        parnetNode: "根节点",
        nodeTypeName: "",
        switch: false,
        sort: 99,
      },
      stepInfoTopicRules: {
        nodeTypeName: [
          { required: true, trigger: "blur", message: "请输入类型名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
      },
      expandId: "",
      nameSearch: "", //搜索
      //表格数据
      tableData1: [],
      //表格表头
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "字段名称",
          key: "name",
          minWidth: 281,
        },
        {
          title: "编号",
          key: "code",
          minWidth: 281,
        },
        {
          title: "字段类型",
          key: "syllableType",
          minWidth: 280,
          render: (h, params) => {
            const row = params.row;
            let text = "";
            switch (row.type) {
              case 1:
                text = "字符串";
                break;
              case 2:
                text = "整型";
                break;
              case 3:
                text = "浮点型";
                break;
              case 4:
                text = "时间类型";
                break;
              case 5:
                text = "时间域";
                break;
              case 6:
                text = "文本域";
                break;
              case 7:
                text = "布尔型";
                break;
            }
            return h("div", text);
          },
        },
        {
          title: "排序",
          key: "sort",
          minWidth: 280,
        },
        {
          title: "操作",
          key: "action",
          width: 100,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "修改",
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
                        this.numTabs2 = true;
                        this.numTabs = false;
                        const row  = params.row;
                        this.stepAdd = {
                          propertyCode: row.code,
                          propertySourceData: row.dataSourceData,
                          propertyName: row.name,
                          propertySort: row.sort,
                          propertyType: Number(row.type),
                          propertyId: row.id,
                          groupId: this.stepInfo.groupId,
                        }
                      },
                    },
                  }),
                ]
              ),
            ]);
          },
        },
      ],
      //添加字段信息
      stepAdd: {
        pkid: 0,
        propertyId: null,
        groupId:"",
        propertyName: "",
        propertyCode: "",
        propertyType: 1,
        propertySort: 99,
        propertySourceData: "",
      },
      //添加字段信息表单验证
      stepAddRules: {
        propertyName: [
          { required: true, trigger: "blur", message: "请输入字段名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        propertyCode: [
          { required: true, message: "请输入字段编号", trigger: "blur" },
        ],
      },
      //字段类型
      syllableTypeList: [
        {
          value: 1,
          label: "字符串",
        },
        {
          value: 2,
          label: "整形",
        },
        {
          value: 3,
          label: "浮点型",
        },
        {
          value: 4,
          label: "时间类型",
        },
        {
          value: 5,
          label: "时间域",
        },
        {
          value: 6,
          label: "文本域",
        },
        {
          value: 7,
          label: "布尔型",
        },
      ],
      tableDataIndex: 0, //编辑字段信息的index
      endSelectData: [],
      expandData: [], // 拓展列表数据
    };
  },
  methods: {
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    getGroupList() {
      this.$app
        .post("/extend/field/groupList",{})
        .then((res) => {
          if (res.data.code == 0) {
            this.expandData = res.data.data;
            let flag = true;
            this.expandData.map((item,index)=>{
              if (item.id == this.stepInfo.groupId) {
                flag = false;
                this.toggleExpand(item,index)
              }
            })

            if (flag && this.expandData.length>0) {
              this.toggleExpand(this.expandData[0],0)
            }
          }
        });
    },
    // 拓展详情
    toggleExpand(data, i) {
      this.stepInfo = {
        groupId: data.id,
        groupName: data.name,
        groupIsDefault: data.isDefault,
        groupSort: data.sort,
        groupUseType: data.useType
      }
      this.actiIndex = i;

      this.searchList();
    },
    // 删除拓展信息
    delExpand(id) {
      this.modal2 = true;
      this.expandId = id;
    },
    // 编辑拓展详细信息
    editStepInfo() {
      this.$refs["step"].validate((valid) => {
        if (valid) {
          this.$app.post("/extend/field/saveGroup", this.stepInfo).then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("保存成功");
              this.stepInfo.groupId = res.data.data.id;
              this.getGroupList();
            } else {
              this.$Message.error(res.data.msg);
            }
          });
        }
      })
    },
    //删除提示
    delitem() {
      this.modal_loading = true;
      this.$app
        .post("/extend/field/deleteGroup", { groupIds: [this.expandId] })
        .then((res) => {
          this.modal_loading = false;
          this.modal2 = false;
          if (res.data.code == 0) {
            this.getGroupList();

            this.$Message.success(res.data.msg);
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //添加字段
    addSyllable() {
      this.numTabs = false;
      this.numTabs2 = true;
      this.stepAdd = {
        pkid: 0,
        propertyId: "",
        groupId: this.stepInfo.groupId,
        propertyName: "",
        propertyCode: "",
        propertyType: 1,
        propertySort: 99,
        propertySourceData: "",
      }
    },
    //保存添加、编辑字段
    saveSyllable() {
      this.$refs["stepAdd"].validate((valid) => {
        if (valid) {
          this.$app
            .post("/extend/field/saveProperty", this.stepAdd )
            .then((res) => {
              if (res.data.code == 0) {
                this.numTabs = true;
                this.numTabs2 = false;
                this.searchList();
              }
            })
        }
      });
    },
    //返回
    back() {
      this.numTabs = true;
      this.numTabs2 = false;
      this.$refs["stepAdd"].resetFields();
    },
    //添加信息拓展
    addExpand() {
      this.stepInfo = {
        groupId: "",
        groupName: "",
        groupIsDefault: false,
        groupSort: 1,
        groupUseType: 1
      }
      this.actiIndex = -1;
      this.numTabs = true;
      this.numTabs2 = false;
      this.nameActive = "name1";
    },
    //选择删除表格
    ok() {
      if (this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
      } else {
        let delIds = [];
        for (let i = 0; i < this.endSelectData.length; i++) {
          delIds.push(this.endSelectData[i].id);
        }
        this.$app
          .post("/extend/field/deleteProperties", { propertyIds: delIds })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.searchList();
              this.endSelectData = [];
            } else {
              this.$Message.error("删除失败");
            }
          });
      }
    },
    //取消删除表格
    cancel() {
      this.endSelectData = [];
    },
    //搜索
    searchList() {
      this.$app
        .post("/extend/field/propertyList", {
          search: this.nameSearch,
          groupId: this.stepInfo.groupId,
        })
        .then((res) => {
          this.tableData1 = res.data.data;
        });
    },
  },
  mounted() {
    this.getGroupList();
  },
};
</script>
