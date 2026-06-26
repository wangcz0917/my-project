<template>
  <div class="file-list">
    <Card :padding="0" :shadow="false" :dis-hover="true" :bordered="false">
      <Row slot="title">
        <Col span="6">
          <Row type="flex" justify="start" align="middle" class="mainHeaderL">
            <!-- <Icon type="edit"></Icon>
            <span class="approvalText">批注数量：</span> -->
          </Row>
        </Col>
        <Col span="18">
          <Row type="flex" justify="end" align="middle" class="mainHeaderL">
            <Select
              v-model.trim="status"
              @on-change="changeStatus"
              placeholder="请选择批注类型"
              style="width: 200px; margin-right: 20px"
            >
              <Option
                v-for="item of annotationsList"
                :key="item.type"
                :value="item.type"
                >{{ item.label }}</Option
              >
            </Select>
            <Input
              v-model="search"
              @on-change="changeSearch"
              style="width: 200px"
              type="text"
              placeholder="请输入文件名称"
            />
          </Row>
        </Col>
      </Row>

      <!--表格-->
      <Row justify="center" align="middle" class="advanced-router">
        <Table :data="tableData1" :columns="tableColumns1" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
          <Col span="7">
            
          </Col>
          <Col span="7">
            <Row type="flex" justify="center" class="mainFooterC">
              <!-- 文字描述 -->
              参会端中文件、图片、电子白板的批注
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
                :page-size-opts="pageSizeOpts"
              ></Page>
            </Row>
          </Col>
        </Row>
      </Row>
    </Card>
    <!-- 预览 -->
    <Modal
      :mask-closable="false"
      v-model="viewModal"
      title="预览"
      width="85%"
      class-name="previewModal vertical-center-modal"
      @on-cancel="viewModal = false"
    >
      <!-- <iframe :src="pdfUrl" width="100%" height="800px" v-if="pdfUrl"></iframe> -->
      <div>
        <Spin fix v-if="isShowSpin" style="top: 50px">
          <Icon type="load-c" size="22" class="demo-spin-icon-load"></Icon>
          <div style="font-size: 16px">加载中...</div>
        </Spin>

        <div :style="{ height: modalHeight + 'px' }">
          <div
            v-for="(item, index) in imgsList"
            :key="index"
            class="contentBox"
          >
            <img v-lazy="item.imgPath" />
          </div>
        </div>
      </div>

      <div slot="footer"></div>
    </Modal>
  </div>
</template>
<script>
export default {
  components: {},
  data() {
    return {
      annotationsList: [
        {
          type: 1,
          label: "文件批注",
        },
        {
          type: 2,
          label: "图片批注",
        },
        {
          type: 3,
          label: "电子白板",
        },
      ],
      search: "",
      status: 1,
      dataTotal: 0,
      currentPage: 1,
      pageSize: 50,
      pageSizeOpts: [10, 20, 30, 40, 50],
      tableData1: [],
      viewModal: false,
      modalHeight: "700",
      isShowSpin: true,
      imgsList: [],
      tableColumns1: [
        {
          title: "名称",
          key: "name",
          sortable: false,
          minWidth: 150,
          render: (h, params) => {
            let name = "";
            switch (this.status) {
              case 1:
                name = params.row.datumTitle;
                break;
                
              case 2:
                name = params.row.name;
                break;

              case 3:
                name = params.row.name;
                break;
          
              default:
                break;
            }

            return h("div", name);
          },
        },
        {
          title: "文件后缀",
          key: "fileExt",
          sortable: false,
          render: (h, params) => {
            let fileExt = "";
            if (this.status == 1 && params.row.datumInitPath) {
              fileExt = params.row.datumInitPath.match(/\.([^\.]+)$/)[1];
            } else if(params.row.filePath){
              fileExt = params.row.filePath.match(/\.([^\.]+)$/)[1];
            }
            return h("div", fileExt);
          },
        },
        {
          title: "批注时间",
          key: "createTime",
          sortable: false,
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
                  class: {
                    addressBox: true,
                  },
                  props: {
                    type: "success",
                    icon: "android-download",
                    size: "small",
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      let data = {
                        filePath: params.row.uploadUrl + params.row.filePath,
                        name: params.row.name
                      };
                      if (this.status == 1) {
                        data.filePath = params.row.uploadUrl + params.row.datumInitPath;
                        data.name = params.row.datumTitle;
                      }
                      this.downloadReport(data);
                    },
                  },
                },
                "下载"
              ),
              h(
                "Button",
                {
                  class: {
                    addressBox: true,
                  },
                  props: {
                    type: "info",
                    icon: "eye",
                    size: "small",
                    disabled: this.status == 1,
                  },
                  style: {
                    margin: "0 2px",
                  },
                  on: {
                    click: () => {
                      let row = params.row;
                      this.modalHeight = window.innerHeight - 100;
                      this.imgsList = [];
                      let img = new Image();
                      img.src = row.uploadUrl + row.filePath;
                      img.onload = () => {
                        this.isShowSpin = false;
                      };
                      this.imgsList.push({
                        imgPath: row.uploadUrl + row.filePath,
                      });
                      this.viewModal = true;
                    },
                  },
                },
                "预览"
              ),
            ]);
          },
        },
      ],
    };
  },
  computed: {},
  watch: {},
  methods: {
    // 下载文件
    async downloadReport(data) {
      try { 
        // 发起网络请求获取数据  
        const response = await fetch(data.filePath);  
          
        // 检查响应状态码  
        if (!response.ok) {  
          throw new Error(`HTTP error! status: ${response.status}`);  
        }  
          
        // 将响应数据转换为 Blob 对象  
        const blob = await response.blob();  
          
        // 创建一个指向 Blob 对象的 URL  
        const urlObject = URL.createObjectURL(blob);  
          
        // 创建一个 <a> 标签用于下载  
        const a = document.createElement('a');  
        a.href = urlObject;  
        a.download = data.name;  
        a.style.display = 'none'; // 隐藏 <a> 标签  
          
        document.body.appendChild(a);  
          
        // 触发点击事件以下载文件  
        a.click();  
          
        // 下载完成后移除 <a> 标签并释放 URL 对象  
        document.body.removeChild(a);  
        URL.revokeObjectURL(urlObject);  
          
      } catch (error) {  
        console.error('Error downloading file:', error);  
      }  
    },
    changeStatus() {
      this.currentPage = 1;
      this.getFileCommentList();
    },

    initMeetingTopics() {
      this.getFileCommentList();
    },
    changeSearch() {
      this.getFileCommentList();
    },
    // 资料批注分页列表
    getFileCommentList() {
      let params = {
        pageNo: this.currentPage,
        pageSize: this.pageSize,
        search: this.search,
      };
      switch (this.status) {
        case 1:
          this.$app
            .post("/meetingDatum/comment/page", params)
            .then((res) => {
              if (res.data.code == 0) {
                this.dataTotal = res.data.data.total;
                this.tableData1 = res.data.data.records;
              } else {
                this.$Message.warning(res.data.msg);
              }
            });
          break;

        case 2:
          this.$app
            .post("/meetingDatum/imageComment/page", params)
            .then((res) => {
              if (res.data.code == 0) {
                this.dataTotal = res.data.data.total;
                this.tableData1 = res.data.data.records;
              } else {
                this.$Message.warning(res.data.msg);
              }
            });
          break;

        case 3:
          this.$app.post("/whiteboard/userHistory/page", params).then((res) => {
            if (res.data.code == 0) {
              this.dataTotal = res.data.data.total;
              this.tableData1 = res.data.data.records;
            } else {
              this.$Message.warning(res.data.msg);
            }
          });
          break;

        default:
          break;
      }
    },
    //翻页
    changePage(page) {
      this.currentPage = page;
      this.getFileCommentList();
    },
    // 切换分页数量
    changePageSize(size) {
      this.pageSize = size;
      if (this.currentPage == 1) {
        this.getFileCommentList();
      }
    },
  },

  created() {},
  mounted() {
    this.getFileCommentList();
  },
};
</script>
<style lang="less" scoped>
/deep/.ivu-card-head {
  margin-bottom: 15px;
  padding: 15px 0;
  padding-top: 0;
}

.mainHeaderL {
  height: 32px;

  .approvalNum {
    color: #2d8cf0;
  }

  .approvalText {
    margin-left: 5px;
  }
}
/deep/.previewModal {
  overflow: hidden !important;
  display: -webkit-box;
  display: -ms-flexbox;
  display: flex;
  -webkit-box-align: center;
  -ms-flex-align: center;
  align-items: center;
  -webkit-box-pack: center;
  -ms-flex-pack: center;
  justify-content: center;

  .ivu-modal-footer {
    padding: 0;
    border: 0 none;
  }
  .contentBox {
    display: flex;
    align-items: center;
    justify-content: center;
    img {
      max-width: 100%;
      box-shadow: none;
      margin-bottom: 10px;
    }
  }
  .ivu-modal-body {
    padding: 10px;
    height: auto;
    overflow: auto;
  }
  .ivu-modal {
    top: 0 !important;
  }
}
</style>
