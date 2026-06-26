<style lang="less">
.ivu-collapse > .ivu-collapse-item > .ivu-collapse-header {
  padding-left: 18px;
  i {
    margin-right: 5px;
  }
}

.scrollCon{
  height: 650px;
  overflow: auto;
}

.treeClass{
  .el-tree-node__content{
    height: 52px;
    margin: 0 16px;
    border-bottom: 1px solid rgba(0, 0, 0, 0.1);
  }

  /* 移除hover时的背景色 */
  .el-tree-node__content:hover {
      background-color: inherit;
  }
  
  /* 如果有边框或其他hover样式，也需要一起覆盖 */
  .el-tree .el-tree-node__content:hover {
      border-color: inherit;
      /* 其他需要移除的hover样式 */
  }
}

// 影响全局的列表样式
// .ivu-card-body {
//   padding: 10px 16px 8px 16px;
// }
.roleManage {
  .ivu-card-shadow {
    box-shadow: none;
  }
  .container{
    display: flex;
  }
  .roleDiv{
      width: 380px;
    }
  .rightTab {
    flex: 1;
  }
  .leftMenu {
    .ivu-card-body {
      padding: 0;
      padding-bottom: 10px;
      .leftMenuList {
        margin: 0 13px 0 0;
        display: flex;
        justify-content: space-between;
        align-items: center;
        line-height: 36px;
        border-bottom: 1px dotted #e5e5e5;
        cursor: pointer;
        &:last-child {
          border-bottom: none;
        }
        span {
          margin-left: 21px;
          padding-left: 20px;
          border-left: 1px dotted #9dbdd6;
          position: relative;
          font-size: 14px;
          text-overflow: ellipsis;
          overflow: hidden;
          white-space: nowrap;
          &:before {
            content: "";
            display: block;
            width: 10px;
            position: absolute;
            z-index: 1;
            left: 0;
            top: 50%;
            border: 1px dotted #9dbdd6;
            border-width: 1px 0 0;
          }
        }
        a {
          display: flex;
          justify-content: space-between;
          align-items: center;
          i {
            padding-right: 20px;
          }
        }
        &:hover {
          background: #deeefa;
        }
        &.actived {
          background: #deeefa;
        }
      }
    }
    .cardContent {
      height: 490px;
    }
  }
  // .leftMenu ,
  .rightTab {
    .ivu-tabs-bar {
      margin-bottom: 0 !important;
      .ivu-tabs-tab {
        border-radius: 0;
        background: #fff;
        border-radius: 0 !important;
      }
      .ivu-tabs-tab-active {
        border-top: 1px solid #3399ff;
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
    .ivu-form-item-content {
      margin-right: 30px;
    }
    .ivu-tabs-content {
      .ivu-tabs-tabpane {
        border: 1px solid #dddee1;
        border-top: none;
        padding-top: 60px;
      }
    }
    .managePanel {
      width: 95%;
      margin: 0 auto;
      max-height: 550px;
      overflow-y: auto;
      .closeSet {
        margin: 0 0 20px 0;
      }
      .managePanelButton {
        display: flex;
        justify-content: flex-end;
        margin-bottom: 10px;
      }
      .ivu-collapse-header {
        position: relative;
        .checkAllButton {
          position: absolute;
          right: 12px;
          top: 0;
          .ivu-checkbox {
            margin-right: 5px;
          }
        }
      }
      .managePanelLabel {
        margin: 10px 8px 10px 0;
        span:nth-child(2) {
          display: inline-block;
          vertical-align: middle;
          width: 120px;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }
      }
      .centerDiv {
        display: flex;
        justify-content: flex-start;
        margin: 20px 0;
        button {
          margin-right: 20px;
        }
      }
    }
  }
  .roleTitle {
    height: auto;
  }
}
.slide-fade-enter-active {
  transition: all 0.5s ease-in-out;
}
.slide-fade-leave-active {
  transition: all 0.5s cubic-bezier(1, 0.5, 0.8, 1);
}
.slide-fade-enter,
.slide-fade-leave-to {
  transform: translateX(10px);
  opacity: 0;
}
</style>
<style lang="less" scoped>
.roleBox{
  /deep/.ivu-card-body{
    height: 100%;
  }
}

.filterType{
  position: absolute;
  top: 3px;
  right: 16px;
}
</style>
<template>
  <div style="height:100%">
    <Card :shadow="false" class="h100 roleBox">
      <Tabs
        :value="'1'"
      >
        <!-- 角色管理 -->
        <TabPane
          type="card"
          name="1"
          label="角色管理"

        >
        <!--           v-if="$_isAdmin() || $_isSqAdmin()" -->
          <div class="roleManage">
            <Card dis-hover :bordered="false">
              <Row slot="title" class="mainHeader">
                <Col span="24">
                  <Row type="flex" justify="start" class="mainHeaderL">
                    <Button type="primary" icon="plus" @click="addRole"
                      >添加</Button
                    >
                  </Row>
                </Col>
              </Row>

              <div class="container">
                <div class="roleDiv">
                  <Collapse accordion v-model.trim="subTab">
                    <Card dis-hover :bordered="false" class="leftMenu">
                      <p slot="title" class="roleTitle">角色列表</p>
                      <div class="cardContent overY">
                        <div
                          class="leftMenuList"
                          v-for="(item, index) in roleList"
                          :key="index"
                          :class="{ actived: leftIndex == index }"
                          @click="
                            selectUser(
                              item.pkid,
                              item.rName,
                              item.remark,
                              item.rType,
                              item.sort,
                              item.isDefault,
                              item.code,
                              item.source,
                              index
                            )
                          "
                        >
                          <span style="font-size: 12px">{{ item.rName }}</span>
                          <div v-if="!item.isDefault">
                            <Button
                              icon="trash-b"
                              type="error"
                              size="small"
                              @click="trashList(item.pkid)"
                            ></Button>
                          </div>
                          <div
                            v-else
                            style="padding-right: 5px; font-size: 12px"
                          >
                            默认
                          </div>
                        </div>
                      </div>
                      <Row
                        type="flex"
                        justify="center"
                        style="margin-top: 20px"
                      >
                        <Col span="5">
                          <Button
                            :type="roleBtn == '全部' ? 'primary' : 'ghost'"
                            @click="changeRole(0)"
                            >全部</Button
                          >
                        </Col>
                        <Col span="6">
                          <Button
                            :type="roleBtn == '前端管理' ? 'primary' : 'ghost'"
                            @click="changeRole(2)"
                            >前端管理</Button
                          >
                        </Col>
                        <!-- <Col span="6">
                          <Button
                            :type="roleBtn == '系统管理' ? 'primary' : 'ghost'"
                            @click="changeRole(1)"
                            >系统管理</Button
                          >
                        </Col> -->
                        <Col span="5">
                          <Button
                            :type="roleBtn == '业务管理' ? 'primary' : 'ghost'"
                            @click="changeRole(3)"
                          >业务管理</Button
                          >
                        </Col>
                      </Row>
                    </Card>
                  </Collapse>
                </div>
                <div class="rightTab">
                    <Form
                      class="step-form"
                      ref="roleStep"
                      :model="roleStep"
                      :rules="roleStepRules"
                      :label-width="100"
                      v-if="set"
                      key="form"
                    >
                      <FormItem label="角色名称：" prop="name">
                        <Input
                          v-model.trim="roleStep.name"
                          type="text"
                          placeholder="请输入角色名称"
                        ></Input>
                      </FormItem>

                      <FormItem label="角色标识：" prop="code">
                        <Input
                          :disabled="roleStep.source == 1"
                          v-model.trim="roleStep.code"
                          type="text"
                          placeholder="请输入角色标识，必须是英文和数字组成"
                        ></Input>
                      </FormItem>

                      <FormItem label="角色说明：" prop="roleInfo">
                        <Input
                          v-model.trim="roleStep.roleInfo"
                          type="text"
                          placeholder="请输入角色说明"
                        ></Input>
                      </FormItem>

                      <FormItem label="角色类型：">
                        <Select
                          v-model.trim="roleStep.roleType"
                          @on-change="switchModuleType"
                          style="width: 200px"
                          placeholder="请选择类型"
                        >
                          <Option
                            v-for="item in roleTypeList"
                            :value="item.value"
                            :key="item.value"
                          >{{ item.label }}</Option>
                        </Select>
                      </FormItem>

                      <FormItem label="是否默认：">
                        <i-switch
                          v-model.trim="roleStep.isDefault"
                          size="large"
                        >
                          <span slot="open">是</span>
                          <span slot="close">否</span>
                        </i-switch>
                      </FormItem>

                      <!--<FormItem label="排序：">
                        <InputNumber v-model.trim="roleStep.roleOrder" :max="100" :min="1"></InputNumber>
                      </FormItem>-->

                      <FormItem label style="text-align: right">
                        <span>
                          <Button
                            type="primary"
                            icon="arrow-right-c"
                            @click="selectPower"
                            style="margin-right: 20px"
                            >高级设置</Button
                          >
                          <Button
                            type="primary"
                            icon="checkmark-round"
                            :loading="saveLoading"
                            @click="save"
                            >保存</Button
                          >
                        </span>
                      </FormItem>
                    </Form>

                    <!--        multiple  -->
                    <div class="managePanel overY" v-else key="div">
                      <Collapse v-model.trim="manage">

                        <!-- <Tree :data="menuArray" 
                        show-checkbox 
                        ref="tree4"
                        @on-select-change="handleSelectChange"

                        ></Tree> -->


                        <ele-tree
                          :data="menuArray"
                          show-checkbox
                          node-key="pkid"
                          check-strictly
                          ref="tree"
                          class="treeClass"
                          :default-expanded-keys="[2, 3]"
                          :default-checked-keys="menuIds"
                          :props="defaultProps">
                        </ele-tree>



                        <!-- @on-check-change="checkChange" -->

                        <!-- <Panel
                          :name="Mindex.toString()"
                          v-for="(item, Mindex) in menuArray"
                          :key="Mindex"
                        >
                          {{ item.name }}
                          <div
                            class="checkAllButton"
                            @click.stop="handleCheckAll(item.checkAll, Mindex)"
                          >
                            <Checkbox v-model.trim="item.checkAll">
                              <span>全选</span>
                            </Checkbox>
                          </div>

                          <p slot="content">
                            <CheckboxGroup
                              v-model.trim="menuIds"
                              @on-change="
                                (v) => {
                                  checkAllGroupChange(v, Mindex);
                                }
                              "
                            >
                              <Checkbox
                                :label="val.pkid"
                                v-for="(val, Cindex) in item.children"
                                :key="Cindex"
                                class="managePanelLabel"
                              >
                                <span>{{ val.name }}</span>
                              </Checkbox>
                            </CheckboxGroup>
                          </p>
                        </Panel> -->
                      </Collapse>
                    </div>
                  <div
                    class="centerDiv"
                    v-if="!set"
                    style="float: right;margin-top: 15px; margin-right: 30px"
                  >
                    <Button
                      type="primary"
                      icon="arrow-left-c"
                      @click="backStep"
                      style="margin-right: 20px"
                      >关闭高级设置</Button
                    >
                    <Button
                      type="primary"
                      icon="checkmark-round"
                      :loading="saveLoading"
                      @click="save"
                      >保存</Button
                    >
                  </div>
                </div>
              </div>
            </Card>
          </div>
        </TabPane>
        <!-- $_isAdmin() -->
        <TabPane name="2" label="权限管理" v-if="false">
          <Card :dis-hover="true" :bordered="false">
            <p
              slot="title"
              style="height: 34px; line-height: 34px; margin-top: -13px"
            >
              <Button type="primary" icon="plus" @click="addManage"
                >添加</Button
              >
              <!--搜索-->
              <Input
                v-model.trim="authSearch"
                placeholder="请输入名称查询"
                style="float: right; width: 200px; top: 0"
                @on-change="searchList"
                clearable
              />
              <Select
                v-model.trim="authModular"
                @on-change="switchModule"
                filterable
                placeholder="请选择模块查询"
                :clearable="true"
                style="float: right; width: 200px; margin-right: 10px"
              >
                <Option
                  v-for="item in modularList"
                  :value="item.pkid"
                  :key="item.pkid"
                >{{ item.mName }}</Option>
              </Select>
            </p>

            <!--表格-->
            <Row justify="center" align="middle" class="advanced-router">
              <Table
                :data="tableData1"
                :columns="tableColumns1"
                @on-selection-change="changeChoseTableData1"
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
                      title="是否删除所选权限？"
                      placement="top-start"
                      @on-ok="deltManage"
                      @on-cancel="cancel"
                    >
                      <Button type="error" :disabled="tableData1DeleteIds.length==0" icon="trash-a">删除</Button>
                    </Poptip>
                  </Row>
                </Col>
                <Col span="10">
                  <Row type="flex" justify="center" class="mainFooterC">
                    <!-- 文字描述 -->
                  </Row>
                </Col>
                <Col span="7">
                  <Row type="flex" justify="end" class="mainFooterR">
                    <Page
                      :total="tableData1Total"
                      :page-size="tableData1PageSize"
                      :current="tableData1PageNo"
                      @on-change="changePage"
                    ></Page>
                  </Row>
                </Col>
              </Row>
            </Row>
          </Card>
        </TabPane>
        <!-- $_isAdmin() -->
        <TabPane name="3" label="模块管理" v-if="false">
          <Card :dis-hover="true" :bordered="false">
            <p
              slot="title"
              style="height: 34px; line-height: 34px; margin-top: -13px"
            >
              <Button type="primary" icon="plus" @click="addModular()"
                >添加</Button
              >
              <!--搜索-->
              <Input
                v-model.trim="modularSearch"
                placeholder="请输入模块名称"
                style="float: right; width: 200px; top: 0"
                @on-change="modularSearchList"
              />

              <Select
                v-model.trim="moduleType"
                @on-change="switchRealModuleType"
                filterable
                placeholder="请选择模块分类"
                :clearable="true"
                style="float: right; width: 200px; margin-right: 10px"
              >
                <Option
                  v-for="item in moduleTypes"
                  :value="item.value"
                  :key="item.value"
                  >{{ item.label }}</Option
                >
              </Select>
            </p>

            <!--表格-->
            <Row justify="center" align="middle" class="advanced-router">
              <Table
                :data="tableData2"
                :columns="tableColumns2"
                @on-selection-change="changeChoseTableData2"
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
                      title="是否删除所选项？"
                      placement="top-start"
                      @on-ok="deltModular"
                      @on-cancel="cancelMoudle"
                    >
                      <Button type="error" :disabled="tableData2DeleteIds.length==0" icon="trash-a">删除</Button>
                    </Poptip>
                  </Row>
                </Col>
                <Col span="10">
                  <Row type="flex" justify="center" class="mainFooterC">
                    <!-- 文字描述 -->
                  </Row>
                </Col>
                <Col span="7">
                  <Row type="flex" justify="end" class="mainFooterR">
                    <Page
                      :total="tableData2Total"
                      :page-size="tableData2PageSize"
                      :current="tableData2PageNo"
                      @on-change="changePage2"
                    ></Page>
                  </Row>
                </Col>
              </Row>
            </Row>
          </Card>
        </TabPane>
        <!-- v-if="$_isAdmin()" -->
        <TabPane name="4" label="路由管理" >
          <Card :dis-hover="true" :bordered="false">
            <p
              slot="title"
              style="height: 34px; line-height: 34px; margin-top: -13px"
            >
              <Button type="primary" icon="plus" @click="addModular()"
                >添加</Button
              >
              
              <!--搜索-->
              

             
            </p>
            <div class="filterType">
              <Select
                v-model="filterType"
                @on-change="switchFilterType"
                style="width: 200px;float: right;"
                placeholder="请选择类型"
              >
                <Option
                  v-for="item in roleTypeList"
                  :value="item.value"
                  :key="item.value"
                >{{ item.label }}</Option>
              </Select>
            </div>

            <!--表格-->
            <Row justify="center" align="middle" class="advanced-router scrollCon">


              <TreeTable
                :items='MenuList' 
                :columns='columns'
                @on-row-click='rowClick'
                @on-selection-change='selectionClick'
              ></TreeTable>
        
           
            </Row>
          </Card>
        </TabPane>
      </Tabs>
    </Card>

    <!--删除-->
    <Modal :mask-closable="false" v-model.trim="trashModal" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>删除后{{ trashContent }}将无法恢复</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          size="large"
          long
          :loading="delLoading"
          @click="delroleList"
          >删除</Button
        >
      </div>
    </Modal>
    <!--权限管理添加,修改事件提示框-->
    <Modal
      :mask-closable="false"
      v-model="modal1"
      width="360"
      @on-cancel="cancelModal('authStep', 'modal1')"
    >
      <p slot="header" >
        <!-- <Icon type="information-circled"></Icon> -->
        <span>{{ title }}</span>
      </p>
      <div style="text-align: center">
        <Form
          class="step-form"
          ref="authStep"
          :model="authStep"
          :rules="authStepRules"
          :label-width="90"
          label-position="right"
        >
          <FormItem label="所属模块：" prop="moduleId">
            <Select
              v-model.trim="authStep.moduleId"
              placeholder="请选择所属模块"
              filterable
            >
              <Option
                v-for="item in modularList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.mName }}</Option
              >
            </Select>
          </FormItem>
          <FormItem label="权限名称：" prop="mName">
            <Input
              v-model.trim="authStep.mName"
              placeholder="请选输入权限名称"
            ></Input>
          </FormItem>

          <FormItem label="权限标识：" prop="mIdentity">
            <Input
              v-model.trim="authStep.mIdentity"
              placeholder="请输入权限标识"
            ></Input>
          </FormItem>

          <FormItem label="权限描述：" prop="mRemark">
            <Input
              type="textarea"
              v-model.trim="authStep.mRemark"
              :autosize="{ minRows: 2 }"
              placeholder="请输入权限描述"
            ></Input>
          </FormItem>
        </Form>
      </div>
      <div slot="footer">
        <Button
          type="text"
          @click="cancelModal('authStep', 'modal1')"
          >取消</Button
        >
        <Button
          type="primary"
          :loading="authLoading"
          @click="confirmAuth('authStep')"
          >确认</Button
        >
      </div>
    </Modal>
    <!--模块管理添加,修改事件提示框-->
    <Modal
      :mask-closable="false"
      v-model.trim="modal2"
      width="500"
      @on-cancel="cancelModal('modularStep', 'modal2')"
    >
      <p slot="header">
        <!-- <Icon type="information-circled"></Icon> -->
        <span>{{ title2 }}</span>
      </p>
      <div style="text-align: center">
        <Form
          class="step-form"
          ref="modularStep"
          :model="modularStep"
          :rules="modularStepRules"
          :label-width="90"
          label-position="right"
        >
          <FormItem label="模块编号：" prop="path">
            <Input
              v-model.trim="modularStep.path"
              placeholder="请输入模块编号"
            ></Input>
          </FormItem>

          <FormItem label="模块名称：" prop="name">
            <Input
              v-model.trim="modularStep.name"
              placeholder="请输入模块名称"
            ></Input>
          </FormItem>

          <FormItem label="权限标识：" prop="permission">
            <Input
              v-model.trim="modularStep.permission"
              placeholder="请输入权限标识"
            ></Input>
          </FormItem>

          <FormItem label="模块状态：" prop="status">
            <Select
              v-model.trim="modularStep.statusCon"
              placeholder="请选择状态"
              filterable
            >
              <Option :value="0">禁用</Option>
              <Option :value="1">启用</Option>
            </Select>
          </FormItem>
          <!-- disabled -->
          <FormItem label="模块类别：" prop="category">
            <Select
              v-model.trim="modularStep.category"
              placeholder="请选择类别"
              filterable
              disabled
            >
              <Option
                v-for="item in roleTypeList"
                :value="item.value"
                :key="item.value"
              >{{ item.label }}</Option>

              <!-- <Option :value="1">系统管理</Option>
              <Option :value="2">前端管理</Option> -->
              <!-- 业务管理则属于系统管理特殊 -->
              <!--<Option :value="3">业务管理</Option>-->
            </Select>
          </FormItem>

          <FormItem label="模块排序：" prop="sort">
            <InputNumber style="width: 100%;" v-model.trim="modularStep.sort" :max="100" :min="1"></InputNumber>
          </FormItem>

         

          <!-- <FormItem label="模块标识：" prop="code">
            <Input
              v-model.trim="modularStep.code"
              placeholder="请输入模块标识"
            ></Input>
          </FormItem> -->

          <!-- <FormItem label="模块说明：" prop="mRemark">
            <Input
              v-model.trim="modularStep.mRemark"
              placeholder="请输入模块说明"
            ></Input>
          </FormItem> -->
        </Form>
      </div>
      <div slot="footer">
        <Button
          type="text"
          @click="cancelModal('modularStep', 'modal2')"
          >取消</Button
        >
        <Button
          type="primary"
          :loading="modularLoading"
          @click="confirmModular('modularStep')"
          >确认</Button
        >
      </div>
    </Modal>

 


  </div>
</template>
<script>
import DragableTable from "../main-components/dragableTable.vue";

import TreeTable from "@/components/TreeTable/TreeTable.vue";
export default {
  components: {
    DragableTable,
    TreeTable
  },
  data() {
    const validateCode = (rule, value, callback) => {
      if (!this.originallyCode || this.originallyCode != this.roleStep.code) {
        if (this.roleStep.code) {
          this.$app
            .post("/role/validata-code/"+this.roleStep.code, {})
            .then((res) => {
              if (res.data.code == 0) {
                const pattern = /^[A-Za-z0-9]+$/ // 正则表达式
                if(!pattern.test(this.roleStep.code)){
                  callback(new Error("角色标识必须为英文或者数字"));
                } else{
                  callback();
                }
              } else {
                callback(new Error(res.data.msg));
              }
            });
        } else{
          if (this.roleStep.code === "") {
            callback(new Error("请输入角色标识"));
          } 
        }
      } else {
        callback();
      }
    };
    return {
      allMenuList:[],   // 所有菜单列表
      filterType: 2,    // 路由管理筛选绑定值
      columns: [
        {
            title: '菜单名称',
            key: 'name',
            sortable: true,
            width: '150',
        },{
            title: '路径',
            key: 'path',
            width: '150',
        }, {
            title: '操作',
            type: 'action',
            actions: [
            {
                type: 'add',
                text: '添加'
            },{
                type: 'primary',
                text: '编辑'
            }, {
                type: 'error',
                text: '删除'
            }],
            width: '150',
      }],

      // MenuList:[],
      MenuListSearch:'',

      MenuList: [],

      deletePkid:'',

      menuIds:[],

      newMenuArray:[],

      defaultProps: {
        children: 'children',
        label: 'name'
      },


      trashContent: "", //删除提示框的内容提示
      trashModal: false, //显示隐藏删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      roleBtn: "全部", //角色列表按钮切换
      //角色管理数据
      set: true, //是否开启高级设置
      tabActiveName: "name1", //默认选中角色信息
      roleList: [],
      roleTypeList: [
        // {
        //   value: 1,
        //   label: "后台管理",
        // },
        {
          value: 2,
          label: "前端管理",
        },
        {
          value: 3,
          label: "业务管理",
        },
      ],
      trashUser: 0, //删除第几个人员
      //角色信息验证规则
      roleStep: {
        roleId: "", //角色ID
        name: "", //角色名称
        roleInfo: "", //角色说明
        roleOrder: 1, //模块排序
        code: "",     //角色标识
        roleType: 3,
        source: "",
        isDefault: false,
      },
      // 原先角色标识，用于是否请求校验角色标识接口
      originallyCode: "",
      roleDeleteIds: [],
      roleStepRules: {
        name: [
          { required: true, trigger: "blur", message: "角色名称不能为空" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        code: [
          {
            required: true,
            trigger: "blur",
            validator: validateCode,
          },
        ],
        num: [
          {
            required: true,
            message: "请输入许可号",
            trigger: "blur",
          },
        ],
      },
      tab: "1", //默认选中的标签页
      subTab: "1-1", //默认选中的标签页
      manage: ["0"], //权限设置
      //复选框列表数据
      menuArray: [
        {
          checkAll: false,
          rolePermissionArray: [],
          name: "",
          children: [],
        },
      ],




      saveLoading: false, //是否开启保存按钮的加载中状态

      //权限管理数据
      //选择模块列表
      modularList: [
        {
          pkid: "",
          mName: "",
        },
      ],
      authModular: "", //绑定选择模块变量
      authSearch: "", //搜索权限
      title: "", //权限管理添加,修改提示框标题
      modal1: false, //隐藏，显示权限管理添加,修改事件提示框
      authLoading: false, //是否开启权限管理添加,修改提示框确认按钮的加载中状态
      tableData1: [],
      tableData1PageNo: 1,
      tableData1PageSize: 10,
      tableData1Total: 0,
      tableData1DeleteIds: [],
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "模块名称",
          minWidth: 200,
          key: "modularName",
          render: (h, params) => {
            return h(
              "div",
              {
                props: {},
              },
              params.row.module.mName
            );
          },
        },
        {
          title: "权限名称",
          minWidth: 200,
          key: "mName",
        },
        {
          title: "权限标识",
          key: "mIdentity",
          width: 200,
        },
        {
          title: "权限描述",
          key: "mRemark",
          width: 180,
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 110,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.$_has("M_Authority_Per_Update")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        this.editManage(params.row.pkid);
                      },
                    },
                  },'修改'),
              //   ]
              // ),
            ]);
          },
        },
      ],
      //权限管理添加,修改事件，验证规则
      authStep: {
        pkid: "",
        mName: "",
        mIdentity: "",
        mRemark: "",
        moduleId: "",
      },
      authStepRules: {
        moduleId: [
          {
            required: true,
            type: "string",
            message: "请选择所属模块",
            trigger: "change",
          },
        ],
        mName: [
          { required: true, trigger: "blur", message: "请选输入权限名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        mIdentity: [
          {
            required: true,
            trigger: "blur",
            validator: this.validationPermissionIdentity,
          },
        ],
      },

      //模块管理数据
      modularSearch: "", //搜索模块
      title2: "", //模块管理添加,修改提示框标题
      modal2: false, //隐藏，显示模块管理添加,修改事件提示框
      modularLoading: false, //是否开启模块管理添加,修改提示框确认按钮的加载中状态
      tableData2: [],
      tableData2PageNo: 1,
      tableData2PageSize: 10,
      tableData2Total: 0,
      tableData2DeleteIds: [],
      moduleType: "",
      leftIndex: -1, //左边选择的样式
      moduleTypes: [
        {
          value: 1,
          label: "后台系统",
        },
        {
          value: 2,
          label: "升降机前端",
        },
      ],

      tableColumns2: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "模块编号",
          minWidth: 200,
          key: "mNo",
        },
        {
          title: "模块名称",
          minWidth: 200,
          key: "mName",
        },
        {
          title: "模块分类",
          key: "mCategroy",
          width: 120,
          render: (h, params) => {
            const text = params.row.mCategroy == 1 ? "后台系统" : "升降机前端";

            return h("div", text);
          },
        },
        {
          title: "模块描述",
          key: "mRemark",
          width: 160,
        },
        {
          title: "操作时间",
          key: "fillTime",
          sortable: true,
          width: 150,
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 110,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: "修改",
              //       placement: "top",
              //     },
              //   },
              //   [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "edit",
                      size: "small",
                      // shape: "circle",
                    },
                    style: {
                      margin: "0 2px",
                      // display: this.$_has("M_Authori_Module_Update")
                      //   ? "inline-block"
                      //   : "none"
                    },
                    on: {
                      click: () => {
                        this.editModular(params.row.pkid);
                      },
                    },
                  },'修改'),
              //   ]
              // ),
            ]);
          },
        },
      ],
      //模块管理添加,修改事件，验证规则
      modularStep: {
        "alwaysShow": true,
        "children": "",
        "component": "@/test",
        "componentName": "",
        "icon": "home",
        "name": "",
        "parentId": "",
        "path": "",
        "permission": "",
        "pkid": "",
        "sort": 0,
        "status": true,
        "type": 1,
        "visible": true,
        "category": 1,
        // "code": "",
        "statusCon":1
      },
      modularStepRules: {
        path: [
          {
            required: true,
            message: "请输入模块编号",
            trigger: "blur",
          },
        ],
        name: [
          { required: true, trigger: "blur", message: "请输入模块名称" },
          { trigger: "blur", validator: this.$misc.validateInput },
          {
            type: "string",
            max: this.$misc.max,
            message: "最多" + this.$misc.max + "字",
            trigger: "blur",
          },
        ],
        permission:[
          {
            required: true,
            message: "请输入权限标识",
            trigger: "blur",
          },
        ]
      },
    };
  },
  methods: {

    rowClick(data, index, event,text,type) {
      var pkid=data.pkid
      this.deletePkid=pkid
      if(type=="add"){  
         // 添加
        this.addModular(pkid)
      }else if(type=="primary"){
        // 编辑
        this.editModular(pkid);
      }else{
        // 删除
        this.trashModal = true;
        this.trashContent = "权限";
      }
    },
    selectionClick(arr) {
    },
    sortClick(key, type) {
    },


    handleSelectChange(selectedNodes) {
      // 如果当前节点已经是选中状态，则不做处理
      if (selectedNodes.length > 0 && selectedNodes[0].selected) {
        return;
      }
 
      // 取消所有节点的选中状态
      this.unselectAllNodes(this.menuArray);
 
      // 标记选中的节点
      selectedNodes.forEach(node => {
        this.markSelected(node);
      });
    },
    unselectAllNodes(nodes) {
      nodes.forEach(node => {
        node.selected = false;
        if (node.children) {
          this.unselectAllNodes(node.children);
        }
      });
    },
    markSelected(node) {
      node.selected = true;
      if (node.children) {
        this.markSelected(node.children);
      }
    },




    validationPermissionIdentity(rule, value, callback) {
      if (!value) {
        return callback(new Error("请填写权限标识"));
      }

      this.$app
        .post("/permission/validationPermissionIdentity", {
          mIdentity: value,
          pkid: this.authStep.pkid,
        })
        .then((res) => {
          if (res.data.data.status == 1) {
            return callback(new Error("权限标识已存在"));
          } else {
            callback();
          }
        });
    },
    //角色管理事件
    //添加角色
    addRole() {
      this.menuIds = [];
      this.set = true;
      this.roleStep.roleId = "";
      this.roleStep.name = "";
      this.roleStep.roleInfo = "";
      this.roleStep.role = "0";
      this.roleStep.roleType = 3;
      this.roleStep.isDefault = false;
      this.roleStep.code = "";
      this.originallyCode = "";
      this.roleStep.source = "";
      this.leftIndex = -1;
      this.initMoudle();
    },
    //选择人员职位
    selectUser(id, name, remark, type, sort, isDefault, code , source ,index) {
      if (this.set) this.$refs["roleStep"].resetFields(); //如果是在高级设置里面就不要清除表单，因为没有
      this.set = true;

      this.leftIndex = index;
      this.set = true;
      //重置表单并隐藏提示语
      //this.$refs["roleStep"].resetFields();
      this.roleStep.roleId = id;
      this.roleStep.name = name;
      this.roleStep.roleInfo = remark;
      this.roleStep.roleType = type;
      this.roleStep.roleOrder = sort;
      this.roleStep.isDefault = isDefault;
      this.roleStep.source = source;
      this.roleStep.code = code;
      this.originallyCode = code;
      this.rolePermissions(type);
    },
    //删除人员
    trashList(id) {
      this.roleDeleteIds = [];
      this.trashModal = true;
      this.trashContent = "角色";
      this.roleDeleteIds.push(id);
    },
    //删除
    delroleList() {
      this.delLoading = true;

      if (this.trashContent == "角色") {
        this.deltRole();
      } else if (this.trashContent == "权限") {
        this.deltManage();
      } else if (this.trashContent == "模块") {
        this.deltModular();
      }

      this.delLoading = false;
      this.trashModal = false;
    },
    //选择权限
    selectPower() {
      //如果在高级设置里面
      if (this.set) {
        this.$refs["roleStep"].validate((valid) => {
          if (valid) {
            if (!this.roleStep.roleId) {
              // 后台管理
              if (this.roleStep.roleType == 3) {
                this.menuArray = this.allMenuList.systemMenus;
              } else{   // 前端管理
                this.menuArray = this.allMenuList.clientMenus;
              }
            }

          // this.$app
          // .post("/role/menu/"+this.roleStep.roleId, {}).then((res)=>{
          //   console.log(res)
          //   this.menuArray=res.data.data.systemMenus
          // })


            this.set = false;
          } else {

          }
        });
      }
    },
    //全选反选
    handleCheckAll(res, i) {
      if (res) {
        this.menuArray[i].rolePermissionArray = [];
      } else {
        this.menuArray[i].children.forEach((value) => {
          this.menuArray[i].rolePermissionArray.push(value.id);
        });
      }
    },
    //选中单个复选框
    checkAllGroupChange(data, i) {
 
      this.menuArray[i].rolePermissionArray = data;
 
      if (data.length == this.menuArray[i].children.length) {
        this.menuArray[i].checkAll = true;
      } else {
        this.menuArray[i].checkAll = false;
      }
    },
    //选择权限
    backStep() {
      this.set = true;
    },
    //保存
    save() {
      // if (this.roleStep.name == "") {
      //   return;
      // }
      // let checkedNodes = this.$refs.tree4.getCheckedNodes();
      // console.log(checkedNodes);

      // let getSelectedNodes = this.$refs.tree4.getSelectedNodes();
      // console.log(checkedNodes);
      let isReturn = true;
      if (this.set) {
        this.$refs["roleStep"].validate((valid) => {
          if (valid) {
            isReturn = true;
          } else{
            isReturn = false;
          }
        });
      }

      if (!isReturn) {
        return;
      }

      try {
        const checkedNodes = this.$refs.tree.getCheckedNodes();
        this.newMenuArray=[]
        checkedNodes.map((item,index)=>{
          this.newMenuArray.push(item.pkid)
        })
      } catch (error) {
        this.newMenuArray = this.menuIds;
        if (!this.newMenuArray || this.newMenuArray.length == 0) {
          this.$Message.error("请点击高级设置选择菜单权限");
          return
        }
      }
      // return
      this.saveLoading = true;
      this.$app
        .post("/role/assign-role-menu", {
          roleId: this.roleStep.roleId,
          menuIds: this.newMenuArray,
          name: this.roleStep.name,
          code: this.roleStep.code,
          remark: this.roleStep.roleInfo,
          type: this.roleStep.roleType,
          isDefault: this.roleStep.isDefault,
        })
        .then((res) => {
          this.saveLoading = false;
          if (res.data.code == 0) {
            this.menuIds = this.newMenuArray;
            this.$Message.success("保存成功");
            // this.rolePermissions();

            //加载角色列表

            switch (this.roleBtn) {
              case "全部":
                {
                  this.initRoleList();
                }
                break;
              case "前端管理":
                {
                  this.initRoleList(2);
                }
                break;
              case "系统管理":
                {
                  this.initRoleList(1);
                }
                break;
              case "业务管理":
              {
                this.initRoleList(3);
              }
                break;
              default:
                break;
            }
          } else {
            this.$Message.error("保存失败");
          }
        });
      this.backStep();
    },
    //删除权限
    deltRole() {
      if (this.roleDeleteIds == null || this.roleDeleteIds.length == 0) {
        this.$Message.warning("请选择需要删除项！");
        return;
      }
      let that = this;
      this.$app
        .post("/role/del", {
          roleIds: this.roleDeleteIds,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success(res.data.msg);
            //加载角色列表
            switch (this.roleBtn) {
              case "全部":
                {
                  this.initRoleList();
                }
                break;
              case "前端管理":
                {
                  this.initRoleList(2);
                }
                break;
              case "系统管理":
                {
                  this.initRoleList(1);
                }
                break;
              case "业务管理":
              {
                this.initRoleList(3);
              }
                break;
              default:
                break;
            }
            this.roleStep = {
              roleId: "", //角色ID
              name: "", //角色名称
              roleInfo: "", //角色说明
              roleOrder: 1, //模块排序
              code: "",     // 角色标识
              roleType: 3,
              isDefault: false,
              source:"",
            };
            this.originallyCode = "";
            this.menuIds = [];
            this.menuArray = [];
            this.roleDeleteIds = [];
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },

    //权限管理事件
    mockTableData1() {
      return this.dataList();
    },
    dataList() {
      let data = [];
      for (let i = 0; i < 13; i++) {
        data.push({
          pkid: i,
          modularName: Math.floor(Math.random() * 3),
          authName: "使用会议向导" + Math.floor(Math.random() * 100 + 1),
          authMark: "P_NavSettings_Use" + Math.floor(Math.random() * 100 + 1),
        });
      }
      return data;
    },
    //添加权限
    addManage() {
      this.modal1 = true;
      this.title = "添加权限";
      this.authStep.pkid = null;
    },
    //修改权限
    editManage(permissionId) {
      this.$app
        .post("/permission/info", {
          permissionId: permissionId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal1 = true;
            this.title = "修改权限";

            this.authStep = {
              pkid: res.data.data.pkid,
              mName: res.data.data.mName,
              mIdentity: res.data.data.mIdentity,
              mRemark: res.data.data.mRemark,
              moduleId: res.data.data.moduleId,
            };
          }
        });
    },
    //删除权限
    deltManage() {
      // if (
      //   this.tableData1DeleteIds == null ||
      //   this.tableData1DeleteIds.length == 0
      // ) {
      //   this.$Message.warning("请选择需要删除项！");
      //   return;
      // }

      this.$app
        .post("/role/menu-del/"+this.deletePkid, {
          id: this.deletePkid,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // this.initPermissionList();
            // //加载所有模块
            // this.initMoudle();
            this.initRoleMenuList()
            this.deletePkid = '';
            this.$Message.success("删除成功");
          } else {
            this.$Message.error("删除失败");
          }
        });
    },
    //权限确定事件
    confirmAuth(formName) {
      let that = this;

      that.$refs[formName].validate((valid) => {
        if (valid) {
          that.authLoading = true;

          that.$app.post("/permission/save", that.authStep).then((res) => {
            that.modularLoading = false;

            if (res.data.code == 0) {
              that.authLoading = false;
              that.modal1 = false;
              that.$refs[formName].resetFields();

              that.tableData1PageNo = 1;
              that.initPermissionList();

              //加载所有模块
              that.initMoudle();

              that.$Message.success("保存成功");
            } else {
              that.$Message.error("保存失败");
            }
          });
        }
      });
    },
    //取消事件
    cancelModal(formName, model) {
      this[model] = false;
      this.$refs[formName].resetFields();
    },
    //权限单个删除操作
    remove(index) {
      this.tableData1.splice(index, 1);
    },
    //选择删除
    ok() {
      this.$Message.info("删除操作");
    },
    //取消删除权限
    cancel() {
      this.tableData1DeleteIds = []

      this.initPermissionList();
      ////this.$Message.info('取消操作');
    },
    // 取消删除模块
    cancelMoudle(){
      this.tableData2DeleteIds = []
      this.initModuleList()
    },
    search(data, argumentObj) {
      //console.log(data, argumentObj);
      let res = data;
      let dataClone = data;
      for (let argu in argumentObj) {
        if (argumentObj[argu].length > 0) {
          res = dataClone.filter((d) => {
            return d[argu].indexOf(argumentObj[argu]) > -1;
          });
          dataClone = res;
        }
      }
      return res;
    },
    //搜索权限
    searchList() {
      this.tableData1PageNo = 1;
      this.initPermissionList();
    },
    //权限翻页
    changePage(n) {
      this.tableData1PageNo = n;
      this.initPermissionList();
    },

    //模块管理事件
    mockTableData2() {
      return this.dataList2();
    },
    dataList2() {
      let data = [];
      for (let i = 0; i < 13; i++) {
        data.push({
          pkid: i,
          modularNum: Math.floor(Math.random() * 3),
          modularName: "使用会议向导" + Math.floor(Math.random() * 100 + 1),
          modularType:
            "P_NavSettings_Use" + Math.floor(Math.random() * 100 + 1),
          otime: new Date(),
        });
      }
      return data;
    },
    //时间格式化
    formatDate(date) {
      const y = date.getFullYear();
      let m = date.getMonth() + 1;
      m = m < 10 ? "0" + m : m;
      let d = date.getDate();
      d = d < 10 ? "0" + d : d;
      let h = date.getHours();
      h = h < 10 ? "0" + h : h;
      let mi = date.getMinutes();
      mi = mi < 10 ? "0" + mi : mi;

      return y + "-" + m + "-" + d + " " + h + ":" + m;
    },
    //模块确定事件
    confirmModular(formName) {
      let that = this;

      that.$refs[formName].validate((valid) => {
        if (valid) {
          that.modularLoading = true;
          that.modularStep.status= that.modularStep.statusCon==1?true:false
          that.$app.post("/role/menu-save", that.modularStep).then((res) => {
            that.modularLoading = false;

            if (res.data.code == 0) {
              that.modal2 = false;
              that.$refs[formName].resetFields();

              that.tableData2PageNo = 1;
              that.initRoleMenuList()
              // that.initModuleList();
              // //加载所有模块
              // that.initModuleAll();
              // //加载所有模块
              // that.initMoudle();

              that.$Message.success("保存成功");
            } else {
              that.$Message.error("保存失败");
            }
          });
        }
      });
    },
    //添加模块
    addModular(pkid) {
      this.modal2 = true;
      this.title2 = "添加模块";

      var parentId=pkid?pkid:''


      this.modularStep = {
        "alwaysShow": true,
        "children": "",
        "component": "@/test",
        "componentName": "",
        "icon": "home",
        "name": "",
        "parentId": parentId,
        "path": "",
        "permission": "",
        "pkid": "",
        "sort": 0,
        "status": true,
        "type": 1,
        "visible": true,
        "category": this.filterType,
        // "code": "",
        "statusCon":1
      };
    },
    editModular(moduleId) {
      this.$app
        .post("/role/menu-info/"+moduleId, {
          id: moduleId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal2 = true;
            this.title2 = "修改模块";

            this.modularStep = {
                "alwaysShow": res.data.data.alwaysShow,
                "children":  res.data.data.children,
                "component":  res.data.data.component,
                "componentName":  res.data.data.componentName,
                "icon":  res.data.data.icon,
                "name":  res.data.data.name,
                "parentId":  res.data.data.parentId,
                "path":  res.data.data.path,
                "permission":  res.data.data.permission,
                "pkid":  res.data.data.pkid,
                "sort":  res.data.data.sort,
                "status":  res.data.data.status,
                "statusCon":res.data.data.status?1:0,
                "type":  res.data.data.type,
                "visible":  res.data.data.visible,
                "category":  res.data.data.category,
                // "code":  res.data.data.code,
            };

            //加载所有模块
            // this.initMoudle();
            // //加载所有模块
            // this.initModuleAll();
          }
        });
    },
    deltModular() {
      if (
        this.tableData2DeleteIds == null ||
        this.tableData2DeleteIds.length == 0
      ) {
        this.$Message.warning("请选择需要删除项！");
        return;
      }

      this.$app
        .post("/module/del", {
          moduleIds: this.tableData2DeleteIds,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.initModuleList();

            //加载所有模块
            this.initMoudle();
            //加载所有模块
            this.initModuleAll();

            //加载权限列表
            this.initPermissionList();

            this.tableData2DeleteIds = [];
            this.$Message.success("删除成功");
          } else {
            this.$Message.error("删除失败");
          }
        });
    },

    switchRealModuleType() {
      this.modularSearchList();
    },
    //搜索模块
    modularSearchList() {
      this.tableData2PageNo = 1;
      this.initModuleList();
    },
    //模块翻页
    changePage2(n) {
      this.tableData2PageNo = n;
      this.initModuleList();
    },

    // 切换路由权限筛选
    switchFilterType(value){
      this.modularStep.category=value
      this.initRoleMenuList();
    },
    // 获取权限管理
    initRoleMenuList(callBack) {
      this.$app.post("/role/menu-list", { search: this.MenuListSearch }).then((res) => {
        if (this.filterType == 2) {
          this.MenuList = res.data.data.clientMenus;
        } else if(this.filterType == 3){
          this.MenuList = res.data.data.systemMenus;
        }

        this.allMenuList = res.data.data;
      });
    },

    //加载角色列表
    initRoleList(RType) {
      this.$app.post("/role/list", { rType: Number(RType) }).then((res) => {
        this.roleList = res.data.data;
      });
    },
    //加载权限列表
    initPermissionList() {
      let that = this;

      that.$app
        .post("/permission/list", {
          pageNo: that.tableData1PageNo,
          pageSize: that.tableData1PageSize,
          permissionName: that.authSearch,
          moduleId: that.authModular,
        })
        .then((res) => {
          if (res.data.code == 0) {
            that.tableData1 = res.data.data.records;
            that.tableData1Total = res.data.data.total;
          }
        });
    },
    //加载模块列表
    initModuleList() {
      let that = this;

      that.$app
        .post("/module/list", {
          pageNo: that.tableData2PageNo,
          pageSize: that.tableData2PageSize,
          moduleName: that.modularSearch,
          moduleType: that.moduleType,
        })
        .then((res) => {
          if (res.data.code == 0) {
            that.tableData2 = res.data.data.records;
            that.tableData2Total = res.data.data.total;
          }
        });
    },
    initModuleAll() {
      this.$app.post("/module/all").then((res) => {
        if (res.data.code == 0) {
          this.modularList = res.data.data;
        }
      });
    },
    rolePermissions(type) {
      this.$app
        .post("/role/menu/"+this.roleStep.roleId, {})
        .then((res) => {
          if (res.data.code == 0) {

            let temp = null;

            // res.data.data.systemMenus.forEach((e) => {

            //   e.collect.forEach(e1 => {
            //     temp += "normal_user.permissionEnumList.add(" + e1 + ");"
            //     temp += "\n";
            //   });

            // })

            // console.log(temp);
            this.menuIds=res.data.data.menuIds

            // res.data.data.systemMenus.map((item,index)=>{
            //   if(item.path=='M_User_Permissions'){
            //     item.disabled=true
            //   }
            // })

            // 前端管理
            if (type == 2) {
              this.menuArray = res.data.data.clientMenus;
            } else if(type == 3){   // 业务管理
              this.menuArray = res.data.data.systemMenus;
            }
            // this.getrolePermissionArray(res.data.data.systemMenus,res.data.data.menuIds);

            // console.log(this.getrolePermissionArray(res.data.data.systemMenus,res.data.data.menuIds))

          }
        });
    },

    checkChange(data){
      var newMenuArray=[]
      data.map((item,index)=>{
        newMenuArray.push(item.pkid)
      })

      this.newMenuArray=newMenuArray
    },

    ttt1(val){
      
    },

    // 递归获取
    getrolePermissionArray(menuArray,menuIds){
      menuArray.map((item,index)=>{
        item.title=item.name
        item.checked=false
        if(menuIds.indexOf(item.pkid)>0){
          item.checked=true
        }
        if(item.children.length>0){
          item.children=this.getrolePermissionArray(item.children,menuIds)
        }
      })

      return menuArray
    },


    ttt(){

    },



    initMoudle() {
      this.$app
        .post("/role/permissions", {
          roleId: 0,
          moduleType: this.roleStep.roleType,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.menuArray = res.data.data;
          }
        });
    },
    changeChoseTableData1(data) {
      let that = this;
      this.tableData1DeleteIds = [];
      $(data).each(function (i, v) {
        that.tableData1DeleteIds.push(v.pkid);
      });
    },
    changeChoseTableData2(data) {
      let that = this;
      this.tableData2DeleteIds = [];

      $(data).each(function (i, v) {
        that.tableData2DeleteIds.push(v.pkid);
      });
    },
    switchModule(moduleId) {
      this.authModular = moduleId;
      this.authStep.moduleId = moduleId;
      //加载权限列表
      this.initPermissionList();
    },
    changeRole(key) {
      if (key == 0) {
        this.roleBtn = "全部";
      } else if (key == 2) {
        this.roleBtn = "前端管理";
      } else if (key == 1) {
        this.roleBtn = "系统管理";
      }else if (key == 3) {
        this.roleBtn = "业务管理";
      }
      // 设置联动
      key && (this.roleStep.roleType = key);
      this.initRoleList(key);

      this.set = true;
      this.roleStep.roleId = "";
      this.roleStep.name = "";
      this.roleStep.roleInfo = "";
      this.roleStep.role = "0";
      this.roleStep.code = "";
      this.originallyCode = "";
      this.roleStep.source = "";

      //如果选择全部则默认后端角色
      this.roleStep.roleType = key == 0 ? 3 : key;
      this.roleStep.isDefault = false;
    },
    //切换角色
    switchModuleType() {
      if(this.roleStep.roleId && this.roleStep.roleType){
        this.rolePermissions(this.roleStep.roleType);
      }
    },
  },

  created() {
    //加载角色列表
    this.initRoleList();
    //加载权限列表
    this.initRoleMenuList()
    //加载权限列表
    // this.initPermissionList();
    //加载模块列表
    // this.initModuleList();
    //加载所有模块
    this.initModuleAll();
    //加载所有模块
    this.initMoudle();
  },
};
</script>
