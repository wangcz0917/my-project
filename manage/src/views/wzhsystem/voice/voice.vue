<template>
    <div class="voice">
        <Card shadow="">
            <Row slot="title" class="mainHeader">
                <Col span="24">
                    <Row type="flex" justify="end" class="mainHeaderR">
                        <Input
                        v-model.trim="voiceSearch"
                        placeholder="请输入声纹名称查询"
                        clearable
                        style="width: 200px"
                        @on-change="searchList"
                        />
                    </Row>
                </Col>
            </Row>

            <Row justify="center" align="middle" class="advanced-router">
                <!-- 表格显示 -->
                <Table :columns="columns1" :data="data1" @on-selection-change="selectData"></Table>

                <!--底部功能栏-->
                <Row class="mainFooter" type="flex" align="middle" justify="center">
                <Col span="12">
                    <Row type="flex" justify="start" class="mainFooterL">
                    <Poptip
                        confirm
                        placement="top-start"
                        title="是否删除所选声纹？"
                        @on-ok="ok"
                        @on-cancel="cancel"
                    >
                        <Button type="error" :disabled="endSelectData.length==0" icon="trash-a">删除</Button>
                    </Poptip>
                    </Row>
                </Col>
             
                <Col span="12">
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

            <!--删除提示框-->
            <Modal :mask-closable="false" v-model.trim="voiceModal2" width="360">
                <p slot="header" style="color: #f60; text-align: center">
                <Icon type="information-circled"></Icon>
                <span>确认删除</span>
                </p>
                <div style="text-align: center">
                <p>删除声纹后将无法恢复</p>
                </div>
                <div slot="footer">
                <Button
                    type="error"
                    size="large"
                    long
                    :loading="modal_loading"
                    @click="del"
                    >删除</Button
                >
                </div>
            </Modal>

        </Card>
    </div>
</template>
<script>
    export default {
        data() {
            return {
                dataTotal: 0,
                currentPage: 1,
                pageSize: 12,
                pageSizeOpts:[12,24,36,48,60],
                voiceSearch:'',
                voiceModal2:false,
                modal_loading:false,
                columns1: [
                    {
                        type: 'selection',
                        width: 60,
                        align: 'center'
                    },
                    {
                        title: '声纹人员',
                        key: 'userName'
                    },
                    {
                        title: '创建时间',
                        key: 'createTime'
                    }
                ],
                data1: [],
                endSelectData:[]
            }
        },
        created() {},
        mounted() {
            this.getVoiceList()
        },
        methods: {
            searchList(val){
                this.currentPage=1
                this.pageSize=12
                this.getVoiceList()
            },
            del(){

            },
            ok(){
                var that=this
                var params={}
                var id=[]
                that.endSelectData.map((item,index)=>{
                    id.push(item.pkid)
                })
                params.id=id.join()
                that.$app.post("/voice/delVoiceprint", params).then((res) => {  
                    // if(res.code==0){
                        that.endSelectData=[]
                        that.getVoiceList()
                        that.$Message.success("删除成功！");
                    // }
                    
                })
            },
            cancel(){},
            selectData(val){
                this.endSelectData=val
            },
            changePage(val){
                this.currentPage=val
                this.getVoiceList()
            },
            changePageSize(val){
                this.pageSize=val
                this.getVoiceList()
            },
            getVoiceList(){
                var that=this
                var params={}
                params.userName=that.voiceSearch
                params.pageNo=that.currentPage
                params.pageSize=that.pageSize
                this.$app.post("/voice/getVoiceprint", params).then((res) => {
               
                    var resData=res.data
                    if(resData.code==0){
                        that.dataTotal=resData.data.total
                        that.data1=resData.data.list
                    }
                })
            },
        }
    }
</script>
<style lang="less">

</style>