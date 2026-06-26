<style lang="less">
#tableFooter {
  text-align: center;
  cursor: pointer;

  i {
    vertical-align: middle;
  }

  span {
    vertical-align: middle;
    color: #2292fc;
  }
}

.table-tr-hide {
  display: none;
}

.vote-list {
  .ivu-table-body {
    td {
      cursor: move !important;
    }
  }
}

.scoreModalBox{
  .templateBox{
    color: #2d8cf0;
    position: absolute;
    bottom: 19px;
    cursor: pointer;
  }
}

.voteModalCard {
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

.scoreResultBox{
  padding: 0 16px;

  .voteTitle{
    font-size: 16px;
    color: #333333;
    margin-bottom: 16px;
  }

  .scoreTitle{
    font-size: 13px;
    color: #9E9E9E;
    margin-bottom: 12px;
  }

  .selectionList{
    color: #333333;
    font-size: 13px;
    margin-bottom: 24px;

    &:last-child {
      margin-bottom: 0;
    }

    .scoreTitle{
      color: #9E9E9E;
    }

    .reviewText{
      margin-bottom: 16px;

      &:last-child {
        margin-bottom: 0;
      }
    }
    .resultList{
      color: #2097F3;
    }

    .resultBox{
      margin-right: 40px;
    }

    .reviewBox{
      max-height: 270px;
      overflow: auto;
      background-color: #F8F8F9;
      padding: 10px 10px 6px 16px;

      .reviewList{
        margin-bottom: 10px;

        .reviewUserName{
          display: flex;
          align-items: center;
          margin-bottom: 6px;
          font-size: 14px;

          img{
            width: 16px;
            height: 16px;
            margin-right: 5px;
          }
        }

        .reviewListText{
          margin: 0 28px 0 20px;
          padding-bottom: 10px;
          border-bottom: 1px solid rgba(216, 216, 216, 0.5);
        }
      }
    }
  }

}
</style>

<template>
  <div class="vote-list">
    <meet-select></meet-select>
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="6">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addVote" v-if="meetingID">添加</Button>
            <Button type="primary" style="margin: 0 15px;" @click="importVote" v-if="meetingID">导入投票</Button>
            <Button type="success" @click="importScore" v-if="meetingID">导入评分</Button>
            &nbsp;
          </Row>
        </Col>
        <Col span="18">
        <Row type="flex" justify="end" class="mainHeaderR">
          <label>所属会议：</label>
          <Select v-model.trim="meetingID" @on-change="switchMeeting" placeholder="请选择会议名称查询" style="width: 200px">
            <Option v-for="item in meetingList" :value="item.pkid" :key="item.pkid">{{ item.meetingName }}
            </Option>
          </Select>
          <label>所属议题：</label>
          <Select v-model.trim="topicId" @on-change="switchTopic" placeholder="默认全部议题" ref="autocomplete"
            style="float: right; width: 200px; margin-right: 10px" clearable>
            <Option v-for="item in topicList" :value="item.pkid" :key="item.pkid">{{ item.title }}
            </Option>
          </Select>
          <Select v-model.trim="isTiming" @on-change="searchList" clearable placeholder="请选择是否为定时投票"
            style="width: 150px">
            <Option :value="1">定时投票</Option>
            <Option :value="0">非定时投票</Option>
          </Select>
          <!--搜索-->
          <Input v-model.trim="voteSearch" placeholder="请输入投票名称查询" style="width: 200px" @on-change="searchList"
            clearable />
        </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <DragableTable ref="T1" v-model="tableData1" :columns-list="tableColumns1" @on-selection-change="changeChose"
          @on-select-all="selectAll" @on-end="handleSort" @on-select="getTableChosedValue">
        </DragableTable>

        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
          <Row type="flex" justify="start" class="mainFooterL">
            <Poptip confirm placement="top-start" title="是否删除所选投票？" @on-ok="ok" @on-cancel="cancel">
              <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
            </Poptip>
          </Row>
          </Col>
          <Col span="7">
          <Row type="flex" justify="center" class="mainFooterC">
            <!-- 文字描述 -->
            可通过拖动列表行进行上下排序，也可以在此控制投票的开始、结束
          </Row>
          </Col>
          <Col span="10">
          <Row type="flex" justify="end" class="mainFooterR">
            <Page
              :total="dataTotal"
              :page-size="pageSize"
              :current="currentPage"
              @on-change="changePage"
              show-sizer
              @on-page-size-change="changePageSize"
              :page-size-opts="pageSizeOpts">
            </Page>
          </Row>
          </Col>
        </Row>
        <!--删除提示框-->
        <Modal :mask-closable="false" v-model.trim="modal2" width="360">
          <p slot="header" style="color: #f60; text-align: center">
            <Icon type="information-circled"></Icon>
            <span>确认删除</span>
          </p>
          <div style="text-align: center">
            <p>删除后投票将无法恢复</p>
          </div>
          <div slot="footer">
            <Button type="error" size="large" long :loading="modal_loading" @click="del">删除
            </Button>
          </div>
        </Modal>

        <!--取消提示框-->
        <Modal :mask-closable="false" v-model.trim="modal3" width="360" :title="modal3Title">
          <div class="modalContent">
            <p style="font-size: 16px">你确认要{{ modal3Title }}吗？</p>
          </div>
          <div slot="footer" >
            <Button type="text" :loading="modal_loading" @click="modal3=false">取消
            </Button>
            <Button type="primary" :loading="modal_loading" @click="handleSubmit">确认
            </Button>
            <!-- <Button type="error" :loading="modal_loading" @click="startVote(2)">完成投票
            </Button> -->
          </div>
        </Modal>

        <!--取消提示框-->
        <Modal :mask-closable="false" v-model.trim="modal4" width="360" title="开始投票">
          <div class="modalContent">
            <p style="font-size: 16px">{{ modal4Title }}</p>
          </div>
          <div slot="footer">
            <Button type="text" :loading="modal_loading" @click="cancelStart">取消
            </Button>
            <Button type="primary" :loading="modal_loading" @click="startVote(1)">开始新的投票
            </Button>
          </div>
        </Modal>

        <Modal :mask-closable="false" :width="800" :height="500" v-model.trim="showCurrentTableData" title="查看投票结果">
          <Table :data="tableData2" :columns="tableColumns2" stripe></Table>
          <div style="overflow: hidden; margin-top: 10px">
            <div style="float: right">
              <Page :total="receiverTotal" :page-size="receiverPageSize" :current="receiverPageNum"
                @on-change="changeReceiverPage"></Page>
            </div>
          </div>
        </Modal>
      </Row>
      <Modal :mask-closable="false" v-model="voteOptModal" title="投票选项" class="voteOptModal">
        <Table :columns="voteOptCol" :data="voteOptData" :row-class-name="rowClassName">
          <!--<p slot="footer" id="tableFooter" @click="addvoteOpt" style="">-->
          <!--<Icon color="#2292FC" type="android-add-circle" size="18"/>-->
          <!--<span>添加</span>-->
          <!--</p>-->
        </Table>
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
          <FormItem label="所属会议：">
            <Select v-model.trim="meetingID" placeholder="请选择会议名称查询" :disabled="true">
              <Option v-for="item in meetingList" :value="item.pkid" :key="item.pkid">{{ item.meetingName }}
              </Option>
            </Select>
          </FormItem>
          <FormItem label="所属议题：">
            <Select v-model.trim="scoreTopicId">
              <Option v-for="item in topicList" :value="item.pkid" :key="item.pkid">{{ item.title }}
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

      <!-- 投票评分结果 -->
      <Modal
        :mask-closable="false"
        v-model="scoreResultModal"
        title="查看投票结构"
        width="720">
        <div class="scoreResultBox">
          <div class="voteTitle">{{ voteInfo.vTitle }}</div>
          <div class="selectionList">
            <div class="scoreTitle">投票规则:</div>
            <span class="resultBox">
              <span>类型：</span>
              <span class="resultList">{{ voteInfo.doneType == 1? "末次有效": "首次有效" }}</span>
            </span>
            <span class="resultBox">
              <span>模式：</span>
              <span class="resultList">{{ voteInfo.isAnonymous == 1? "匿名投票": "实名投票" }}</span>
            </span>
          </div>
          <div class="selectionList">
            <div class="scoreTitle">数据统计:</div>
            <span class="resultBox">
              <span>平均评分：</span>
              <span class="resultList">{{ setAverage(voteInfo) }}</span>
            </span>
            <span class="resultBox">
              <span>应评人数：</span>
              <span class="resultList">{{ userIds.length }}</span>
            </span>
            <span class="resultBox" v-if="voteInfo && voteInfo.voteItems">
              <span>实评人数：</span>
              <span class="resultList" >{{ itemList.length / voteInfo.voteItems.length }}</span>
            </span>
            <span class="resultBox" v-if="voteInfo && voteInfo.voteItems">
              <span>弃评人数：</span>
              <span class="resultList">{{ userIds.length - (itemList.length / voteInfo.voteItems.length) }}</span>
            </span>
          </div>
          <div class="selectionList">
            <div class="scoreTitle">投票项得分:</div>
            <div class="reviewText" v-for="item,index in voteInfo.voteItems" :key="index">
              <span>{{ index + 1 }}、</span>
              <span>{{ item.itemName }}</span>
              <span class="resultList">（{{ setItemScore(item) }}分）</span>
            </div>
          </div>
          <div class="selectionList">
            <div class="scoreTitle">评议信息:</div>
            <div class="reviewBox">
              <div class="reviewList" v-for="item,index in voteInfo.reviewList" :key="index">
                <div class="reviewUserName">
                  <img src="@/images/reviewUserIcon.png" alt="">
                  {{ item.commentUserName }}
                </div>
                <div class="reviewListText">{{ item.content }}</div>
              </div>
              <div style="text-align: center;color: #999;padding: 15px;" v-if="!voteInfo.reviewList || voteInfo.reviewList.length == 0">
                暂无数据
              </div>
            </div>
          </div>
        </div>
        <div slot="footer">
          <Button type="text"  @click="scoreResultModal=false">取消</Button>
          <Button type="primary" @click="scoreResultModal=false">确认</Button>
        </div>
      </Modal>
    </Card>
  </div>
</template>
<script>
import DragableTable from "@/components/dragable-table/dragable-table";
import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import UploadFiles from "@/components/upload-files/upload-files";
export default {
  votelist: this,
  components: {
    DragableTable,
    MeetSelect,
    UploadFiles,
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
    setAverage(){
      return (data)=>{
        if (!data.voteItems) {
          return
        }
        let scoresNum = 0;
        
        data.voteItems.map((item)=>{
          scoresNum += this.setItemScore(item);
        })
        return Math.round(scoresNum / data.voteItems.length * 100) / 100;
      }
    },
  },
  data() {
    return {
      voteInfo:{},              // 评分结果详情
      scoreResultModal: false,  // 投票评分结果弹框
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
      importText: "导入评分",
      modal3: false,
      modal4: false,
      modal3Title:"完成投票",
      modal4Title: "你确认要开始投票吗，是否继续？",
      type:null,
      previousVoteId: 0,
      meetingList: [],
      topicList: [],// 议题集合数据
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts:[10,20,30,40,50,200],
      meetingID: "",
      topicId: 0,
      progressTopicId: null,// 进行中的议题id
      voteID: 0,
      excludeUserIds: [],
      voteMethod: 0,
      showCurrentTableData: false, //隐藏投票结果
      meetingSearch: "",
      deleteId: null,
      SelectedDatas: null,
      endSelectData: [],
      voteSearch: "",
      modal2: false,
      modal_loading: false,
      tableData1: [],
      timing: 0,
      isTiming: "",
      leastUnit:"meeting",           // 会议最小单位
      tableColumns1: [
        {
          type: "selection",
          width: 60,
          align: "center",
        },
        {
          title: "投票名称",
          key: "vTitle",
          minWidth: 300,
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.vTitle},
              style:{
                cursor:"pointer"
              }
            },params.row.vTitle)
          }
        },
        {
          title: "投票类型",
          width: 90,
          key: "vItemType",
          render: (h, params) => {
            const row = params.row;
            return h("div", row.vItemType === 1 ? "默认项" : row.vItemType === 2 ? "自定义": "评分");
          },
        },
        {
          title: "投票模式",
          key: "isAnonymous",
          width: 100,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            return h("div", row.isAnonymous == "0" ? "实名投票" : "匿名投票");
          },
        },
        {
          title: "状态",
          key: "vStatus",
          width: 100,
          sortable: false,
          render: (h, params) => {
            const row = params.row;
            let color = "";
            let text = "";
            switch (row.vStatus) {
              case 0:
                color = "#82af6f";
                text = "未开始";
                break;
              case 1:
                color = "#d15b47";
                text = "进行中";
                break;
              case 2:
                color = "#abbac3";
                text = "已完成";
                break;
              case 3:
                color = "#abbac3";
                text = "已取消";
                break;
              default:
                color = "#82af6f";
                text = "未开始";
                break;
            }
            return h(
              "Tag",
              {
                props: {
                  type: "border",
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
        {
          title: "操作时间",
          key: "updateTime",
          width: 150,
          sortable: false,
        },
        {
          title: "操作",
          key: "action",
          width: 345,
          align: "center",
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            // 显示开始投票按钮的状态
            var isShow = false;
            // 当前是议题单位模式
            var isTopicUnit = this.leastUnit === "topic";
            // 投票绑定的议题是在进行中的议题
            var isProgress = params.row.topicId === this.progressTopicId;
            // 判断是否是议题单位模式
            if (isTopicUnit) {
              // 是则判断投票绑定的议题是否是进行中的议题
              if (isProgress) {
                // 是则设置为显示
                isShow = true;
              }
            } else {
              // 不是议题单位模式则不限制按钮
              isShow = true;
            }
            var isrvItemType = params.row.vItemType === 1 ? true : false; // 1默认项  自定义
            var isvStatus = params.row.vStatus == 1 ? true : false; //0未开始  1进行中   2已完成  3已取消
            return h("div", [
              // h(
              //   "Tooltip",
              //   {
              //     props: {
              //       content: isvStatus ? "正在进行无法修改" : "修改",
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
                  disabled: params.row.vStatus == 0 || params.row.vStatus == 3 ? false : true,
                  //   disabled: isvStatus
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let query = {
                      voteId: params.row.pkid,
                      id: this.meetingID,
                    };
                    this.$router.push({
                      name: "vote_edit",
                      query: query,
                    });
                  },
                },
              }, '修改'),
              //   ]
              // ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: isShow ? isvStatus ? "正在进行无法开始投票" : "开始投票" : "当前投票绑定的议题未进行中",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "primary",
                      icon: "ios-play",
                      size: "small",
                      // shape: "circle",
                      disabled: isShow ? isvStatus ? true : false : true,
                    },
                    style: {
                      margin: "0 2px",
                      position: "relative",
                    },
                    on: {
                      click: () => {
                        this.voteID = params.row.pkid;
                        this.timing = params.row.timing;
                        this.excludeUserIds = params.row.excludeUserIds;
                        this.modal4 = true;
                      },
                    },
                  }, '投票'),
                ]
              ),

              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: params.row.vStatus == 1 ? "完成" : "未开始投票无法完成",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "success",
                      icon: "android-done",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.vStatus == 1 ? false : true,
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.voteID = params.row.pkid;
                        this.modal3 = true;
                        this.type = 2
                        this.modal3Title ="完成投票"
                      },
                    },
                  }, '完成'),
                ]
              ),
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: params.row.vStatus == 1 ? "取消" : "未开始投票无法取消",
                    placement: "top",
                  },
                },
                [
                  h("Button", {
                    props: {
                      type: "error",
                      icon: "android-cancel",
                      size: "small",
                      // shape: "circle",
                      disabled: params.row.vStatus == 1 ? false : true,
                    },
                    style: {
                      margin: "0 2px",
                    },
                    on: {
                      click: () => {
                        this.voteID = params.row.pkid;
                        this.modal3 = true;
                        this.type = 3
                        this.modal3Title ="取消投票"
                      },
                    },
                  }, '取消'),
                ]
              ),
              h('Dropdown',
                {
                  props: {
                    transfer: true,
                  },
                },
                [
                  h('div', [
                    h('Button', {
                      props: {
                        type: 'primary',
                        size: 'small',
                        icon: "ios-more",
                      },
                      style: {
                        margin: "0 2px",
                      },
                      class: {
                        'dropdownIcon': true
                      },
                    }, '更多')
                  ]),
                  h('DropdownMenu', {
                    slot: 'list'
                  }, [
                    h('DropdownItem', {
                      class: {
                        'dropdownIcon2': true
                      }
                    }, [
                      h(
                          "Tooltip",
                          {
                            props: {
                              transfer: true,
                              content: isrvItemType ? "默认项投票无法查看投票项" : "查看投票项",
                              placement: "top",
                            },
                            style:{
                              margin: "0 0 5px 0",
                              display: 'block'
                            }
                          },
                          [
                            h("Button", {
                              props: {
                                type: "info",
                                icon: "android-list",
                                size: "small",
                                // shape: "circle",
                                disabled: isrvItemType ? true : false,
                              },
                              style:{
                                width:"70px",
                             },
                              on: {
                                click: () => {
                                  this.voteID = params.row.pkid;
                                  this.voteMethod = params.row.aMethod;
                                  this.viewVoteItems();
                                },
                              },
                            }, '投票项'),
                          ]
                        ),
                      h(
                        "Tooltip",
                        {
                          props: {
                            transfer: true,
                            content: params.row.vStatus == 0 ? "未开始投票无法查看投票统计" : "投票统计",
                            placement: "top",
                          },
                          style:{
                            margin: "0 0 5px 0",
                            display: 'block'
                          }
                        },
                        [
                          h("Button", {
                            props: {
                              type: "info",
                              icon: "pie-graph",
                              size: "small",
                              // shape: "circle",
                              disabled: params.row.vItemType == 3? true: params.row.vStatus == 0 ? true : false,
                            },
                            style:{
                                width:"70px",
                            },
                            on: {
                              click: () => {
                                let query = { id: params.row.pkid };
                                this.$router.push({
                                  name: "vote_result",
                                  query: query,
                                });
                              },
                            },
                          }, '统计'),
                        ]
                      ),
                      h(
                        "Tooltip",
                        {
                          props: {
                            transfer: true,
                            content: params.row.vStatus == 0 ? "未开始投票无法查看投票结果" : "投票结果",
                            placement: "top",
                          },
                          style:{
                            margin: "0 0 5px 0",
                            display: 'block'
                          }
                        },
                        [
                          h("Button", {
                            props: {
                              type: "info",
                              icon: "stats-bars",
                              size: "small",
                              // shape: "circle",
                              disabled: params.row.vStatus == 0 ? true : false,
                            },
                            style:{
                                width:"70px",
                            },
                            on: {
                              click: () => {
                                this.voteID = params.row.pkid;
                                this.voteTopicId = params.row.topicId;
                                // 评分投票
                                this.show(this.voteID,params.row.vItemType);
                              },
                            },
                          }, '结果'),
                        ],
                      ),
                      h(
                        "Tooltip",
                        {
                          props: {
                            transfer: true,
                            content: params.row.vStatus != 2 ? "未结束投票无法导出投票" : "导出投票",
                            placement: "top",
                          },
                          style:{
                            display: 'block'
                          }
                        },
                        [
                          h("Button", {
                            props: {
                              type: "info",
                              icon: "android-download",
                              size: "small",
                              disabled: params.row.vStatus != 2 ? true : false,
                            },
                            style:{
                              width:"70px",
                            },
                            on: {
                              click: () => {
                                this.exportVote(params.row.pkid,params.row.vTitle)
                              },
                            },
                          }, '导出'),
                        ]
                      ),
                    ])
                  ])
                ]),
              /*h(
                       "Tooltip",
                       {
                           props: {
                               content: isvStatus ? "正在进行无法删除" : "删除",
                               placement: "top"
                           }
                       },
                       [
                           h("Button", {
                               props: {
                                   type: "error",
                                   icon: "trash-a",
                                   size: "small",
                                   shape: "circle"
                               },
                               style: {
                                   margin: "0 2px",
                                   display: this.$_has("M_Vote_Delete")? "none" : "inline-block"
                                   // display: isvStatus || params.row.vStatus == 1  ? "none" : "inline-block"
                               },
                               on: {
                                   click: () => {
                                       this.deleteId = params.row.pkid;
                                       this.modal2 = true;
                                   }
                               }
                           })
                       ]
                   )*/
            ]);
          },
        },
      ],
      tableData2: [],
      receiverPageSize: 12,
      receiverPageNum: 1,
      receiverSize: 0,
      receiverTotal: 0,
      //投票结果格式
      tableColumns2: [
        {
          title: "投票名称",
          key: "voteName",
          render:(h,params) => {
            return h("span",{
              attrs: {title: params.row.voteName},
              style:{
                cursor:"pointer"
              }
            },params.row.voteName)
          }
        },
        {
          title: "投票项",
          key: "itemName",
          sortable: false,
        },
        {
          title: "投票人",
          key: "userName",
          sortable: false,
        },
        {
          title: "终端编号",
          key: "nodeName",
          sortable: false,
        },
        {
          title: "操作时间",
          key: "updateTime",
          sortable: false,
        },
      ],
      voteOptModal: false,
      //投票选项表格
      voteOptCol: [
        {
          title: "默认项",
          key: "isDefault",
          width: 140,
          sortable: false,
          render: (h, params) => {
            return h("div", [
              h(
                "Tooltip",
                {
                  props: {
                    transfer: true,
                    content: "未设置默认未投票方式",
                    placement: "right",
                    disabled: this.voteMethod == 3,
                  },
                },
                [
                  h("radio", {
                    props: {
                      disabled: true,
                      value:
                        this.voteMethod != 3 ? false : params.row.isDefault,
                    },
                    on: {
                      "on-change": (val) => {
                        this.voteOptData.forEach((item, i) => {
                          if (params.index !== i) {
                            item.isDefault = false;
                          } else {
                            item.isDefault = val;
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
        {
          title: "投票项",
          key: "itemName",
          render: (h, params) => {
            if (params.row.isEdit) {
              return h("Input", {
                props: {
                  value: params.row.itemName,
                },
                on: {
                  "on-change": (event) => {
                    params.row.itemName = event.target.value; //双向绑定
                    this.voteOptData[params.index] = params.row;
                  },
                  "on-blur": (event) => {
                    params.row.isEdit = false;
                  },
                },
              });
            } else {
              return h("div", params.row.itemName);
            }
          },
        },
        /*{
                        title: "操作",
                        key: "action",
                        width: 220,
                        align: "center",
                        render: (h, params) => {
                            return h("div", [
                                h(
                                    "Tooltip",
                                    {
                                        props: {
                                            content: "修改",
                                            placement: "top"
                                        }
                                    },
                                    [
                                        h("Button", {
                                            props: {
                                                type: "success",
                                                icon: "edit",
                                                size: "small",
                                                shape: "circle"
                                            },
                                            style: {
                                                margin: "0 2px"
                                            },
                                            on: {
                                                click: () => {
                                                    // this.voteOptData[params.index].isEdit = true;

                                                    params.row.isEdit = true;
                                                    // //console.log(this.voteOptData)
                                                    // this.voteOptData[params.index] = params.row;
                                                }
                                            }
                                        })
                                    ]
                                ),
                                h(
                                    "Tooltip",
                                    {
                                        props: {
                                            content: "删除",
                                            placement: "top"
                                        }
                                    },
                                    [
                                        h("Button", {
                                            props: {
                                                type: "error",
                                                icon: "trash-a",
                                                size: "small",
                                                shape: "circle"
                                            },
                                            style: {
                                                margin: "0 2px"
                                            },
                                            on: {
                                                click: () => {

                                                    this.voteOptData[params.index].isDelete = true;
                                                    //this.voteOptData.splice(params.index, 1);
                                                }
                                            }
                                        })
                                    ]
                                )
                            ]);
                        }
                    }*/
      ],
      voteOptData: [],
      userIds:[],     // 议题下人员ids
      voteTopicId:"",   // 点击结果的投票议题id
      resultMap: new Map(),
      itemList:[],
    };
  },
  methods: {
    setItemScore(data){
      let scoresNum = 0;
      if (!data.scores) {
        return 0
      }
      data.scores.map((item)=>{
        scoresNum += item;
      })
      return Math.round(scoresNum / data.scores.length * 100) / 100; 
    },
    // 投票导出
    async exportVote(id,vTitle){
      this.$store.commit("changeShowLoading", {
        status: true,
        text: "正在导出投票，请等待"
      });

      await this.$app.postFiles("/vote/exportExcel", { voteId: id }, vTitle + '.xls');

      this.$store.commit("changeShowLoading", { status: false, text: "" });
      // this.$app
      //   .getFiles(
      //     "/vote/exportExcel",
      //     { voteId: id },
      //     "导出投票" + ".zip"
      //   )
      //   .then(() => {
      //     this.$store.commit("changeShowLoading", { status: false, text: "" });
      //   });
    },
    // 获取议题下的人员
    getTopicUser(callBack) {
      this.$app
        .post("/meetingTopicUser/list?a=" + Math.random(), {
          topicIds: [this.voteTopicId],
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.userIds = [];
            res.data.data.map((item) => {
              if (item.node && item.node != 0) {
                this.userIds.push(item.userId);
              }
            });
            if (callBack) {
              callBack();
            }
          }
        });
    },
    // 获取投票详情
    getVoteInfo(id){
      // 获取投票项评分
      this.$app
        .post("/vote/getVoteResult", {
          voteID: id,
          pageSize: -1,
          pageNum: 1,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.itemList = res.data.data.array;
            this.$app
              .post("/vote/get", {
                voteId: id,
              })
              .then((res) => {
                if (res.data.code == 0) {
                  // 获取评议列表
                  this.$app
                    .post("/vote/comment/list", {
                      voteIds: [id],
                    })
                    .then((_data) => {
                      if (_data.data.code == 0) {
                        this.voteInfo = res.data.data;
                        this.voteInfo.reviewList = _data.data.data;

                        this.resultMap = new Map();
                        this.itemList.forEach(item => {
                          if (!this.resultMap.has(item.itemId)) {
                            this.resultMap.set(item.itemId, []);
                          }
                          // 将 score 添加到对应 itemId 的数组中
                          this.resultMap.get(item.itemId).push(item.score);
                        });

                        this.voteInfo.voteItems.map((item)=>{
                          item.scores = this.resultMap.get(item.pkid);
                        })

                        this.getTopicUser(()=>{
                          this.scoreResultModal = true;
                        })

                      }
                    });
                }
              });
          }
        });
    },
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
      if (this.topicId) {
        this.scoreTopicId = this.topicId;
      } else{
        this.scoreTopicId = this.topicList[0].pkid;
      }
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
      if (this.topicId) {
        this.scoreTopicId = this.topicId;
      } else{
        this.scoreTopicId = this.topicList[0].pkid;
      }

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
            this.dataList();
          } else{
            this.$Message.error(res.data.msg);
          }
          this.$store.commit("changeShowLoading", { status: false, text: "" });
        });
    },
    rowClassName(row, index) {
      if (row.isDelete) {
        return "table-tr-hide";
      }
    },
    dataList() {
      if (this.meetingID) {
        this.$app
          .post("/vote/page", {
            pageNo: this.currentPage,
            pageSize: this.pageSize,
            voteSearch: this.voteSearch,
            meetingId: this.meetingID,
            topicId: this.topicId,
            isTiming: this.isTiming,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.endSelectData = []
              this.dataTotal = res.data.data.total;
              this.tableData1 = res.data.data.records;

              this.tableData1.forEach((item) => {
                //进行中的会议不能勾选
                if (item.vStatus == 1) {
                  this.$set(item, "_disabled", true);
                }
              });
            }
          });
      }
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
    //接收人员翻页
    changeReceiverPage(page) {
      this.receiverPageNum = page;
      this.dataList2();
    },
    //投票结果数据
    dataList2() {
      this.$app
        .post("/vote/getVoteResult", {
          voteID: this.voteID,
          pageSize: this.receiverPageSize,
          pageNum: this.receiverPageNum,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.tableData2 = res.data.data.array;
            this.receiverSize = res.data.data.size;
            this.receiverTotal = res.data.data.total;
          }
        });
    },
    //投票结果
    show(id,type) {
      if (type == 3) {
        this.getVoteInfo(id);
      } else{
        this.showCurrentTableData = true;
        this.dataList2();
      }
    },
    //删除提示
    del() {
      this.modal_loading = true;
      this.$app
        .post("/vote/delete", {
          deleteId: this.deleteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.modal_loading = false;
            this.modal2 = false;
            this.$Message.success("删除成功");
            this.changePage(1);
          } else {
            this.modal_loading = false;
            this.modal2 = false;
            this.$Message.error(res.data.msg);
          }
        });
    },
    //选择删除
    ok() {
      let delIds = "";
      if (this.endSelectData == null) {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
      for (let i = 0; i < this.endSelectData.length; i++) {
        delIds += this.endSelectData[i].pkid + ",";
      }
      if (delIds.length > 0) {
        delIds = delIds.substring(0, delIds.length - 1);
        this.$app
          .post("/vote/delete", {
            deleteId: delIds,
          })
          .then((res) => {
            if (res.data.code == 0) {
              this.$Message.success("删除成功");
              this.changePage(1);
              const clientType = this.$store.state.app.enums.clientType;
              // 通知客户端、PAD
              this.$_commSocket.sendTo_Meeting_Client(
                "voteReload",
                "",
                this.meetingID,
                [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN,clientType.ELEVATOR_BIG_SCREEN]
              );
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      } else {
        this.$Message.warning("请选择需要删除项！");
        return false;
      }
    },
    //删除取消
    cancel() {
      this.endSelectData = [];
      this.SelectedDatas = null;
      this.dataList();
    },
    //搜索
    searchList() {
      this.currentPage = 1;
      this.$misc.debounce(this.dataList);
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.dataList();
    },
    // 切换分页数量
    changePageSize(size){
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.dataList();
      }
    },
    //添加
    addVote() {
      let query = { id: this.meetingID };
      this.$router.push({
        name: "vote_edit",
        query: query,
      });
    },
    changeChose(data) {
      //选项发生变化的时候使用
      this.endSelectData = data;
    },
    getTableChosedValue(selection, row) {
      //当多选的时候有变化的时候调用该方法
      this.selectall = false;
      this.SelectedDatas = selection;
    },
    selectAll(selection) {
      //全选
      this.selectall = true;
      this.SelectedDatas = selection;
    },
    handleSubmit(){
      if(this.type == 2){
        this.startVote(2)
      } else {
        this.startVote(3)
      }
    },
    startVote(val) {
      this.$app
        .post("/vote/changeStatus", {
          voteID: this.voteID,
          meetingID: this.meetingID,
          val: val,
          previousVoteId: this.previousVoteId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            // 操作当前投票数据的议题
            var topicId = res.data.data.topicId;
            const clientType = this.$store.state.app.enums.clientType;
            //开始投票
            if (val == 1) {
              // 通知客户端、PAD
              this.$_commSocket.sendTo_Meeting_Client(
                "voteStart",
                { voteId: this.voteID, timing: this.timing, topicId: topicId, excludeUserIds: this.excludeUserIds },
                this.meetingID,
                [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.ELEVATOR_BIG_SCREEN]
              );
            }
            //取消投票
            else if (val == 3) {
              // 通知客户端、PAD
              this.$_commSocket.sendTo_Meeting_Client(
                "voteCancel",
                { voteId: this.voteID, topicId: topicId, excludeUserIds: this.excludeUserIds },
                this.meetingID,
                [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.ELEVATOR_BIG_SCREEN]
              );
            }
            //完成投票
            else if (val == 2) {
              // 通知客户端
              this.$_commSocket.sendTo_Meeting_Client(
                "voteEnd",
                { voteId: this.voteID, topicId: topicId, excludeUserIds: this.excludeUserIds },
                this.meetingID,
                [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN, clientType.ELEVATOR_BIG_SCREEN]
              );
            }

            this.dataList();
          }else{
            this.$Message.error(res.data.msg);
          }
        });

      this.modal3 = false;
      this.modal4 = false;
    },

    switchMeeting(meetingID) {
      this.meetingID = meetingID;
      this.getLeastUnit(meetingID);
      this.initMeetingTopics(meetingID);
      this.dataList();
    },
    // 选择议题
    switchTopic(topicId) {
      this.topicId = topicId;
      this.dataList();
    },
    // 获取议题集合数据
    initMeetingTopics(meetingId) {
      let that = this;
      that.$app.post("/meetingTopic/getCurentTopicList", { meetingID: meetingId }).then((res) => {
        if (res.data.code == 0) {
          that.topicList = res.data.data;
          that.topicList.forEach((item,index) => {
            if (index == 0) {
              that.topicId = item.pkid;
            }
            // 判断议题是进行中的状态
            if (item.status == 2) {
              // 当前进行中的议题id放到全局变量中
              that.progressTopicId = item.pkid;
              that.topicId = item.pkid;
            }

          });
          that.dataList();
        }
      });
    },
    //取消开始投票
    cancelStart() {
      this.modal4 = false;
    },
    addvoteOpt() {
      this.voteOptData.push({
        isDefault: false,
        itemName: "",
        isEdit: true,
        isDelete: false,
      });
    },

    //修改投票项
    saveVoteOpt() {
      this.$app
        .post("/vote/editVoteItem", {
          voteId: this.voteID,
          items: this.voteOptData,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.voteOptModal = false;

            this.$Message.success("保存成功");
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    //查看投票项
    viewVoteItems() {
      this.voteOptData = [];

      this.$app
        .post("/vote/findVoteItem", { voteId: this.voteID })
        .then((res) => {
          if (res.data.code == 0) {
            this.voteOptModal = true;
            this.voteOptData = res.data.data;
            this.voteOptData.forEach((item) => {
              this.$set(item, "isEdit", false); //设置双向绑定key值
            });
          } else {
            this.$Message.error(res.data.msg);
          }
        });
    },
    handleSort(e) {
      this.$app
        .post("/vote/updateSort", {
          voteArr: e.value,
          pageNo: this.currentPage,
        })
        .then((res) => {
          if (res.data.code == 0) {
            this.$Message.success("保存成功");
          }
          const clientType = this.$store.state.app.enums.clientType;
          this.$_commSocket.sendTo_Meeting_Client(
            "voteReload",
            "",
            this.meetingID,
            [clientType.ELEVATOR, clientType.PAD, clientType.PAD_BIG_SCREEN,clientType.ELEVATOR_BIG_SCREEN]
          );
        });
      // e.value   拖拽后的列表数据顺序
    },
    // 获取会议参数配置
    getLeastUnit(id) {
      var param={}
      param.businessConfigList=[{
        businessId:id,
        configNos: [
          this.$store.state.configNos.meetingConfigNos.meeting_unit,
        ]
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 会议最小单位
                case this.$store.state.configNos.meetingConfigNos.meeting_unit:
                    this.leastUnit = item.configValue;
                  break;

                default:
                  break;
              }
            })
          }
        })
    },
  },
  mounted() {
    var that = this;
    // 查询会议列表集合
    that.$app.post("/meeting/meetingList", { roomNo: this.getMeetingRoomNo }).then((res) => {
      if (res.data.code == 0) {
        // 赋值所属会议集合
        this.meetingList = res.data.data;
        that.$store.commit("setNowVue", that);
        var ua = navigator.userAgent.toLocaleLowerCase();
        if (ua.match(/msie/) != null || ua.match(/trident/) != null) {
          $(".ivu-select-input").focus(),
            setTimeout(() => {
              $(".ivu-select-input").blur();
            }, 150);
        }
        that.$misc.manipulateMeetingId(
          that,
          that.$route.query.meetingId,
          (meetingId) => {
            // 使用完清空路由中的参数值
            that.$router.push({ query: {} });
            // 判断当前会议室中的会议是否不为空
            if (meetingId != null && meetingId != "") {
              // 不为空则使用当前会议室中开始的会议
              that.meetingID = meetingId;
            } else {
              // 为空则判断会议集合中是否不为空
              if (that.meetingList.length != 0) {
                // 不为空则使用第一个数据
                that.meetingID = that.meetingList[0].pkid;
              }
            }
            this.getLeastUnit(that.meetingID);
            this.initMeetingTopics(that.meetingID);
          }
        );
      }
    });
  },
};
</script>
