<template>
    <div class="systemMinutes">
        <Card shadow="">
            <Row slot="title" class="mainHeader">
                <Col span="6">
                    <Button type="primary" icon="plus" @click="addMinutes">添加</Button>
                </Col>  
                <Col span="18">
                    <Row type="flex" justify="end" class="mainHeaderR">
                        <Input
                        v-model.trim="MinutesSearch"
                        placeholder="请输入模板名称查询"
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
                        title="是否删除所选模板？"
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
            <!-- <Modal :mask-closable="false" v-model.trim="MinutesModal2" width="360">
                <p slot="header" style="color: #f60; text-align: center">
                <Icon type="information-circled"></Icon>
                <span>确认删除</span>
                </p>
                <div style="text-align: center">
                <p>删除后模板将无法恢复</p>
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
            </Modal> -->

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
                MinutesSearch:'',
                MinutesModal2:false,
                modal_loading:false,
                columns1: [
                    {
                        type: 'selection',
                        width: 60,
                        align: 'center'
                    },
                    {
                        title: '模板名称',
                        key: 'templateName'
                    },
                    {
                        title: "是否默认",
                        key: "isDefault",
          
                        render: (h, params) => {
                            const row = params.row;
                            const color = row.isDefault == 1 ? "#2db7f5" : "#d15b47";
                            const text = row.isDefault == 1 ? "是" : "否";

                            return h(
                            "Tag",
                            {
                                props: {
                                type: "dot",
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
                        title: '创建时间',
                        key: 'createTime'
                    },
                    {
                        title: "操作",
                        width: 130,
                        key: "action",
                        align: "center",
                        fixed: window.isFixedOperate? 'right': false,
                        render: (h, params) => {
                            return h("div", [
                                h("Button", {
                                    props: {
                                        type: "info",
                                        icon: "person",
                                        size: "small",
                                    },
                                    style: {
                                        margin: "0 2px",
                                    },
                                    on: {
                                        click: () => {
                                            this.changesMinutes(params.row)
                                        },
                                    },
                                }, '修改纪要模板'),
                            ])
                        },
                    }
                ],
                data1: [],
                endSelectData:[]
            }
        },
        created() {},
        mounted() {
            this.getMinutesList()
        },
        methods: {
            changesMinutes(data){
                console.log(data)
                let query = {
                    "templateContent":data.templateContent,
                    "templateName":data.templateName,
                    "pkid":data.pkid,
                    "templateImg":data.templateImg,
                    "isDefault":data.isDefault
                }
                this.$router.push({
                    name: "changes_minutes",
                    query: query,
                });

            },
            searchList(val){
                this.currentPage=1
                this.pageSize=12
                this.getMinutesList()
            },
            del(){
                var that=this
                var params={}
                console.log(this.endSelectData)
                // meeting/minutesTemplate/del
            },
            ok(){
                var that=this
                if(that.data1.length==that.endSelectData.length){
                    that.$Message.success("请保留至少一个模板！");
                    return
                }
                var params={}
                var id=[]
                that.endSelectData.map((item,index)=>{
                    id.push(item.pkid)
                })
                params.pkid=id.join()
                that.$app.post("/meeting/minutesTemplate/del", params).then((res) => {
                    // if(res.code==0){
                        that.getMinutesList()
                        that.endSelectData=[]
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
                this.getMinutesList()
            },
            // 添加会议模板
            addMinutes(){
                this.$router.push({
                    name: "changes_minutes",
                });
            },
            changePageSize(val){
                this.pageSize=val
                this.getMinutesList()
            },
            getMinutesList(){
                var that=this
                var params={}
                params.name=that.MinutesSearch
                params.pageNo=that.currentPage
                params.pageSize=that.pageSize
                this.$app.post("/meeting/minutesTemplate/get", params).then((res) => {
                    var resData=res.data
                    if(resData.code==0){
                        that.dataTotal=resData.data.total
                        that.data1=resData.data.records
                    }
                })
            },
        }
    }
</script>
<style lang="less">

</style>