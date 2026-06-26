
<template>
    
  <div class="iviewScrollPage" v-if="isShow">
    <div class="iviewScrollPageTop" v-if="!isRank">
      <div v-for="(item, index) in tree1data" :key="item.id" @click.stop="changesScroll(item)" :data-id="item.id" :class="index==tree1data.length-1?'noType':''">{{ index==0? item.title :'&nbsp;'+ ' / ' +item.title }}</div>
    </div>

    <Scroll :on-reach-bottom="handleReachEdge" :height="height" v-for="(item, index) in tree1data" :key="index" v-show="index==showPageIndex" class="iviewScrollPageScroll">
      <div class="iviewScrollPageNull" v-if="item.data.length==0">暂无数据</div>
      <div v-else :class="isRank?'rankStyle':''">
        <Card class="scrollCard" :bordered="false" dis-hover  v-for="(items, indexs) in item.data" :key="indexs" >
          <div :class="isBtnType?'scrollCardBody':'scrollCardBody isBorder' " >
            <div class="scrollCardBodyL">
              <div @click.stop="getData(items)" class="iconCon" v-if="!isBtnType">
                <Icon type="ios-folder-outline"></Icon>
              </div>
              <div v-if="isArea">
                <Radio-group class="radioStyle" v-model="radioId" @on-change="changeRadio($event,items)">
                  <Radio :label="items.id" :disabled="items.dptType == 1">
                    <div>{{ items.title+(items.total?' ('+items.total+')':'') }}</div>
                  </Radio>
                </Radio-group>
              </div>
              <div v-else>
                <Checkbox-group class="checkboxStyle" v-model="departmentIds" @on-change="changeCheck($event,true,items)">
                  <Checkbox :label="items.id" :disabled="(items.status? true : false) && departmentStatusEnums && items.status != departmentStatusEnums.normal.value">
                    <div>
                      {{ items.title }}

                      <span 
                        v-if="$misc.getSecrecySystem() && departmentStatusEnums && items.status != departmentStatusEnums.unauthorized.value" 
                        :style="'color:' + setStatusFun(items).color"
                        >({{ setStatusFun(items).text }})
                      </span>

                      <Tooltip 
                        v-if="$misc.getSecrecySystem() && departmentStatusEnums && items.status == departmentStatusEnums.unauthorized.value" 
                        transfer 
                        placement="top" 
                        :content="items.authorizedRemark">
                        <span :style="'color:' + setStatusFun(items).color">({{ setStatusFun(items).text }})</span>
                      </Tooltip>
                    </div>
                  </Checkbox>
                </Checkbox-group>
                
              </div>
  
              <div 
                @click.stop="getData(items)" 
                :class="'subordinateText ' + (items.childTotal>0 || (items.children && items.children.length >0)?'':'hideIcon')
                + (!departmentStatusEnums || !$misc.getSecrecySystem()? '' : items.status == departmentStatusEnums.normal.value ? '': ' disableStyle')">
                <span>下级</span>
              </div>
            </div>
          </div>
        </Card>
      </div>
    </Scroll>
    <div class="iviewScrollPageNull" v-if="tree1data.length==0">暂无数据</div>
  </div>
   
</template>
<script>
  export default {
    name: "departmentMode",
    data() {
      return {
        tree1data: [
          {
            "depId":0,
            'title':'公司',
            'data':[],
            'index':0,
            'total':0
          }
        ],
        showPageIndex:0,
        title:'',
        pageNo:1,
        pageSize:40,
        depId:0,
        styleId:'',
        // total:0,
        isShow:false,
        departmentIds:[],
        prevDepartmentIds:[],
        treeTitleList:[],
        isInit:true,
        isChangeCheck: false,      // 是否进行了选择
        radioId:0,
        areaTitle:"",
        areaNameS:"",
        departmentStatusEnums:{},
      }
    },
    props: {
      list: {
        type: Array,
        default: () => [],
      },
      height: {
        type: [String, Number],
        default: 0
      },
      isShowBtn:{
        type: Boolean,
        default: false
      },
      isBtnType:{
        type: Boolean,
        default: false
      },
      isInterfaceUrl:{
        type: String,
        default: ""
      },
      isSignSelect:{
        type: Boolean,
        default: false
      },
      isShowAll:{
        type: Boolean,
        default: false
      },
      isRank:{
        type: Boolean,
        default: false
      },
      isArea:{
        type: Boolean,
        default: false
      },
      areaIds:{
        type: Array,
        default: ()=> []
      },
      areaId:{
        type: String,
        default: ""
      },
    },

    mounted(){
      if (!this.isArea) {
        this.departmentStatusEnums = JSON.parse(sessionStorage.getItem('emums')).departmentStatusEnums;
      } else{
        this.departmentStatusEnums = null;
      }
      this.tree1data = []
      this.initData()
      // 签名人员选择页面
      if(this.isSignSelect){
        this.isShow = true
      }
    },
    methods: {
      setStatusFun(item) {
        if (!this.departmentStatusEnums.authorizing) {
          return ""
        }
        let statusObj = {
          color:"#19be6b",
          text:"正常",
        }
        switch (item.status) {
          case this.departmentStatusEnums.authorizing.value:
            statusObj.color = "#f90";
            statusObj.text = this.departmentStatusEnums.authorizing.name;
            break;

          case this.departmentStatusEnums.unauthorized.value:
            statusObj.color = "#ed3f14";
            statusObj.text = this.departmentStatusEnums.unauthorized.name;
            break;
      
          default:
            break;
        }

      return statusObj
    },
      changeRadio(val,data){
        let str = "";
        let areaIdStr = "";
        this.tree1data.map((item,index)=>{
          if (index != 0) {
            str += item.title + "/"
            areaIdStr += item.depId + "/"
          }
        })
        this.areaTitle = str + data.title;
        this.areaIdStr = areaIdStr + val;
      },
      changeCheck(val,isInitType,data){
        if (isInitType) {
          this.isChangeCheck = true;
        }

        var isCheck=false

        if(val.indexOf(data.id)>-1){
          isCheck=true
        }

        if(isCheck){
          this.treeTitleList.push(data)
        }else{
          this.treeTitleList.map((item,index)=>{
            if(item.id==data.id){
              this.treeTitleList.splice(index,1)
            }
          })
        }
      },
      uploadData(dpts,type){

        var that=this
        setTimeout(function(){
          that.tree1data = []
          that.isShow = true
          that.initData(dpts,type)
        },200)
          
      },

        changesScroll(item){
          if(item.depId==this.depId){

          }else{

            var tree1data=this.tree1data[item.index].data
            var tree1data1=this.tree1data[item.index+1].data
            var id=this.tree1data[item.index+1].depId
            tree1data=tree1data.map(function(items){
              if(id==items.id){
                items.total=tree1data1.length
              }
              return  items
            })

            this.depId=item.depId
            this.showPageIndex=item.index;
            this.tree1data.splice(item.index+1,this.tree1data.length-1-item.index)

            if (this.isArea) {
              this.initData(true);
            }
          }
        },

        getData(item){
          if (this.departmentStatusEnums && item.status != this.departmentStatusEnums.normal.value && this.$misc.getSecrecySystem()) {
            return;
          }
          this.depId=item.id;
          this.title=item.title
          this.pageNo=1;
          this.showPageIndex++;
          
          if (!this.tree1data[this.showPageIndex] && this.isRank) {
            this.tree1data.push({
              "depId":this.depId,
              'title':this.title,
              "index":this.showPageIndex
            })
            this.tree1data[this.showPageIndex].data = item.children;
          } else{
            this.initData(this.isArea==true);
          }
        },
        handleReachEdge (dir) {
          var that=this
          return new Promise(resolve => {
            setTimeout(() => {
              if (dir > 0) {
                      
              } else {
                if(that.tree1data[that.showPageIndex].data.length>=that.tree1data[that.showPageIndex].total){
                  that.$Message.success('已经到底了！')
                }else{
                  that.pageNo++;
                  that.initData()
                }
              }
              resolve();
            }, 100);
          });
        },

        initData(isDelIds) {
          if (this.isRank) {
            this.$app
              .post("/position/getUserRankList", { })
              .then(res => {
                if (res.data.code == 0) {
                  
                  var data = res.data.data?res.data.data:[];
  
                  if(this.tree1data[this.showPageIndex]){
  
                  }else{
                      this.tree1data.push({
                        "depId":this.depId,
                        'title':this.depId?this.title:'职位',"data":[],
                        "index":this.showPageIndex
                      })
                  }
  
                  data.forEach((item)=>{
                    this.tree1data[this.showPageIndex].data.push(item)
                  })
                  
                  this.tree1data[this.showPageIndex].total=res.data.data.total;
                }
              })
          } else if (this.isArea){
            
            if (this.areaIds.length == 1 && this.areaIds[0] == "00000000000000000000000000000000") {
              isDelIds = true;
            }
            if (this.areaIds.length == 0) {
              isDelIds = true;
            }
            this.depId == 0? this.depId = "00000000000000000000000000000000" : this.depId;
            this.$app.post('/admin/area/list',{
              areaParentId: isDelIds? this.depId: this.areaIds.length>0? undefined: this.depId,
              ids: isDelIds? undefined : this.areaIds,
            })
            .then(res => {
              if (res.data.code == 0 && res.data.data != "") {
                
                res.data.data.sort((a,b)=>{
                  return a.sort - b.sort
                })
                var data = res.data.data.data?res.data.data.data:[];
                
                if(this.tree1data[this.showPageIndex]){

                }else{
                  this.tree1data.push({
                    "depId":this.depId,
                    'title':this.depId != "00000000000000000000000000000000"?this.title:'楼层',
                    "data":[],
                    "index":this.showPageIndex
                  })
                }
                this.tree1data[this.showPageIndex].data = [];
                res.data.data.forEach((item,index)=>{
                  if (!isDelIds) {
                    this.showPageIndex++;
                    if (!this.tree1data[this.showPageIndex]) {
                      this.tree1data.push({
                        "depId":item.pkid,
                        'title':item.areaName,
                        "data":[],
                        "index":this.showPageIndex
                      })
                      this.areaNameS += item.areaName + "/";
                    }
                    if (index == res.data.data.length-1) {
                      this.depId = item.pkid;
                      this.initData(true);
                    }
                    return
                  }
                  if (item.pkid == this.areaId) {
                    this.radioId = this.areaId;
                    this.areaTitle = this.areaNameS + item.areaName;
                    this.$emit("changeAreaTitle",this.areaTitle);
                  }
                  if (item.childTotal) {
                    item.children=[];
                  }
                  this.tree1data[this.showPageIndex].data.push({
                    childTotal: item.childTotal,
                    id: item.pkid,
                    depId: item.depId,
                    areaParentId: item.areaParentId,
                    sort: item.sort,
                    text: item.areaName,
                    title: item.areaName,
                  })
                })

              } else {
                this.tree1data = []
              }
            })
          } else{
            this.$app
              .post("/dept/getDepartmentList", {
                depId:this.depId,
                pageSize: this.pageSize,
                pageNo: parseInt(this.pageNo)
              })
              .then(res => {
                if (res.data.code == 0 && res.data.data != "") {
  
                  var data = res.data.data.data?res.data.data.data:[];
  
                  if(this.tree1data[this.showPageIndex]){
  
                  }else{
                      this.tree1data.push({
                          "depId":this.depId,
                          'title':this.depId?this.title:'公司',"data":[],
                          "index":this.showPageIndex
                      })
                  }
  
      
                  data.forEach((item)=>{
                    item.children=[];
      
                    this.tree1data[this.showPageIndex].data.push(item)
  
                  })
  
                  // if(this.isBtnType && this.tree1data[this.showPageIndex].data[0].id!=0){
                  //     this.tree1data[this.showPageIndex].data.unshift(
                  //         { title: "全部人员", selected: true, id: 0 },
                  //         { title: "其他人员", selected: false, id: -1 }
                  //     );
                  // }
                  
                  this.tree1data[this.showPageIndex].total=res.data.data.total;
                } else {
                  this.tree1data = []
                }
              })
          }
        },
    }
  };
</script>
<style lang="less" scoped>
  .iviewScrollPage{
    height: 550px;

    .iviewScrollPageTop{
      display: flex;
      align-items: center;
      flex-wrap: wrap;
      color: #1c2438;
      font-weight: 700;
      font-size: 14px;

      &>div{
        flex-shrink: 0;
        cursor: pointer;
      }

      .noType{
        cursor: not-allowed;
        font-weight: normal;
      }
    }

    .iviewScrollPageScroll{
      margin: 10px 0;
      margin-top: 0;
    }

    .iviewScrollPageNull{
      text-align: center;
    }

    /deep/.ivu-card-body{
      padding: 4px 6px;
    }
    .scrollCard{
      margin: 5px 0;
      // border-bottom: 1px solid #000;

      .scrollCardBody{
        display: flex;
        width: 100%;
        align-items: center;
        justify-items: center;

        &.isBorder{
          border-bottom: 1px solid #ddd;
          padding-bottom: 5px;
        }

        .scrollCardBodyL{
          flex: 1;
          display: flex;
          align-items: center;
  
          .iconCon{
            width: 20px;
            height: 30px;
            display: flex;
            align-items: center;
          }
          .hideIcon{
            display: none;
          }
          &>i{
            margin-right:10px;
          }
          &>div{
            padding: 2px 5px;
          }
          .noTypeBack {
            cursor: default;
          }
        }
      }
    }
    
    .rankStyle{
      display: flex;
      flex-wrap: wrap;

      .scrollCard{
        width: 172px;
        display: flex;
        align-items: center;
      }
    }

    .dptType{
      flex-shrink: 0;
      cursor: default !important;

      &>div{
        cursor: default;
      }
    }
  }

  .subordinateText{
    color: #2097f3;
    font-size: 14px;
    margin-left: auto;
    cursor: pointer;
  }

  .disableStyle{
    cursor: not-allowed;
  }

  .checkboxStyle{
    display: flex;
    align-items: center;

    /deep/.ivu-checkbox-wrapper{
      display: flex;
      align-items: center;
      font-size: 13px;

      .ivu-checkbox{
        margin-right: 8px;
      }
    }
  }

  .radioStyle{
    display: flex;
    align-items: center;

    /deep/.ivu-radio-wrapper{
      display: flex;
      align-items: center;
      font-size: 13px;

      .ivu-checkbox{
        margin-right: 8px;
      }
    }
  }
    
</style>


