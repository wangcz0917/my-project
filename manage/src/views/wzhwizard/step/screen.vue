<style lang="less" scoped>
.step-div {
  label {
    text-align: left !important;
  }
}
.imgBox {
  width: 100%;
  height: 450px;
  padding: 1em;
  background: #f9f9f9;
  display: -webkit-box;
  display: box;
  -webkit-box-pack: center;
  box-pack: center;
  -webkit-box-align: center;
  box-align: center;
  text-align: center;
  img {
    max-width: 90%;
    max-height: 100%;
    margin: 0 auto;
  }
  @media screen and (max-height: 500px) {
    height: 250px;
  }
  @media screen and (max-height: 600px) {
    height: 300px;
  }
  @media screen and (max-height: 700px) {
    height: 450px;
  }
  @media screen and (max-height: 800px) {
    height: 500px;
  }
}
.screenMenuBox{
  .screenMenu{
    color: #999999;
    /deep/.ivu-icon{
      width: 15px;
    }
    /deep/.ivu-menu-item{
      font-size: 16px;
    }
  }

  .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu) {
    border-right: 2px solid #2097F3 !important;
  }
  
  .ivu-menu-light.ivu-menu-vertical .ivu-menu-item-active:not(.ivu-menu-submenu){
    color: #2d8cf0;
  }
}

.screenMenuItem{
  display: flex;
  align-items: center;

  .screenSvg{
    width: 16px;
    height: 16px;
    margin-right: 8px;
    flex-shrink: 0;
  }
}
</style>
<template>
  <div class="step-div">
    <div class="step-header-con">
      <!--<h2>前屏后屏</h2>-->
    </div>
    <Form
      class="step screenMenuBox"
      ref="step"
      :model="step"
      :rules="stepRules"
      :label-width="88"
    >
      <Row :gutter="20" style="margin: 0 10px; text-align: center">
        <Col span="3" style="">
          <Menu :theme="theme3"
            :active-name="activeName"
            class="screenMenu"
            @on-select="henderSelect"
            width="100%"
            >
              <MenuItem :name="1">
                <div class="screenMenuItem">
                  <svg class="screenSvg" fill="none" version="1.1" width="18" height="18" viewBox="0 0 18 18"><defs><mask id="master_svg0_61_3924" style="mask-type:alpha" maskUnits="objectBoundingBox"><g><rect x="0" y="0" width="18" height="18" rx="0" fill="#FFFFFF" fill-opacity="1"/></g></mask></defs><g mask="url(#master_svg0_61_3924)"><g><g><rect x="1.5" y="2.5" width="15" height="11" rx="1.5" fill-opacity="0" stroke-opacity="1" :stroke="beforeSvgColor" fill="none" stroke-width="1"/></g><g><rect x="3" y="15" width="12" height="1" rx="0.5" :fill="beforeSvgColor" fill-opacity="1"/></g></g></g>
                  </svg>
                  <span>前屏布局</span>
                </div>
              </MenuItem>
              <MenuItem :name="2">
                <div class="screenMenuItem">
                  <svg class="screenSvg" fill="none" version="1.1" width="18" height="18" viewBox="0 0 18 18"><defs><mask id="master_svg0_61_3925" style="mask-type:alpha" maskUnits="objectBoundingBox"><g><rect x="0" y="0" width="18" height="18" rx="0" fill="#FFFFFF" fill-opacity="1"/></g></mask></defs><g mask="url(#master_svg0_61_3925)"><g><g><rect x="1.5" y="3.5" width="15" height="11" rx="1.5" fill-opacity="0" stroke-opacity="1" :stroke="afterSvgColor" fill="none" stroke-width="1"/></g><g><rect x="4" y="7" width="10" height="1" rx="0.5" :fill="afterSvgColor" fill-opacity="1"/></g><g><rect x="6" y="10" width="6" height="1" rx="0.5" :fill="afterSvgColor" fill-opacity="1"/></g></g></g></svg>
                  <span>后屏布局</span>
                </div>
              </MenuItem>
              <MenuItem :name="3">
                <div class="screenMenuItem">
                  <svg class="screenSvg" fill="none" version="1.1" width="18" height="18" viewBox="0 0 18 18"><defs><mask id="master_svg0_61_3926" style="mask-type:alpha" maskUnits="objectBoundingBox"><g><rect x="0" y="0" width="18" height="18" rx="0" fill="#FFFFFF" fill-opacity="1"/></g></mask></defs><g mask="url(#master_svg0_61_3926)"><g><g><rect x="1.5" y="3.5" width="15" height="11" rx="1.5" fill-opacity="0" stroke-opacity="1" :stroke="bigSvgColor" fill="none" stroke-width="1"/></g><g><ellipse cx="6" cy="9" rx="2.5" ry="2.5" fill-opacity="0" stroke-opacity="1" :stroke="bigSvgColor" fill="none" stroke-width="1"/></g><g><rect x="10" y="7" width="4" height="1" rx="0.5" :fill="bigSvgColor" fill-opacity="1"/></g><g><rect x="10" y="10" width="3" height="1" rx="0.5" :fill="bigSvgColor" fill-opacity="1"/></g></g></g></svg>
                  <span>大屏布局</span>
                </div>
              </MenuItem>
          </Menu>
        </Col>
        <Col span="21" v-show="activeName == 1">
          <FormItem label="前屏布局：" prop="beforeScreenId">
            <Select
              v-if="refreshBeforeScreen"
              v-model="step.beforeScreenId"
              filterable
              @on-change="changeSreen(step.beforeScreenId, 1)"
              placeholder="请选择前屏样式（铭牌）"
            >
              <Option
                v-for="item in screenList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.tempName }}</Option
              >
            </Select>
          </FormItem>
          <div class="imgBox">
            <img :src="previewImg" alt="前屏预览图" />
          </div>
        </Col>
        <Col span="20" v-show="activeName == 2">
          <FormItem label="后屏布局：" v-if="refreshAfterScreen">
            <Select
              v-model="step.afterScreenId"
              filterable
              @on-change="changeSreen(step.afterScreenId, 2)"
              placeholder="请选择后屏样式（终端）"
            >
              <Option
                v-for="item in screenList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.tempName }}</Option
              >
            </Select>
          </FormItem>
          <div class="imgBox">
            <img v-if="previewImg" :src="previewImg" alt="后屏预览图" />
          </div>
        </Col>
        <Col span="20" v-show="activeName == 3">
          <FormItem label="大屏布局：" v-if="refreshBigScreen">
            <Select
              v-model="step.bigScreenId"
              filterable
              @on-change="changeSreen(step.bigScreenId, 3)"
              placeholder="请选择大屏样式（终端）"
            >
              <Option
                v-for="item in screenList"
                :value="item.pkid"
                :key="item.pkid"
                >{{ item.tempName }}</Option
              >
            </Select>
          </FormItem>
          <div class="imgBox">
            <img v-if="previewImg" :src="previewImg" alt="大屏预览图" />
          </div>
        </Col>
      </Row>
    </Form>
    <div class="wizardBottom">
      <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
      <Button @click="handleSubmit('next')" style="float: right" type="primary"
        >下一步</Button
      >
    </div>
  </div>
</template>


<script>
export default {
  props: ["stepNum"],
  data() {
    return {
      bigSvgColor: "#000000",
      afterSvgColor: "#000000",
      beforeSvgColor: "#2d8cf0",
      activeName: 1,
      refreshAfterScreen: true,
      refreshBigScreen: true,
      refreshBeforeScreen: true,
      theme3: 'light',
      screenList: [],
      isFirst: 0, //判断是否是第一次进入该页面。
      previewImg: "", //预览图
      step: {
        beforeScreen: "",
        afterScreen: "",
        beforeScreenId: "",
        afterScreenId: 0,
        bigScreenId:0,
        meetingId: "",
      },
      stepRules: {
        beforeScreenId: [
          {
            required: true,
            message: "请选择前屏模板",
            trigger: "blur",
          },
        ],
      },
    };
  },
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  methods: {
    henderSelect(val){
      this.activeName = val;
      this.bigSvgColor = "#000000";
      this.afterSvgColor = "#000000";
      this.beforeSvgColor = "#000000";
      switch (val) {
        case 1:
          this.beforeSvgColor = "#2d8cf0";
          break;

        case 2:
          this.afterSvgColor = "#2d8cf0";
          break;

        case 3:
          this.bigSvgColor = "#2d8cf0";
          break;
      
        default:
          break;
      }
      this.findBeforeScreen(this.activeName);
    },
    handleSubmit(num) {
      if (num == "prev") {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      } else {
        var that = this;
        this.$refs["step"].validate((valid) => {
          if (valid) {
            this.step.afterScreenId = this.step.afterScreenId? this.step.afterScreenId: "";
            this.step.bigScreenId = this.step.bigScreenId? this.step.bigScreenId: "";
            this.$app
              .post("/navigation/screen/saveScreen", this.step)
              .then((res) => {
                if (res.data.code == 0) {
                  //跳转到指定位置
                  let stepTemp = that.$store.state.app.wizardStepNumTemp;
                  if (stepTemp > that.stepNum) {
                    //事件监听到父级执行
                    that.$emit("submitFun", stepTemp);
                  } else {
                    //事件监听到父级执行
                    that.$emit("submitFun", num);
                  }
                } else {
                  this.$Message.error(res.data.msg);
                }
              });
          }
        });
      }
    },
    changeSreen(val,type) {
      this.previewImg = "";
      if (!val) {
        switch (type) {
          case 2:
            this.previewImg = require("../../../images/afterScreenDefault.png");
            break;
  
          case 3:
            this.previewImg = require("../../../images/bigScreenDefault.png");
            break;
        
          default:
            break;
        }
        return
      }
      this.screenList.forEach((item) => {
        if (item.pkid != 0 && item.pkid == val) {
          this.previewImg = this.userImgUrl + item.previewImg + "?r=" + Math.random();
        }
      });
    },
    findBeforeScreen(tempType,callBack) {
      this.$app
        .post("/sreen/all", {
          tempType: tempType,
        })
        .then((res) => {
          if (res.data.code == 0) {
            if (callBack) {
              callBack();
            }

            let isDefault = false;
            this.refreshBeforeScreen = false;
            switch (tempType) {
              case 5:
              case 1:
                this.screenList = res.data.data;
                if (!this.step.beforeScreenId) {
                  for (let index in this.screenList) {
                    let item = this.screenList[index];
                    if (item.isDefault == 1) {
                      isDefault = true;
                      // 绑定默认的数据id
                      this.step.beforeScreenId = item.pkid;
                      break;
                    }
                  }
                  if (!isDefault) {
                    // 没有默认则绑定默认的第一条数据id
                    this.step.beforeScreenId = this.screenList[0].pkid;
                  }
                }
                // 刷新一下默认的图片
                this.changeSreen(this.step.beforeScreenId);
                setTimeout(() => {
                  this.refreshBeforeScreen = true;
                });
                break;

              case 2:
                this.screenList = res.data.data;
                this.screenList.unshift(
                  {
                    pkid: 0,
                    tempName: "默认"
                  }
                )
                this.step.afterScreenId = this.step.afterScreenId? this.step.afterScreenId: 0;
                // 刷新图片
                this.changeSreen(this.step.afterScreenId,2);
                this.refreshAfterScreen = false;
                setTimeout(() => {
                  this.refreshAfterScreen = true;
                });
                break;

              case 3:
                this.screenList = res.data.data;
                this.screenList.unshift(
                  {
                    pkid: 0,
                    tempName:"默认"
                  }
                )
                this.step.bigScreenId = this.step.bigScreenId? this.step.bigScreenId: 0;
                // 刷新图片
                this.changeSreen(this.step.bigScreenId,3);
                this.refreshBigScreen = false;
                setTimeout(() => {
                  this.refreshBigScreen = true;
                });
                break;
            
              default:
                
                break;
            }

            this.$forceUpdate();
          }
        });
    },
    findrelScreenTemp(callBack) {
      this.$app
        .post("/navigation/screen/getMeetingScreen", {
          meetingId: this.step.meetingId,
        })
        .then((res) => {
          if (res.data.code == 0) {
            var data = res.data.data;
            if (data.length > 0) {
              for (var i = 0; i < data.length; i++) {
                if (data[i].tempType == 1 || data[i].tempType == 5) {
                  this.step.beforeScreenId = data[i].pkid;
                } else if (data[i].tempType == 2) {
                  this.step.afterScreenId = data[i].pkid;
                } else if (data[i].tempType == 3) {
                  this.step.bigScreenId = data[i].pkid;
                }
              }
            }
          }
          if (callBack) {
            callBack();
          }
        });
    },
  },
  mounted() {
    if (
      this.$store.state.app.navigationMeetingId != null &&
      this.$store.state.app.navigationMeetingId != ""
    ) {
      this.step.meetingId = this.$store.state.app.navigationMeetingId;
    } else {
      this.step.meetingId = this.$route.query.meetingId;
    }
    
    //初始
    this.findrelScreenTemp((()=>{
      this.findBeforeScreen(this.activeName);
    }))
  },
};
</script>
