<style lang="less">
.guideList {
  margin: 0 0 20px 0;
  .ivu-card-head {
    padding: 10px 16px;
  }
  .formGroup {
    display: flex;
    align-items: center;
    .formGroupLeft {
      width: 290px;
      margin: 0 2% 0 1%;
      .formGroupLeftBottom {
        margin-bottom: 0;
        .ivu-upload-drag {
          div {
            padding: 0 !important;
          }
        }
      }
    }
    .formGroupRight {
      flex: 1;
      display: flex;
      align-items: center;
      .ivu-steps-item {
        &:hover {
          cursor: pointer;
        }
      }
      .ivu-steps .ivu-steps-title{
        margin-bottom: 0;
      }
      .ivu-steps .ivu-steps-head, .ivu-steps .ivu-steps-main{
        vertical-align: middle;
      }
    }
    .formLine {
      display: flex;
    }
  }
}
.notClick {
  pointer-events: none;
}
</style>

<template>
  <div id="wizardList">
    <Card shadow="">
      <Row slot="title" class="mainHeader">
        <Col span="12">
          <Row type="flex" justify="start" class="mainHeaderL">
            <Button type="primary" icon="plus" @click="addGuide">添加</Button>
          </Row>
        </Col>
        <Col span="12">
          <Row type="flex" justify="end" class="mainHeaderR">
            <Button
              style="float: right"
              type="primary"
              icon="checkmark-round"
              :loading="saveLoading"
              @click="saveGuide"
              >保存</Button
            >
          </Row>
        </Col>
      </Row>
      <div
        ref="cardList"
        class="cardList overY"
        :style="{ height: cardHeight + 'px' }"
      >
        <Card
          v-for="(item, index) in StepList"
          :key="item.pkid"
          :class="['guideList', 'step_' + item.pkid]"
        >
          <!--<p slot="title">
                </p>-->

          <Tooltip
            slot="extra"
            content="默认模板无法被删除"
            placement="left"
            :disabled="!item.isDefualt"
          >
            <a
              href="javascript:;"
              :disabled="item.isDefualt"
              @click="trashGuide(item.pkid)"
            >
              <Icon type="close-round" :disabled="item.isDefualt"></Icon>
            </a>
          </Tooltip>

          <!-- <a href="javascript:;" slot="extra" @click="trashGuide(item.pkid)"  :disabled="item.isDefualt" >
                    <Icon type="close-round"></Icon>
                </a> -->

          <ul class="formGroup formLine">
            <div style="display: inline-block; width: 110px">
              <upload-files
                name="图片"
                ref="upload"
                :boxHeight="120"
                :fileWidth="96"
                :fileHeight="90"
                :formatArr="['4']"
                :on-format-error="handleFormatError"
                :max-size="4096"
                :editData="{ name: '', src: item.imgUrl ? item.uploadUrl + item.imgUrl : '' }"
                @onSuccess="uploadBack"
                @onRemove="
                  (v) => {
                    editRemobeFile(item.pkid, item.imgUrl);
                  }
                "
                @beforeUpload="
                  (v) => {
                    handleUpload(v, item.pkid, index, item);
                  }
                "
                :isInitDefaultList="false"
                :formatData="formatData"
                :isNotRequest="false"
              ></upload-files>
            </div>
            <Form
              class="formGroupLeft"
              ref="item"
              :model="item"
              :label-width="90"
            >
              <div class="formLine">
                <FormItem label="默认向导：">
                  <RadioGroup v-model.trim="guide">
                    <Radio
                      :label="index"
                      :class="[
                        'default_' + item.pkid,
                        item.isDefualt ? ' nav_default' : '',
                      ]"
                      :tip="index"
                      :true-value="true"
                    >
                      <span>是</span>
                    </Radio>
                  </RadioGroup>
                </FormItem>
                <FormItem label="排序：">
                  <InputNumber
                    :min="1"
                    v-model.trim="item.sort"
                    @on-change="validateSameNumber(item)"
                    style="width:68px"
                  ></InputNumber>
                </FormItem>
              </div>
              <FormItem
                label="向导名称："
                class="formGroupLeftBottom"
                prop="navName"
                :rules="nameRule"
              >
                <Input
                  v-model.trim="item.navName"
                  style="width: 200px; margin-bottom: 0px"
                  placeholder="请输入向导名称"
                ></Input>

                <!--<Upload multiple type="drag" action="//jsonplaceholder.typicode.com/posts/" :format="['jpg','jpeg','png']" style="width: 200px">
                            <div style="padding: 20px 0">
                                <p>选择图片</p>
                            </div>
                        </Upload>-->
              </FormItem>
            </Form>

            <div class="formGroupRight">
              <Steps :current="current">
                <Step
                  v-for="(val, index) in item.stepItem"
                  :title="val.name"
                  :key="index"
                  :class="[
                    index == 0 || index == 8 || val.check
                      ? 'ivu-steps-status-finish'
                      : '',
                    'itemClass',
                  ]"
                ></Step>
              </Steps>
            </div>
          </ul>
        </Card>
      </div>
    </Card>
    <!--删除-->
    <Modal :mask-closable="false" v-model.trim="trashModal" width="360">
      <p slot="header" style="color: #f60; text-align: center">
        <Icon type="information-circled"></Icon>
        <span>确认删除</span>
      </p>
      <div style="text-align: center">
        <p>您确认删除改会议向导吗？</p>
      </div>
      <div slot="footer">
        <Button
          type="error"
          size="large"
          long
          :loading="delLoading"
          @click="delGuideList"
          >删除</Button
        >
      </div>
    </Modal>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
export default {
  components: {
    UploadFiles,
  },
  data() {
    return {
      formatData:{},
      StepList: [],
      itemList: [],
      guide: -1,
      delNavigationId: "",
      current: 0,
      num: 0, //删除的序号
      trashModal: false, //显示隐藏删除提示框
      delLoading: false, //是否开启删除按钮的加载中状态
      saveLoading: false, //是否开启保存按钮的加载中状态
      uploadFile: null, //上传文件
      rootPath: null,
      index: 0,
      isCanUpload: true, //判断文件是否能上传 默认能 true
      cardHeight: 700,
      nameRule: {
        validator: (rule, value, callback) => {
          if (value === "") {
            callback(new Error("向导名称不能为空"));
          } else if (this.oldName === value) {
            callback();
          } else {
            let names = this.StepList.map((item) => item.navName);
            if (names.filter((name) => name === value).length > 1) {
              callback(new Error("向导名称不能重复"));
            } else if (
              this.$misc.regEn.test(value) ||
              this.$misc.regCn.test(value)
            ) {
              callback(new Error("包含特殊字符"));
            } else if (value.length > this.$misc.max) {
              callback(new Error("最多" + this.$misc.max + "字"));
            } else {
              callback();
            }
          }
        },
        trigger: "blur",
      },
    };
  },
  computed: {},
  methods: {
    // 验证数字重复
    validateSameNumber(item) {
      let newArr = this.StepList;
      for (let value of newArr) {
        if (value != item && value.sort == item.sort) {
          this.$Message.warning("该排序号已经被使用，建议换一个");
        }
      }
    },
    //添加
    addGuide() {
      //获取排序最大值
      this.$misc.getMaxSort(
        this,
        "/navigation/manager/findNavigationMaxSort",
        null,
        (res) => {
          if (res == this.index) {
            this.$Message.warning("请先保存！");
            return;
          }
          let obj = {
            sort: res,
            navName: "",
            isDefualt: false,
            stepItem: this.itemList,
            imgUrl: "",
          };
          if (this.$refs.upload) {
            if (this.$refs.upload.length > 0) {
              this.$refs.upload[0].fileDatas = [];
            }
          }
          this.StepList.push(obj);
          this.index = res;
          //添加自动滚动条滚到最上面
          this.$nextTick(() => {
            this.$refs.cardList.scrollTop = this.$refs.cardList.scrollHeight;
          });
        }
      );
    },
    //保存
    saveGuide() {
      let flag = false;
      // //console.log(this.$refs.item);
      this.$refs.item.forEach((list) => {
        list.validate((valid) => {
          if (!valid) {
            flag = true;
          }
        });
      });
      //console.log(flag)
      if (!flag) {
        let that = this;

        this.saveLoading = true;

        $(that.StepList).each(function (stepIndex, step) {
          $(".step_" + step.pkid)
            .find(".itemClass")
            .each(function (itemIndex, item) {
              if (
                $(item).hasClass("ivu-steps-status-finish") ||
                itemIndex == 0 ||
                itemIndex == 8
              ) {
                step.stepItem[itemIndex].check = true;
              } else {
                step.stepItem[itemIndex].check = false;
              }
            });

          $(".default_" + step.pkid)
            .find(".ivu-radio")
            .each(function (itemIndex, item) {
              if ($(item).hasClass("ivu-radio-checked")) {
                step.isDefualt = true;
              } else {
                step.isDefualt = false;
              }
            });
        });

        this.$app
          .post("/navigation/manager/save", this.StepList)
          .then((res) => {
            this.saveLoading = false;

            if (res.data.code == 0) {
              this.initNavigationList();
              this.$Message.success("保存成功");
            } else {
              this.$Message.error(res.data.msg);
            }
          });
      } else {
        this.$Message.destroy();
        this.$Message.warning("你有未填写的信息，请仔细检查");
      }
    },
    //删除向导
    delGuideList() {
      this.index = 0;
      this.delLoading = true;
      let navigationId = this.delNavigationId;
      //判断向导编号是否为null ,为null就不进入后台删除
      if (navigationId == null || navigationId == "") {
        this.initNavigationList();
        this.delLoading = false;
        this.trashModal = false;
        this.$Message.success("删除成功");
      } else {
        this.$app
          .post("/navigation/manager/del", {
            navigationId: this.delNavigationId,
          })
          .then((res) => {
            this.delNavigationId = null;
            if (res.data.code == 0) {
              this.initNavigationList();
              this.delLoading = false;
              this.trashModal = false;
              this.$Message.success(res.data.msg);
            } else {
              this.initNavigationList();
              this.trashModal = false;
              this.$Message.error(res.data.msg);
            }
          });
      }
    },

    //删除向导
    trashGuide(navigationId) {
      this.delNavigationId = navigationId;
      this.trashModal = true;
    },
    initNavigationList() {
      this.$app.post("/navigation/manager/list").then((res) => {
        if (res.data.code == 0) {
          this.StepList = res.data.data;
          this.defaultList = [];
          this.StepList.forEach((item) => {
            item.stepItem.map((list,index)=>{
              if (list.itemId == 7) {
                item.stepItem.splice(index,1);
              }
            })
            if (
              item.navName == "典型会议向导" ||
              item.navName == "自定义会议向导" ||
              item.navName == "极简版会议向导"
            ) {
              item.isDefualt = true;
            }
          });
        }
      });
    },
    initItemList() {
      this.$app.post("/navigation/manager/navigationItemList").then((res) => {
        if (res.data.code == 0) {
          for (let i = 0, len = res.data.data.length; i < len; i++) {
            var item = res.data.data[i];
            // 人员排座不进行展示
            if (item.value == 7) {
              // 跳出本次循环
              continue;
            }
            var check = i == 0 || i == 1 || i == 8;
            this.itemList.push({
              itemId: item.value,
              name: item.name,
              defaultCheck: false,
              check: check,
            });
          }
        }
      });
    },
    selectDefault() {
      let that = this;
      setTimeout(function () {
        that.guide = Number($(".nav_default").attr("tip"));
        console.log(that.guide,123456);
        // console.log(that.guide)
      }, 350);
    },
    uploadBack() {
      //上传之后
    },
    editRemobeFile(navigationId, imgUrl) {
      //删除文件
      this.StepList = this.StepList.map((item) => {
        if (item.pkid === navigationId) {
          item.imgUrl = "";
        }
        return item;
      });
      this.$app
        .post("/navigation/manager/delNavigationIco?rand=" + Math.random(), {
          navigationId: navigationId,
          icoName: imgUrl,
        })
        .then((res) => {
          if (res.data.code == 0) {
            //根据第几个向导进行赋值
            this.$Message.success("删除成功！");
          } else {
            this.$Message.warning("删除失败");
          }
        });
    },
    handleUpload(file, navigationId, index, item) {
      //处理文件v,item.pkid,index
      this.uploadFile = file;
      /*if(file.type==""){
                this.$Notice.warning({
                    title: '文件格式不正确',
                    desc: '文件 ' + file.name + ' 格式不正确，请上传 jpg,png,jpeg 格式的图片。'
                });
                this.$refs.upload[index].delImg1(0);
                return false;
            }*/
      //this.handleFormatError(file);
      if (this.isCanUpload) {
        //调用上传文件的方法
        this.uploadFileAjax(file, navigationId, index);
      } else {
        this.$refs.upload[index].clearFiles();
      }
    },
    uploadFileAjax(file, navigationId, index) {
      //上传文件
      let formData = new FormData();
      formData.append("file", file);
      if (navigationId != null && navigationId != "") {
        formData.append("navigationId", navigationId);
      }

      this.$app
        .post(
          "/navigation/manager/uploadNavigationIco?rand=" + Math.random(),
          formData
        )
        .then((res) => {
          if (res.data.code == 0) {
            //根据第几个向导进行赋值
            this.StepList[index].imgUrl = res.data.data;
            this.$Message.success("上传成功！");
          } else {
            this.$refs.upload[index].delImg1(0);
            this.$Message.warning(res.data.msg);
          }
        });
    },
    handleFormatError(file) {
      //验证图片格式
      this.$Notice.warning({
        title: "文件格式不正确",
        desc:
          "文件 " + file.name + " 格式不正确，请上传 jpg,png,jpeg 格式的图片。",
      });
    },
    getFileFormatsByModel(){
      this.$app.post("/file/getFileFormatsByModel",[4]).then(res => {
        if (res.data.code == 0) {
          this.formatData = res.data.data;
        }
      });
    }
  },
  created(){

  },
  mounted() {
    this.getFileFormatsByModel();
    this.initNavigationList();
    this.initItemList();
    this.cardHeight =
      document.getElementsByClassName("single-page")[0].clientHeight - 65 - 32;
    //console.log()
    // var text ='<span class="ivu-steps-icon ivu-icon ivu-icon-ios-checkmark-empty"></span>';
    // $(".formGroupRight").find(".ivu-steps-item").eq(0).find(".ivu-steps-head-inner").html(text);
    // $(".formGroupRight").find(".ivu-steps-item").eq(8).find(".ivu-steps-head-inner").html(text);

    let that = this
    $("#wizardList")
      .off()
      .on("click", ".ivu-steps-item", function () {
        var index = $(this).index();

        /** 会议向导配置管理,去掉单议题选项和添加参会人员选项《去除单议题或多议题只存在一个的样式控制》*/
        //var active1 = $(this).parent().find(".ivu-steps-item").eq(1).hasClass("ivu-steps-status-finish");
        //var active2 = $(this).parent().find(".ivu-steps-item").eq(2).hasClass("ivu-steps-status-finish");
         // 当点击设备设置时，并且switchFlag为false时则不可选择设备设置
        // var flag = !window.switchFlag && index == 7;

        // if (flag) {
        //   that.$Message.warning("无法选择此步骤")
        //   return
        // }

        if (index != 0 && index != 8) {
          /*if(active1 && index == 2){
                    $(this).parent().find(".ivu-steps-item").eq(2).removeClass("ivu-steps-status-finish");
                }else if(active2 && index == 1){
                    $(this).parent().find(".ivu-steps-item").eq(1).removeClass("ivu-steps-status-finish");
                }else{*/
          if ($(this).hasClass("ivu-steps-status-finish")) {
            $(this).removeClass("ivu-steps-status-finish");
            $(this)
              .find(".ivu-steps-head-inner")
              .html("<span>" + (index + 1) + "</span>");
          } else {
            $(this).addClass("ivu-steps-status-finish");
            $(this)
              .find(".ivu-steps-head-inner")
              .html("<span>" + (index + 1) + "</span>");
          }

          //}
        }
      });
    this.rootPath = ajaxUrl;
    this.selectDefault();
  },
  destroyed() {
    //取消绑定的click
    $("#wizardList").off("click", ".ivu-steps-item");
  },
};
</script>
