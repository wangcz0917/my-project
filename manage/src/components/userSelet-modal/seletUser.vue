<template>
  <Row :gutter="24" :class="isChoosepeople?' ivuRowBox':''">
    <Col span="4" v-show="isShouLeft">
      <!-- <Tree
        class="leftMenuTree"
        :data="deptTreeData"
        @on-select-change="getUsersByDept"
        empty-text="请先添加部门！"
      ></Tree> -->

      <iviewScroll
        height="535"
        ref="iviewScroll"
        :isShowBtn=false
        :isBtnType=true
        @getItemId="getUsersByDept"
      ></iviewScroll>


      <!-- <vue-easy-tree
        class="easyTree"
        ref="veTree"
        node-key="id"
        height="100%"
        :data="deptTreeData"
        :props="props"
        :expand-on-click-node="false"
        :indent="18">
          <span slot-scope="{ data }">
            <span :class="'leftMenuTree' + (MenuTreeId == data.id?' MenuTreeActive': '')" @click="changTree(data)">
              {{ data.title }}
            </span>
          </span>
      </vue-easy-tree> -->
    </Col>
    <Col :span="componentType === 'multiple'?isShouLeft?'13':'16':'15'">
      <Input
        v-model.trim="searchUserVal"
        style="margin: 14px 19px; width: 94%"
        :maxlength="255"
        @on-change="searchUser"
        placeholder="请输入人员名称查询"
        clearable
      />
      <div
        id="userList"
        v-show="componentType === 'multiple'"
      >
        <template v-for="(dept, i) in deptUserList">
          <Card dis-hover :bordered="false" :key="i" v-if="i == 0">
            <p slot="title" class="textTit">
              人员数量({{ selectedData.length + notDelUserData.length}}/{{
                total?total:oldUser.length
              }})
            </p>
            <span slot="extra">
              <a href="#" v-if="dept.userList.length >0 && refreshChecked">
                <Checkbox
                  v-model.trim="dept.checked"
                  :indeterminate="dept.indeterminate"
                  :disabled="dept.disabled"
                  @on-change="checkAllUser(i)"
                >
                  全选
                </Checkbox>
              </a>
            </span>
            <!-- @scroll="scrollLoadUser" -->
            <Scroll class="scrollBox" :style="scrollBoxStyle" :on-reach-bottom="changesScroll"  :height="ScrollHeight">
              <!-- <div class="scroll-bar" :style="{ 'height': scrollHeight +'px' }"></div> -->
              <div class="listBox multipleBox" :style="{ 'transform': 'translateY(' + multipleTop + ')' }">
                <Checkbox-group
                  :class="isChoosepeople?' notLabelMargin' :''"
                  v-model="dept.multiChecked"
                  @on-change="
                    (v) => {
                      change(v, i);
                  }"
                >
                  <Checkbox
                    v-for="user in showList"
                    :key="user.id" 
                    :label="user.id"
                    :disabled="user.disabled"
                    style="display: inline-flex; align-items: center"
                  >
                    <span
                      style="
                        word-wrap: break-word;
                        width: 8em;
                        margin-left: 0.5em;
                      "
                      >{{ user.nickname }}</span
                    >
                  </Checkbox>
                </Checkbox-group>
                <div
                  v-if="dept.userList.length == 0 && !isLoad"
                  style="text-align: center; color: #aaa"
                >
                  该部门无人员
                </div>
              </div>
            </Scroll>
            
            <!-- <p
              v-else
              v-show="dept.userList.length != oldUser.length"
              style="text-align: center; color: #aaa"
            >
              加载更多
            </p> -->
          </Card>
        </template>
        <Spin v-show="isLoad" fix>
          <Icon type="load-c" size="18" class="demo-spin-icon-load"></Icon>
          <div>加载中...</div>
        </Spin>
      </div>
      <div
        id="userList"
        v-show="componentType === 'radio'"
      >
          <template v-for="(dept, i) in deptUserList">
            <Card dis-hover :bordered="false" :key="i" v-if="i == 0">
              <p slot="title">人员数量 ({{ oldUser.length }})</p>
              <!-- @scroll="scrollLoadUser" -->
              <Scroll  class="scrollBox"  :on-reach-bottom="changesScroll"  :height="ScrollHeight">
                <!-- <div class="scroll-bar" :style="{ 'height': scrollHeight +'px' }  "></div> -->
                <div class="listBox" :style="{ 'transform': 'translateY(' + radioTop + ')' }">
                  <RadioGroup
                    v-model.trim="choosePerson"
                    @on-change="
                      (v) => {
                        changeRadio(v, i);
                      }
                    "
                  >
                    <Radio
                      v-for="user in showList"
                      :key="user.id"
                      :label="user.id"
                      :disabled="user.disabled"
                      style="display: inline-flex; align-items: center"
                    >
                      <span
                        style="
                          word-wrap: break-word;
                          width: 8em;
                          margin-left: 0.5em;
                          white-space: normal;
                        "
                        >{{ user.nickname }}</span
                      >
                    </Radio>
                  </RadioGroup>

                  <div
                    v-if="dept.userList.length == 0 && isLoad"
                    style="text-align: center; color: #aaa"
                  >
                    该部门无人员
                  </div>
                </div>
              </Scroll >
              <!-- <p
                v-else
                v-show="dept.userList.length != oldUser.length"
                style="text-align: center; color: #aaa"
              >
                加载更多
              </p> -->
            </Card>
          </template>
          <Spin v-show="isLoad" fix>
            <Icon type="load-c" size="18" class="demo-spin-icon-load"></Icon>
            <div>加载中...</div>
          </Spin>
      </div>
    </Col>
    <Col span="7" v-show="componentType === 'multiple'">
      <Input
        style="margin-top: 2px; width: 100%"
        :maxlength="255"
        placeholder="请输入人员名称查询"
        clearable
        v-model.trim="selectUserName"
        @on-change="changUserName"
      />
      <div class="userNameBox">
        <div v-if="isShowStyle">
          <div class="userTitle1">原有人员</div>
          <!-- 没有进行搜索 -->
          <div v-show="!selectUserName">
            <template v-for="item in notDelUserData">
              <span class="username" :key="item.pkid">
                <Tag>{{ item.nickname ? item.nickname : item.userName }}</Tag>
              </span>
            </template>
            <div v-show="notDelUserData.length == 0" class="notUser">
              <span>
                暂无原有人员
              </span>
            </div>
          </div>
          <!-- 搜索数据 -->
          <div v-show="selectUserName">
            <template v-for="item in originalServal">
              <span class="username" :key="item.id">
                <Tag>{{ item.nickname ? item.nickname : item.userName }}</Tag>
              </span>
            </template>
            <div v-show="originalServal.length == 0" class="notUser">
              <span>
                暂无原有人员
              </span>
            </div>
          </div>
        </div>
        <div class="userTitle">当前选择人员</div>
        <!-- 没有搜索人员 -->
        <div v-show="!selectUserName">
          <template v-for="item in selectedData">
            <span v-if="!item.disabled" class="username" :key="item.id">
              <Tag closable @on-close="handleClose(item.id)">{{ item.nickname ? item.nickname : item.userName }}</Tag>
            </span>
          </template>
          <div v-show="notUser" class="notUser">
            <span>
              暂无当前选择人员
            </span>
          </div>
        </div>
        <!-- 搜索人员 -->
        <div v-show="selectUserName">
          <template v-for="item in currentServal">
            <span v-if="!item.disabled" class="username" :key="item.id">
              <Tag closable @on-close="handleClose(item.id)">{{ item.nickname ? item.nickname : item.userName }}</Tag>
            </span>
          </template>
          <div v-show="currentServal.length == 0" class="notUser">
            <span>
              暂无当前选择人员
            </span>
          </div>
        </div>
        
      </div>
    </Col>
    <Col span="4" v-show="componentType === 'radio'">
      <div class="userNameBox">
        <div class="userTitle">当前选择人员</div>
        <div class="username" v-if="choosePersonRecordData && choosePersonRecordData.id && choosePersonRecordData.id == choosePerson">
          <Tag>{{ choosePersonRecordData.nickname }}</Tag>
        </div>
        <div v-show="!choosePerson" class="notUser">
          <span>
            暂无当前选择人员
          </span>
        </div>
      </div>
    </Col>
  </Row>
</template>

<script>
import VueEasyTree from "@/components/vue-easy-tree";
import iviewScroll from "@/components/iviewScroll/iviewScroll";
export default {
  name: "seletUser",
  components:{
    VueEasyTree,
    iviewScroll
  },
  data(){
    return{
      props:{                // 部门数据格式
        children: 'children',
        label: 'title'
      },
      deptTreeData: [], //选择人员组件的数据
      searchUserVal: "", //人员搜索内容
      deptUserList: [], //记录人员数据
      choosePersonRecord: 0, //当前选中的人员(单选)
      choosePersonRecordData:null, // 当前选中的人员信息(单选)
      choosePersonRecord2: [], //当前选中的人员(多选)
      choosePerson: "", //当前选中的人员
      selectedData: [],  // 全部选择的人员的数组
      goTimeout: null,   // 加载滚动的刷新率
      inputTimer: null,  // 搜索框防抖
      data: [], //记录组件人员
      pageListNum: 201, // 第一次加载时当前部门下的数据，用于全选时数据过多卡顿问题
      pageNum: 0, // 人员选择当前第几次加载
      oldUser: [], // 当前部门下的源数据
      notUser:false,     // 暂无已选人员
      scrollHeight:0,    // 滚动的高度
      radioTop:0,         // 单选可视区域的偏移量
      multipleTop:0,     // 多选可视区域的偏移量 
      itemHeight: 54,   // 每一行的高度
      showNum: 170,      // 可视区域内显示几条数据
      multipleStart: 0, // 多选滚动过程显示的开始索引
      multipleEnd: 170,  // 多选选滚动过程显示的结束索引
      radioStart: 0, // 单选滚动过程显示的开始索引
      radioEnd: 170,  // 单选滚动过程显示的结束索引
      lineNum:4,      // 一行显示几条数据
      MenuTreeId:null,     // 选择部门的id
      treeId:0,         // 选择的部门id用于判断是否于返回的部门一致，防止数据请求过慢，覆盖前一个请求
      userNames:[],     // 可删除的名称
      selectUserName:"",// 选择人员搜索条件
      originalServal:[],// 右侧搜索原有人员数据
      currentServal:[], // 右侧搜索当前人员
      refreshChecked:true,  // 控制全选的显示隐藏
      isLoad:true,      // 加载中

      isScroll:true,
      total:0,
      isInitLoad:true,
    }
  },
  computed: {
    scrollBoxStyle(){
      if (this.isChoosepeople) {
        return {height: `calc(100vh - 436px)`};
      }
    },
    // 可视区域显示的数组，用计算属性计算
    showList(){
      if (this.componentType === 'multiple') {
        // .slice(this.multipleStart, this.multipleEnd);
        return this.oldUser
      } else{
        // .slice(this.radioStart, this.radioEnd);
        return this.oldUser
      }
    }
  },
  props: {
    // 弹框开关
    peopleModal: {
      type: Boolean,
      default: false,
    },
    // 单选/多选
    componentType: {
      type: String,
      default: "radio",
    },
    // 高度
    ScrollHeight: {
      type: Number,
      default: 530,
    },
    // 外部传入的人员数组
    modelUserData: {
      type: Array,
      default: () => [],
    },
    // 多选已选择不可删除的人员
    notDelUserData: {
      type: Array,
      default: () => [],
    },
    // 多选已选择可右侧删除人员集合
    selectDelUser: {
      type: Array,
      default: () => [], 
    },
    // 单选已选择的人员
    selectRadioUser: {
      type: Object,
      default: ()=> {},
    },
    // 是否显示不可删除的原有人员样式
    isShowStyle: {
      type: Boolean,
      default: false
    },
    // 是否在弹框外显示可删除人员
    isdelUser: {
      type: Boolean,
      default: false
    },
    // 是否创会时参会人员页面
    isChoosepeople: {
      type: Boolean,
      default: false,
    },
    // 是否显示左侧部门
    isShouLeft: {
      type: Boolean,
      default: true,
    },
    // 是否使用人员密级禁用选择
    isLevelDisabled:{
      type: Boolean,
      default: false,
    },
    // 弹框id，用于重复调用组件时，数据初始化
    modalId: {
      type: String,
      default: "choosePeopleModal"
    },
  },
  methods: {
    // 右侧搜索人员
    changUserName(){
      if (!this.selectUserName) {
        return
      }
      this.originalServal = [];
      this.notDelUserData.map((item)=>{
        let userName = item.nickname ? item.nickname : item.userName;
        if (userName.indexOf(this.selectUserName) != -1) {
          this.originalServal.push(item);
        }
      })
      this.currentServal = [];
      this.selectedData.map((item)=>{
        if (item.nickname.indexOf(this.selectUserName) != -1) {
          this.currentServal.push(item);
        }
      })
    },
    // 点击部门
    changTree(val){
      this.MenuTreeId = val.id;
      this.treeId = val.id;
      this.getUsersByDept({ id: this.MenuTreeId }, this.searchUserVal);
      this.oldUser = [];
    },
    // 判断是否有禁选已选人员
    setNotUser() {
      if (this.selectedData.length == 0) {
        this.notUser = true;
      } else{
        this.notUser = false;
      }
    },

    // 多选删除人员
    handleClose(id,callBack,ids){
      if (ids && ids.length>0) {
        this.oldUser.map((item)=>{
          if (ids.indexOf(item.id) != -1) {
            item.disabled = false;
          }
        })
        try {
          let userLIst =  JSON.parse(JSON.stringify(this.deptUserList));
          let multiCheckedLength = userLIst[0].multiChecked.length;
          while(multiCheckedLength--) {
            if (ids.indexOf(userLIst[0].multiChecked[multiCheckedLength]) != -1) {
              userLIst[0].multiChecked.splice(multiCheckedLength,1);
            }
          }
  
          
          let selectedDataLength =  this.selectedData.length;
  
          while(selectedDataLength--) {
            if (ids.indexOf(this.selectedData[multiCheckedLength]).id != -1) {
              this.selectedData.splice(multiCheckedLength,1);
            }
          }
  
          this.deptUserList = userLIst;
        } catch (error) {
          
        }
        

      } else{

        if (callBack) {
          callBack()
        }
        
        this.selectedData.map((item,index)=>{
          if (item.id == id) {
            this.selectedData.splice(index,1)
          }
        })
        if (this.deptUserList[0]) {
          this.deptUserList[0].multiChecked.map((item,index)=>{
            if (item == id) {
              this.deptUserList[0].multiChecked.splice(index,1);
            }
          })
        }
      }
      this.setNotUser();
      // 刷新选中人员
      this.refreshSelectUsers(true);
      // 右侧搜索人员
      this.changUserName();
    },

    changesScroll(dir){

      return new Promise(resolve => {
          setTimeout(() => {

            if(dir>0){
              this.isScroll=false

              var  params=[{ id : this.MenuTreeId,type:false  }]
              this.$emit("addPageCon", params, this.searchUserVal);
            }else{
              if(this.total<=this.deptUserList[0].userList.length+1){
                this.$Message.info('已经到底了!');
              }else{
                this.isScroll=false
  
                var  params=[{ id : this.MenuTreeId,type:true }]
                this.$emit("addPageCon", params, this.searchUserVal);
              }
           
            }

            resolve();
          }, 200);
      });
    },

    // 滚动更新
    scrollLoadUser(e,top) {

      return
      console.log(5555)

      // console.log(e.srcElement.scrollTop,this.scrollHeight - $(".scrollBox").height())

      if(e.srcElement.scrollTop == this.scrollHeight - $(".scrollBox").height() && this.isScroll){
        this.isScroll=false
        console.log("滚动到底部加载")
        var  params=[{ id : this.MenuTreeId }]
        this.$emit("addPageCon", params, this.searchUserVal);
      }


      if (this.goTimeout != null) {
        clearTimeout(this.goTimeout)
      }
      //获取滚动高度
      this.goTimeout = setTimeout(() => {
        let scrollTop = 0;
        let hideNum = 44;
        if (this.isChoosepeople && this.lineNum >= 5) {
          // 一行展示数据过多，向上索引减去80
          hideNum = 80
        }
        if (this.componentType === 'multiple') {
          if (e) {
            scrollTop = e.srcElement.scrollTop;
          } else{
            scrollTop = top;
          }
          //开始的数组索   引向上滚动时防止出现大量空白开始索引减去50
          this.multipleStart = Math.floor((scrollTop / this.itemHeight)) * this.lineNum - hideNum;
          //结束索引
          if (this.multipleStart < 0) {
            this.multipleStart = 0
          }
          this.multipleEnd = this.multipleStart + this.showNum;
          // 滚动的偏移量
          this.multipleTop = Math.floor(this.multipleStart / this.lineNum) * this.itemHeight;
          this.multipleTop = this.multipleTop + 'px';
        } else{
          if (e) {
            scrollTop = e.srcElement.scrollTop;
          } else{
            scrollTop = top;
          }
          //开始的数组索引
          this.radioStart = Math.floor((scrollTop / this.itemHeight)) * this.lineNum - hideNum;
          if (this.radioStart < 0) {
            this.radioStart = 0
          }
          //结束索引
          this.radioEnd = this.radioStart + this.showNum;
          this.radioTop = Math.floor(this.radioStart / this.lineNum) * this.itemHeight;
          this.radioTop = this.radioTop + 'px';
        }

      },20);
    },
    // 人员搜索
    searchUser() {
      if (this.inputTimer) {
        clearTimeout(this.inputTimer);
      }
      if (this.searchUserVal) {
        this.treeId = null;
      } else{
        this.treeId = this.MenuTreeId;
      }
      this.inputTimer = setTimeout(() => {
        this.inputTimer = null;
        this.getUsersByDept({ id : this.MenuTreeId }, this.searchUserVal);
      },250);
    },
    // 传给父组件请求部门下的人员数据
    getUsersByDept(data,searchUserVal,isInit) {
      this.MenuTreeId = data.id;
      this.treeId = data.id;
      var params=[]
      params.push(data)
      if (isInit) {
        this.searchUserVal = "";
        this.selectUserName = "";
        $("#"+this.modalId).find(".departmentTitle").eq(0).click();
        $("#"+this.modalId).find(".titleHover").eq(0).click();
      } else{
        this.$emit("getUserData", params, this.searchUserVal);
      }
      this.isLoad = true;
      this.oldUser = [];
    },
    checkUserIsExist(id) {
      let isExist = false;
      this.selectedData.forEach((item) => {
        if (item.id == id) {
          isExist = true;
        }
      });
      return isExist;
    },
    // 去重选中的人员
    setSelectedData(){
      let result = [];
      let obj = {};
      for (var i = 0; i < this.selectedData.length; i++) {
        if (!obj[this.selectedData[i].id]) {
          result.push(this.selectedData[i]);
          obj[this.selectedData[i].id] = true;
        }
      }
      this.selectedData = result
    }, 

    //全选、反选
    checkAllUser(i) {
      let currDept = this.deptUserList[i];
      if (currDept.checked) {
        for (let index = 0; index < currDept.userList.length; index++) {
          if ((this.notDelUserData.length + this.selectedData.length) >= 200) {
            this.$Message.warning('最高选择不可超过200人');
            break;
          }
          if (!currDept.userList[index].disabled) {
            this.selectedData.push(currDept.userList[index]);
          }
          this.setSelectedData()
        }
        currDept.indeterminate = false;
      } else {
        let delIds = []
        this.oldUser.forEach((item) => {
          if (!item.disabled) {
            delIds.push(item.id)
          }
        });
        
        let dataLength = this.selectedData.length;
        while(dataLength--) {
          if (delIds.indexOf(this.selectedData[dataLength].id) != -1) {
            this.selectedData.splice(dataLength,1);
          }
        }

        let multiLength = this.deptUserList[0].multiChecked.length;
        while(multiLength--) {
          if (delIds.indexOf(this.deptUserList[0].multiChecked[multiLength]) != -1) {
            this.deptUserList[0].multiChecked.splice(multiLength,1);
          }
        }
      }
      this.setSelectedData();
      // 全选时刷新其他部门的人员
      this.refreshSelectUsers();
      this.setNotUser();
      // 右侧搜索人员
      this.changUserName();
    },
    // 选中发起人
    changeRadio(data,i){
      var that=this
      that.choosePersonRecordData=null
      this.showList.forEach((item) => {
        if(item.id==data){
          that.choosePersonRecordData=item
        }
      });
    },
    // 选中单个复选框
    change(data, i) {
      let delIds = []
      this.showList.forEach((item) => {
        delIds.push(item.id);
      });
      // 删除已选择人员 
      let dataLength = this.selectedData.length;
      while(dataLength--) {
        if (delIds.indexOf(this.selectedData[dataLength].id) != -1) {
          this.selectedData.splice(dataLength,1);
        }
      }
      try {
        data.map((item,index)=>{
          if ((this.notDelUserData.length + this.selectedData.length) >= 200) {
            this.$Message.warning('最高选择不可超过200人');
            setTimeout(()=>{
              this.deptUserList[0].multiChecked.splice(this.deptUserList[0].multiChecked.length-1,1);
              this.refreshSelectUsers(true);
            });
            throw ""
          }
          this.showList.map((item1) => {
            if (item1.id === item) {
              if (!item1.disabled) {
                this.selectedData.push(item1);
              }
            }
          }); 
          
        })
      } catch (e) {
        
      }
      this.selectedData.sort((a, b) => {
        return a.id-b.id // 升序
      })

      

      // 右侧搜索人员
      this.changUserName();
      this.refreshSelectUsers(true);
      this.setNotUser();
    },
    // 刷新选择人员
    refreshSelectUsers(isDelUset) {
      $.each(this.deptUserList, (i, deptEn) => {
        deptEn.indeterminate = false;
        deptEn.checked = false;
        deptEn.disabled = false;
        // 右侧删除人员时不用添加选中状态
        if (!isDelUset) {
          if (this.selectedData.length > 0) {
            $.each(this.oldUser, (j, userEn) => {
              if (this.checkUserIsExist(userEn.id)) {
                deptEn.multiChecked.push(userEn.id);
              }
            });
          }
        }
        deptEn.multiChecked = new Set(deptEn.multiChecked);
        deptEn.multiChecked = [...deptEn.multiChecked];
        
        if (deptEn.multiChecked.length == this.oldUser.length) {
          deptEn.indeterminate = false;
          deptEn.checked = true;
        } else if(deptEn.multiChecked.length > 0){
          deptEn.indeterminate = true;
          deptEn.checked = false;
        } else{
          deptEn.checked = false;
        }
        // 在加载后显示全选,解决点击其他部门全选展示异常问题
        this.$nextTick(()=>{
          this.refreshChecked = true;
        })
        
        let disabledList = this.oldUser.filter(
          (item) => item.disabled
        );
        if (disabledList.length == this.oldUser.length) {
          deptEn.disabled = true;
        }
        this.$forceUpdate();
      });

    },
    // 返回父组件所要的数据
    emitData(callBack) {
      if (this.componentType === "radio") {
        // 给父组件传递单选数据
        if (callBack) {
          callBack(this.choosePersonRecordData)
        }
      } else if (this.componentType === "multiple") {
        // 给父组件传递多选数据
        if (callBack) {
          callBack(this.selectedData)
          this.selectedData = [];
        }
      }
    },
    // 关闭弹框时人员变为初始人员
    radioClose(){
      if (this.selectRadioUser) {
        this.choosePerson = this.selectRadioUser.id;
        this.choosePersonRecordData = this.selectRadioUser;
      } 
      if(this.selectedData.length > 0 || this.selectDelUser.length > 0){
        this.selectedData = this.selectDelUser;
        this.setSelectedData();
      }
    },
    
    // 设置选中的人员
    selectUserFun(val){
      this.total=val[0].total
      $.each(val, (i, deptEn) => {
        this.refreshChecked = false
        deptEn.multiChecked = []
        deptEn.indeterminate = false;
        deptEn.checked = false;
        deptEn.disabled = false;
        
        // 父组件传入可删除人员
        if (this.selectDelUser.length != 0) {
          this.selectDelUser.map((item)=>{
            this.selectedData.push(item)
          })
        }
        // 选中的可删除人员
        if (this.selectedData.length != 0) {
          let checkedIds = []
          this.selectedData.map((item)=>{
            checkedIds.push(item.id)
          })
  
          deptEn.userList.map((item)=>{
            if (checkedIds.indexOf(item.id) != -1) {
              deptEn.multiChecked.push(item.id);
            }
          })
        }
        // 不可删除的原有人员
        if (this.notDelUserData.length != 0) {
          let disabledIds = [];
          this.notDelUserData.forEach((item)=>{
            let pkid = item.pkid? item.pkid: item.userID;
            // 判断中控是否有此人员
            if (dmControl && dmControl.getPersonData(pkid)) {
              disabledIds.push(pkid);
            }
          })
          
          $.each(deptEn.userList, (j, userEn) => {
            if (disabledIds.indexOf(userEn.id) != -1) {
              deptEn.multiChecked.push(userEn.id);
              userEn.disabled = true;
            }
          });
        }
        this.$nextTick(()=>{
          deptEn.multiChecked = new Set(deptEn.multiChecked);
          deptEn.multiChecked = [...deptEn.multiChecked];
          this.setNotUser();
        })
        this.setSelectedData();
      });
      this.deptUserList = val;
      this.isInitLoad = false;
      let meetingEncryptLevel = localStorage.getItem("encryptLevel");
      // console.log(val)
      var encryptLevelList=JSON.parse(JSON.stringify(this.$store.state.app.encryptLevelList))

      var allowUserValueList=[]
      encryptLevelList.map((items,indexs)=>{
        if(items.optionValue==meetingEncryptLevel){
          allowUserValueList=items.allowUserValue.split(",")
        }
      })

      val[0].userList.map((item)=>{
        // 开启密级时把人员密级加到人员名称后面
        let encryptLevelStr = item.encryptLevelText+")";
        if (this.$misc.getSecrecySystem() && item.nickname.slice(-2) != encryptLevelStr.slice(-2)) {
          item.nickname = item.nickname + "(" + item.encryptLevelText + ")";
        }
        // 会议密级小于人员密级时禁用人员  会议密级禁用人员只在创会和中控页面使用
        if (this.$route.path === '/wizardtemplate' || this.$route.path === '/wzhmeeting/control-page' || this.isLevelDisabled) {
          // item.encryptLevel < meetingEncryptLevel
          if (this.componentType == "multiple" &&  this.$misc.getSecrecySystem() && allowUserValueList.indexOf(item.encryptLevel+'')==-1) {
            item.disabled = true;
          }
        }
      })

      // 部门下人员总数据
      this.oldUser = val[0].userList;

      // 加延时器可以取到dom宽度
      setTimeout(() => {
        if (this.isChoosepeople) {
          // 一行显示多少条数据
          let centerW = $(".multipleBox").width() / 160;
          // 创会参会人员页面一行展示过多 为防止滚动时出现大量空白数据增加渲染的条数
          this.multipleEnd = 200;
          this.showNum = 200;
          this.lineNum = Math.floor(centerW);
        }
        // 计算滚动区域的高
        this.scrollHeight = Math.ceil(this.oldUser.length / Math.floor(this.lineNum)) * this.itemHeight;

        // this.scrollLoadUser(null,0)
        
        $(".scrollBox").scrollTop(0);
      });


      // 全选暂时为200人，为了全选时给出提示数据要为201 .slice(0,this.pageListNum);
      this.deptUserList[0].userList = this.oldUser;
      // this.pageNum = 0;
      this.refreshSelectUsers();
      // 右侧搜索人员
      this.changUserName();

      this.isLoad = false;
    }
  },
  
  watch: {
    // 已选可删除人员
    selectDelUser:function(val){
      if (!this.modelUserData[0]) {
        return
      }
      let checkedIds = []
      val.map((item)=>{
        checkedIds.push(item.id)
      })
      this.modelUserData[0].multiChecked = [];
      this.selectedData = [];
      this.oldUser.map((item)=>{
        if (checkedIds.indexOf(item.id) != -1) {
          this.modelUserData[0].multiChecked.push(item.id);
          this.selectedData.push(item);
        }
      })

      this.setSelectedData();
      this.setNotUser();
      this.refreshSelectUsers();
    },
    // 已选禁用不可删除人员
    notDelUserData:function(val){
      if (!this.modelUserData[0]) {
        return
      }
      let checkedIds = []
      val.map((item)=>{
        checkedIds.push(item.pkid)
      })

      this.modelUserData[0].multiChecked = [];
      this.oldUser.map((item)=>{
        if (checkedIds.indexOf(item.id) != -1) {
          this.modelUserData[0].multiChecked.push(item.id);
          item.disabled = true;
        }
      })
      
      this.setSelectedData();
      this.setNotUser();
      this.refreshSelectUsers(true);
    },
    peopleModal:function(val){
      if (val) {
        this.scrollLoadUser(null,0)
        $(".scrollBox").scrollTop(0);
        this.setNotUser();
      } else{
        // this.selectedData = [];
        // this.selectUserFun(this.deptUserList);
      }
    },
    // 单选人员
    selectRadioUser: function (val){
      this.choosePerson = this.selectRadioUser.id;
      this.choosePersonRecordData = this.selectRadioUser;
    },
    // 部门下的人员数据
    modelUserData: function (val){
      if(!val[0]){
        return
      }
      this.isScroll=true;
      // if(this.treeId == val[0].deptID || (this.MenuTreeId == -1 && val[0].deptName=='其他人员') || (val[0].deptID== -1 && val[0].deptName=='搜索结果')){
      //   }
      this.selectUserFun(val)

    },
  },
  mounted() {
    // 监听浏览器发生变化
    if (this.isChoosepeople) {
      window.onresize = () => {
        // 一行显示多少条数据
        let centerW = $(".multipleBox").width() / 160;
        // 创会参会人员页面一行展示过多 为防止滚动时出现大量空白数据增加渲染的条数
        this.multipleEnd = 200;
        this.showNum = 200;
        this.lineNum = Math.floor(centerW);
        // 计算滚动区域的高
        this.scrollHeight = Math.ceil(this.oldUser.length / Math.floor(this.lineNum)) * this.itemHeight;
        
        this.scrollLoadUser(null,$(".scrollBox").scrollTop())
      }
    }
    if (this.isChoosepeople) {
      this.getUsersByDept({ id: null }, "");
    }
    if (this.selectRadioUser) {
      this.choosePerson = this.selectRadioUser.id;
      this.choosePersonRecordData = this.selectRadioUser;
    }

  },
}
</script>

<style lang="less" scoped>

  .ivu-row {
    border: 1px solid #dddee1;
    margin: 0 !important;
    height: 600px;
    overflow: hidden;

    & > div:nth-child(1), & > div:nth-child(3), & > div:nth-child(4) {
      height: 100%;
      // overflow-y: auto;
      border-right: 1px solid #dddee1;
      padding: 12px;
      // padding-right: 0 !important;

      &::-webkit-scrollbar-track {
        background: #eee;
        border-radius: 5px;
      }

      &::-webkit-scrollbar {
        width: 10px;
        height: 10px;
        border-radius: 5px;
      }

      &::-webkit-scrollbar-thumb {
        background: #ccc;
        border-radius: 5px;
      }
    }

    & > div:nth-child(3), & > div:nth-child(4) {
      border-left: 1px solid #dddee1;
      border-right: none;
    }

    & > div:nth-child(3){
      padding-left: 19px !important;
      padding-right: 19px !important;
    }

    & > div:nth-child(2) {
      padding: 0 !important;
      height: 90%;

      #userList {
        height: 100%;
        // overflow-y: auto;
        position: relative;

        &::-webkit-scrollbar-track {
          background: #eee;
          border-radius: 5px;
        }

        &::-webkit-scrollbar {
          width: 10px;
          height: 10px;
          border-radius: 5px;
        }

        &::-webkit-scrollbar-thumb {
          background: #ccc;
          border-radius: 5px;
        }

        .listBox{
          // position: absolute;
          width: 100%;
          top: 0;
        }
        .notBorder{
          /deep/.ivu-card-head{
            display: none;
          }
        }
        /deep/.ivu-card-body{
          padding: 0;
        }
      }
      .scrollBox{
        height: 486px;
        // overflow-y: auto;
        position: relative;
        margin-left: 16px;
      }

      .ivu-card-head {
        border-top: 1px solid #e9eaec;
        background: #f3f3f3;
        border-bottom: none;
      }

      .ivu-card-body {
        .ivu-radio-wrapper {
          white-space: normal;
        }
        label {
          width: 8.5em;
          margin: 1em 3.4em 1em 0;

          &:nth-child(4n) {
            margin: 1.5em 0;
          }
        }
      }
    }
    // 选择人员组件
    .ivu-tree {
      width: 100%;
      display: inline-block;

      &.leftMenuTree {
        & > .ivu-tree-children {
          color: #495060 !important;
        }
      }

      ul {
        font-size: 14px;

        li {
          margin: 0;

          & > span:nth-child(2) {
            border-bottom: 1px #eee solid;
          }
        }
      }

      .ivu-tree-title:hover {
        color: #2d8cf0;
        background-color: #f2f2f2 !important;
      }

      .ivu-tree-title-selected {
        color: #2d8cf0;
        background-color: transparent !important;
      }

      .ivu-tree-title {
        line-height: 40px;
        vertical-align: middle;
        width: 90%;
      }
    }
    .easyTree{
      height: 100%;
      .leftMenuTree{
        // color: #2d8cf0;
        display: inline-block;
        height: 41px;
        line-height: 41px;
        font-size: 14px;
        margin-left: 12px;
        cursor: pointer;
        white-space: nowrap;
      }
      .MenuTreeActive{
        color: #2d8cf0;
      }
      /deep/.hover .leftMenuTree:hover{
        color: #2d8cf0;
      }
      /deep/.el-tree-node__expand-icon{
        font-size: 14px;
        cursor: pointer;
      }
      /deep/.el-tree-node__content{
        display: flex;
        align-items: center;
      }
      /deep/.vue-recycle-scroller__item-view {
        width: auto;
      }
      /deep/.vue-recycle-scroller__item-wrapper{
        overflow: visible;
      }
      /deep/.resize-observer{
        display: none;
      }
    }
  }

  .ivuRowBox{
    height: calc(100% - 50px);
  }

  .userNameBox{
    margin-top: 10px;
    overflow-y: auto;
    height: calc(100% - 42px);
    .notUser{
      text-align: center;
      color: #ccc;
      padding: 10px 0;
      display: inline-block;
    }

    .userTitle{
      padding: 16px 0;
      padding-bottom: 8px;
      font-weight: 700;
      // text-align: center;
      
    }
    .userTitle1{
      padding: 8px 0;
      padding-top: 0;
      font-weight: 700;
    }

    .username{
      /deep/.ivu-tag{
        margin: 4px 4px 2px 0;
      }
    }
  }
 /* 标题超出覆盖checkbox*/
  .textTit{
    width: 88%;
    overflow: hidden;
    white-space: nowrap;
    text-overflow: ellipsis;
  }
  .notLabelMargin{
    label {
      width: 8.5em;
      margin: 1.5em 3.4em 1.5em 1.5em !important;

      // &:nth-child(4n) {
      //   margin: 1.5em 0;
      // }
    }
  }
  
  .ivu-spin-text i{
    font-size: 30px !important;
  }
  .ivu-spin-text div{
    font-size: 18px !important;
  }
  /deep/.ivu-spin-fix{
    .ivu-spin-main{
      top: 30%;
    }
  }
</style>