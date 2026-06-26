<template>
  <div>
    <!-- 导入功能 -->
    <Modal
      :mask-closable="false"
      v-model="morPathModal"
      title="功能选择"
      width="460"
      class="morPathModal"
      :footer-hide="true"
    >
      <Row>
        <Col span="12" v-for="item in morPathData" :key="item.text" style="text-align:center;">
          <div class="homeModalCard" @click="morPathJumps(item.id)">
            <Icon :type="item.icon" size="25"></Icon>
            <p>{{item.text}}</p>
          </div>
        </Col>
      </Row>
    </Modal>

    <!-- 上传表单存储 -->
    <form enctype="multipart/form-data" name="form1" id="importUserForm">
      <input
        v-show="false"
        id="inputFile"
        type="file"
        ref="file"
        accept=".xls, .xlsx"
        @change="getFile($event)"
      >
    </form>

    <!-- 导入数据选择弹框 -->
    <Modal
      :mask-closable="false"
      v-model="importDataModal"
      title="导入数据选择"
      class="importDataModal controlAuthorization"
      width="700"
    >
      <Table :data="importData" :columns="$misc.getSecrecySystem() ? importColumnWithEncrypt : importColumn" @on-selection-change="changeImportUser"></Table>
      <div slot="footer">
        <Button type="primary" size="default" @click="affirmIpo" :loading="importLoading">确认导入</Button>
      </div>
    </Modal>
  </div>
</template>

<script>
export default {
  // 导入人员
  name: "modelImportUser",
  props: {
    // 启用状态
    morPathStatus: {
      type: Boolean,
      default: false
    },
    // 当前会议ID
    meetingID: {
      default: '0'
    },
    // 当前议题ID
    topicID: {
      type: String,
      default: ""
    }
  },
  computed: {
    getMeetingRoomNo() {
      return this.$store.state.app.meetingRoomNo;
    },
  },
  data () {
    return {
      // 服务路径
      ajaxUrl:ajaxUrl,
      // 导入人员选择模块框
      morPathModal: false,
      // 人员导入
      morPathData: [
        //跳转数据
        {id: 1, text: '下载模板', icon: 'android-download'},
        {id: 2, text: '导入人员', icon: 'android-people'}
      ],
      // 导入数据选择模态框
      importDataModal: false,
      // 要导入的数据
      importData: [],
      // 导入成功后的数据
      importSuccessData: [],
      // 人员导入时的加载状态
      importLoading: false,
      // 普通非密级，人员导入表头
      importColumn: [
        {
          type: 'selection',
          align: 'center',
          width: 60
        },

        {
          title: '状态',
          align: "center",
          key: 'isSucceed',
          width: 150,
          render: (h, params) => {
            const row = params.row;
            const color = row.isSucceed ? 'blue' : 'red';
            const text = row.isSucceed ? '验证成功' : '验证失败';

            if (row.isSucceed) {
              return h(
                'Tag',
                {
                  props: {
                    type: 'dot',
                    color: color
                  }
                },
                text
              );
            } else {
              return h(
                'Poptip',
                {
                  props: {
                    trigger: 'hover',
                    placement: 'bottom'
                  }
                },
                [
                  h(
                    'Tag',
                    {
                      props: {
                        type: 'dot',
                        color: color
                      }
                    },
                    text
                  ),
                  h(
                    'div',
                    {
                      slot: 'content'
                    },
                    [h('span', row.errorMsg)]
                  )
                ]
              );
            }
          }
        },

        {
          title: '座位编号',
          align: 'center',
          key: 'nodeNo'
        },
        {
          title: '人员名称',
          align: 'center',
          key: 'name'
        },
        {
          title: '参会身份',
          align: 'center',
          key: 'roleName'
        },
        {
          title: '职务名称',
          align: 'center',
          key: 'userRank'
        }
      ],

      // 密级类型下的人员导入表头
      importColumnWithEncrypt: [
        {
          type: 'selection',
          align: 'center',
          width: 60
        },

        {
          title: '状态',
          align: "center",
          key: 'isSucceed',
          width: 150,
          render: (h, params) => {
            const row = params.row;
            const color = row.isSucceed ? 'blue' : 'red';
            const text = row.isSucceed ? '验证成功' : '验证失败';

            if (row.isSucceed) {
              return h(
                'Tag',
                {
                  props: {
                    type: 'dot',
                    color: color
                  }
                },
                text
              );
            } else {
              return h(
                'Poptip',
                {
                  props: {
                    trigger: 'hover',
                    placement: 'bottom'
                  }
                },
                [
                  h(
                    'Tag',
                    {
                      props: {
                        type: 'dot',
                        color: color
                      }
                    },
                    text
                  ),
                  h(
                    'div',
                    {
                      slot: 'content'
                    },
                    [h('span', row.errorMsg)]
                  )
                ]
              );
            }
          }
        },

        {
          title: '座位编号',
          align: 'center',
          key: 'nodeNo'
        },
        {
          title: '人员名称',
          align: 'center',
          key: 'name'
        },
        {
          title: '参会身份',
          align: 'center',
          key: 'roleName'
        },
        {
          title: '职务名称',
          align: 'center',
          key: 'userRank'
        },
        {
          title: '人员密级',
          align: 'center',
          key: 'encryptLevel'
        },
      ],
    }
  },
  mounted(){
    
  },
  methods: {

    // 显示弹框
    morPathOpen() {
      this.morPathModal=true;
    },

    // 导入人员选择方式
    morPathJumps (id) {
      if (id == 1) {
        this.$Message.info('下载模板');
        let url = ajaxUrl + '/layout/downloadUserRowSeatTemplate?meetingId=' + this.meetingID + "&roomNo=" + this.getMeetingRoomNo;
        this.$app.getFiles(url, {}, '编排座位.xlsx');
      } else {
        this.$refs.file.click();
      }
    },

    // 导入文件上传前
    getFile (event) {
      //置空原来选中的数据
      this.importSuccessData = [];
      this.importData = [];

      event.preventDefault();

      let formData = new FormData();
      formData.append("meetingID",this.meetingID);
      formData.append("topicID",this.topicID);
      formData.append('file', event.target.files[0]);
      formData.append('roomNo', this.getMeetingRoomNo);

      this.$app
        .post('/layout/validationImportUser?a=' + Math.random(), formData)
        .then(res => {
          if (res.data.code == 0) {
            this.importDataModal = true;
            this.morPathModal = false; //关闭选择模态框
            this.importData = res.data.data;

            this.importData.forEach(item => {
              //默认选中可以导入的数据
              if (!item.isSucceed) {
                this.$set(item, '_disabled', true);
              } else {
                this.importSuccessData.push(item);
                this.$set(item, '_checked', true);
              }
            });
          } else {
            this.$Message.error(res.data.msg);
          }
          this.importLoading = false;
          document.getElementById('importUserForm').reset();
        });
    },
    // 确认导入
    affirmIpo () {
      let meetingId = this.meetingID;
      let topicId = this.topicID;

      let that = this;
      that.importLoading = true;
      that.$app
        .post('/layout/importUser?a=' + Math.random(), {
          meetingId: meetingId,
          topicId: topicId,
          importData: that.importSuccessData
        })
        .then(res => {
          if (res.data.code == 0) {
            //关闭选中框
            that.importDataModal = false;

            that.$Message.success('导入成功');

            that.$emit("importEnd",that.importSuccessData);
          } else {
            that.$Message.error(res.data.msg);
          }
        });
    },
    // 选中可以导入的数据
    changeImportUser (v) {
      this.importSuccessData = v;
    },
  },
  watch:{
    // 父级激活
    morPathStatus:{
      deep:false,
      handler() {
        this.morPathOpen()
      }
    }
  }
};
</script>

<style lang="less">

  .controlAuthorization {
    :global(.ivu-table-column-center) {
      :global(.ivu-table-cell) {
        & > :global(span) {
          display: block !important;
        }
      }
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

  .importDataModal {
    .ivu-modal-body {
      .ivu-table-wrapper {
        .ivu-table {
          .ivu-table-body {
            max-height: 600px;
            overflow-y: auto;
            overflow-x: none;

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
</style>
