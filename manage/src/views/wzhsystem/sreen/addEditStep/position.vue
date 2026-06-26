<style lang="less" scoped>
.flexGrow {
  flex-grow: 1;
}
.verify{
  border: 1px solid red !important;
  color: red !important;
  background:#fff !important;
}
#stepPosition {
  height: 100%;
  width: 100%;
  display: -webkit-box;
  display: box;
  -webkit-box-orient: vertical;
  box-orient: vertical;
  // overflow: auto;
  .stepPositionTop {
    width: 100%;
    // height: calc(~"100%  -  38px");
    display: flex;
    /*border-bottom: 1px solid #dddee1;*/
    overflow-x: auto;
    overflow-y: none;
    // min-height: 428px;
    -webkit-box-flex: 1;
    box-flex: 1;
    height: 100%;

    .stepPositionLeft {
      min-width: 250px;
      max-width: 250px;
      .flexGrow;
      border-right: 1px solid #dddee1;
      padding-right: 10px;
      margin-right: 10px;
      flex: 1;

      &>div {
        height: 85%;
        overflow: auto;
        div{
          cursor: pointer;
          width: 100%;
          padding: 0 10px;
          color: #fff;
          background: #2d8cf0;
          border-radius: 4px;
          line-height: 32px;
          height: 32px;
          display: flex;
          align-items: center;
          justify-content: space-between;
          margin-top: 10px;
          margin-bottom: 20px;
          &:hover {
            background: #499cf3;
          }
          &.divActive {
            background: none;
            border: 1px solid #2d8cf0;
            color: #2d8cf0;
          }
        &::-webkit-scrollbar{
            width: 1px;
            height: 10px;
            border-radius: 5px;
          }
        }
        &::-webkit-scrollbar{
          width: 5px
        }
      }
    }
    .stepPositionRight {
      min-width: 250px;
      max-width: 250px;
      .flexGrow;
      border-left: 1px solid #dddee1;
      margin-left: 10px;
    }
    .stepPositioncenter {
      .flexGrow;
      &>div{
        // width: 800px;
        // height: 480px;
        position: relative;
        margin:0 auto;
        .outer{
          background-position: 0;
          background-size: 100% 100% !important;
          position: absolute;
        }
        #forword {
          width: calc(100% - 20px)!important;
          height: calc(100% - 20px)!important;
          position: relative;
          top: 10px;
          background: url(/src/images/screen/bg.png);
          background-size: cover;
          margin: 0 auto;
          -webkit-user-select: none;
          -moz-user-select: none;
          -ms-user-select: none;
          user-select: none;
          & > div {
            position: absolute;
            // overflow: hidden;
            border: 1px #fff solid;
            // font-size: 36px;
            /deep/.content-container{
              overflow: hidden;
            }
            &.borderNo{
              border: 1px #2d8bf000 solid;
              &.active:before {
                outline: none;
                & > div{
                  background: transparent;
                }

              }
              &.active{
                /deep/.vdr-stick{
                  display: none !important;
                }
              }
            }
            &.dragTextDiv {
              width: 100%;
              height: 100%;
              top: 0;
              left: 0;
              .dragText {
                border: 1px #fff solid;
                overflow: hidden;
                .vdr-stick {
                  display: none;
                }
                &.active:before {
                  outline: none;
                }

              }
            }

          }
        }
      }
    }
  }
  .stepPositionTop::-webkit-scrollbar {
    width: 8px;
    height: 10px;
  }
  .stepPositionTop::-webkit-scrollbar-thumb {
    border-radius: 4px;
    background-color: #d6d6d6;
  }
  .stepPositionTop::-webkit-scrollbar-track {
    border-radius: 4px;
    background-color: #ffffff;
  }
  .imgText{
    text-align: center;
    padding-top: 20px;
  }
  .systemBottom{
    margin-top:10px;
    position:static;
  }
}
.isValidText{
  color: #ed1c24;
  position: absolute;
  top: 28px;
}

.detailTitle {
  &::before {
    content: "";
    width: 2px;
    height: 12px;
    background: #2097f3;
    display: inline-block;
    vertical-align: middle;
    margin-right: 10px;
  }
  & > span {
    font-size: 14px;
    color: #2097f3;
    vertical-align: middle;
    font-weight: bold;
    &>span{
      color:#999;
      font-weight: 100;
    }
  }
}
.detailMHeader {
  padding: 16px 12px 0;
  margin-bottom: 10px;
}
</style>
<style lang="less">
.ivu-select-dropdown.ivu-transfer-no-max-height.ivu-color-picker-transfer {
  width: 24%;
}

</style>
<template>
  <div id="stepPosition">
    <div class="stepPositionTop">
      <div class="stepPositionLeft">
        <div class="showscroll">
          <label class="detailTitle">
            <span>方案列表</span>
          </label>
          <div
            v-for="(item, index) in positionData"
            :key="index"
            :class="changCon(item,index)"
            @click="tabDivIdea(index)"
          >
            <span>{{getScenarioName(step.temptype,item)}}</span>
            <span v-show="index != 0" @click.stop="handleClose(index)">
            <Icon type="close"></Icon>
          </span>
          </div>
        </div>
        <!--模板类型是大屏并且没有选中人员姓名元素则不显示添加姓名方案按钮-->
        <Button v-if="step.temptype!==3 && step.temptype!==2 && step.showelementcolll.indexOf(4)>-1" type="primary" icon="plus" long @click="handleAdd"></Button>
      </div>
      <div class="stepPositioncenter">
        <div :style="{width:styleSize.width + 'px',height:styleSize.height + 'px',flexShrink:0}">
          <div class="outer" style="width:100%;height:100%;">
          <div id="forword">
            <template v-for="(val, infoIndex) in positionData[0].LayoutTempDetailList">
              <vue-drag-resize
                :minh="25"
                :minw="100"
                :class="{'borderNo':!hideName}"
                @dragging="v=>{onDragging(v,infoIndex) }"
                @resizing="v=>{onResizing(v,infoIndex)}"
                :isActive="activeIndex == infoIndex && activeLeft=='0'"
                :isDraggable="activeLeft=='0'"
                :isResizable="activeLeft=='0'"
                @clicked="v=>{onActivated(v,infoIndex)}"
                @deactivated="v=>{onBlur(v,infoIndex)}"
                :parentLimitation="true"
                v-show=" hideName || val.elementtype!=2"
                :key="infoIndex"
                :w="parseInt(val.elewidth / proportionObj.proportionWidth)"
                :h="calHeight(infoIndex) / proportionObj.proportionHeight"
                :x="parseInt(val.elestartpoint.split(',')[0] / proportionObj.proportionWidth)"
                :y="parseInt(val.elestartpoint.split(',')[1] / proportionObj.proportionHeight)"
                :style="{fontSize:val.eleheight / proportionObj.proportionHeight +'px', lineHeight: calLineHeight(infoIndex), fontFamily: val.fontFamilyName, color: val.textcolor,textAlign:positionList[val.horizontalalign - 1].style}"
              >
                <div v-html="insert_flg(infoIndex)"></div>
              </vue-drag-resize>
            </template>

            <template v-for="(val, index) in positionData[activeLeft].LayoutTempDetailList">
              <vue-drag-resize
                v-if="activeLeft!==0"
                :key="val.randomIndex"
                class="dragText"
                @dragging="v=>{onDragging(v,index)}"
                :isActive="false"
                :isDraggable="true"
                :isResizable="false"
                :snapToGrid="true"
                :gridX="5"
                :gridY="5"
                :parentLimitation="true"
                :w="parseInt(val.textsize / proportionObj.proportionWidth)"
                :h="parseInt(val.textsize / proportionObj.proportionHeight)"
                :x="parseInt(val.elestartpoint.split(',')[0] / proportionObj.proportionWidth)"
                :y="parseInt(val.elestartpoint.split(',')[1] / proportionObj.proportionHeight)"
                :style="{fontSize: val.textsize / proportionObj.proportionHeight + 'px', lineHeight: val.textsize / proportionObj.proportionHeight + 'px',fontFamily: val.fontFamilyName, color: val.textcolor }"
              >{{textWord[index]}}</vue-drag-resize>
            </template>
          </div>
          </div>
        </div>
        <div class="imgText">实际照片宽为:{{step.width}}&nbsp;&nbsp;&nbsp;实际照片高为:{{step.height}}</div>
      </div>
      <div class="stepPositionRight">
        <label class="detailTitle">
          <span>文本属性</span>
        </label>
        <div class="detailMHeader">
          <template v-for="(val, index) in positionData[0].LayoutTempDetailList">
            <div
              v-if="hideName && activeForm==index"
              :key="index"
            >
              <Form label-position="right" :label-width="50">
                <FormItem label="字数：">
                  <InputNumber
                    :max="val.wordNum"
                    :min="1"
                    v-model.trim="val.selectNum"
                    @on-change="renderSum(val,index)"
                    @on-blur="blurSum(val,index,'字数')"
                    placeholder="请输入字数"
                    style="width:95%"
                  ></InputNumber>
                </FormItem>
                <FormItem label="宽度：">
                  <InputNumber
                    :max="maxWidth"
                    :min="202"
                    v-model.trim="val.elewidth"
                    @on-blur="blurSum(val,index,'宽度')"
                    placeholder="请输入宽度"
                    style="width:95%">
                  </InputNumber>
                </FormItem>
                <FormItem label="高度：">
                  <InputNumber
                    :max="maxHeight"
                    :min="52"
                    v-model.trim="val.eleheight"
                    @on-change="v=>{changeHeight(v,index,val.textsize)}"
                    @on-blur="blurSum(val,index,'高度')"
                    placeholder="请输入高度"
                    style="width:95%"
                  ></InputNumber>
                </FormItem>
                <FormItem label="对齐：">
                  <Select v-model.trim="val.horizontalalign" :transfer="true" style="width:95%" placeholder="请选择对齐方式">
                    <Option
                      v-for="item in positionList"
                      :value="item.value"
                      :key="item.value"
                    >{{ item.label }}</Option>
                  </Select>
                </FormItem>

                <!-- <FormItem v-if="isBigScreen" label="换行：">
                  <Select v-model.trim="val.wordwrap" :transfer="true" style="width:90%"  placeholder="请选择">
                    <Option
                      v-for="item in wordwrapList"
                      :value="item.style"
                      :key="item.value"
                    >{{ item.label }}</Option>
                  </Select>
                </FormItem> -->
                <FormItem v-if="isBigScreen" label="行距：">

                  <Select v-model.trim="val.rowpitch?val.rowpitch:1.0" :transfer="true" style="width:95%" placeholder="请选择行间距">

                    <Option
                      v-for="item in rowpitchList"
                      :value="item.style"
                      :key="item.value"
                    >{{ item.label }}</Option>
                  </Select>
                </FormItem>
                <FormItem label="颜色：" v-if="step.temptype != 13 && step.temptype != 14" class="colorpicker">
                  <!-- <ColorPicker format="hex" v-model.trim="val.textcolor" style="width:90%"/> -->
                  <ele-colorpicker
                    format="hex"
                    v-model.trim="val.textcolor"
                    style="width:95%;"
                    size="large"
                  />
                </FormItem>
                <FormItem label="颜色：" v-else>
                  <Select v-model.trim="val.textcolor" :transfer="true" style="width:95%" placeholder="请选择颜色">
                    <Option value="#ff0000">红色</Option>
                    <Option value="#ffffff">白色</Option>
                    <Option value="#000000">黑色</Option>
                    <Option value="#00cc66">绿色</Option>
                    <Option value="#0000ff">蓝色</Option>
                    <Option value="#ffea00">黄色</Option>
                    <Option value="#ff7200">橙色</Option>
                  </Select>
                </FormItem>
                <FormItem label="字体：">
                  <Button @click="clickFontBtn($event,val)" :type="(val.fontName?'primary':'default')">{{ val.fontName? val.fontName: "选择字体"}}</Button>
                </FormItem>
              </Form>
            </div>
          </template>
          <div v-if="!hideName">
            <Form label-position="right" :label-width="50">
              <FormItem label="字数：" >
                <InputNumber
                  :max="wordNum"
                  :min="1"
                  v-model.trim="positionData[activeLeft].elenum"
                  placeholder="请输入字数"
                  @on-change="v=>{changeDetail(v,'selectNum')}"
                  @on-blur="customBlurSum(positionData[activeLeft],activeLeft,'字数')"
                  style="width:95%"
                ></InputNumber>
              </FormItem>
              <FormItem label="字号：" prop="textsize">
                <InputNumber
                  :max="maxSize"
                  :min="12"
                  v-model.trim="positionData[activeLeft].LayoutTempDetailList[0].textsize"
                  placeholder="请输入字号"
                  @on-blur="customBlurSum(positionData[activeLeft].LayoutTempDetailList[0],activeLeft,'字号')"
                  @on-change="v=>{changeDetail(v,'textsize')}"
                  style="width:95%"
                ></InputNumber>
                  <div class="isValidText" v-show="isValidText">
                    <span>文字最大不可超出边界</span>
                  </div>
              </FormItem>
              <FormItem label="颜色：" v-if="step.temptype != 13 && step.temptype != 14">
                <ColorPicker
                  @on-change="v=>{changeDetail(v,'textcolor')}"
                  format="hex"
                  v-model.trim="positionData[activeLeft].LayoutTempDetailList[0].textcolor"
                  style="width:95%"
                />
              </FormItem>
              <FormItem label="颜色：" v-else>
                <Select @on-change="v=>{changeDetail(v,'textcolor')}" v-model.trim="positionData[activeLeft].LayoutTempDetailList[0].textcolor" :transfer="true" style="width:90%" placeholder="请选择颜色">
                  <Option value="#ff0000">红色</Option>
                  <Option value="#ffffff">白色</Option>
                  <Option value="#000000">黑色</Option>
                  <Option value="#00cc66">绿色</Option>
                  <Option value="#0000ff">蓝色</Option>
                  <Option value="#ffea00">黄色</Option>
                  <Option value="#ff7200">橙色</Option>
                </Select>
              </FormItem>
              <FormItem label="字体：">
                  <Button
                    @click="clickFontBtn"
                    :type="(positionData[activeLeft].LayoutTempDetailList[0].fontName?'primary':'default')">
                    {{
                      positionData[activeLeft].LayoutTempDetailList[0].fontName?
                      positionData[activeLeft].LayoutTempDetailList[0].fontName:
                      "选择字体"
                    }}
                  </Button>
                </FormItem>
            </Form>
          </div>
        </div>
      </div>
    </div>
    <div class="systemBottom">
      <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
      <Button
        @click="handleSubmit('next')"
        style="float:right;"
        type="primary"
        :loading="nextLoading"
      >下一步</Button>
    </div>

    <Modal :mask-closable="false" v-model.trim="fontModal" width="550">
      <p slot="header" style="color: #2d8cf0">
        <Icon type="checkmark-circled"></Icon>
        <span>字体列表</span>
      </p>
      <!--搜索-->
      <div style="margin-bottom: 15px;">
        <Row slot="title">
          <Col>
            <Row type="flex"
                justify="end">
                <Input
                  v-model.trim="fontSearch"
                  placeholder="请输入字体名称查询"
                  clearable
                  style="width: 200px"
                  @on-change="getFontList"
                />
            </Row>
          </Col>
        </Row>
      </div>
      <Table
        stripe
        border
        :columns="tableColumns"
        :data="fontList"
      ></Table>
      <div style="margin: 10px 10px 0; overflow: hidden">
        <div style="float: right">
          <Page
            :total="fontTotal"
            :current="fontPageNo"
            :pageSize="fontPageSize"
            @on-change="getFontList"
          ></Page>
        </div>
      </div>
      <div slot="footer">
        <Button type="text" @click="fontModal = false;">关闭</Button>
      </div>
    </Modal>
  </div>
</template>
<script>
import VueDragResize from "vue-drag-resize";
export default {
  props: {
    stepNum: Number,
    step: Object,
    pkID: String
  },
  components: {
    VueDragResize
  },
  data() {
    return {
      defaultListIndex:"",    // 默认方案中选择的哪个元素下标
      fontModal: false,  // 字体弹框
      fontSearch:"",    // 字体文字筛选
      fontList:[],      // 字体列表
      fontPageNo:1,     // 字体分页
      fontPageSize:10,  // 字体分页数量
      fontTotal:0,      // 字体总数量
      tableColumns: [
        {
          title: "字体标题",
          key: "fontName",
          width: 198,
        },
        {
          title: "字体名称",
          key: "fontFamilyName",
          width: 198,
        },
        {
          title: "操作",
          key: "action",
          align: "center",
          width: 120,
          fixed: window.isFixedOperate? 'right': false,
          render: (h, params) => {
            return h("div", [
              h("Button", {
                props: {
                  type: "success",
                  icon: "android-checkmark-circle",
                  size: "small",
                },
                style: {
                  margin: "0 2px",
                },
                on: {
                  click: () => {
                    let fontData = { id: params.row.id, fontFamilyName: params.row.fontFamilyName, fontName: params.row.fontName};
                    this.positionData[this.activeLeft].LayoutTempDetailList.map((item)=>{
                      if (this.defaultListIndex) {
                        if (this.defaultListIndex == item.randomIndex) {
                          item.systemFontId = fontData.id;
                          item.fontName = fontData.fontName;
                          item.fontFamilyName = fontData.fontFamilyName;
                        }
                        return
                      }

                      item.systemFontId = fontData.id;
                      item.fontName = fontData.fontName;
                      item.fontFamilyName = fontData.fontFamilyName;
                    })
                    this.fontModal = false;
                  },
                },
              },'选择'),
            ]);
          },
        },
      ],
      programmeNum:7, // 前屏方案为10，其他为7
      nextLoading: true,
      screen: true, // 前屏true 后屏false
      isScreen:false,   // 纯前屏
      dpiType: 2, // 分辨率
      wordNum: 7,
      isBigScreen: false, // 是否为大屏
      activeLeft: 0,  // 当前方案
      activeForm: 0,
      activeIndex: -1,
      hideName: true, // 是否显示人名
      textWord: ["壹", "贰", "叁", "肆", "伍", "陆", "柒","捌","玖","拾"],
      count: [],
      styleSize:{},// 展示图片的宽高
      backImg:"",// 修改时的图片
      proportionObj:{
        proportionWidth:0,
        proportionheigth:0
      },
      maxWidth:"",//最大宽度
      maxHeight:"",//最大高度
      maxSize:"",//最大字号
      isValidText:false,// 超出提示
      positionData: [
        {
          fname: "方案(默认)",
          isdefault: "1",
          elenum: "0",
          LayoutTempDetailList: [],
        }
      ],
      tempData:[],
      //字体
      // fontList: [
      //   {
      //     value: "0",
      //     label: "隶书"
      //   },
      //   {
      //     value: "1",
      //     label: "思源黑体"
      //   },
      //   {
      //     value: "2",
      //     label: "思源柔黑体"
      //   },
      //   {
      //     value: "3",
      //     label: "思源宋体"
      //   },
      //   {
      //     value: "4",
      //     label: "幼圆"
      //   },
      //   /*{
      //     value: "5",
      //     label: "楷体"
      //   },
      //   {
      //     value: "6",
      //     label: "隶书"
      //   },
      //   {
      //     value: "7",
      //     label: "微软雅黑"
      //   },
      //   {
      //     value: "8",
      //     label: "华文彩云"
      //   },
      //   {
      //     value: "9",
      //     label: "华文仿宋"
      //   },
      //   {
      //     value: "10",
      //     label: "华为行楷"
      //   },
      //   {
      //     value: "11",
      //     label: "华文琥珀"
      //   },
      //   {
      //     value: "12",
      //     label: "华文楷体"
      //   },
      //   {
      //     value: "13",
      //     label: "华文隶书"
      //   },
      //   {
      //     value: "14",
      //     label: "华文宋体"
      //   },
      //   {
      //     value: "15",
      //     label: "华文细黑"
      //   },
      //   {
      //     value: "16",
      //     label: "华文新魏"
      //   },
      //   {
      //     value: "17",
      //     label: "华文中宋"
      //   },
      //   {
      //     value: "18",
      //     label: "方正小标宋简体"
      //   },
      //   {
      //     value: "19",
      //     label: "楷体_GB2312"
      //   },
      //   {
      //     value: "20",
      //     label: "仿宋_GB2312"
      //   }*/
      // ],
      positionList: [
        {
          value: 1,
          style: "left",
          label: "靠左"
        },
        {
          value: 2,
          style: "center",
          label: "居中"
        },
        {
          value: 3,
          style: "right",
          label: "靠右"
        }
      ],
      wordwrapList: [
        {
          value: 0,
          style: 0,
          label: "否"
        },
        {
          value: 6,
          style: 6,
          label: "6字换行"
        },
        {
          value: 7,
          style: 7,
          label: "7字换行"
        },
        {
          value: 8,
          style: 8,
          label: "8字换行"
        },
        {
          value: 9,
          style: 9,
          label: "9字换行"
        },
        {
          value: 10,
          style: 10,
          label: "10字换行"
        },
        {
          value: 11,
          style: 11,
          label: "11字换行"
        },
        {
          value: 12,
          style: 12,
          label: "12字换行"
        }
      ],
      rowpitchList: [
        {
          value: 1.0,
          style: 1.0,
          label: "1倍行间距"
        },
        {
          value: 1.25,
          style: 1.25,
          label: "1.25倍行间距"
        },
        {
          value: 1.5,
          style: 1.5,
          label: "1.5倍行间距"
        },
        {
          value: 1.75,
          style: 1.75,
          label: "1.75倍行间距"
        },
        {
          value: 2.0,
          style: 2.0,
          label: "2.0倍行间距"
        }
      ]
    };
  },
  computed: {
    //大屏端默认方案，在指定位置插入换行符
    insert_flg() {
      return index => {
        const val = this.positionData[0].LayoutTempDetailList[index];
        const str = val.message.substr(0, val.selectNum);
        if (this.isBigScreen) {
          if (!val.wordwrap) {
            return str;
          }
          let newstr = "";
          for (let i = 0; i < str.length; i += val.wordwrap) {
            let tmp = str.substring(i, i + val.wordwrap);
            newstr += tmp + "</br>";
          }
          return newstr;
        } else {
          return str;
        }
      };
    },
    //默认方案高度验算
    calHeight() {
      return index => {
        const val = this.positionData[0].LayoutTempDetailList[index];
        if (this.isBigScreen) {
          let height
          //return val.rowpitch ? parseInt(height * val.rowpitch) : height;
          if(val.wordwrap==undefined || val.wordwrap==0){
            height =val.eleheight
          }else{
            height =
              val.selectNum <= val.wordwrap
                ? val.eleheight
                : ((parseInt(val.selectNum / val.wordwrap) + 1) * val.eleheight);
          }
          return height;
        } else {
          return  val.eleheight;
        }
      };
    },
    //默认方案行间距验算
    calLineHeight() {
      return index => {
        const val = this.positionData[0].LayoutTempDetailList[index];
        return val.eleheight / this.proportionObj.proportionHeight + "px";
      };
    }
  },
  methods: {
    // 字体分页
    getFontList(){
      this.$app
        .post("/systemFont/page", {
          search: this.fontSearch,
          pageSize: this.fontPageSize,
          pageNo: parseInt(this.fontPageNo),
        })
        .then((response) => {
          if (response.data.code == 0) {
            this.fontList = response.data.data.records;
            this.fontTotal = response.data.data.total;
          }
        })
    },
    // 点击选择字体按钮
    clickFontBtn(e,val){
      this.defaultListIndex = val?val.randomIndex:"";
      this.fontModal = true;
    },
    // 不同的模板中方案名称返回值
    getScenarioName(value, item) {
      // 判断方案的类型不是默认的
      if (item.isdefault === 0) {
        // 则返回生成的名称
        return item.fname;
      }
      // 默认方案名称
      var ret = "方案(默认)";
      // 筛选
      switch (value) {
        case 1: {
          ret = "前屏默认";
          break;
        }
        case 2: {
          ret = "后屏默认";
          break;
        }
        case 3: {
          ret = "大屏默认";
          break;
        }
        case 4: {
          ret = "墨水屏默认";
          break;
        }
        case 5: {
          ret = "桌牌默认";
          break;
        }
        case 13: {
          ret = "WiFi墨水屏默认";
          break;
        }
        case 14: {
          ret = "新款墨水屏布局";
          break;
        }
        case 16: {
          ret = "新款前屏默认";
          break;
        }
        default: {
          ret = "方案(默认)";
          break;
        }
      }
      // 返回数据
      return ret;
    },
    //点击左边的div切换
    tabDivIdea(i) {
      this.activeLeft = i;
      if (i == 0) {
        this.hideName = true;
      } else {
        this.setMaxSize()
        this.hideName = false;
      }
    },
    //添加方案
    handleAdd() {
      let that = this;
      if (this.positionData.length == this.programmeNum) {
        this.$Message.warning("最多只能添加"+ (this.programmeNum == 10? "十" : "七") +"个方案");
        return;
      }
      // 删除方案操作后方案名称不重复
      let num;
      let programmeNum = this.programmeNum == 10? programmeNum = 9 : programmeNum = 6
      for (let i = 1; i <= programmeNum; i++) {
        let exist = false;
        for (let j = 1; j < that.positionData.length; j++) {
          // 解决更改方案中的字数之后方案名称出现重复的问题
          if (("姓名方案" + i) === that.positionData[j].fname) {
            exist = true;
          }
        }
        if (!exist) {
          num = i;
          break;
        }
      }
      // 添加方案操作后字数不重复
      let elenum;
      for (let i = 2; i <= this.programmeNum; i++) {
        let exist = false;
        for (let j = 1; j < that.positionData.length; j++) {
          // 判断字数数据
          if (i === that.positionData[j].elenum) {
            exist = true;
          }
        }
        if (!exist) {
          elenum = i;
          break;
        }
      }
      let obj = {
        fname: "姓名方案" + num,
        elenum: this.positionData.length >= this.programmeNum ? this.programmeNum : elenum,
        isdefault: 0,
        LayoutTempDetailList: [],
      };
      for (let i = 0; i < obj.elenum; i++) {
        let randomIndex = new Date().getTime() + i + Math.random() * 1000000;
        let childObj = {
          selectNum: obj.elenum,
          wordNum: this.programmeNum,
          textsize: parseInt(50 * this.proportionObj.proportionHeight),
          eleheight: parseInt(50 * this.proportionObj.proportionHeight),
          elewidth: parseInt(50 * this.proportionObj.proportionWidth),
          wordwrap: 0,
          rowpitch: 1.0,
          textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
          elementtype: 2,
          elestartpoint: parseInt((100 + (i + 1) * 50) * this.proportionObj.proportionWidth) + "," + parseInt(176 * this.proportionObj.proportionHeight),
          horizontalalign: 0,
          verticalalign: 0,
          sort: i + 1,
          randomIndex: randomIndex,
        };
        obj.LayoutTempDetailList.push(childObj);
      }
      this.positionData.push(obj);

      // 限制增加方案超出边界
      let maxWidth = this.step.width - (parseInt(20 * this.proportionObj.proportionWidth))
      this.positionData[this.positionData.length-1].LayoutTempDetailList.map((item,index)=>{
        let elestartpoint = item.elestartpoint.split(',')
        if (elestartpoint[0] > (maxWidth - item.elewidth)) {
          elestartpoint[0] = maxWidth - item.elewidth
        }
        item.elestartpoint = elestartpoint[0] + "," + elestartpoint[1]
      })
      // 姓名方案增加排序
      this.positionData.sort(function (obj1, obj2) {
        var val1 = parseInt(obj1.fname.replace("姓名方案",""));
        var val2 = parseInt(obj2.fname.replace("姓名方案",""));
        if (val1 < val2) {
          return -1;
        } else if (val1 > val2) {
          return 1;
        } else {
          return 0;
        }
      });
      // 验证重复字数姓名方案数据
      this.filterWordsNameScheme();
    },
    //删除方案
    handleClose(index) {
      this.positionData.splice(index, 1);
      // this.textWord.splice(index - 1, 1);
      // this.textList.splice(index - 1, 1);
      this.tabDivIdea(index - 1);
      // 验证重复字数姓名方案数据
      this.filterWordsNameScheme();
    },
    //默认方案，点击事件
    onActivated(event, i) {
      // 点击后显示拖拽点
      this.activeForm = i;
      $(".vdr")
        .eq(i)
        .children(".vdr-stick")
        .css("display", "block");
    },
    //默认方案，离焦事件
    onBlur(event, i) {
      if (this.activeForm == i) {
        // 当前元素离焦后隐藏拖拽点
        $(".vdr-stick").css("display", "none");
      } else {
        // 切换元素后上一个元素隐藏拖拽点
        $(".vdr")
          .eq(i)
          .children(".vdr-stick")
          .css("display", "none");
      }
      // 离焦后隐藏拖拽点
    },
    // 自定义文字到边界设置为最大字号
    setMaxSize(){
      let maxHeightArr = []
      let maxWidthArr = []
      this.positionData[this.activeLeft].LayoutTempDetailList.map((item,index)=>{
        maxWidthArr.push(item.elestartpoint.split(',')[0])
        maxHeightArr.push(item.elestartpoint.split(',')[1])
      })
      let maxWidth = Math.max(...maxWidthArr)
      let maxHeight = Math.max(...maxHeightArr)
      maxWidth = this.step.width - (maxWidth + parseInt(20 * this.proportionObj.proportionWidth));
      maxHeight = this.step.height - (maxHeight + parseInt(20 * this.proportionObj.proportionHeight));
      maxWidth>maxHeight?this.maxSize = maxHeight :this.maxSize = maxWidth;
      this.maxSize = parseInt(this.maxSize);
    },

    //div拖动后赋值
    onDragging(newRect, index) {
      this.maxHeight = (this.step.height - parseInt(20 * this.proportionObj.proportionHeight))
      this.maxWidth = this.step.width - parseInt(20 * this.proportionObj.proportionWidth)
      if (this.activeLeft == 0) {
        this.positionData[0].LayoutTempDetailList[index].elestartpoint = parseInt(newRect.left * this.proportionObj.proportionWidth) + "," + parseInt(newRect.top * this.proportionObj.proportionHeight);
        this.activeIndex = index;
      } else {
        this.positionData[this.activeLeft].LayoutTempDetailList[index].elestartpoint = parseInt(newRect.left * this.proportionObj.proportionWidth) + "," + parseInt(newRect.top * this.proportionObj.proportionHeight);
        this.setMaxSize()
      }
    },
    //div调整大小时赋值
    onResizing(newRect, index) {
      this.positionData[0].LayoutTempDetailList[index].elewidth = parseInt(newRect.width * this.proportionObj.proportionWidth);

     // 限制宽度到边界时不可更改宽度
      let elewidth = this.positionData[0].LayoutTempDetailList[index].elewidth
      let elestartpoint = this.positionData[0].LayoutTempDetailList[index].elestartpoint.split(',');
      let width = this.step.width - parseInt(20 * this.proportionObj.proportionWidth);
      elestartpoint[0] = Number(elestartpoint[0]) + Number(elewidth);

      if (elestartpoint[0] >= width) {
        this.maxWidth = this.positionData[0].LayoutTempDetailList[index].elewidth
      }

      this.positionData[0].LayoutTempDetailList[index].elestartpoint = parseInt(newRect.left * this.proportionObj.proportionWidth) + "," + parseInt(newRect.top * this.proportionObj.proportionHeight);


      this.positionData[0].LayoutTempDetailList[ index ].textsize = parseInt(newRect.height * this.proportionObj.proportionHeight);

      if (this.isBigScreen) {
        let val = this.positionData[0].LayoutTempDetailList[index];
        val.eleheight = val.selectNum <= 0 ? parseInt(newRect.height) * parseInt(this.proportionObj.proportionHeight): parseInt( (parseInt(newRect.height)) * parseInt(this.proportionObj.proportionHeight));
        val.lineHeight = parseInt(val.eleheight * this.proportionObj.proportionHeight);
      } else {
        this.positionData[0].LayoutTempDetailList[index].lineHeight = parseInt(newRect.height * this.proportionObj.proportionHeight);
        this.positionData[0].LayoutTempDetailList[index].eleheight = parseInt(newRect.height * this.proportionObj.proportionHeight);
      }
    },
    // 限制高度到边界时不可更改高度
    changeHeight(val, index, textsize) {
      let elestartpoint = this.positionData[0].LayoutTempDetailList[index].elestartpoint.split(',');
      let height = this.step.height - (20 * this.proportionObj.proportionHeight);
      // elestartpoint[1] = Number(elestartpoint[1]) + Number(textsize);
      height = parseInt(height)
      if (elestartpoint[1] >= height) {
        this.maxHeight = parseInt(textsize);
      } else{
        this.positionData[0].LayoutTempDetailList[index].textsize = val
        this.positionData[0].LayoutTempDetailList[index].eleheight = val
      }
    },
    // 解决修改字数时视图没有更新的问题
    renderSum(val,index){
      this.$forceUpdate()
    },
    // 限制默认最小
    blurSum(val,index,name){
      switch (name) {
        case "字数":
          if (val.selectNum <= 1) {
            val.selectNum = 1
            this.$set(this.positionData[0].LayoutTempDetailList,[index],val)
          }
          break;

        case "宽度":
          if (val.elewidth <= 202) {
            val.elewidth = 202
            this.$set(this.positionData[0].LayoutTempDetailList,[index],val)
          }
          break;

        case "高度":
          if (val.eleheight <= 52) {
            val.eleheight = 52;
            this.$set(this.positionData[0].LayoutTempDetailList,[index],val);
          }
          break;

        default:
          break;
      }

    },
    // 限制自定义最小
    customBlurSum(val,index,name){
      let that = this
      // console.log(val,index,name);
      switch (name) {
        case "字数":
          if (val.elenum <= 1) {
            this.positionData[index].elenum = 1
            this.$forceUpdate()

          }
          break;

        case "字号":
          if (val.textsize <= 12) {
            this.positionData[index].LayoutTempDetailList.map((item,index)=>{
              item.textsize = 12
            })
            this.$forceUpdate()
          }
          this.isValidText = false;
          break;

        default:
          break;
      }
    },
    //添加的方案中字数判断
    changeDetail(val, detail) {
      // 判断数据是否为空
      if (val == null) {
        // 为空默认为1
        val = 1;
      }
      if (detail == "selectNum") {
        //如果当前的字数比选中的少
        if (
          val > this.positionData[this.activeLeft].LayoutTempDetailList.length
        ) {
          let num =
            val -
            this.positionData[this.activeLeft].LayoutTempDetailList.length;
          for (let i = 0; i < num; i++) {
            let obj = this.positionData[this.activeLeft].LayoutTempDetailList[
              this.positionData[this.activeLeft].LayoutTempDetailList.length - 1
            ];
            obj = JSON.parse(JSON.stringify(obj));
            obj.elestartpoint =
              parseInt(obj.elestartpoint.split(",")[0]) +
              parseInt(obj.eleheight) +
              "," +
              obj.elestartpoint.split(",")[1];
            let randomIndex = new Date().getTime() + i + Math.random() * 1000000;
            obj.randomIndex = randomIndex;
            this.positionData[this.activeLeft].LayoutTempDetailList.push(obj);
            obj.sort = obj.sort + 1;
          }
        } else {
          //如果当前的字数比选中的多
          let num =
            this.positionData[this.activeLeft].LayoutTempDetailList.length -
            val;
          for (let i = 0; i < num; i++) {
            // const element = num
            this.positionData[this.activeLeft].LayoutTempDetailList.pop();
          }
        }
        this.positionData[this.activeLeft].elenum = val;
        // 验证重复字数姓名方案数据
        this.filterWordsNameScheme();



        if (this.activeLeft != 0) {
          this.positionData[this.activeLeft].LayoutTempDetailList.map((item,index)=>{
            let elestartpoint = item.elestartpoint.split(',')
            if (elestartpoint[0]>(this.step.width - parseInt(20 * this.proportionObj.proportionWidth) - item.elewidth)) {
              elestartpoint[0] = this.step.width - parseInt(20 * this.proportionObj.proportionWidth) - item.elewidth;
              item.elestartpoint = elestartpoint.join(",")
            }
          })
        }
      } else {
        this.positionData[this.activeLeft].LayoutTempDetailList.map(
          (item,index) => {
            item[detail] = val;
            if (detail == "textsize") {
              val = parseInt(val)
              if (val >= this.maxSize) {
                this.isValidText = true;
              } else{
                this.isValidText = false;
              }
              //如果是字体更改的话 ，需要把高度和宽度都改完这个
              item["elewidth"] = val;
              item["eleheight"] = val;
              item["textsize"] = val;
              item["randomIndex"] = new Date().getTime() + index + Math.random() * 1000000;
            }
          }
        );
      }
    },
    // 左列表附加验证样式
    changCon(item,index) {
      // 判断重复数据中有对应的数据
      if (this.tempData.indexOf(item.fname) !== -1) {
        // 附加样式
        return "verify";
      } else if (this.activeLeft === index) {
        // 附加样式
        return "divActive";
      }
    },
    // 筛选重复字数的姓名方案
    filterWordsNameScheme() {
      let that = this;
      // 重复方案的名称
      that.tempData = []
      // 方案数据
      var positionData = that.positionData;
      // 排序查找
      positionData.concat().sort(function (obj1, obj2) {
        var val1 = obj1.elenum;
        var val2 = obj2.elenum;
          if (val1 < val2) {
            return -1;
          } else if (val1 > val2) {
            return 1;
          } else {
            return 0;
          }
        }).sort(function (obj1, obj2) {
        // 判断方案名称相等并且不在重复方案数据中
        if (obj1.elenum === obj2.elenum && that.tempData.indexOf(obj1.fname) === -1) {
          // 则附加重复的方案
          that.tempData.push(obj1.fname);
          // 附加重复方案本身
          that.tempData.push(obj2.fname);
        }
      })
      // 判断方案是否存在重复的值
      if (that.tempData.length > 0) {
        // 则提示有重复方案
        this.$Message.warning("有重复字数的姓名方案！");
      }
    },
    //提交
    handleSubmit(num) {
      // 验证重复字数姓名方案数据
      this.filterWordsNameScheme();
      // 判断是否有重复的数据
      if (this.tempData.length > 0) {
        this.step.noValidate = true
        // 有则验证不通过
        return false;
      }
      this.step.noValidate = false
      this.step.imgWidth = this.styleSize.width
      this.step.imgHeight = this.styleSize.height
      if (this.step.backgroundimg) {
        this.step.backImg = this.step.backgroundimg
      }

      this.$emit("childByValue", this.positionData, "position");
      let stepTemp = this.$store.state.systemStepNumTemp;
      if (stepTemp > this.stepNum) {
        //事件监听到父级执行
        this.$emit("submitFun", stepTemp);
      } else {
        //事件监听到父级执行
        this.$emit("submitFun", num);
      }
    },
    // 根据真实图片宽高来换算展示的宽高比列
    setImgSize(){
      this.styleSize = {
        width:"",
        height:""
      };

      const centerW=$(".stepPositioncenter").width();
      const centerH=$(".stepPositioncenter").height() -50;

      const sizeT=parseInt(Math.max(this.step.width/centerW,this.step.height/centerH)*100)/100;
      this.proportionObj.proportionWidth=this.proportionObj.proportionHeight=sizeT<1?1:sizeT;

      this.styleSize.width=parseInt(this.step.width/this.proportionObj.proportionWidth);
      this.styleSize.height=parseInt(this.step.height/this.proportionObj.proportionHeight);

      this.maxWidth = this.step.width - parseInt(20 * this.proportionObj.proportionWidth)
      this.maxHeight = this.step.height - parseInt(20 * this.proportionObj.proportionHeight)
    },
    // 前屏数据
    setCount(width,height){
      var that = this
      this.count = [
          {
            identify: "4",
            elementtype: 2,
            sort: 0,
            message: "姓名姓名姓名姓名姓名姓名",
            selectNum: 2,
            wordNum: 10,
            elewidth: width - parseInt(20 * this.proportionObj.proportionWidth),
            eleheight: parseInt(height / 4),
            textsize: parseInt(height / 4),
            lineHeight: parseInt(height / 4),
            top: parseInt(height / 3),
            left: 0,
            elestartpoint: "0," + parseInt(height / 3),
            textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
            verticalalign: 0,
            horizontalalign: 2
          },
          {
            identify: "8",
            elementtype: 3,
            sort: 0,
            message:
              "职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务",
            selectNum: 2,
            wordNum: 10,
            elewidth: parseInt(width / 3),
            eleheight: parseInt(height / 7),
            textsize: parseInt(height / 7),
            lineHeight: parseInt(height / 7),
            top: parseInt(height * 0.7),
            left: parseInt(width / 2),
            elestartpoint: parseInt(width - (width / 3) - parseInt(20 * this.proportionObj.proportionWidth)) + "," + parseInt(height * 0.7),
            textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
            verticalalign: 0,
            horizontalalign: 2
          },
          {
            identify: "16",
            elementtype: 4,
            sort: 0,
            message:
              "单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称",
            selectNum: 2,
            wordNum: 10,
            elewidth: width - parseInt(20 * this.proportionObj.proportionWidth),
            eleheight: parseInt(height / 8),
            textsize: parseInt(height / 8),
            lineHeight: parseInt(height / 8),
            top: parseInt((height / 9)),
            left: 0,
            elestartpoint: "0," + parseInt((height / 9)),
            textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
            verticalalign: 0,
            horizontalalign: 2
          }
        ];
    }
  },
  created() {
    this.getFontList();
  },
  mounted() {
    var that = this
    this.setImgSize()
    //判断是否是大屏，大屏显示换行和行间距
    this.isBigScreen = this.step.temptype == 3 ? true : false;
    //进页面时判断前屏后屏
    this.screen =
      this.step.temptype == 1 || this.step.temptype == 4 || this.step.temptype == 5  || this.step.temptype == 13 || this.step.temptype == 14 || this.step.temptype == 16 ? true : false;

    this.count = [];
    this.dpiType = this.step.dpiType;
    if (!this.screen) {
      // 后屏数据
      this.count = [
        {
          identify: "1",
          elementtype: 5,
          message: "进入系统",
          selectNum: 4, //字数
          wordNum: 6, //字数
          elewidth:parseInt(this.step.width / 3.5) - parseInt(20 * this.proportionObj.proportionWidth),
          sort: 0,
          eleheight: parseInt(this.step.height / 9),
          lineHeight: parseInt(this.step.height / 9),
          textsize: parseInt(this.step.height / 9),
          top: parseInt(this.step.height / 6),
          left: parseInt(this.step.width / 2),
          elestartpoint: parseInt(this.step.width / 2) + "," + parseInt(this.step.height / 1.2),
          textcolor: "#666666",
          verticalalign: 0,
          horizontalalign: 1
        },
        {
          identify: "64",
          elementtype: 7,
          message: "退出登录",
          selectNum: 4, //字数
          wordNum: 6, //字数
          elewidth:parseInt(this.step.width / 3.5) - parseInt(20 * this.proportionObj.proportionWidth),
          sort: 0,
          eleheight: parseInt(this.step.height / 9),
          lineHeight: parseInt(this.step.height / 9),
          textsize: parseInt(this.step.height / 9),
          top: parseInt(this.step.height / 6),
          left: parseInt(this.step.width / 4.5),
          elestartpoint: parseInt(this.step.width / 4.5) + "," + parseInt(this.step.height / 1.2),
          textcolor: "#666666",
          verticalalign: 0,
          horizontalalign: 1
        },
        {
          identify: "2",
          elementtype: 1,
          sort: 0,
          message:
            "会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称会议名称",
          selectNum: 4,
          wordNum: 30,
          elewidth: parseInt(this.step.width) - parseInt(20 * this.proportionObj.proportionWidth),
          eleheight: parseInt(this.step.height / 8),
          textsize: parseInt(this.step.height / 8),
          lineHeight: parseInt(this.step.height / 8),
          top: parseInt(this.step.height / 35),
          left: 0,
          elestartpoint: "0," + parseInt(this.step.height / 35),
          textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
          verticalalign: 0,
          horizontalalign: 2
        },
        {
          identify: "4",
          elementtype: 2,
          sort: 0,
          message: "姓名姓名姓名姓名姓名姓名",
          selectNum: 4,
          wordNum: 10,
          elewidth: parseInt(this.step.width) - parseInt(20 * this.proportionObj.proportionWidth),
          eleheight: parseInt(this.step.height / 5),
          textsize: parseInt(this.step.height / 5),
          lineHeight: parseInt(this.step.height / 5),
          top: parseInt(this.step.height / 2.2),
          left: 0,
          elestartpoint: "0," + parseInt(this.step.height / 3),
          textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
          verticalalign: 0,
          horizontalalign: 2
        },
        {
          identify: "8",
          elementtype: 3,
          sort: 0,
          message:
            "职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务职务",
          selectNum: 4,
          wordNum: 10,
          elewidth: this.step.width / 2 - parseInt(20 * this.proportionObj.proportionWidth),
          eleheight: parseInt(this.step.height / 12),
          textsize: parseInt(this.step.height / 12),
          lineHeight: parseInt(this.step.height / 12),
          top: parseInt(this.step.height / 1.4),
          left: parseInt(this.step.width / 2),
          elestartpoint: parseInt(this.step.width / 2) + "," + parseInt(this.step.height / 1.4),
          textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
          verticalalign: 0,
          horizontalalign: 2
        },
        {
          identify: "16",
          elementtype: 4,
          sort: 0,
          message:
            "单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称单位名称",
          selectNum: 4,
          wordNum: 10,
          elewidth: this.step.width / 2 - parseInt(20 * this.proportionObj.proportionWidth),
          eleheight: parseInt(this.step.height / 12),
          textsize: parseInt(this.step.height / 12),
          lineHeight: parseInt(this.step.height / 12),
          top: parseInt(this.step.height / 1.4),
          left: 0,
          elestartpoint: "0," + parseInt(this.step.height / 1.4),
          textcolor: (that.step.temptype != 13 && that.step.temptype != 14)?"#F9FF1C":'#000000',
          verticalalign: 0,
          horizontalalign: 2
        }
      ];
    } else {
      // 前屏数据
      this.setCount(this.step.width,this.step.height)
    }
    $(".outer").css({
      "background-image": "url(" + this.step.uploadUrl + this.step.backgroundimg + ")",
    });

    // 数据初始化
    if(this.step.temptype == 1){
      this.isScreen=true
      this.programmeNum = 10
    }
    if (this.pkID !== "" && !this.step.TempScheme) {
      this.$app
        .post("/sreen/getLayoutTempAllByTempId", {
          layoutID: this.pkID
        })
        .then(async res => {
          if (res.data.code == 0) {
            let step = res.data.data;
            // 将前面选择展示的元素与后端返回的元素改为一致,1:会议名称,2:参会人员,3:人员职务,4:人员单位,5:进入系统,7：退出登录
            let showelementcolll = []
            this.step.showelementcolll.map((item)=>{
              switch (item) {
                case 1:
                  showelementcolll.push(5)
                  break;
                case 2:
                  showelementcolll.push(1)
                  break;
                case 4:
                  showelementcolll.push(2)
                  break;
                case 8:
                  showelementcolll.push(3)
                  break;
                case 16:
                  showelementcolll.push(4)
                  break;
                case 64:
                  showelementcolll.push(7)
                  break;
                default:
                  break;
              }
            })
            this.step.backImg = step.backgroundimg
            if (this.step.backgroundimg == undefined) {
              $(".outer").css({
                "background-image": "url(" + step.uploadUrl + step.backgroundimg + ")",
                "background-size": "cover"
              });
            }
            this.positionData = step.TempScheme;
            let LayoutTempDetailList = []


            step.TempScheme[0].LayoutTempDetailList.map((item)=>{
              if (showelementcolll.indexOf(item.elementtype) != -1) {
                let index = showelementcolll.indexOf(item.elementtype);
                showelementcolll.splice(index,1)

                LayoutTempDetailList.push(item)
              }
            })

            // 解决修改时再次选择展示元素导致显示不出
            if (showelementcolll.length > 0) {
              this.count.map((item,index)=>{
                if (showelementcolll.indexOf(item.elementtype) != -1) {
                  LayoutTempDetailList.push(item)
                }
              })
            }

            this.positionData[0].LayoutTempDetailList = LayoutTempDetailList
            // 减去空白区域的left、top值
            this.positionData.forEach((item,index) => {
              item.LayoutTempDetailList.map((list,i)=>{
                // 后端返回数据减去边距
                if (index == 0 && showelementcolll.indexOf(list.elementtype) == -1) {
                  list.elestartpoint = (Number(list.elestartpoint.split(',')[0]) - 10 * this.proportionObj.proportionWidth) + ',' + (Number(list.elestartpoint.split(',')[1]) - 10 * this.proportionObj.proportionHeight)
                }
                // 自定义文字减去边距
                if (index != 0) {
                  list.elestartpoint = (Number(list.elestartpoint.split(',')[0]) - 10 * this.proportionObj.proportionWidth) + ',' + (Number(list.elestartpoint.split(',')[1]) - 10 * this.proportionObj.proportionHeight)
                }

                list.randomIndex = new Date().getTime() + i + Math.random() * 1000000;
              })
            });

            // 修改时没有更换图片
            if (this.step.backgroundimg == step.backgroundimg || this.step.backgroundimg == undefined) {
              await this.positionData[0].LayoutTempDetailList.forEach((item,index) => {
                item.selectNum = 4
                item.wordNum = 20
              });
              this.nextLoading = false;
              return
            } else{
              // 更改图片展示样式初始化
              let count = []
              await this.count.map((list)=>{
                if (step.showelementcolll.indexOf(list.identify) != -1) {
                  count.push(list)
                }
              })
              this.positionData[0].LayoutTempDetailList = count
            }
            //修改了新的展示元素
            //arr1是保存的数据 arr2是编辑的数据 arr3是选中的展示元素后台原有的数据，arr4是选中的展示元素没有的数据
            let [arr1, arr2, arr3, arr4] = [
              JSON.parse(
                JSON.stringify(step.TempScheme[0].LayoutTempDetailList)
              ),
              JSON.parse(JSON.stringify(this.step.showelementcolll)),
              [],
              []
            ];
            await arr1.forEach((item, i) => {
              arr2.forEach((list, j) => {
                if (item.collltype == list) {
                  arr3.push(item);
                  arr2.splice(j, 1);
                }
              });
            });
            if (arr2.length > 0) {
              await arr2.forEach(i => {
                this.count.forEach(l => {
                  if (i == l.identify) {
                    arr4.push(l);
                  }
                });
              });
            }
            this.positionData[0].LayoutTempDetailList = arr3.concat(arr4);
            this.nextLoading = false;
          }
        });
    } else {
      // 更换图片字体重置样式
      if (this.step.backgroundimg != this.step.backImg) {
        this.step.backImg = this.step.backgroundimg
        this.step.showelementcolll.forEach(i => {
          this.count.forEach(l => {
            if (i == l.identify) {
              this.positionData[0].LayoutTempDetailList.push(l);
            }
          });
        });
      } else{
        // 没有更换图片按原有样式进行渲染
        this.positionData = this.step.TempScheme;
      }
      this.nextLoading = false;
    }

    this.positionData.map((item,index)=>{
      item.LayoutTempDetailList.map((list,i)=>{
        list.randomIndex = new Date().getTime() + i + Math.random() * 1000000;
      })
    })
    // 验证重复字数姓名方案数据
    this.filterWordsNameScheme();
  },

};
</script>
