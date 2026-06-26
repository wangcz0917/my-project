
<style src="@/views/wzhcontrol/center.css"></style>
<style lang="less" scoped>
  .nodeListModalSeached{
    padding-bottom: 1rem;
  }
</style>
<style lang="less">
#controlTableNode {
  /deep/.ivu-table-cell {
    & > span {
      -webkit-box-pack: center;
    }
  }
}
#publicModal {
  font-size: 0;
  .publicBox {
    display: inline-block;
    width: 105px;
    padding: 0 5px;
    text-align: center;
    .publicName {
      display: block;
      padding: 10px 0;
      word-break: break-all;
      /deep/.ivu-tooltip-rel {
        display: block;
        width: 100%;
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
  .publicImg {
    border-radius: 0;
  }
}
#meetingCenterCard {
  .ivu-card-head {
    border: none;
    padding-bottom: 0;
  }
}

.vertical-center-modal {
  display: flex;
  align-items: center;
  justify-content: center;
  .ivu-modal {
    top: 0;
  }
}


.chekboxlayout /deep/ .ivu-card-head {
  background-color: rgb(243, 243, 243);
  border-bottom: none;
}
</style>
<style lang="less" scoped>
.alignBtn span {
  height: 24px;
  img {
    width: 18px;
    height: 18px;
    display: block;
    margin-top: 5px;
  }
}
.controlAuthorization {
  /deep/.ivu-table-column-center {
    .ivu-table-cell {
      & >span {
        display: block !important;
      }
    }
  }
}
</style>
<template>
  <div>
    <meet-select></meet-select>
    <Card :shadow="false" id="meetingCenterCard">
      <div slot="title" id="divLayoutTop">
        <div class="divLayoutBottomLeft">
          <!-- <Button
            type="primary"
            class="layoutBtn layoutControlDiv"
            id="btnAddNode"
            >添加终端</Button
          > -->
          <Button type="primary" :loading="wiFiEInkLoading" @click="seachInkScreen" class="layoutBtn layoutControlDiv" id="searchWiFiEInk">搜索WiFi墨水屏</Button>
        </div>
        <div class="divLayoutBottomCenter">
          <div>
            <span id="layoutRoomName">{{ boardRoomName }}</span>
            <a class="remarks" href="#" @click.stop="getRemarkList"
              >查看设备备注<Icon type="ios-help-outline"></Icon
            ></a>
          </div>
        </div>
        <div class="divLayoutBottomRight meetingControlDiv">
          <Button
            type="success"
            class="layoutBtn"
            @click="setScene"
            id="btnSetScene"
            style="margin-right: 10px"
            >更换场景</Button
          >
          <Button type="primary" class="layoutBtn" id="btnNodeList"
            >终端列表</Button
          >
        </div>
      </div>
      <!-- 外框 -->
      <div id="divLayoutMain">
        <!-- 布局框 -->
        <div id="divLayoutMainCenter">
          <!-- 布局 -->
          <!--<div id="divLayoutMainCenterDiv">
              <div id="divLayoutMainCenterDivBox">
                  <div id="divDefaultNodeArea"></div>
              </div>
          </div>-->
        </div>
      </div>
      <!-- 底部-按钮 -->
      <div id="divLayoutBottom" style="height: 32px; margin-top: 16px">
        <div class="divLayoutBottomLeft">
          <b>选择：</b>空白区域拖动框选 / 按住CTRL点选及反选
        </div>
        <div class="divLayoutBottomCenter">
          <!-- 默认隐藏工具栏 -->
          <Button-group id="alignToolBar" v-show="false">
            <template v-for="(item, index) in barBtn">
              <Button
                type="ghost"
                :key="index"
                class="alignBtn"
                :data-fun="item.f"
                style="vertical-align: middle"
              >
                <Tooltip :content="item.txt" placement="top">
                  <img :src="item.src" />
                </Tooltip>
              </Button>
            </template>
          </Button-group>
        </div>
        <div class="divLayoutBottomRight">
          <Tooltip content="删除已选中的终端及对应的椅子" placement="top-end">
            <!-- btnDisabled -->
            <Button type="warning" class="layoutBtn" v-show="false" id="btnDisabled">禁用</Button>
          </Tooltip>
          <Button type="primary" class="layoutBtn" v-show="false" id="btnApply">应用</Button>
        </div>
      </div>
    </Card>

    <!--终端信息弹框-->
    <NodeInfoModal 
      ref="nodeInfoModal"
      :internalNodeInfoModal="internalNodeInfoModal"
      @closeNodeInfo="closeNodeInfo" 
      :nodeIconList="nodeIconList" 
      :chairIconList="chairIconList"
      @addOrUpdateNode="addOrUpdateNode"
      :isRoomNode="true"
      :isRoomEditNode="isRoomEditNode"
      @updateNodePermit="updateNodePermit"
      :nodeTypeList="nodeTypeList"
     >
    </NodeInfoModal>
    <!--编辑场景弹框-->
    <Modal
      :mask-closable="false"
      v-model.trim="setSceneModal"
      width="600"
      class-name="vertical-center-modal"
    >
      <p slot="header" style="color: #2d8cf0">
        <Icon type="information-circled"></Icon>
        <span>编辑场景</span>
      </p>
      <!-- <Upload accept=".jpg,.png" type="drag" :max-size="2048"
                          :before-upload="beforeUpload"
                          :on-exceeded-size="overSize"
                          action="">
                      <div style="padding: 20px 0">
                          <Icon type="ios-cloud-upload" size="52" style="color: #3399ff"></Icon>
                          <p>从本地选择文件</p>
                      </div>
      </Upload>-->
      <upload-files
        ref="upload"
        name="图片"
        :formatArr="[4]"
        :multiple="false"
        @beforeUpload="beforeUpload"
        :fileWidth="300"
        :fileHeight="170"
        :editData="editData"
        @onRemove="editRembeFile"
        :max-size="2048"
      ></upload-files>
      <!-- <div v-if="uploadFile !== null">已选择文件：{{uploadFile.name}}</div> -->
      <div slot="footer">
        <Button type="text" @click="setSceneModal = false">取消</Button>
        <Button type="primary" :loading="loading" @click="confirmUpload"
          >确定</Button
        >
      </div>
    </Modal>
    <!--终端列表-->
    <Modal :mask-closable="false" v-model.trim="nodeListModal" width="950">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-circled"></Icon>
        <span>终端列表</span>
      </p>
      <!--搜索-->
      <div class="nodeListModalSeached">
        <Row slot="title">
          <Col span="6">
            <Row type="flex"
                justify="start"
                class="mainHeaderL">
              <Button type="primary"
                      icon="plus"
                      @click="internalNodeInfoModal = true; isRoomEditNode = false">添加终端</Button>
            </Row>
          </Col>
          <Col span="18">
            <Row type="flex"
                justify="end">
                <Select
                  v-model.trim="nodeTypes"
                  style="width: 200px;margin-right: 15px;"
                  @on-change="nodeTypeChange"
                  placeholder="请选择终端类型"
                  clearable
                >
                  <Option v-for="item in nodeTypeList" :key="item.id" :value="item.id">{{ item.name }}</Option>
                </Select>
                <Input
                  v-model.trim="nodeSearch"
                  placeholder="请输入终端编号、终端IP地址或MAC地址"
                  clearable
                  style="width: 260px"
                  @on-change="searchNodeList"
                />
            </Row>
          </Col>
        </Row>
        <!-- <Select
          v-model.trim="showNodeJoinStatus"
          @on-change="searchNodeList"
          style="width: 200px"
        >
          <Option
            v-for="item in nodeJoinStatusList"
            :value="item.value"
            :key="item.value"
          >{{ item.label }}</Option>
        </Select> -->
      </div>

      <Table
        stripe
        border
        class="controlAuthorization"
        :columns="tableColumns"
        :data="nodeListData"
        :loading="loading"
        @on-selection-change="outHandleRowChange"
        height="521"
      ></Table>
      <div style="margin: 10px 10px 0; overflow: hidden">
        <!-- <div style="float: left">
          <Poptip
            confirm
            placement="top-start"
            title="是否删除所选终端？"
            @on-ok="ok"
            @on-cancel="cancel"
          >
            <Button type="error" :disabled="nodeIds.length==0" icon="trash-a">删除</Button>
          </Poptip>
        </div> -->
        <div style="float: right">
          <Page
            :total="dataTotal"
            :current="currentPage"
            :pageSize="pageSize"
            @on-change="changePage"
          ></Page>
        </div>
      </div>
      <div slot="footer">
        <Button type="text" @click="nodeListModal = false; nodeIds = [];">关闭</Button>
      </div>
    </Modal>
    <!--确认删除弹框-->
    <Modal :mask-closable="false" v-model.trim="confirmDelModal" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>该终端在其它会议室中被占用，是否全部删除？</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          long
          @click="
            delRoomNode(
              currRowData,
              true
            )
          "
          >删除</Button
        >
      </div>
    </Modal>
    <!-- 查看设备备注 -->
    <Modal
      id="publicModal"
      v-model="remarkBol"
      title="会议设备列表"
      @on-ok="remarkBol = false"
      @on-cancel="remarkBol = false"
      footer-hide
    >
      <template v-for="(item, index) in remarkList">
        <div :key="index" class="publicBox">
          <Avatar :src="item.uploadUrl+item.img" class="publicImg" size="small" />
          <Tooltip class="publicName" :content="item.nodeName" placement="top">
            {{ item.nodeName }}
          </Tooltip>
        </div>
      </template>
      <template v-if="remarkList.length == 0">
        <p style="margin-bottom: 10px; font-weight: bold; text-align: center">
          暂无设备
        </p>
      </template>
    </Modal>
  </div>
</template>

<script>
import { MeetingControl } from "@/views/wzhcontrol/js/MeetingControl";
import UploadFiles from "@/components/upload-files/upload-files";

import MeetSelect from "@/components/meet-modelsel/meetModeSel";

import NodeInfoModal from "./component/NodeInfoModal.vue";

export default {
  components: {
    UploadFiles,
    MeetSelect,
    NodeInfoModal
  },
  computed: {
    ControlCenter() {
      return this.$store.state.app.ControlCenter;
    },
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },

  data() {
    return {
      nodeTypes:"",              // 筛选的终端类型
      nodeTypeList:[],        // 终端类型
      isRoomEditNode:true,       // 修改终端：true,  添加终端false
      nodeSearch:"",//终端地址
      nodeIds:[],//选中的终端id
      nodeRelIds:[],
      thisNumPag:0,//添加终端表格页码
      remarkBol: false, // 设备是否显示布尔变量
      remarkList: [], // 硬件设备集合
      remarkIds:[],   // 硬件设备ids 
      visible: false, //预览图模态框
      previewImg: "", // 预览图地址
      defaultCheckIdentifying: false, //是否默认勾选流媒体标识
      pagenum: 1,
      allCellSec: false,
      showNodeJoinStatus:-1,
      nodeJoinStatusList:[
        {
          value: -1,
          label: '全部'
        },
        {
          value: 1,
          label: '已启用'
        },
        {
          value: 0,
          label: '未启用'
        },
      ],
      //上传组件的编辑数据
      editData: {},
      // 会议中心控制器
      // ControlCenter: null,
      // 会议室名称
      boardRoomName: "默认会议室",
      // 会议室名称
      boardRoomNo: "DEFAULT",
      // 终端图标集合
      nodeIconList: [],
      // 椅子图标集合
      chairIconList: [],
      // 终端列表数据
      nodeListData: [],
      // 终端列表列字段
      tableColumns: [
        // {
        //   type: "selection",
        //   width: 60,
        //   align: "center",
        // },
        {
          title: "终端编号",
          key: "nodeNo",
          align: "center",
          width: 95,
          ellipsis: true,
        },
        {
          title: "升降编号",
          key: "eqNo",
          align: "center",
          width: 95,
          ellipsis: true,
        },
        {
          title: "终端IP",
          key: "nodeIp",
          width: 125,
          align: "center",
          ellipsis: true,
        },
        {
          title: "MAC地址",
          key: "mac",
          align: "center",
          minWidth: 160,
        },
        {
          title: "终端类型",
          key: "nodeTypeName",
          align: "center",
          width: 100,
          ellipsis: true,
        },
        // {
        //   title: "启用",
        //   key: " permitStatus",
        //   align: "center",
        //   width: 100,
        //   render: (h, params) => {
        //     return h(
        //       "i-switch",
        //       {
        //         props: {
        //           type: "primary",
        //           size: "large",
        //           value: params.row.isEnable,
        //         },
        //         on: {
        //           "on-change": (value) => {
        //             //当点击授权时默认勾选流媒体标识等于true
        //             this.defaultCheckIdentifying = true;
        //             this.currRowData = params.row;
        //             if (value) {

        //               this.updateNodePermit(
        //                 params.row.pkid,
        //                 1
        //               );

        //               this.permitOpt = true;

        //             } else {
        //               // 取消授权
        //               this.updateNodePermit(
        //                 params.row.pkid,
        //                 0
        //               );

        //             }
        //           },
        //         },
        //       },
        //       [
        //         h(
        //           "span",
        //           {
        //             slot: "open",
        //           },
        //           "ON"
        //         ),
        //         h(
        //           "span",
        //           {
        //             slot: "close",
        //           },
        //           "OFF"
        //         ),
        //       ]
        //     );
        //   },
        // },
        {
          title: "操作",
          key: "action",
          width: 200,
          align: "center",
          render: (h, params) => {
            let domList = [];
            domList.unshift(
              h("Button", {
                props: {
                  type: "success",
                  icon: "edit",
                  size: "small",
                  // shape: "circle",
                  disabled: !params.row.isEnable
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    this.isRoomEditNode = true;
                    this.getNodeInfo(params.row.pkid,true);
                  },
                },
              },'修改'),
              h("Button", {
                props: {
                  type: "warning",
                  icon: "ios-locked-outline",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    this.currRowData = params.row;
                    this.updateNodePermit(params.row.pkid,0);
                  },
                },
              },'禁用'),
            );
            return h("div", domList);
          },
        },
      ],
      dataTotal: 0,
      currentPage: 1,
      pageSize: 10,
      // 当前操作的行数据
      currRowData: {},
      // 授权操作
      permitOpt: false,
      // 已选中的文件
      uploadFile: null,
      // 弹框显隐控制
      internalNodeInfoModal: false,
      setSceneModal: false,
      nodeListModal: false,
      confirmDelModal: false,

      loading: false,
      wiFiEInkLoading: false,// 搜索WiFi墨水屏Loading

      // 对齐工具栏按钮集合
      barBtn: [
        { txt: "左对齐", f: "al", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAwCAYAAABuZUjcAAABFklEQVRoge2ZMQ6CQBBFn2jjEeg8Cq21vY1ei8baWGq7R7FROYRGA6yRGMUx0XEw85LthvDY7E72L70QwhjIqZkBmyzLsE4SpdM4cvPGkSQKX0lfPWCFpCui97i4NoO294UQfib2qrNJZrxsl3vg/OVxBJbAUPJhEvFcqdv0gQkwlRRLxLVb5EhS5F1FGxfXxsW1cXFtXFybvxY/KHg02UqKJOJzoPiY1nNOwApYSIpbg0RkbTFEt4pbvl/xzKmNpcwpHaXL2FLmlFJdFVrMnBJSSTts0vupbr1UKvysoo2La+Pi2ri4Nv95OnzA+c36r2Exc0ooLGVOKbvyD7hnTm063Q6bm8/SWm6lFL9uvmrRG3a9AVwAO6dh1ie4DN8AAAAASUVORK5CYII=" },
        { txt: "垂直对齐", f: "hc", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACYAAAAwCAYAAAB9sggoAAABNElEQVRYhe2ZPQ6CQBBGP1cbj0DnUWip7W30WjTWxlJbjmLjzyE0miWrISMbdnZHwGResglBdnjRHfiECRKpqsoWKACUrtIawDHP86TCJlXMYaUyN8qgGR1IiWWe7cHFxFExLl9d6bqMy5McH9XtzU72fWO2/S/uhCGDEjrvDmAHYE4L+MRKCHVXB1MASwCrULE+pJos6A7tSi4qxkXFuKgYFxXj8ndi1549TnSHT2wD4PZ7HzwA7AFs6Qczz4QDM2GIBEXRAi7xfomN5X+lOJPIjE8R/ylNRL5vG22iscO6FKbHfB9K/ZjBjEzqTUYvF8lrI5HPstB7JRcV46JiXFSMy2jF6JW/7YY8CGaAfB/CzfSY70M527crs4h834Zm/sGREms2kMh6lRJ7N1C9cJOrAXgBRgNkUqz9qesAAAAASUVORK5CYII=" },
        { txt: "右对齐", f: "ar", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAC4AAAAwCAYAAABuZUjcAAABIElEQVRoge2ZsQ6CMBRFr8ri6Ni/YWV2d8HfYnE2js78DMrm6KLBNCkJEuG9wb625J2EhOElnDTppRdWSIC6rq1kAaBytmWWgrjDSpv+fh1ch48ZTJqUxL9QcWnIzel2dBDyPJ98LHfFtwDOAF4AOs/XzUXfLFzxA4A9gI3AyptBXk/CFd/5cZzEUAOaKtKouDQqLo2KS6Pi0ixe/OHZY0xLDXDFTwAuAN5/1ftNY1s8NcRt+U93rI0GUnyuhYQk3c4ZslNSUJ2zcD3Pd5fkXuzOWXGqkiDszhmTdA/pNE6V0F9vO+6gnlWkUXFpVFwaFZdmMX8k2G+u0NgVv0foxeqcR86gIOzOeY30hDhLFmunpNA4FGAYIm1K4n2INADKDzJPYYCiGBplAAAAAElFTkSuQmCC" },
        { txt: "上对齐", f: "at", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAuCAYAAABu3ppsAAABCklEQVRoge2ZTQrCMBBGX8VL9AKeo1sv4MalXqvuPIJd5xzutV5BQSqV0kU1JTaJ08A86CrM8D2aH0gyY8waKIGctKiB3SLR8HSZy8UMgviQtQJ74JZg+Es7hZZAlegUUmZBNgxhjAmSqyiKKP2G2Hah9my4As2P37Wrjd2vxyYw9WzIu9rY/XpsAj670rfa0P16lg4NPtaJhcYj5GRSP4lVQBwVkEYFpFEBaVRAGhWQRgWkUQFpVEAaFZBGBRx5etQ+xgb/JXDyqK3GBl0utkKwAbbA6sdeZ+A4B4E7cIjROLqA7Vo8FLoLSaMC0rgsYpF7f1dsf6D26PnXR3ObwNTX+/fruWcmd4AXyrQ+DaYrMekAAAAASUVORK5CYII=" },
        { txt: "水平对齐", f: "vc", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAmCAYAAACCjRgBAAABRUlEQVRYhe2ZQU7DMBBFX1JUblCpt8m2LEBCYsO2XKtbjtBuc5nSihuwCjJypSp4QmyPbSr5LeP8yXzJk8w4DSP6vjcXNsAOWI/X/+AEbIFD13We0jBaQRWSPFazy5K5RTIQkryG1pu7GYJf20xgcF22WzIaaUvOMaDBPfAKrDxjfQLvwJd0Qy4DJonnQO0D8CItSjWgzVNEvMepxVwGFhHa5dRiLgPJqAZKUw2Uphoozc0baIRm67oxC2nmxhpno+eBmENrh5cP+5BB4WGMYqWIN9icN23E8FKan+Hp1mugMQbegPM/SMaXo5m/zTywd2wh7aJLVsTSqUT0W+gyAjrihdBII2X9kJWmGihNNVCaaqA0uQycIrSTbU4uA6H91tH+bxDJdTbq6rdUSG4g9Z+aOQY0JqpkSDWQrOi0kQwkKzpVgG90nT/pvGRGSAAAAABJRU5ErkJggg==" },
        { txt: "下对齐", f: "ab", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAuCAYAAABu3ppsAAABHElEQVRoge2aPQ6CQBCFH2j0BibehhYLTUxsbPFatB5BWy6DGG9gpcGsFJjhZxf2STJfQsPyNvMF2E0YAtTIsqw8EQNIAazr4y0UABIA1yiKekbtCIWUTfEwmdRL5QZJwKb4IbK9mXcI/DxmAi+fhX+R7sBkUAE2kxfo8hI7YfYVZ6R9ZXQBwxLAEcCqZ+4B4AzgKV3gS6AsYm+Z3QA4SIO+3oGdQ3bbNOhLYOaQXTQN6jLKRgXYqAAbFWCjAmxUgI0KsFEBNirARgXYqACbLh+2KN/9uyLdgcJhzruH+SokgVNbUCA3Tb6x56uQHqGLY59s7PmUvyEYqgHBIjRd+ZtZLqd0lDXHoUNXns3nr4Cp78RBKWC7RrPJASRvn4FRFOEp2lAAAAAASUVORK5CYII=" },
        { txt: "水平等分", f: "vd", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACQAAAAwCAYAAAB5R9gVAAABcUlEQVRYhe2YPU7DQBBGP4xbChokkDgFF3DLBbhAoKRIBS0FBQ0cAOUaIKh8gNwiSkBp0/KnEWvJGWZ31utd0cyTLGXsnfHT2plkdwcCbdvSyVMAM3d1AuC5aRppuMqQelWgGCUf4veYBcbFElUvJESJ0udUouqFhP4FE9IwIY3a9YgofGNT+5NE5RrWCsA3Ozj8+srlZqXqNayh5GqYW9SJMh1buUMev298zWLxt01AeqR9DgAcK2NOWLwAsOZCObgE8ABgV6k1Z/EngGmJr/1thIwE5dyUENobkbtvnVrDhDRMSMOENExIw4Q0TEjDhDRKCH2NyP0oIfQ6IvelxJ/8MwAXbuXR54rFdyxeA3jkQtryJoYNgHthHBe6lmqR0NuIxeJ7P/Ct8YfsCdA7dM4LR7J0m5dZoRl68swQbSZ052kWj3LfXKKWps1N8Z9NypzbLj6sU2uYkIYJaYSEqPd0pDTOpHohoa6D5+rIej0AP+ILTO0YoemfAAAAAElFTkSuQmCC" },
        { txt: "垂直等分", f: "hd", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAkCAYAAADPRbkKAAABbUlEQVRYhe2YMU7DQBBFn8FtOppISNyAM7jNEaihgCJFDpGagoIq10Ck8xk4AhI2RYpwgMTRWmvJRcAzi727VvKk7Tya/72e2VknKMjzvHl4DiyBiSb+F/bAGrgDfrIsUwVfOCScAs89iW80zIBH12AtV8BlT+Lb3PgyEBWjN5C2CjMKtHqaAiqASrg+BjL6pNBQWc0zY2BlO8vYMJpXY6+BxBh4AL4jEKPlC7g3Bt7sdiTCdTuQoFeFBrOujfZUc3T76Fg+RomoOEkDG2A3gJZPlyAXAyWwALYuCY9gxul3W8RqUsekL3adOXk6r5Qhp1XJmSAtYu3E+p9V2HwipAZ8TqxTm0+E1IDvcVucz6WNqn7FKKm0AaMfJRJhl2m/GV87IMojvROHoEtT3a3MDhTKIo2pBsrznXhAujTVd+K0dSf+ixB1IPqspbNQkC7U5ywULS4ncai2ehTpDpSedYmbitSAz05VdxfRk8ABh9+D9VmTI9MAAAAASUVORK5CYII=" },
        { txt: "背景水平对齐", f: "hcb", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACMAAAAwCAYAAACbm8NsAAACWElEQVRYhe2Yy2oUQRiFP9ODb+AmNzEXQRHxAVxMBBGfQGMcxmHQrWSnC0FwobugOy8hjjEkvkBAXDhv4BURYwST6EtoUApOh/K3i0lXT8+qz65P/3X+r3u6uqrnAJHqdrtu4CFgDTgNrABt4E+9Xo8KHYqFkeaBM8BBoAWcLxJWFOZwj+OBwvRVFUxIFUxIFUxIFUxINa0xubSftScmN70zp4ATRa8sUq7vyRTmLvAG+AA8HOBP5/o8Ut93wG1nXPcKrgFPgKRkkER9rnrevIP5ZArdVmCxRCCXu6g+vj47mIvAD3OiCSyVAJQot2n8n8Ccg/mqDZIFagCdPgIlymsY3/WdcRzpw/pFxo4pnAOe9QHIjV9Wnq8d9XX9/5k5G+4VAmybAZcUFAuUaH88a/xt9dtIDTuNN1WwZfxZBeYFSkEuZIDMqN+est4p31RogVzgnZww9zJAtnTBm7Y49IJzQFcy/HM5Yc5meC3l/6cQzBFNQauXOWFeZXhLyt8XzIRb5zI+Q14At3LC3NA4X+PKn+gFM6nCceOvaVru5oTZ1bgQ0GQIZloFY2bgKnA5AsQCrRp/TP2mLYwzXgOjZsCK3pixID5QQ3m+RtX3aAozJWPEFC5rDSkK4gM1letrRP2nhvQ8WJCOpmC/QHygVgbQMPDcwRzPAGmXAGKBOsY/5mDue8bjkkF8oLb6pVqoATc19X4DH0uGsEBuZ/lAz+77mk68HSCE1d4NqMX+5dVLMbnVF2VIFUxIFUxIFUxIFUxIRWG+m2P7rTVQmAXt0n4BT4H16CTgL8pne8ebUeasAAAAAElFTkSuQmCC" },
        { txt: "背景垂直对齐", f: "vcb", src: "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAADAAAAAkCAYAAADPRbkKAAAB/klEQVRYhd2ZO0sDQRRGT1RsLUUstBBsFAWxs0gRH+nFRjstbUQb/4OWllaiiFiLZWwEUUHRxs7GB8FGLCxUlAt3YFmSze7sXGHzQdidgblzzmYfk02JjKnVam5APzAPPACnWesAc8AwcAw8SUe5XM5cpMtjYkkPcA30ansb2MgwfgtY1/1NFXn3AenwGQSMROBRmK2UY6PwaJ0RTw5vgXugHutLIxGHR+vce3J4C8jXPQu8xfqTJBrBy/gZ39OHHAKSG2A6pUQz+Apwm4MhlwApJczgCSBAC4krS3gCCZAgMRFrB4UnoAAJEi7B4QksgEpUGkiYwGMggEJWIs+JuhU8OZYSrSKwQ8AocAd8GM1jJoBCnxvWb4+UIsvjQkYu4irwDPwW7CPMVRHYBfoKePSFedfiNvqfKYnACvBaQHj5Gbost9GTgp5C7ZE8byWCx+ethOVFPA6sAWOGc5gtJRaAfa3/DSwCRxYTWQgI/AHQGZnjQPeDS4Q+heLwLp3avxB4vqACzeBdTCRCCTSC/wF2dOsSXCKEQDP4JWBVt2YSeQWS4A+1fWgpkUcgDbyLmYSvgKyd9lLCuzST2MuzFvMVGAC6I+1W8C6NJKTOoCeHt4D8uXGh+58p4V2chIyTSB15BekV3yfxFzAFTAKPwEvG8SJxpkf+Upcb2QP8AVZPsB1EDxqrAAAAAElFTkSuQmCC" },
      ],
      resizeTime:null,
    };
  },

  beforeDestroy() {  
    if (this.resizeTime) {
      clearTimeout(this.resizeTime);  
    }
    $(window).off("resize").resize();
  },

  mounted() {
    var $vue = this;

    // 事先准备
    (function () {
      // 获取终端类型
      $vue.$app
        .post("/node/typeList?a=" + Math.random(), {})
        .then((response) => {
          if (response.data.code == 0) {
            $vue.nodeTypeList = response.data.data;
          } else {
          }
        });
      // 获取当前会议室
      $vue.$app
        .post("/boardroom/info?a=" + Math.random(), { roomNo: $vue.getMeetingRoomNo })
        .then((response) => {
          if (response.data.code == 0) {
            // 会议室名称
            $vue.boardRoomName = response.data.data.roomName;
            // 赋值设备集合数据
            $vue.remarkIds = response.data.data.publicNodeIds;
          }
        });
      // 获取已存在的终端
      $vue.getNodes();
    })();

    // 终端布局对象

    let ControlCenter = new MeetingControl(
      document.getElementById("divLayoutMainCenter"),
      {
        layoutMode: { layout: true },
        btnDisabled: document.getElementById("btnDisabled"),
        btnApply: document.getElementById("btnApply"),
        alignBtn: document.getElementsByClassName("alignBtn"),
        alignToolBar: document.getElementById("alignToolBar"),
      },
      {
        // 加载布局背景
        eventImgLoad: function (e, callback) {
          callback();
        },
        // 加载终端布局数据
        eventNodeLoad: function (e, callback) {
          let that = e;

          // 获取终端相关图标
          $vue.$app
            .post("node/roomNodeLayoutList?a=" + Math.random(), { })
            .then((res) => {
              if (res.data.code == 0) {

                $vue.$app
                  .post("/layout/getNodeLayout?a=" + Math.random(), { roomNo: $vue.getMeetingRoomNo })
                  .then((response) => {

                    try {
                      if (response.data.code == 0) {
                        if (callback) {
                          // 获取终端图标方案
                          $vue.nodeIconList = [];
                          // 获取椅子图标方案
                          $vue.chairIconList = [];
                          res.data.data.map((item)=>{
                            // 终端类型不使用图标和侯会屏暂不添加到终端图标中
                            if (item.type == "device" && item.style != "0") {
                              $vue.nodeIconList.push(item);
                            }
                            if (item.type == "chair") {
                              $vue.chairIconList.push(item);
                            }
                          })

                          var result = response.data;
                          callback(
                            result.data,
                            null,
                            $vue.nodeIconList,
                            $vue.chairIconList,
                          );
                        }
                      } else {
                        that.message(response.data.msg, response.data.cod);
                      }
                    } catch (e) {}

                  });
              }
            });
        },
        // 加载会议数据
        eventMeetingLoad: function (e, callback) {},
        // 加载人员数据
        eventPersonLoad: function (e, callback) {
          if (callback) {
            callback([]);
          }
        },
        // 布局图片加载完成 - 调整大小
        callback_loadbg: function () {
          // 清除绑定窗口变化事件
          $(window).off("resize").resize();
          // 窗口变化时重新加载桌子布局
          $vue.resizeTime = null;
          $(window).off("resize").resize(function() {
            if ($vue.resizeTime) {
              clearTimeout($vue.resizeTime);  
            }
            $vue.resizeTime = setTimeout(() => {
              ControlCenter.loadBgImg(function (e) {
                // 加载数据
                ControlCenter.Refreshs(e,)
              })
            }, 500);
          })

          //窗体高度
          $("#divLayoutMainCenter").css({
            height: $("body").height() - 301 + "px",
          });

          let cBoxObj = $("#divLayoutMainCenterDivBox");
          cBoxObj.removeClass();
          if (cBoxObj.height() >= $("#divLayoutMainCenter").height()) {
            cBoxObj.addClass("bigImg");
          } else {
            cBoxObj.addClass("smallImg");
          }
        },
        callback_meetingback: function (e) {},
        callback_load: function (e) {
          let that = e;
          // 监听Ctrl按下放开，用于选择
          $(document)
            .off("keydown keyup")
            .on("keydown", function (e) {
              let keycode = e.keyCode || e.which;
              if (keycode == 17) {
                that.layoutMode.select = true;
              }
            })
            .on("keyup", function (e) {
              let keycode = e.keyCode || e.which;
              if (keycode == 17) {
                that.layoutMode.select = false;
              }
            });
        },
        /*绑定页面按钮事件*/
        bindEvent: function (e) {
          let that = e;
          $("#btnAddNode,#searchWiFiEInk,#btnNodeList,#btnSetScene").show();

          /*添加人员弹框*/
          $("#btnAddNode")
            .unbind("click")
            .click(function () {
              $vue.internalNodeInfoModal = true;
            });
          // 保存人员布局
          $("#btnApply")
            .unbind("click")
            .click(function () {
              that.saveLayoutNodes(
                "/layout/saveNodeLayout?a=" + Math.random(),
                null,
                $vue
              );
            });
          // 删除人员事件
          $("#btnDisabled")
            .off()
            .on("click", function () {
              let nodeDisabledIds = [];
              $.each(
                $(
                  "div.selected[data-type='node'],div.selected[data-type='equip']"
                ),
                function (index, item) {
                  let nodeID = $(this).attr("keyVal");
                  nodeDisabledIds.push(nodeID);
                  // that.treatData().delNode(nodeID);
                }
              );
              // 取消授权
              $vue.updateNodePermit(
                nodeDisabledIds,
                0
              );
              // that.refresh().node_Person();
              $(this).fadeOut();
            });
          // 终端列表按钮
          $("#btnNodeList")
            .off()
            .on("click", function () {
              $vue.nodeListModal = true;
              $vue.showNodeJoinStatus = -1;
              $vue.nodeSearch = "";
              $vue.getNodeList();
            });
        },
        eventConfirm: function (type, objData) {
          if (objData) {
            $vue.$Modal[type](objData);
          }
        },
        eventPrompt: function (msg, status) {
          switch (parseInt(status)) {
            case 0:
              $vue.$Message.success(msg);
              break;
            case 1:
              $vue.$Message.warning(msg);
              break;
            default:
              $vue.$Message.info(msg);
              break;
          }
        },
        click: function (e, data) {
          let that = e || $vue.ControlCenter;
          switch (data.eleType) {
            case 1: //单击终端
              $vue.getNodeInfo(data.pkid);
              break;
            case 2: //单击座位
              $vue.getNodeInfo(data.pkid);
              break;
            case 3: //单击人员
              break;
            case 4: //单击设备
              $vue.getNodeInfo(data.pkid);
              break;
            default:
          }
        },
      }
    );
    this.$store.commit("setControlCenter", ControlCenter);
  },
  methods: {
    // 获取设备列表
    getRemarkList(){
      this.remarkList = [];
      if (this.remarkIds) {
        this.$app
          .post("/admin/publicNode/list?a=" + Math.random(), { publicNodeIds: this.remarkIds.split(",") })
          .then((response) => {
            if (response.data.code == 0) {
              // 赋值设备集合数据
              this.remarkList = response.data.data;
              this.remarkBol = true
            } else{
              this.$Message.error(res.data.msg);
            }
          });
      } else{
        this.remarkBol = true
      }
    },
    editRembeFile() {
      this.editData = {};
      this.uploadFile = null;
    },
    // 显示会议室终端列表
    getNodeList() {
      this.loading = true;
      let nodeTypes = [];
      if (this.nodeTypes) {
        nodeTypes.push(this.nodeTypes)
      }
      this.$app
        .post("/boardroom/node/list?a=" + Math.random(), {
          pageNo: this.currentPage,
          pageSize: this.pageSize,
          search:this.nodeSearch,
          nodeJoinStatus:1,             // 状态已启用
          roomNo: this.getMeetingRoomNo,
          nodeTypes:nodeTypes,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.dataTotal = res.data.data.total;
            this.nodeListData = res.data.data.records;

            this.loading = false;
          } else {
            this.$Message.warning("终端列表数据异常！");
          }
        });
    },
    //选择删除
    ok() {
      let delIds = "";
      if (this.nodeIds == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.nodeIds.length; i++) {
        delIds += this.nodeIds + ",";
      }
      delIds = delIds.substring(0, delIds.length - 1);
      var that = this
      this.$app
        .post("/node/delRoomNodeList", {
          nodeIds: delIds,
          confirmDel:false,
          roomNo: this.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            that.confirmDelModal = false;
            that.$Message.success("删除成功！");
            that.getNodeList();

            that.ControlCenter.nodes = [];
            that.ControlCenter.refresh().node_Person();

            let data = {
              nodeIds: this.nodeIds,
            }

            this.sendNodeCancelAuth(data,[delIds])

          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //删除取消
    cancel() {
      this.nodeIds = [];
      this.nodeRelIds = [];
      this.getNodeList();
    },
    // 终端列表页码切换
    changePage(page) {
      this.currentPage = page;
      this.getNodeList();
    },
    //终端列表选中数据
    outHandleRowChange(selection) {
      this.nodeIds = selection.map((item) => item.pkid);
      this.nodeRelIds = selection.map((item) => item.nodeRelID);
    },
    // 发送终端取消授权状态
    sendNodeCancelAuth(data,nodeIds){
      const clientType = this.$store.state.app.enums.clientType;

      data.roomNo = this.$store.state.app.meetingRoomNo;
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "nodeCancelAuth", 
        data,
        [
          {
            rooms: [this.$store.state.app.meetingRoomNo],
            meetings: null,
            nodes: null,
            users: null,
            clients: [clientType.GUIDE],
            type: "Allow"
          },
          {
            rooms: null,
            meetings: null,
            nodes: nodeIds,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );
    },
    // 发送终端授权状态
    sendNodeAuth(data,nodeIds){
      const clientType = this.$store.state.app.enums.clientType;
      data.roomNo = this.$store.state.app.meetingRoomNo
      this.$_commSocket.sendTos_Room_Meeting_Nodes_Users_Client_Type(
        "nodeAuth", 
        data,
        [
          {
            rooms: this.$store.state.app.meetingRoomNo,
            meetings: null,
            nodes: null,
            users: null,
            clients: [clientType.GUIDE],
            type: "Allow"
          },
          {
            rooms: null,
            meetings: null,
            nodes: nodeIds,
            users: null,
            clients: null,
            type: "Allow"
          },
        ],
      );
        
    },
    // 修改终端信息
    addOrUpdateNode(nodeId) {
      this.isRoomEditNode = true;
      this.internalNodeInfoModal = false;
      let self = this.ControlCenter;
      self.saveLayoutNodes(
        "/layout/saveNodeLayout?a=" + Math.random(),
        (()=>{
          self.Refreshs("",true);

          if (this.permitOpt) {
            this.updateNodePermit(
              this.currRowData.pkid,
              1
            );
          }
          this.getNodeList();
          let data = {
            nodeIds:[nodeId],
          }
          this.sendNodeAuth(data, [nodeId]);
        }),
        this
      );
    },
    // 获取终端信息
    getNodeInfo(nodeID, isAuthorize,params) {
      this.$refs.nodeInfoModal.getNodeInfo(nodeID, isAuthorize,params);
    },
    // 删除会议室终端关联
    delRoomNode(row, confirmDel) {
      let that = this;

      that.$app
        .post("/node/delRoomNode?a=" + Math.random(), {
          nodeID: row.pkid,
          nodeRelID: row.roomNodeRelId,
          confirmDel: confirmDel,
          roomNo: that.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            if (res.data.data) {
              that.confirmDelModal = false;
              that.$Message.success("删除成功！");
              that.getNodeList();

              that.ControlCenter.nodes = [];
              that.ControlCenter.refresh().node_Person();
              let data = {
                nodeIds: [row.pkid],
              }

              this.sendNodeCancelAuth(data,[row.pkid]);

            } else {
              that.confirmDelModal = true;
            }
          } else {
            that.$Message.warning(res.data.msg);
          }
        });
    },
    //修改终端授权状态      isSubassembly: 是否是子组件调用启用方法
    updateNodePermit(nodeID, status,isSubassembly) {

      let that = this;
      if (status == 0) {
        let nodeIds = [];
        if (nodeID instanceof Array) {
          nodeIds = nodeID;
        } else{
          nodeIds.push(nodeID);
        }
        that.$app
        .post("/boardroom/node/disabled?a=" + Math.random(), {
          nodeIds: nodeIds,
          roomNo: that.getMeetingRoomNo,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // 取消授权后删除数据
            let nodes = that.ControlCenter.getNodes(true);
            for (let i = nodes.length - 1; i >= 0; i--) {
              if (nodeIds.indexOf(nodes[i].nodeId) != -1) {
                that.ControlCenter.nodes.splice(i, 1);
              }
            }
            that.$Message.success("已取消启用！");
            // that.ControlCenter.refresh().node_Person();
            //刷新布局
            let self = that.ControlCenter;
            self.Refreshs("",true);

            let data = {
              nodeIds: nodeIds,
            }

            this.sendNodeCancelAuth(data,nodeIds);


            this.getNodeList();
          } else{
            that.$Message.warning(res.data.msg);
            this.getNodeList();
          }
        })

      } else{
        let nodeIds = [];
        if (nodeID instanceof Array) {
          nodeIds = nodeID;
        } else{
          nodeIds.push(nodeID);
        }
        that.$app
          .post("/boardroom/node/enabled?a=" + Math.random(), {
            nodeIds: nodeIds,
            roomNo: that.getMeetingRoomNo,
          })
          .then((res) => {
            if (res.data.code == 0) {
              if (res.data.data) {
                that.ControlCenter.treatData().addNode(res.data.data);
              }
              let self = this.ControlCenter;
              self.Refreshs("",true);

              that.permitOpt = false;
              that.nodeInfoModal = false;
              that.$Message.success("启用成功！");
              if (!isSubassembly) {
                that.getNodeInfo(nodeID);
              }

              let data = {
                nodeIds: nodeIds,
              }

              this.sendNodeAuth(data,nodeIds);

              this.getNodeList();
            } else{
              that.$Message.warning(res.data.msg);
              this.getNodeList();
            }
          })
      }
    },
    // 关闭终端信息弹框
    closeNodeInfo() {
      this.isRoomEditNode = true;
      this.internalNodeInfoModal = false;
      if (this.permitOpt) {
        this.permitOpt = false;
      }
    },
    // --------- 文件上传部分 ----------
    beforeUpload(file) {
      this.uploadFile = file;
    },
    overSize(file, fileList) {
      this.$Message.warning("请上传大小不超过2M的文件！");
    },
    confirmUpload() {
      if (this.uploadFile != null) {
        this.loading = true;
        let formData = new FormData();
        formData.append("file", this.uploadFile);
        formData.append("roomNo", this.getMeetingRoomNo);
        this.$app
          .post("/file/uploadRoomScene?a=" + Math.random(), formData)
          .then((res) => {
            if (res.data.code == 0) {
              this.ControlCenter.bgImg = null;
              
              //获取当前操作的会议室
              this.$misc.findCurrBoardRoom(this, (res) => {
                if (res.code == 0) {
                  localStorage.setItem("layoutBackgroundPath", res.data.layoutBackgroundPath);
                  this.ControlCenter.refresh().chart();
                }
              });
              this.$Message.success("上传成功！");
              this.loading = false;
              this.setSceneModal = false;
              this.uploadFile = null;
            } else {
              this.$Message.warning(res.data.msg);
              this.loading = false;
            }
          });
      } else if (
        this.uploadFile == null &&
        Object.keys(this.editData).length > 0
      ) {
        this.setSceneModal = false;
      } else if(
        this.uploadFile == null &&
        Object.keys(this.editData).length == 0
      ){
        this.$Message.warning("请先选择要上传的文件！");
      }
    },
    // 更换场景
    setScene() {
      let userImgUrl = localStorage.getItem("setUserImgUrl")
      let layoutBackgroundPath = localStorage.getItem("layoutBackgroundPath");
      if (userImgUrl && layoutBackgroundPath) {
        this.editData = {
          name: "",
          src: userImgUrl + layoutBackgroundPath,
        };
      }
      this.$refs.upload.clearFiles();
      this.setSceneModal = true;
    },
    //搜索
    searchNodeList() {
      this.currentPage = 1;
      this.getNodeList();
    },
    // 筛选终端类型
    nodeTypeChange(){
      this.getNodeList();
    },
    //获取所有终端信息
    getNodes() {
      this.$refs.nodeInfoModal.getNodes();
    },
    // 搜索WiFi墨水屏
    seachInkScreen() {
      // 按钮加载
      this.wiFiEInkLoading = true;
      this.$app.post("/node/searchWiFiTablePlate?a=" + Math.random(), { roomNo: this.getMeetingRoomNo }).then((res) => {
        if (res.data.code == 0) {
          this.$Message.success("搜索成功，请授权添加");
          let self = this.ControlCenter;
          self.Refreshs("",true);
        } else {
          this.$Message.error("搜索失败，请检查配置");
        }
        // 按钮释放
        this.wiFiEInkLoading = false;
      });
    },
  },
};
</script>
