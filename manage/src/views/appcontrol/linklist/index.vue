<template>
    <Card>
        <Row slot="title" class="mainHeader">
            <!-- <Col span="12">
            </Col> -->
            <Col span="24">
            <Row type="flex" justify="end" class="mainHeaderR">
                <Select
              style="width: 150px"
              placeholder="请选择状态"
              clearable
              v-model="pageData.nStatus"
              @on-change="getNodeList"
            >
            
              <Option :value="1">在线</Option>
              <Option :value="2">离线</Option>
            </Select>
                <Input placeholder="请输入标题查询" v-model="pageData.clientId" @on-change="getNodeList" style="width: 200px" clearable />
            </Row>
            </Col>
        </Row>
        <Table ref="T1" :data="tableData" :columns="tableColumns" @on-selection-change="changeChose" @on-select-all="selectAll" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
                <Poptip confirm placement="top-start" title="是否删除所选设备连接？" @on-ok="ok" @on-cancel="cancel">
                    <Button type="error" :disabled="endSelectData.length == 0" icon="trash-a">删除</Button>
                </Poptip>
            </Row>
            </Col>
            <Col span="10">
            <Row type="flex" justify="center" class="mainFooterC">
                <!-- 文字描述 -->
            </Row>
            </Col>
            <Col span="7">
            <Row type="flex" justify="end" class="mainFooterR">
                <Page :total="dataTotal" :page-size="pageData.pageSize" :current="pageData.pageNo" @on-change="changePage">
                </Page>
            </Row>
            </Col>
        </Row>
    </Card>
</template>
<script>
export default {
    data() {
        return {
            pageData:{
                pageNo:1,
                pageSize:12,
                clientId:'',
                nStatus:null,
            },
            dataTotal: 0,
            endSelectData:[],
            tableColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "设备连接号",
                    minWidth: 200,
                    key: "clientId",
                },
                {
                    title: "连接状态",
                    width: 200,
                    key: "nStatus",
                    render:(h,params) =>{
                        return h("Tag",
                        {
                            props:{
                                type:'border',
                                color:params.row.nStatus==1?'green':params.row.nStatus==2?'red':''
                            }
                        },
                        params.row.nStatus==1?'在线':params.row.nStatus==2?"离线":'')
                    }
                },
                {
                    title: "新增时间",
                    minWidth: 150,
                    key: "fillTime",
                },
                {
                    title: "更新时间",
                    minWidth: 150,
                    key: "updateTime",
                },
            ],
            tableData: []
        }
    },
    mounted(){
        this.getNodeList()
    },
    methods:{
        getNodeList(){
            this.$app.post("mqtt/imqttNodeList",this.pageData).then(res => {
                if(res.data.code == 0 ){
                    this.tableData = res.data.data.records
                    this.dataTotal = res.data.data.total;
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
       
        //翻页
        changePage(page) {
            this.pageData.pageNo = page;
            this.getNodeList();
        },
        changeChose(data) {
            //选项发生变化的时候使用
            this.endSelectData = data;
        },
        selectAll(selection) {
            //全选
            this.selectall = true;
            this.SelectedDatas = selection;
            },
        //删除取消
        cancel() {
            this.endSelectData = [];
            this.$refs.T1.selectAll(false);
        },
        //选择删除
        ok() {
            if (this.endSelectData == null || this.endSelectData.length == 0) {
                this.$Message.warning("请选择需要删除项！");
                return;
            }

            let delIds = "";
            for (let i = 0; i < this.endSelectData.length; i++) {
                delIds += this.endSelectData[i].pkid + ",";
            }
            if (delIds.length > 0) {
                delIds = delIds.substring(0, delIds.length - 1);
                this.$app
                    .post("/mqtt/deleteIMqttNodes", {
                        deletes: delIds,
                    })
                    .then((res) => {
                        if (res.data.code == 0) {
                            this.$Message.success("删除成功");
                            this.changePage(1);
                        } else {
                            this.$Message.error("删除失败");
                        }
                    });
            }
        },
    }
}
</script>