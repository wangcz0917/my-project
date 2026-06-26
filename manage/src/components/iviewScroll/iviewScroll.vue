
<template>
    
    <div class="iviewScrollPage">
        <div class="iviewScrollPageTop">
            <template v-for="(item, index) in tree1data" >
                <div 
                    @click.stop="changesScroll(item)" 
                    :data-id="item.id"
                    :key="index"
                    :class="tree1data.length > 1 && (index != tree1data.length -1) ?'departmentTitle':''">
                    {{ index==0? item.title :'&nbsp;'+ ' / ' +item.title }}
                </div>
            </template>
        </div>

     
        <Scroll :on-reach-bottom="handleReachEdge" :height="height" v-for="(item, index) in tree1data" :key="index" v-show="index==showPageIndex" class="iviewScrollPageScroll">
            <div class="iviewScrollPageNull" v-if="item.data.length==0">暂无数据</div>
            <div v-else>
                <Card class="scrollCard" :bordered="false" dis-hover  v-for="(items, indexs) in item.data" :key="indexs" >
                    <div :class="isBtnType?'scrollCardBody':'scrollCardBody isBorder' " >
                        <div class="scrollCardBodyL">

                            <div :class="isBtnType?'iconConBox':'iconConBox iconConBoxHover'">
                                <div @click.stop="getData(items)" class="iconCon">
                                    <Icon type="arrow-right-b" :class="items.childTotal>0?'':'hideIcon'" ></Icon>
                                </div>

                                <div @click.stop="getData(items)" class="iconCon" v-if="!isBtnType">
                                    <Icon type="ios-folder-outline"></Icon>
                                </div>

                                <!-- 部门管理页面点击部门名称也可跳转到子部分 -->
                                <div :class="'titleHover ' + (styleId==items.id?'activeStyle':'')" @click.stop="pitchOnData(items)" v-if="isBtnType">
                                    {{ items.title+(items.total?' ('+items.total+')':'') }}
                                    &nbsp;
                                    <span 
                                        v-if="isShowBtn && $misc.getSecrecySystem() && departmentStatusEnums && items.status != departmentStatusEnums.unauthorized.value" 
                                        :style="'color:' + setStatusFun(items).color"
                                        >({{ setStatusFun(items).text }})
                                    </span>

                                    <Tooltip 
                                        v-if="isShowBtn && $misc.getSecrecySystem() && departmentStatusEnums && items.status == departmentStatusEnums.unauthorized.value" 
                                        transfer 
                                        placement="top" 
                                        :content="items.authorizedRemark">
                                        <span :style="'color:' + setStatusFun(items).color">({{ setStatusFun(items).text }})</span>
                                    </Tooltip>
                                </div>
                                <div @click.stop="getData(items)" v-else>
                                    {{ items.title+(items.total?' ('+items.total+')':'') }}
                                    &nbsp;
                                    <span 
                                        v-if="isShowBtn && $misc.getSecrecySystem() && departmentStatusEnums && items.status != departmentStatusEnums.unauthorized.value" 
                                        :style="'color:' + setStatusFun(items).color"
                                        >({{ setStatusFun(items).text }})
                                    </span>

                                    <Tooltip 
                                        v-if="isShowBtn && $misc.getSecrecySystem() && departmentStatusEnums && items.status == departmentStatusEnums.unauthorized.value" 
                                        transfer 
                                        placement="top" 
                                        :content="items.authorizedRemark">
                                        <span :style="'color:' + setStatusFun(items).color">({{ setStatusFun(items).text }})</span>
                                    </Tooltip>
                                </div>
                            </div>
                         
                        </div>
                        <div class="scrollCardBodyR" v-if="isShowBtn">
                            <div style="display:inline-block" v-if="isShowBtn && !isFloor">
                                领导：
                                <span style="font-size: 14px;margin-right:20px;color:#999">{{ items.directorName?items.directorName:"-" }}</span>
                            </div>
                            <Button
                                v-if="$_isSqAdmin() && $misc.getSecrecySystem() && departmentStatusEnums"
                                type="warning"
                                icon="android-checkbox-outline"
                                size="small"
                                :disabled="items.status != departmentStatusEnums.authorizing.value"
                                @click.stop="authorizeBtn(items)"
                                >授权</Button>
                            <Button
                                icon="ios-compose-outline"
                                type="success"
                                size="small"
                                @click.stop="amendBtns(items)"
                                :disabled="departmentStatusEnums && items.status == departmentStatusEnums.authorizing.value"
                                v-if="!$_isSqAdmin()"
                                >修改</Button>
                            <!-- @click.stop="openEditModal(data)" -->
                            <!-- <Button
                            icon="ios-plus-empty"
                            type="primary"
                            size="small"
                            @click.stop="addBtns(items)"
                            >添加</Button> -->
                            <!-- @click.stop="openAddNodeModal(data)" -->
                            <Button
                                icon="ios-minus-empty"
                                type="error"
                                size="small"
                                @click.stop="deleteBtns(items)"
                                v-if="!$_isSqAdmin()"
                                >删除</Button>
                            <!-- @click.stop="delconfig(data)" -->
                        </div>
                    </div>
                
                
                </Card>
            </div>
          
        </Scroll>


  
    </div>
   
</template>
<script>
    export default {
        name: "iviewScroll",
        data() {
            return {
                tree1data: [
                    {
                        "depId":null,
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

                styleId:null,
                areaIds:[],
                departmentStatusEnums:{},
                // total:0,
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
            isFloor:{
                type: Boolean,
                default: false
            },
          
        },


        mounted(){
            this.initData()
        },
        methods: {
            setStatusFun(item) {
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
            // 点击授权
            authorizeBtn(item){
                this.$emit('authorizeBtn',item)
            },
            // type 1 修改 2添加 3删除 
            changesDataCon(dataCon,type){
                var that=this
                if (this.isFloor) {
                    that.initData()
                    return
                }
                // if(type==1){
                    that.tree1data[that.showPageIndex].data.forEach(function(item,index){
                        if(item.id==dataCon.parentDpt || item.id==dataCon.id){
                            if(type==1){
                                item.title=dataCon.deptName
                                item.text=dataCon.deptName

                            }else if(type==2){
                                if(!item.isHavechildren){
                                    item.isHavechildren=true
                                }
                            }else{
                                that.tree1data[that.showPageIndex].data.splice(index,1)
                            }
                        }
                    })

                    if(that.tree1data[that.showPageIndex].data.length<that.pageSize){
                        // this.$emit("getItemId", item);
                        that.tree1data.splice(that.showPageIndex,1)
                        that.initData()
                    }
                // }
            },

            pitchOnData(item){
                // console.log(item)
        
                if(this.isBtnType){
                    this.styleId=item.id
                    // console.log("传当前的id",item)
                    this.$emit("getItemId", item);
                }
            },

            amendBtns(item){
                this.$emit("amendBtn", item);
            },

            addBtns(item){
                // console.log(item)
                this.$emit("addBtn", item);
            },

            deleteBtns(item){
                // console.log(item)
                this.$emit("deleteBtn", item);
            },
            changesScroll(item){
                // console.log(item,this.depId)
                if(item.depId==this.depId){

                }else{
                    this.depId=item.depId
                    this.showPageIndex=item.index;
                    this.tree1data.splice(item.index+1,this.tree1data.length-1-item.index)

                    if (!this.isBtnType) {
                        this.pageNo=1;
                        this.initData(true);
                    }

                    // console.log(this.showPageIndex, this.tree1data)
                }
            },

            getData(item){
                // console.log(item);
                // if(item.isHavechildren){
                    this.depId=item.id;
                    this.title=item.title
                    this.pageNo=1;
                    this.showPageIndex++;
                    this.initData();
                // }
            },
            handleReachEdge (dir) {
                var that=this
                return new Promise(resolve => {
                    // console.log(dir)
                    setTimeout(() => {
                        if (dir > 0) {
                            // const first = this.tree1data[0];
                            // for (let i = 1; i < 11; i++) {
                            //     this.tree1data.unshift(first - i);
                            // }
                                

                        } else {
                            // const last = this.tree1data[this.tree1data.length - 1];
                            // for (let i = 1; i < 11; i++) {
                            //     this.tree1data.push(last + i);
                            // }
                            // console.log(that.tree1data[that.showPageIndex],that.tree1data,that.showPageIndex)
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

            initData(isPushData) {
                if (this.isFloor) {
                    this.$app.post('/admin/area/list',{
                        areaParentId: this.depId ? this.depId :"00000000000000000000000000000000",
                    }).then(res => {
                        if (res.data.code == 0) {
                            res.data.data.sort((a,b)=>{
                                return a.sort - b.sort
                            })
                            if(this.tree1data[this.showPageIndex]){
                                if (this.showPageIndex == 0) {
                                    this.tree1data[0].title = "楼层";
                                }
                            }else{
                                this.tree1data.push({
                                    "depId":this.depId,
                                    'title':this.depId?this.title:"楼层",
                                    "data":[],
                                    "index":this.showPageIndex
                                })
                            }
                            this.tree1data[this.showPageIndex].data = [];
                            res.data.data.forEach((item)=>{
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
                                    title: item.areaName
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
        
                                if (isPushData) {
                                    this.tree1data[this.showPageIndex].data = [];
                                }
                                data.forEach((item)=>{
                                    item.children=[];
                                    if (!this.isShowBtn && item.status != this.departmentStatusEnums.normal.value) {
                                        return
                                    }
                                // item.id=item.pkid;
                                // item.text=item.dptName;
                                // item.title=item.dptName;
                        
                                    this.tree1data[this.showPageIndex].data.push(item)
        
                                })
                                if(this.isBtnType && (this.tree1data[this.showPageIndex].data.length == 0 || this.tree1data[this.showPageIndex].data[0].id!=0)){
                                    this.tree1data[this.showPageIndex].data.unshift(
                                        { title: "全部人员", selected: true, id: null },
                                        { title: "其他人员", selected: false, id: -1 }
                                    );
                                }
                                
        
        
                                this.tree1data[this.showPageIndex].total=res.data.data.total
        
                                // console.log(this.tree1data)
                                // this.tree1data = res.data.data
                                //console.log(this.tree1data, 'this.tree1data')
        
                            } else {
                                this.tree1data = []
                            }
                        })
            
                }
            },
        },
        created() {
            if (!this.isFloor) {
                this.departmentStatusEnums = JSON.parse(sessionStorage.getItem('emums')).departmentStatusEnums;
            } else{
                this.departmentStatusEnums = null;
            }
        }
    };
</script>
<style lang="less">
    .iviewScrollPage{

        .iviewScrollPageTop{
            display: flex;
            align-items: center;
            flex-wrap: wrap;
            color: #1c2438;
            font-weight: 700;

            &>div{
                flex-shrink: 0;
            }

            .departmentTitle{
                &:hover{
                    cursor: pointer;
                    color: #2097f3;
                }
            }
        }

        .iviewScrollPageScroll{
            margin: 10px 0;
        }

        .iviewScrollPageNull{
            text-align: center;
        }

        .ivu-card-body{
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

                    .iconConBox{
                        display: flex;
                        align-items: center;
                        padding: 0;

                        .iconCon{
                            width: 20px;
                            height: 30px;
                            display: flex;
                            align-items: center;
                        }
                        
                        .hideIcon{
                            opacity: 0;
                        }
                        &>i{
                            margin-right:10px;
                        }
                        &>div{
                            padding: 2px 5px;
                        }

                        &>div.activeStyle{
                            background-color: #d5e8fc;
                        }
                    }

                    .iconConBoxHover{
                        &:hover{
                            &>div{
                                cursor: pointer;
                                color: #2097f3;
                            }
                        }
                    }

                    .titleHover{
                        cursor: pointer;
                    }
                }
            }
        }

        .ivu-scroll-container{
            overflow: auto;
        }
    }
    
</style>


