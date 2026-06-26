<style lang="less">
.importDataModal {
  .ivu-modal-body {
    .ivu-table-wrapper {
      .ivu-table {
        .ivu-table-body {
          max-height: 600px;
          overflow-y: auto;
          overflow-x: auto;

          &::-webkit-scrollbar-track {
            background: #eee;
            border-radius: 5px;
          }

          &::-webkit-scrollbar {
            width: 10px;
            height: 1px;
            border-radius: 5px;
          }

          &::-webkit-scrollbar-thumb {
            background: #ccc;
            border-radius: 5px;
          }
        }
      }
    }
  }
}

.nameData {
  display: flex;
  flex-wrap: wrap;

  .nameItem {
    margin-right: 1%;
  }
}

.homeModalCard {
  height: 100px;
  overflow: hidden;
  width: 180px;
  display: inline-block;
  background-color: #f9fafc;
  border: 1px solid #e8eaec;
  border-radius: 4px;
  cursor: pointer;
  text-align: center;
  padding-top: 21px;

  &:hover {
    border: 1px solid #2d8cf0;
  }

  p {
    margin-top: 10px;
  }
}
</style>
<style lang="less" scoped>
.controlAuthorization{
  /deep/.ivu-table-column-center{
    .ivu-table-cell{
      &>span{
        display: block !important;
      }
    }
  }
}
.overY{
  display: flex;
  flex-direction: column;

  /deep/.ivu-card-body{
    flex: 1;
    overflow: auto;

  }

  .easyTree{
    overflow: auto;
    height: 100%;

    /deep/.vue-recycle-scroller__item-wrapper{
      overflow: visible;
    }
    /deep/.el-tree-node__content{
      display: flex;
      align-items: center;
    }
    .leftMenuTree{
      cursor: pointer;
      white-space: nowrap;
      margin-left: 5px;
    }
    .MenuTreeActive{
      color: #2d8cf0;
    }
  }
}

.demo-upload-list {
  display: inline-block;
  width: 60px;
  height: 60px;
  text-align: center;
  line-height: 60px;
  border: 1px solid transparent;
  border-radius: 4px;
  overflow: hidden;
  background: #fff;
  position: relative;
  box-shadow: 0 1px 1px rgba(0, 0, 0, 0.2);
  margin-right: 4px;
  float: left;
}
.demo-upload-list img {
  width: 100%;
  height: 100%;
}
.demo-upload-list-cover {
  display: none;
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  right: 0;
  background: rgba(0, 0, 0, 0.6);
}
.demo-upload-list:hover .demo-upload-list-cover {
  display: block;
}
.demo-upload-list-cover i {
  color: #fff;
  font-size: 20px;
  cursor: pointer;
  margin: 0 2px;
}

.formFace{
  .ivu-form-item-content{
    display: flex;
    flex-wrap: wrap;
    align-items: center;
  }
  .demo-upload-list{
    margin-bottom: 5px;
  }
}

</style>
<template>
  <div class="h100" style="min-width: 1400px;">
    <Row type="flex" justify="center" class="advanced-router h100">
      <Col span="4">
        <Card shadow="" class="overY" >
          <p slot="title" style="height: 34px; line-height: 34px">组织架构</p>
          <!-- <Tree
            class="leftMenuTree"
            :data="deptTreeData"
            @on-select-change="getUsersByDept"
            empty-text="请先添加部门！"
          ></Tree> -->

          <iviewScroll
            height="630"
            ref="iviewScroll"
            :isShowBtn=false
            :isBtnType=true
            @getItemId="getUsersByDept"
          ></iviewScroll>

        </Card>
      </Col>
      <Col span="20" >
        <Card shadow="" class="h100" style="margin-left: 10px;">
          <Row slot="title" class="mainHeader">
            <Col span="16">
              <Row type="flex" justify="start" class="mainHeaderL">
                <span class="ivu-upload">
                  <div class="ivu-upload ivu-upload-select" style="white-space: nowrap;">
                    <Button type="warning" 
                      @click="okAuthorize" 
                      v-if="isSqAdmin && $misc.getSecrecySystem()" 
                      icon="android-checkbox-outline"
                      :loading="authorizeLoading"
                    >
                      一键授权
                    </Button>
                    <Button 
                      type="primary"  
                      @click="addUser"
                      v-if="!isSqAdmin"
                    >添加</Button
                    >
                    <Button
                      type="primary"
                      style="display: inline-block; margin-left: 10px"
                      @click="morPathModal = true"
                      v-if="!isSqAdmin"
                      >导入人员
                    </Button>

                    <!-- <Button
                      v-if="isSqAdmin"
                      type="primary"
                      style="display: inline-block; margin-left: 10px"
                      icon="android-arrow-down"
                      @click="unbindSecureLogin"
                      >解除安全登录</Button> -->

                    <Button
                      type="primary"
                      style="display: inline-block; margin-left: 10px"
                      @click="importFaceZipModal = true"
                      v-if="!isSqAdmin && isShowFaceRecognition"
                    >导入人脸压缩包
                    </Button>

                    <!-- <Button type="primary" @click="connQYwechat" style="display: inline-block; margin-left: 10px">同步企微人员</Button>
                    <Button
                      type="primary"
                      style="display: inline-block; margin-left: 10px"
                      @click="synchronizeDingUser"
                      >同步钉钉人员</Button
                    >
                     <Button type="primary" style="display: inline-block; margin-left: 10px">清理禁用用户</Button> -->
                  </div>
                  <form enctype="multipart/form-data" name="form1" style="display:inline-block">
                    <input
                      type="file"
                      ref="importUserForm"
                      style="display:none"
                      accept=".zip"
                      @change="importUserFormCliek($event)"
                    />
                  </form>
                  <form
                    enctype="multipart/form-data"
                    name="form1"
                    id="importUserForm"
                  >
                    <input
                      id="inputFile"
                      type="file"
                      ref="file"
                      style="display: none"
                      accept=".xls, .xlsx"
                      @change="getFile($event)"
                    />
                  </form>
                </span>
              </Row>
            </Col>
            <Col span="8">
              <Row type="flex" justify="end" class="mainHeaderR">
                <!--搜索-->
                <div style="white-space: nowrap;">
                  <Select
                    v-model.trim="userType"
                    transfer
                    style="width: 150px"
                    @on-change="searchList"
                    placeholder="请选择身份"
                  >
                    <Option value="4">普通人员</Option>
                    <Option value="64">临时人员</Option>
                  </Select>
                  <Select
                    v-model.trim="userStatus"
                    style="width: 150px"
                    @on-change="searchList"
                    clearable
                    placeholder="人员状态"
                  >
                    <Option :value="item.value" v-for="item in userStatusList" :key="item.value">{{ item.name }}</Option>
                  </Select>
                  <Input
                    v-model.trim="userSearch"
                    placeholder="请输入昵称/名称查询"
                    style="width: 150px"
                    @on-change="searchList"
                    clearable
                  />
                </div>
              </Row>
            </Col>
          </Row>
          <DragableTable
            :tableHeight="tableHeight"
            ref="T1"
            v-model="tableData1"
            :columns-list="$misc.getSecrecySystem() ? tableColumnsWithEncrypt : tableColumns1"
            @on-selection-change="changeChose"
            stripe
            :nodragable= false
          ></DragableTable>
          <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
              <Row type="flex" justify="start" class="mainFooterL">
                <Poptip
                  confirm
                  placement="top-start"
                  title="是否删除所选用户？"
                  @on-ok="ok"
                  @on-cancel="cancel"
                >
                  <Button type="error" :disabled="endSelectData.length==0" v-if="!isSqAdmin" icon="trash-a">删除</Button>
                </Poptip>
              </Row>
            </Col>
            <Col span="7">
              <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
                用户可通过表单、表格等多种方式添加用户，对用户进行组织结构、密码等设置
              </Row>
            </Col>
            <Col span="10">
              <Row type="flex" justify="end" class="mainFooterR">
                <Page
                  :total="dataTotal"
                  :current="currentPage"
                  :pageSize="pageSize"
                  @on-change="changePage"
                  show-sizer
                  @on-page-size-change="changePageSize"
                  :page-size-opts="pageSizeOpts"
                ></Page>
              </Row>
            </Col>
          </Row>
        </Card>
      </Col>
    </Row>

    <Modal
      :mask-closable="false"
      v-model="morPathModal"
      title="功能选择"
      width="460"
      class="morPathModal"
      :footer-hide="true"
    >
      <Row>
        <Col
          span="12"
          v-for="item in morPathData"
          :key="item.text"
          style="text-align: center"
        >
          <div class="homeModalCard" @click="morPathJumps(item.id)">
            <Icon :type="item.icon" size="25"></Icon>
            <p>{{ item.text }}</p>
          </div>
        </Col>
      </Row>
    </Modal>


    <!-- 导入人脸 -->
    <Modal
      :mask-closable="false"
      v-model="importFaceZipModal"
      title="功能选择"
      width="460"
      class="importFaceZipModal"
      :footer-hide="true"
    >
      <Row>
        <Col
          span="12"
          v-for="item in importFaceZipModalData"
          :key="item.text"
          style="text-align: center"
        >
          <div class="homeModalCard" @click="importFaceJumps(item.id)">
            <Icon :type="item.icon" size="25"></Icon>
            <p>{{ item.text }}</p>
          </div>
        </Col>
      </Row>
    </Modal>

    <!-- 人脸压缩包上传成功后筛选数据 -->
    <Modal
      :mask-closable="false"
      v-model="importDataFaceModal"
      title="导入数据选择"
      class="importDataModal"
      width="845"
    >
      <Table
        :data="importFaceData"
        :columns="importFaceColumn"
        @on-selection-change="changeImportUserFace"
      ></Table>
      <div slot="footer">
        <!-- <Button type="warning" size="large"  @click="anewIpo">重新上传</Button> -->
        <Button type="primary" size="default" @click="affirmIpoFace">确认导入</Button>
      </div>
    </Modal>

    <Modal :mask-closable="false"
           v-model.trim="isPubModal"
           width="460"
           class-name="vertical-center-modal"
    >
      <p slot="header" style="color:#2d8cf0;">
        <Icon type="information-circled"></Icon>
        <span>上传人脸识别照</span>
      </p>
      <upload-files
        ref="uploadWhiteBoard"
        name="图片"
        :formatArr="[4]"
        :multiple="false"
        @beforeUpload="faceHandleUpload"
        :editData="editData"
        @onRemove="handleRemove"
        :max-size="2048"
        :formatData="formatData"
      ></upload-files>
      <div slot="footer">
        <Button type="text" @click="isPubModal=false">取消</Button>
        <Button type="primary" @click="pubModalOk">确定</Button>
      </div>
    </Modal>


    <Modal
      :mask-closable="false"
      v-model="importDataModal"
      title="导入数据选择"
      class="importDataModal controlAuthorization"
      :width="$misc.getSecrecySystem() ? 1050 : 956"
    >
      <Table
        :data="importData"
        :columns="$misc.getSecrecySystem() ? importColumnWithEncrypt : importColumn"
        @on-selection-change="changeImportUser"
      ></Table>
      <div slot="footer">
        <!-- <Button type="warning" size="large"  @click="anewIpo">重新上传</Button> -->
        <Button
          type="primary"
          size="default"
          @click="affirmIpo"
          :loading="importLoading"
          >确认导入</Button
        >
      </div>
    </Modal>

    <!--<DragableTable-->
    <!--v-model.trim="tableData1"-->
    <!--:columns-list="tableColumns1"-->
    <!--@on-end="changeList"-->
    <!--:tableLoading="tableLoading"-->
    <!--@on-selection-change="changeChose"-->
    <!--@on-select-all="selectAll"-->
    <!--&gt;</DragableTable> -->

    <!--删除提示框-->
    <Modal :mask-closable="false" v-model.trim="modal2" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后用户将无法恢复</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          size="large"
          long
          :loading="modal_loading"
          @click="del"
          >删除</Button
        >
      </div>
    </Modal>
    <!--重置密码提示框-->
    <Modal
      :mask-closable="false"
      :width="450"
      v-model.trim="userRefresh"
      title="重置密码"
      @on-cancel="cancelModal"
    >
      <!--label-width="85"-->
      <Form
        ref="formInline"
        :model="formInline"
        :rules="ruleInline"
        :label-width="85"
      >
        <FormItem label="人员名称：">
          <Input
            type="text"
            v-model.trim="formInline.userName"
            placeholder="userName"
            disabled
          >
            <!--<Icon type="ios-person-outline" slot="prepend"></Icon>-->
          </Input>
        </FormItem>
        <FormItem label="用户名：">
          <Input
            type="text"
            v-model.trim="formInline.userCode"
            placeholder="userCode"
            disabled
          >
            <!--<Icon type="ios-person-outline" slot="prepend"></Icon>-->
          </Input>
        </FormItem>
        <FormItem prop="passWord" label="密码：">
          <Input
            type="password"
            v-model.trim="formInline.passWord"
            :maxlength="255"
            placeholder="密码"
          >
            <!--<Icon type="ios-locked-outline" slot="prepend"></Icon>-->
          </Input>
        </FormItem>
        <FormItem prop="passWord2" label="确认密码：">
          <Input
            type="password"
            v-model.trim="formInline.passWord2"
            :maxlength="255"
            placeholder="确认密码"
          >
            <!-- <Icon type="ios-locked-outline" slot="prepend"></Icon>-->
          </Input>
        </FormItem>
        <FormItem style="display: none">
          <Button id="passwordBtn" type="primary">Signin</Button>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text" @click="cancelModal">取消</Button>
        <Button type="primary" size="large" @click="handleSubmit">保存</Button>
      </div>
    </Modal>

    <!--修改角色提示框-->
    <Modal
      :mask-closable="false"
      :width="(roleList.length<2?2:roleList.length)*160"
      v-model.trim="userIsAdmin"
      title="修改角色"
    >
      <Form ref="roleSelect" :model="roleSelect" :rules="roleSelectRules">
        <FormItem label="人员名称：">
          <!--<p class="userName">{{roleSelect.userName}}</p>-->
          <p class="">{{ roleSelect.userName }}</p>
        </FormItem>
        <FormItem label="选择角色：">
          <CheckboxGroup v-model.trim="roleSelect.roleName">
            <Checkbox v-for="it in roleList" :label="it.pkid" :key="it.pkid"
              >{{ it.rName }}
            </Checkbox>
          </CheckboxGroup>
        </FormItem>
        <FormItem label="批量修改："
                  v-if="endSelectData.length!=0 && (endSelectData.length!=1 || saveIdCon.indexOf(setId) ==-1)">
          <Checkbox v-model="single">是</Checkbox>
        </FormItem>
        <FormItem label="批量人员：" v-if="single">
          <div class="nameData">
            <div v-for="(es,index) in endSelectData" :key="index" class="nameItem">
              <div v-if="es.pkid!=setId">{{ es.nickname }}&nbsp;&nbsp;</div>
            </div>
          </div>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="primary" size="large" @click="roleOK">保存</Button>
      </div>
    </Modal>

    <Modal
      v-model="recordModal"
      width="685"
      title="登录错误超过次数"
      class="recordModalStyle"
      @on-ok="recordModal = false"
    >
      <Table stripe :columns="recordColumns" :data="recordData"></Table>
    </Modal>

    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="userStatusEnums">
    </AuthorizeModal>

  </div>
</template>
<script>
// import DragableTable from "../main-components/dragableTable.vue";
import DragableTable from "@/components/dragable-table/dragable-table";
// import VueEasyTree from "@/components/vue-easy-tree";
import iviewScroll from "@/components/iviewScroll/iviewScroll";
import UploadFiles from '@/components/upload-files/upload-files';
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
import Cookies from "js-cookie";
export default {
  components: {
    DragableTable,
    // VueEasyTree,
    iviewScroll,
    UploadFiles,
    AuthorizeModal
  },
  data() {
    const validatePassCheck = (rule, value, callback) => {
      if (value !== this.formInline.passWord) {
        callback(new Error("两次密码输入不一致，请确认后重试!"));
      } else {
        callback();
      }
    };
    return {
      tableHeight: window.tableHeight,
      props:{                // 部门数据格式
        children: 'children',
        label: 'title'
      },
      single: false,
      userId: "",
      userBindStatus:null, //是否绑卡默认所有
      importLoading: false,
      morPathModal: false,
      importDataModal: false, // 导入人员模态框
      deptId: null,
      dataTotal: 0, // 总条数
      currentPage: 1, // 当前页
      pageSize: 50, // 页面显示条数
      pageSizeOpts:[10,20,30,40,50,200],
      userRefresh: false, // 隐藏重置密码弹框
      userSearch: "",
      userType: '4',
      userBindStatus:null, //是否绑卡默认所有
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      modal2: false,
      modal_loading: false,
      tableLoading: true,
      // data1: this.mockTableData1(),
      tableData1: [],
      morPathData: [
        //跳转数据
        {id: 1, text: "下载模板", icon: "android-download"},
        {id: 2, text: "导入人员", icon: "android-people"},
      ],
      importData: [],
      importSuccessData: [],
      saveIdCon:[],
      importColumn: [
        {
          type: "selection",
          align: "center",
          width: 60,
        },

        {
          title: "状态",
          align: "center",
          key: "isSucceed",
          width: 140,
          render: (h, params) => {
            const row = params.row;
            const color = row.isSucceed ? "blue" : "red";
            const text = row.isSucceed ? "验证成功" : "验证失败";

            if (row.isSucceed) {
              return h(
                "Tag",
                {
                  props: {
                    type: "dot",
                    color: color,
                  },
                },
                text
              );
            } else {
              return h(
                "Poptip",
                {
                  props: {
                    trigger: "hover",
                    // title: params.row.portrayal.length + 'portrayals',
                    placement: "bottom",
                  },
                },
                [
                  h(
                    "Tag",
                    {
                      props: {
                        type: "dot",
                        color: color,
                      },
                    },
                    text
                  ),
                  h(
                    "div",
                    {
                      slot: "content",
                    },
                    [h("span", row.errorMsg)]
                  ),
                ]
              );
            }
          },
        },

        {
          title: "人员名称",
          align: "center",
          key: "name",
          width: 100,
        },
        {
          title: "人员账户",
          align: "center",
          key: "userCode",
          width: 100,
        },
        {
          title: "隶属公司",
          align: "center",
          key: "company",
          width: 100,
        },
        {
          title: "部门",
          align: "center",
          key: "dpts",
          width: 100,
        },
        {
          title: "职位",
          align: "center",
          key: "grouprank",
          width: 100,
        },
        {
          title: "职务名称",
          align: "center",
          key: "userRank",
          width: 100,
        },
        {
          title: "手机号",
          align: "center",
          key: "phone",
          width: 120,
        },
      ],
      importColumnWithEncrypt: [
        {
          type: "selection",
          align: "center",
          width: 60,
        },

        {
          title: "状态",
          align: "center",
          key: "isSucceed",
          width: 140,
          render: (h, params) => {
            const row = params.row;
            const color = row.isSucceed ? "blue" : "red";
            const text = row.isSucceed ? "验证成功" : "验证失败";

            if (row.isSucceed) {
              return h(
                "Tag",
                {
                  props: {
                    type: "dot",
                    color: color,
                  },
                },
                text
              );
            } else {
              return h(
                "Poptip",
                {
                  props: {
                    trigger: "hover",
                    // title: params.row.portrayal.length + 'portrayals',
                    placement: "bottom",
                  },
                },
                [
                  h(
                    "Tag",
                    {
                      props: {
                        type: "dot",
                        color: color,
                      },
                    },
                    text
                  ),
                  h(
                    "div",
                    {
                      slot: "content",
                    },
                    [h("span", row.errorMsg)]
                  ),
                ]
              );
            }
          },
        },

        {
          title: "人员名称",
          align: "center",
          key: "name",
          width: 100,
        },
        {
          title: "人员账户",
          align: "center",
          key: "userCode",
          width: 100,
        },
        {
          title: "隶属公司",
          align: "center",
          key: "company",
          width: 100,
        },
        {
          title: "部门",
          align: "center",
          key: "dpts",
          width: 100,
        },
        {
          title: "职位",
          align: "center",
          key: "grouprank",
          width: 100,
        },
        {
          title: "职务名称",
          align: "center",
          key: "userRank",
          width: 100,
        },
        {
          title: "手机号",
          align: "center",
          key: "phone",
          width: 120,
        },
        {
          title: "人员密级",
          align: "center",
          key: "encryptLevel",
          width: 100,
        },
      ],
      allCellSec: false, // 表格全选
      tableColumns1: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled: this.tableData1.filter((item) => !item.isPermission).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    if (!item.isPermission) {
                      item._checked = value;
                      if (value) {
                        this.endSelectData.push(item);
                      }
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h("Tooltip",
              {
                props: {
                  transfer: true,
                  content: "没有操作权限",
                  placement: "right",
                  disabled: !params.row.isPermission,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row.isPermission,
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData1[params.index]._checked = params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                        this.saveIdCon.push(params.row.pkid);
                      } else {
                        this.removeChose(params.row);
                        if(this.saveIdCon.indexOf(params.row.pkid)!=-1){
                          this.saveIdCon.splice(this.saveIdCon.indexOf(params.row.pkid), 1);
                        }
                      }
                      let flag = true; //默认全部选中
                      //判断全选
                      this.tableData1.forEach((item) => {
                        if (!item._checked && !item.isPermission) {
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
          title: "人员昵称",
          key: "nickname",
          width: 200,
          // sortable: true,
          ellipsis: true, // 超出宽度部分省略
        },
        {
          title: "人员名称",
          key: "userName",
          width: 200,
          // sortable: true,
          ellipsis: true,
        },
        {
          title: "隶属公司",
          key: "company",
          minWidth: 180,
          // sortable: true,
          ellipsis: true,
        },
        /*{
          title: "人员职位",
          minWidth: 200,
          key: "userRank",
          // sortable: true
        },*/
        {
          title: "人员角色",
          minWidth: 150,
          key: "roleNameStr",
          // ellipsis: true,
        },
        {
          title: "面部识别照（张）",
          key: "faceNum",
          minWidth: 130,
          render: (h, params) => {
            let marketType = params.row.faceDiscernCount;
            let colors = "";
            if (marketType == undefined || marketType == "0") {
              marketType = "未上传";
              colors = "red";
            } else {
              marketType = "已上传（" + marketType + "）";
              colors = "#515a6e";
            }
            return h(
              "span",
              {
                style: {
                  color: colors
                }
              },
              marketType
            );
          }
        },
        {
          title: "人员状态",
          key: "userStatus",
          minWidth: 85,
          render: (h, params) => {
            let text = "";
            let color = "";
            switch (params.row.userStatus) {
              // 正常
              case this.userStatusEnums.normal.value:
                text = this.userStatusEnums.normal.name;
                color = "#19be6b";
                break;

              // 禁用
              case this.userStatusEnums.disable.value:
                text = this.userStatusEnums.disable.name;
                color = "#ed3f14";
                break;

              // 已锁定
              case this.userStatusEnums.lock.value:
                text = this.userStatusEnums.lock.name;
                color = "#ed3f14";
                break;

              // 待授权
              case this.userStatusEnums.authorizing.value:
                text = this.userStatusEnums.authorizing.name;
                color = "#f90";
                break;

              // 授权拒绝
              case this.userStatusEnums.unauthorized.value:
                text = this.userStatusEnums.unauthorized.name;
                color = "#ed3f14";
                return h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: params.row.authorizedRemark,
                      placement: "top",
                    },
                  },
                  [
                    h("span" ,
                      {
                        style: {
                          color: color,
                        },
                      },
                      text
                    ),
                  ]
                )
                break;
            
              default:
                break;
            }

            return h("span",
              {
                style: {
                  color: color,
                },
              },
              text
            );
          }
        },
        {
          title: "操作",
          key: "action",
          width: 350,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "warning",
                  icon: "android-checkbox-outline",
                  size: "small",
                  disabled: params.row.userStatus != this.userStatusEnums.authorizing.value,   // 不是待授权则禁用按钮
                },
                style: {
                  margin: "0 2px",
                  // 判断是否是指定的管理员
                  display: this.isSqAdmin && this.$misc.getSecrecySystem()? 'inline-block' : 'none'
                },
                on: {
                  click: () => {
                    // this.authModal = true
                    // this.formValidate.userIds = [params.row.pkid];

                    let query = {id: params.row.pkid};
                    this.$router.push({
                      name: "user_edit",
                      query: query,
                    });
                  },
                },
              },'授权'),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "解除安全登录",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "android-arrow-down",
                      size: "small",
                      disabled: params.row.userStatus != this.userStatusEnums.lock.value,   // 不是已锁定则禁用按钮
                    },
                    style: {
                      margin: "0 2px",
                      display: this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.$Modal.confirm({
                          title: '解除',
                          content: '<p>确认解除此用户的禁用状态？</p>',
                          onOk: () => {
                            this.formValidate = {
                              userIds: [params.row.pkid],
                              status: this.userStatusEnums.normal.value,
                              authorizedRemark: '',
                            }
                            this.changeUserStatus();
                          },
                          onCancel: () => {
                          }
                        });
                      },
                    },
                  },'解除'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid ? "没有操作权限" : "修改人员信息",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                      disabled: (params.row.userStatus == this.userStatusEnums.authorizing.value) ||
                      ((params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid) || this.userType==64)
                    },
                    style: {
                      margin: "0 2px",
                      display: this.isSqAdmin ? 'none' : 'inline-block'
                    },
                    on: {
                      click: () => {
                        if (params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid) {
                          this.$Message.warning('没有操作权限');
                          return;
                        }
                        //console.log(params.row)
                        let query = {id: params.row.pkid};
                        this.$router.push({
                          name: "user_edit",
                          query: query,
                        });
                      },
                    },
                  },'修改'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "重置密码",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "refresh",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && this.userType!=64 && !this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        var userInfo = {
                          pkid: params.row.pkid,
                          userName: params.row.userName,
                          userCode: params.row.userCode,
                          passWord: "",
                          passWord2: "",
                          encryptLevel: params.row.encryptLevel,
                        };

                        this.formInline = userInfo;
                        this.userRefresh = true;
                      },
                    },
                  },'密码'),
                ]
              ),

              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "人脸识别照",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "android-happy",
                      size: "small",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && this.userType!=64 && !this.isSqAdmin && this.isShowFaceRecognition? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.addPubClick(params.row.pkid);
                      },
                    },
                  },'识别'),
                ]
              ),

              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid ? "没有操作权限" : "绑定/解绑",
              //       placement: "top",
              //     },
              //   },
              // ),

              h(
                "Tooltip",
                {
                  props: {
                    content: "修改角色",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "person",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && this.userType!=64 && !this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.setId = params.row.pkid;
                        this.getAdminRole();
                      },
                    },
                  },'角色'),
                ]
              ),

            ]);
          },
        },
      ],
      tableColumnsWithEncrypt: [
        {
          renderHeader: (h, params) => {
            return h("Checkbox", {
              props: {
                value: this.allCellSec,
                disabled: this.tableData1.filter((item) => !item.isPermission).length == 0,
              },
              on: {
                "on-change": (value) => {
                  this.allCellSec = !this.allCellSec;
                  this.endSelectData = [];
                  this.tableData1.forEach((item) => {
                    if (!item.isPermission) {
                      item._checked = value;
                      if (value) {
                        this.endSelectData.push(item);
                      }
                    }
                  });
                },
              },
            });
          },
          width: 60,
          align: "center",
          render: (h, params) => {
            return h("Tooltip",
              {
                props: {
                  transfer: true,
                  content: "没有操作权限",
                  placement: "right",
                  disabled: !params.row.isPermission,
                },
              },
              [
                h("Checkbox", {
                  props: {
                    value: params.row._checked,
                    disabled: params.row.isPermission,
                  },
                  on: {
                    "on-change": (value) => {
                      //与数据双向绑定
                      params.row._checked = value;
                      this.tableData1[params.index]._checked = params.row._checked;
                      if (value) {
                        this.addChose(params.row);
                      } else {
                        this.removeChose(params.row);
                      }
                      let flag = true; //默认全部选中
                      //判断全选
                      this.tableData1.forEach((item) => {
                        if (!item._checked && !item.isPermission) {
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
          title: "人员昵称",
          key: "nickname",
          width: 200,
          // sortable: true,
          ellipsis: true, // 超出宽度部分省略
        },
        {
          title: "人员名称",
          key: "userName",
          width: 200,
          // sortable: true,
          ellipsis: true,
        },
        {
          title: "人员密级",
          key: "encryptLevel",
          width: 100,
          // sortable: true,
          ellipsis: true,
          render: (h, params) => {

            var encryptLevel = params.row.encryptLevel;
            var encryptLevelName=''
            this.$store.commit("judgeMeetLevelUser", {vm:this,encryptLevel:encryptLevel,callback:(name)=>{
              encryptLevelName=name
            }} );
            return h("div", encryptLevelName);
          },
        },
        // {
        //   title: "隶属公司",
        //   key: "company",
        //   minWidth: 200,
        //   // sortable: true,
        //   ellipsis: true,
        // },
        /*{
          title: "人员职位",
          minWidth: 200,
          key: "userRank",
          // sortable: true
        },*/
        {
          title: "人员角色",
          minWidth: 150,
          key: "roleNameStr",
          // ellipsis: true,
        },
        {
          title: "面部识别照（张）",
          key: "faceNum",
          minWidth: 130,
          render: (h, params) => {
            let marketType = params.row.faceDiscernCount;
            let colors = "";
            if (marketType == undefined || marketType == "0") {
              marketType = "未上传";
              colors = "red";
            } else {
              marketType = "已上传（" + marketType + "）";
              colors = "#515a6e";
            }
            return h(
              "span",
              {
                style: {
                  color: colors
                }
              },
              marketType
            );
          }
        },
        {
          title: "人员状态",
          key: "userStatus",
          minWidth: 80,
          render: (h, params) => {
            let text = "";
            let color = "";
            switch (params.row.userStatus) {
              // 正常
              case this.userStatusEnums.normal.value:
                text = this.userStatusEnums.normal.name;
                color = "#19be6b";
                break;

              // 禁用
              case this.userStatusEnums.disable.value:
                text = this.userStatusEnums.disable.name;
                color = "#ed3f14";
                break;

              // 已锁定
              case this.userStatusEnums.lock.value:
                text = this.userStatusEnums.lock.name;
                color = "#ed3f14";
                break;

              // 待授权
              case this.userStatusEnums.authorizing.value:
                text = this.userStatusEnums.authorizing.name;
                color = "#f90";
                break;

              // 授权拒绝
              case this.userStatusEnums.unauthorized.value:
                text = this.userStatusEnums.unauthorized.name;
                color = "#ed3f14";
                return h(
                  "Tooltip",
                  {
                    props: {
                      transfer: true,
                      content: params.row.authorizedRemark,
                      placement: "top",
                    },
                  },
                  [
                    h("span" ,
                      {
                        style: {
                          color: color,
                        },
                      },
                      text
                    ),
                  ]
                )
                break;
            
              default:
                break;
            }

            return h("span",
              {
                style: {
                  color: color,
                },
              },
              text
            );
          }
        },
        {
          title: "操作",
          key: "action",
          width: 350,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "warning",
                  icon: "android-checkbox-outline",
                  size: "small",
                  disabled: params.row.userStatus != this.userStatusEnums.authorizing.value,   // 不是待授权则禁用按钮
                },
                style: {
                  margin: "0 2px",
                  // 判断是否是指定的管理员
                  display: this.isSqAdmin && this.$misc.getSecrecySystem()? 'inline-block' : 'none'
                },
                on: {
                  click: () => {
                    let query = {id: params.row.pkid};
                    this.$router.push({
                      name: "user_edit",
                      query: query,
                    });
                  },
                },
              },'授权'),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "解除安全登录",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "android-arrow-down",
                      size: "small",
                      disabled: params.row.userStatus != this.userStatusEnums.lock.value,   // 不是已锁定则禁用按钮
                    },
                    style: {
                      margin: "0 2px",
                      display: this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.$Modal.confirm({
                          title: '解除',
                          content: '<p>确认解除此用户的禁用状态？</p>',
                          onOk: () => {
                            this.formValidate = {
                              userIds: [params.row.pkid],
                              status: this.userStatusEnums.normal.value,
                              authorizedRemark: '',
                            }
                            this.changeUserStatus();
                          },
                          onCancel: () => {
                          }
                        });
                      },
                    },
                  },'解除'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid ? "没有操作权限" : "修改人员信息",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                      disabled: (params.row.userStatus == this.userStatusEnums.authorizing.value) || 
                       (params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid  || this.userType==64)
                    },
                    style: {
                      margin: "0 2px",
                      // display:this.$_has("M_User_Update")?'inline-block':'none'
                      display: this.isSqAdmin ? 'none' : 'inline-block'
                    },
                    on: {
                      click: () => {
                        if (params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid) {
                          this.$Message.warning('没有操作权限');
                          return;
                        }
                        //console.log(params.row)
                        let query = {id: params.row.pkid};
                        this.$router.push({
                          name: "user_edit",
                          query: query,
                        });
                      },
                    },
                  },'修改'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "重置密码",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "warning",
                      icon: "refresh",
                      size: "small",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && !this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        var userInfo = {
                          pkid: params.row.pkid,
                          userName: params.row.userName,
                          userCode: params.row.userCode,
                          passWord: "",
                          passWord2: "",
                          encryptLevel: params.row.encryptLevel,
                        };

                        this.formInline = userInfo;
                        this.userRefresh = true;
                      },
                    },
                  },'密码'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "人脸识别照",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "android-happy",
                      size: "small",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && this.userType!=64 && !this.isSqAdmin && this.isShowFaceRecognition? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.addPubClick(params.row.pkid);
                      },
                    },
                  },'识别'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: params.row.isPermission && parseInt(sessionStorage.getItem("setUserId")) !== params.row.pkid ? "没有操作权限" : "绑定/解绑",
                    placement: "top",
                  },
                },
              ),
              h(
                "Tooltip",
                {
                  props: {
                    content: "修改角色",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "person",
                      size: "small",
                      disabled: params.row.userStatus == this.userStatusEnums.authorizing.value
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // 判断是否是指定的管理员
                      display: this.$_haveToAdmin() && this.userType!=64 && !this.isSqAdmin? 'inline-block' : 'none'
                    },
                    on: {
                      click: () => {
                        this.setId = params.row.pkid;
                        this.getAdminRole();
                      },
                    },
                  },'角色'),
                ]
              ),
            ]);
          },
        },
      ],
      formInline: {
        pkid: "",
        userName: "",
        passWord: "",
        passWord2: "",
      },
      ruleInline: {
        passWord: [
          { required: true, message: "请输入密码" , trigger: "blur"},
          { trigger: 'blur', validator: this.setPasswordValidator },
          { trigger: 'change', validator: this.setPasswordValidator },
        ],
        passWord2: [
          { required: true, message: "请输入确认密码" },
          {validator: validatePassCheck, trigger: "blur"},
        ],
      },
      roleSelect: {
        userName: "用户名",
        roleName: [],
      },
      roleSelectRules: {},
      roleList: [],
      setId: "",
      userIsAdmin: false, //隐藏，显示修改角色弹框


      importFaceZipModal: false,  // 导入人脸模态框
      importDataModal: false, // 筛选数据模态框
      importSuccessFaceData: [], //用户选择要导入的数据  压缩包
      importFaceData: [], //验证后返回的list数据  压缩包

      importDataFaceModal: false, // 筛选数据模态框  压缩包

      isPubModal: false,
      importFaceZipModalData: [
        //跳转数据
        {id: 1, text: "下载模板", icon: "android-download"},
        {id: 2, text: "导入识别照", icon: "android-people"},
      ],

      //导入验证显示表格   压缩包
      importFaceColumn: [
        {
          type: "selection",
          align: "center",
          width: 60
        },

        {
          title: "状态",
          key: "succeed",
          width: 180,
          render: (h, params) => {
            const row = params.row;
            const color = row.succeed ? "blue" : "red";
            const text = row.succeed ? "验证成功" : "验证失败";

            if (row.succeed) {
              return h(
                "Tag",
                {
                  props: {
                    type: "dot",
                    color: color
                  }
                },
                text
              );
            } else {
              return h(
                "Poptip",
                {
                  props: {
                    trigger: "hover",
                    // title: params.row.portrayal.length + 'portrayals',
                    placement: "right"
                  }
                },
                [
                  h(
                    "Tag",
                    {
                      props: {
                        type: "dot",
                        color: color
                      }
                    },
                    text
                  ),
                  h(
                    "div",
                    {
                      slot: "content"
                    },
                    [h("span", row.errorMsg)]
                  )
                ]
              );
            }
          }
        },

        {
          title: "昵称",
          align: "center",
          key: "name",
        },
        {
          title: "照片数量",
          align: "center",
          key: "photoNum",
          width: 270
        }
      ],

      formatData:{
        accept: ".png,.jpg,",
        format: "png,jpg"
      },
      userIsAdmin: false, //隐藏，显示修改角色弹框
      userFaceDiscernStatus:"",   // 人脸识别筛选状态
      upFileData:"",              // 上传的图片文件
      editData:{},                // 回显人脸图片
      removeImgId:"",            // 删除的人脸ids
      userFindUserFaces: {},      // 当前已上传的人员图片数据

      // 是否是授权管理员账户
      isSqAdmin: false,
      isXtAdmin:false,
      recordModal:false,
       // 登错超次记录数据
       recordData: [],
        // 登录错误超次表头
        recordColumns: [
        {
          title: "人员名称",
          key: "userName",
          align: "center",
          width: 150,
        },
        {
          title: "人员账号",
          key: "userCode",
          align: "center",
          width: 150,
        },
        {
          title: "超时时间",
          align: "center",
          key: "outTime",
          width: 200,
        },
        {
          title: "操作",
          key: "action",
          width: 150,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "解除绑定",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "info",
                      icon: "unlocked",
                      size: "small",
                      shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {

                        this.$Modal.confirm({
                          title: '解除绑定',
                          content: '<p>是否解除绑定？</p>',
                          onOk: () => {
                            this.recordDataId = params.row.pkid;  
                            this.changeUnbindSecureLogin();
                            if(this.isXtAdmin){
                              this.isSqAdmin=false
                              this.recordModal=false
                              this.$Message.success("解除绑定成功");
                            }
                        
                          },
                          onCancel: () => {
                            this.recordDataId=''
                          }
                        });



           
                      },
                    },
                  }),
                ]
              ),
            ]);
          },
        },
      ],
      // 解绑表单数据
      formValidate:{
        userIds: [],
        status:1,
        authorizedRemark:'',
      },
      // 人员状态枚举
      userStatusEnums:{},
      // 人员筛选状态
      userStatus: null,
      // 人员状态列表
      userStatusList:[],
      // 一键授权loading
      authorizeLoading:false,
      // 是否显示人脸识别相关
      isShowFaceRecognition: true,
    };
  },
  computed:{
    meetingRoomList() {
        return this.$store.state.app.meetingRoomList;
      }
  },
  created () {
    this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;
  },
  mounted() {

    this.userStatusEnums = JSON.parse(sessionStorage.getItem('emums')).userStatusEnums;
    this.userStatusList = Object.values(this.userStatusEnums).sort((a, b) => a.value - b.value);;

    this.mockTableData1();
    this.getRoleList();
    this.getConfigList();


    // let _isSqAdmin = this.$_isSqAdmin();
    // let _isXtAdmin = this.$_isXtAdmin();
    // console.log(_isSqAdmin)

    this.isSqAdmin=this.$_isSqAdmin();
    this.isXtAdmin=this.$_isXtAdmin();

    // 判断是否是 超级管理员
    let emums = JSON.parse(sessionStorage.getItem('emums'));
    if (sessionStorage.getItem("userType") == emums.userType.superManager) {
      // this.isSqAdmin = true;
    }


    // console.log(6666)
    if (this.isXtAdmin) {
      this.$app
        .post("/user/unbind-secure-login", {
          pageSize: this.pageSize,
          pageNo: this.currentPage,
        })
        .then((res) => {
          if (res.data.code == 0) {
            for(var i = 0; i< res.data.data.records.length; i++){
              if(res.data.data.records[i].userCode == "sqadmin"){
                // 若bm员锁定，则系统管理员仅可查到bm员的账户
                this.isSqAdmin = true;
                var templist = []
                templist.push(res.data.data.records[i])
                this.recordData = templist;
                break;
              }
            }
          }
        });
    }
    // // 不是高等级系统去除sqadmin的操作栏
    // if (!this.$misc.getSecrecySystem() && this.isSqAdmin) {
    //   this.tableColumns1.splice(this.tableColumns1.length - 1, 1);
    //   this.tableColumnsWithEncrypt.splice(this.tableColumnsWithEncrypt.length - 1, 1);
    // }
  },
  methods: {
    // 获取租户人脸识别配置
    getConfigList(){
      let tenantId = localStorage.getItem("tenantId");
      var param={}
      param.businessConfigList=[{ 
        businessId:tenantId, 
        configNos: [
          this.$store.state.configNos.tenantonfigNos.door_plate_login_method,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
        var businessConfigList=res.data.data.businessConfigList
        if (res.data.code == 0 && businessConfigList.length>0) {
          businessConfigList.map((item)=>{
            switch (item.configNo) {
              // 是否开启WIFI白名单
              case this.$store.state.configNos.tenantonfigNos.door_plate_login_method:
                  let loginMethodList = [
                    {
                      type:1,
                      name:"人脸登录"
                    },
                    {
                      type:2,
                      name:"扫码登录"
                    },
                    {
                      type:4,
                      name:"账号登录"
                    },
                    {
                      type:8,
                      name:"刷卡登录"
                    },
                  ]
                  // 是否显示人脸识别相关
                  this.isShowFaceRecognition = (loginMethodList[0].type & item.configValue);

                  // 是否显示人脸识别相关
                  if (!this.isShowFaceRecognition) {
                    this.tableColumns1.splice(this.tableColumns1.length - 3, 1);
                    this.tableColumnsWithEncrypt.splice(this.tableColumnsWithEncrypt.length - 3, 1);
                  }
                break;
              default:
                break;
            }
          })
        }
      })
    },
    setPasswordValidator(rule, value, callback){
      if (!this.$misc.getSecrecySystem()) {
        this.validateInput(rule, value, callback);
      } else{
        this.$misc.setPasswordValidator(rule, value, callback, this.formInline.encryptLevel);
      }
    },
    // 改变人员状态
    changeUserStatus(){
      this.$app.post("/user/updateStatus",this.formValidate).then(res =>{
        if (res.data.code == 0) {
          this.$Message.success("操作成功");
          this.dataList();
          this.cancelAuth();
        } else {
          this.$Message.error(res.data.msg);
        }
      })
    },
    cancelAuth () {
      this.authModal = false;
      this.$refs.formValidate.resetFields();
      this.formValidate = {
        userIds: [],
        status: 1,
        authorizedRemark: '',
      }
    },
    changeUnbindSecureLogin() {
      this.$app
        .post("/user/change-unbind-secure-login", { userId: this.recordDataId })
        .then((res) => {
          if (res.data.code == 0) {
            this.$app
              .post("/user/unbind-secure-login", {
                pageSize: this.pageSize,
                pageNo: this.currentPage,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  this.recordData = res.data.data.records;
                } else {
                  this.$Message.error(res.data.msg);
                }
              });
          } else {
            this.$Message.error(res.data.msg);
          }
          // 若系统管理员已帮人员解密后，则不允许在使用解密功能
          if(this.roleIds.indexOf("5") != -1){
            this.isSqAdmin = false
          }
          // 重新获取用户列表
          this.dataList()
        });
    },


    //获取登录失败超过次数的用户
    unbindSecureLogin() {
      this.getSecureLogin();
      this.recordModal = true;
    },
    getSecureLogin() {
      // 若已有数据则不在查询
      if(this.recordData && this.recordData.length > 0){
        return;
      }
      this.$app
        .post("/user/unbind-secure-login", {
          pageSize: this.pageSize,
          pageNo: this.currentPage,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.recordData = res.data.data.records;
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },



    //删除图片
    handleRemove() {
      this.upFileData = "";
      this.removeImgId = this.userFindUserFaces.pkid;
      this.editData = {}
      this.$refs.uploadWhiteBoard.clearFiles();
    },
    //人脸识别确认
    pubModalOk() {
      if (this.upFileData) {
        this.removeServer(false,this.upFileToServer);
      }
      // 没有上传图片只删除图片
      if (!this.upFileData && this.removeImgId) {
        this.removeServer(true);
      }
      this.isPubModal = false;
    },
    //文件上传阻止默认上传，设置手动上传点
    faceHandleUpload(file) {
      this.upFileData = file;
    },
    //图片上传
    upFileToServer() {
      if (this.editData.src) {
        return
      }
      const fromData = new FormData();
      fromData.append("file", this.upFileData);
      
      this.$app.post("/user/face/uploadUserFace?userId=" + this.userFindUserFaces.userId, fromData).then(res => {
        if (res.data.code == 0) {
          this.$Message.success("上传成功");
          this.dataList();

          this.addPubClick(this.userFindUserFaces.userId,(()=>{
            // 通知门牌添加图片
            const clientType = this.$store.state.app.enums.clientType;
            this.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
              "updateUserFaceData",
              [
                {
                  userId: this.userFindUserFaces.userId,
                  faceImageUrl: this.userFindUserFaces.imgPath,
                },
              ],
              null,
              null,
              null,
              null,
              [clientType.DOORPLATE],
              "Allow"
            );
          }));
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    // 删除图片
    removeServer(isEnd,callBack) {
      if (this.removeImgId) {
        this.$app.post("/user/face/delUserFace", {"userFaceIds": [this.removeImgId] }).then(res => {
          if (res.data.code == 0) {
            // 通知门牌删除图片
            if (isEnd) {
              const clientType = this.$store.state.app.enums.clientType;
              this.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
                "deleteImage",
                [
                  {
                    userId: this.userFindUserFaces.userId,
                  },
                ],
                null,
                null,
                null,
                null,
                [clientType.DOORPLATE],
                "Allow"
              );
              this.dataList();

              this.userFindUserFaces = {};
              this.removeImgId = "";
              this.$Message.success("删除成功");
            }
            if (callBack) {
              callBack()
            }
          } else {
            this.$Message.error(res.data.msg);
          }
        });
      } else{
        if (callBack) {
          callBack()
        }
      }
    },
    //点击人脸识别照片按钮
    addPubClick(userId,callBack) {
      this.$app.post("/user/face/findUserFaces", { userId: userId }).then(res => {
        if (res.data.code == 0) {
          this.userFindUserFaces = {};
          if (userId) {
            this.userFindUserFaces.userId = userId;
          }
          this.editData = {};
          this.$refs.uploadWhiteBoard.clearFiles();
          res.data.data.forEach((item)=>{
            this.editData = {
              name: "",
              src: item.imgPath,
            }
            this.userFindUserFaces = item;
          })
          
          if (callBack) {
            callBack();
          } else{
            this.isPubModal = true;
          }
        } else {
          this.$Message.error(res.data.msg);
        }
      });
    },
    //压缩包确认导入
    affirmIpoFace() {

      this.$store.commit('changeShowLoading', {status:true,text:"正在导入人脸数据，请稍后"}); // 显示加载

      let that = this;
      that.$app.post("/user/face/importUserFace", {
          importData: that.importSuccessFaceData
      })
        .then(res => {
          if (res.data.code == 0) {
            //关闭选中框
            that.importDataFaceModal = false;
            that.$Message.success("导入成功");
            that.importFaceZipModal = false;
            this.dataList();
            // 通知门牌添加图片
            const clientType = that.$store.state.app.enums.clientType;
            that.$_commSocket.sendTo_Rooms_Meeting_Nodes_Users_Client_Type(
              "updateUserFaceData",
              null,
              null,
              null,
              null,
              null,
              [clientType.DOORPLATE],
              "Allow"
            );
          } else {
            that.$Message.error(res.data.msg);
          }
          this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
        });
    },
    //点击导入人脸按钮
    clickFace() {
      this.$refs.importUserForm.click();
    },
    //选中可以导入的人脸数据
    changeImportUserFace(v) {
      this.importSuccessFaceData = v;
    },

    importUserFormCliek(event) {

      this.$store.commit('changeShowLoading', {status:true,text:"正在导入验证压缩包，请稍后"}); // 显示加载

      //置空原来选中的数据
      this.importSuccessFaceData = [];
      this.importFaceData = [];

      //取消事件的默认动作
      event.preventDefault();

      let formData = new FormData();
      formData.append("file", event.target.files[0]);

      this.$app.post("/user/face/examineUserFaceZip", formData).then(res => {
        if (res.data.code == 0) {
          this.importDataFaceModal = true;
          this.importFaceData = res.data.data;

          this.importFaceData.forEach(item => {
            //默认选中可以导入的数据
            if (!item.succeed) {
              this.$set(item, "_disabled", true);
            } else {
              this.importSuccessFaceData.push(item);
              this.$set(item, "_checked", true);
            }
          });
        } else {
          this.$Message.error(res.data.msg);
        }
        this.$refs.importUserForm.value = null;
        this.$store.commit('changeShowLoading', {status:false,text:""}); // 显示加载
      });
    },
    // 修改角色
    roleOK() {
      // 修改人员id集合数组
      var userIds = [];
      // 当前修改角色的人员id
      userIds.push(this.setId);
      // 判断是否勾选了批量修改按钮
      if (this.single) {
        // 循环选中的批量数据
        for (let i = 0; i < this.endSelectData.length; i++) {
          // 判断批量中的数据不等于选中的人员数据
          if (this.setId !== this.endSelectData[i].pkid) {
            userIds.push(this.endSelectData[i].pkid);
          }
        }
      }
      // 批量为用户设置角色
      this.$app.post("/user/setBatchRole", {
        userIds: userIds,
        roleIds: this.roleSelect.roleName,
      }).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("设置成功");
          this.dataList();
        } else {
          this.$Message.error("设置失败");
        }
        // 设置批量修改按钮为false
        this.single = false;
        this.userIsAdmin = false;
      });
    },
    getRoleList() {
      this.$app.post("/user/getCommonRoleList").then((res) => {
        if (res.data.code == 0) {
          this.roleList = res.data.data;
        }
      });
    },
    getAdminRole() {
      this.roleSelect.roleName = [];
      this.roleSelect.userName = "";
      this.$app
        .post("/user/get", {
          userId: this.setId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // 设置批量修改按钮为false
            this.single = false;
            this.userIsAdmin = true;
            this.roleSelect.userName = res.data.data.userName;
          }
        });
      this.$app
        .post("/user/getUserRoleList", {
          userId: this.setId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.roleSelect.roleName = res.data.data;
          }
        });
    },
    //导入人员选择方式
    morPathJumps(id) {
      if (id == 1) {
        this.$Message.info("下载模板");
        let url = ajaxUrl + "/user/downloadTemplate";
        this.$app.getFiles(url, {}, "人员导入模板.xlsx");
      } else {
        // this.importDataModal = true;
        this.$refs.file.click();
      }
    },
    //导入人脸选择方式
    importFaceJumps(id) {
      if (id == 1) {
        this.$Message.info("下载模板");
        let url = ajaxUrl + "/user/face/downloadFaceZipTemplate";
        this.$app.getFiles(url, {}, "面部识别照导入模板.zip");
      } else {
        // this.importDataModal = true;
        this.$refs.importUserForm.click();
      }
    },
    //选中可以导入的数据
    changeImportUser(v) {
      this.importSuccessData = v;
    },
    //文件上传前
    getFile(event) {
      //置空原来选中的数据
      this.importSuccessData = [];
      this.importData = [];

      event.preventDefault();

      let formData = new FormData();
      formData.append("file", event.target.files[0]);

      this.$app
        .post("/user/validationImportUser?a=" + Math.random(), formData)
        .then((res) => {
          if (res.data.code == 0) {
            this.importDataModal = true;
            this.importLoading = false;
            this.morPathModal = false; //关闭选择模态框
            this.importData = res.data.data;

            this.importData.forEach((item) => {
              //默认选中可以导入的数据
              if (!item.isSucceed) {
                this.$set(item, "_disabled", true);
              } else {
                this.importSuccessData.push(item);
                this.$set(item, "_checked", true);
              }
            });
          } else {
            this.$Message.error(res.data.msg);
          }

          document.getElementById("importUserForm").reset();
        });
    },
    //确认导入
    affirmIpo() {
      let that = this;
      this.importLoading = true
      that.$app
        .post("/user/importUser?a=" + Math.random(), {
          importData: that.importSuccessData,
        })
        .then((res) => {
          if (res.data.code == 0) {
            //关闭选中框
            that.importDataModal = false;
            that.$Message.success("导入成功");
            that.dataList();
          } else {
            that.$Message.error(res.data.msg);
          }
        });
    },
    // 根据部门ID获取人员集合
    getUsersByDept(data) {
      if (data) {
        this.deptId = data.id;
        this.currentPage = 1
        this.dataList();
      }
      // 搜索时取消全选的
      this.allCellSec = false;
    },
    // 关闭模态框清空表单验证
    cancelModal() {
      this.$refs["formInline"].resetFields();
      this.userRefresh = false;
    },
    mockTableData1() {
      this.dataList();
    },
    validateInput(rule, value, callback) {
      var regEn = /[`~!@#$%^&*()_+<>?:"{},.\/;'[\]]/im,
        regCn = /[·！#￥（——）：；“”‘、，|《。》？、【】[\]]/im;
      if (regEn.test(value) || regCn.test(value)) {
        return callback(new Error("包含特殊字符"));
      } else {
        return callback();
      }
    },
    dataList() {
      this.$app
        .post("/user/getUserListByDept", {
          userSearch: this.userSearch,
          userType: this.userType,
          userStatusSearch: this.userStatus,
          pageSize: this.pageSize,
          pageNo: this.currentPage,
          deptId: this.deptId,
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.tableLoading = false;
            // 取职位的最后一个
            var newList = response.data.data.records.forEach((eachUser) => {
              eachUser.userRank = eachUser.userRank.split(",").pop();
            });
            this.tableData1 = response.data.data.records;
            this.dataTotal = response.data.data.total;
            this.tableData1.forEach((item) => {
              this.$set(item, "_checked", false);
            });
            this.endSelectData = [];
            this.SelectedDatas = null;
            // 刷新列表数据时取消全选的
            this.allCellSec = false;
          }
        })
        .catch((response) => {
          //console.log(response);
        });
    },
    // 时间格式化
    formatDate(date) {
      const y = date.getFullYear();
      let m = date.getMonth() + 1;
      m = m < 10 ? "0" + m : m;
      let d = date.getDate();
      d = d < 10 ? "0" + d : d;
      let h = date.getHours();
      h = h < 10 ? "0" + h : h;
      // let mi = date.getMinutes();
      // mi = mi < 10 ? ('0' + mi) : mi;

      return y + "-" + m + "-" + d + " " + h + ":" + m;
    },
    // 密码重置
    handleSubmit() {
      this.$refs["formInline"].validate((valid) => {
        if (valid) {
          this.$app
            .post("/user/changPwd", {
              userId: this.formInline.pkid,
              pwd: this.formInline.passWord,
            })
            .then((res) => {
              this.userRefresh = false;

              if (res.data.code == 0) {
                this.$Message.success("修改成功");
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        }
      });
    },
    // 删除提示
    del(index) {
      this.modal_loading = true;
      this.$app
        .post("/user/delete", { deleteIds: [this.deleteId] })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal_loading = false;
            this.modal2 = false;
            this.$Message.success("删除成功");
            this.deleteId = null;
            this.changePage(1);
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    // 单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    },
    // 选择删除
    ok() {
      let delUserIds = [];
      if (this.endSelectData.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delUserIds.push(this.endSelectData[i].pkid);
      }
      if (delUserIds.length > 0) {
        this.modal_loading = true;
        this.$app
          .post("/user/delete", { deleteIds: delUserIds })
          .then((res) => {
            if (res.data.code == 0) {
              this.modal_loading = false;
              this.$Message.success("删除成功");
              this.changePage(1);

              const clientType = this.$store.state.app.enums.clientType;
              //通知茶水间
              this.$_commSocket.sendTo_Room_Meeting_Nodes_Users_Client_Type(
                "userLeave",
                null,
                null,
                this.$store.state.app.meetingRoomNo,
                null,
                null,
                [clientType.TEA_ROOM],
                "Allow"
              );
              this.allCellSec = false;
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      } else {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    // 点击一键授权
    okAuthorize(){
      this.$refs.authorizeModal.authModal = true;
    },
    // 选择一键授权
    handleStatusChange(formValidate){
      this.authorizeLoading = true;
      this.$app
        .post("/user/batchAuthorize", {status:formValidate.status, authorizedRemark: formValidate.authorizedRemark})
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("一键授权成功");
            this.changePage(1);
          } else {
            this.$Message.error(res.data.msg);
          }
          this.authorizeLoading = false;
        });
    },
    // 删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    // 搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
      // 搜索时取消全选的
      this.allCellSec = false;
    },
    // 翻页
    changePage(pageNo) {
      this.currentPage = pageNo; // 更改当前页
      this.tableLoading = true; // 开启加载动画
      this.dataList(); // 重新获取数据
      // 搜索时取消全选的
      this.allCellSec = false;
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.tableLoading = true; // 开启加载动画
        this.dataList(); // 重新获取数据
        // 搜索时取消全选的
        this.allCellSec = false;
      }
    },
    // 添加
    addUser() {
      this.$router.push({
        name: "user_edit",
      });
    },
    //同步钉钉人员信息
    synchronizeDingUser() {
      this.$Modal.confirm({
        title: "提示",
        content:
          '<p style="font-size: 15px;">同步钉钉组织架构到本地？<span style="color:red;">赘余用户会删除，确定要同步吗？</span></p>',
        loading: true,
        onOk: () => {
          this.$app.get("dingApi/synchronizeDingUser", {}).then((res) => {
            if (res.data.code == 0) {
              this.$Modal.remove();
              this.$Message.success("同步成功");
              this.changePage(1);
            } else {
              this.$Message.error(res.data.msg);
            }
          });
        },
      });
    },

    //同步企业微信
    connQYwechat() {
      this.$Modal.confirm({
        title: "提示",
        content:
          '<p style="font-size: 15px;">同步钉钉组织架构到本地？<span style="color:red;">赘余用户会删除，确定要同步吗？</span></p>',
        loading: true,
        onOk: () => {
          this.$app
            .post("qywechat/interface/qywechatinfo?a=" + Math.random(), {})
            .then((res) => {
              if (res.data.code == 0) {
                this.$Modal.remove();
                this.$Message.success("同步成功");
                this.changePage(1);
              } else {
                this.$Message.error(res.data.msg);
              }
            });
        },
      });
    },
    // 排序
    changeList(e) {
      alert(e.value[e.to].UserName + "从" + e.from + "到" + e.to);
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    addChose(data) {
      //选项发生变化的时候使用
      this.endSelectData.push(data);
    },
    removeChose(data) {
      // if(data.pkid == this.endSelectDatad)
      this.endSelectData.forEach((item, index) => {
        if (item.pkid == data.pkid) {
          this.endSelectData.splice(index, 1);
        }
      });
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
  },
};
</script>
