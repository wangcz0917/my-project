<template>
    <div>
        <meet-select></meet-select>
        <Card>
        <Row slot="title" class="mainHeader">
            <Col span="12">
            <Row type="flex" justify="start" class="mainHeaderL">
                <Button type="primary" icon="plus" @click="addApp">添加</Button>
            </Row>
            </Col>
            <Col span="12">
            <Row type="flex" justify="end" class="mainHeaderR">
                <label style="font-weight:500">所属场景：</label>
                <Select v-model="pageData.situationId" style="width:200px" clearable @on-change="getFileList" placeholder="请选择查看的场景">
                    <Option v-for="item in sceneList" :value="item.pkid" :key="item.pkid">{{ item.situationName }}
                    </Option>
                </Select>
                <Input placeholder="请输入文件名" v-model="pageData.fName" @on-change="getFileList" style="width: 200px" clearable />
            </Row>
            </Col>
        </Row>
        <Table ref="T1" :data="tableData" :columns="tableColumns" @on-selection-change="changeChose"
            @on-select-all="selectAll" stripe></Table>
        <!--底部功能栏-->
        <Row class="mainFooter" type="flex" align="middle" justify="center">
            <Col span="7">
            <Row type="flex" justify="start" class="mainFooterL">
                <Poptip confirm placement="top-start" title="是否删除所选文件格式？" @on-ok="ok" @on-cancel="cancel">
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
    </div>
   
</template>
<script>
import MeetSelect from "@/components/current-organization/organizationModeSel";
export default {
    components:{
        MeetSelect
    },
    data() {
        return {
            pageData: {
                pageNo: 1,
                pageSize: 12,
                name:"",
                situationId:null,
            },
            dataTotal: 0,
            sceneList:[], //场景列表
            tableColumns: [
                {
                    type: "selection",
                    width: 60,
                    align: "center",
                },
                {
                    title: "文件编号",
                    width: 140,
                    key: "pkid",
                },
                {
                    title: "文件名",
                    minWidth: 200,
                    key: "fName",
                },
                {
                    title: "文件大小",
                    width: 150,
                    key: "fileSize",
                    render: (h, params) => {
                        const row = params.row;
                        return h("span", this.$misc.formatSize(row.fileSize));
                    }
                },
                // {
                //     title: "下载地址",
                //     minWidth: 150,
                //     key: "filePath",
                // },
                {
                    title: "上传时间",
                    width: 180,
                    key: "fillTime",
                },
                {
                    title: "操作",
                    width: 150,
                    key: "action",
                    align: "center",
                    fixed: window.isFixedOperate? 'right': false,
                    render: (h, params) => {
                        return h("div", [
                            h("Button", {
                                props: {
                                    type: "info",
                                    icon: "android-download",
                                    size: "small",
                                },
                                style: {
                                    margin: "0 2px",
                                },
                                on: {
                                    click: () => {
                                        this.downloadReport(params.row);
                                    },
                                },
                            }, '下载'),
                        ])
                    },
                }
            ],
            tableData: [],
            endSelectData: []
        }
    },
    mounted() {
         // 场景
         this.getSituationList()
       
    },
    computed: {
        getMeetingRoomNo() {
            return this.$store.state.app.meetingRoomNo;
        },
    },
    methods: {
        getFileList() {
            this.$app.post("mqtt/imqttFileList", this.pageData).then(res => {
                if (res.data.code == 0) {
                    this.tableData = res.data.data.records
                    this.dataTotal = res.data.data.total;
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
     // 场景列表
     getSituationList() {
            const params = {
                pageNo: null,
                pageSize: null,
                roomNo: this.getMeetingRoomNo
            }
            this.$app.post("klk/imqttABSituationList", params).then(res => {
                if (res.data.code == 0) {
                    this.sceneList = res.data.data.records
                    this.pageData.situationId = this.sceneList.length>0?this.sceneList[0].pkid:'';
                    this.getFileList()
                }
            })
        },
        //添加
        addApp() {
            this.$router.push({
                name: "add_cloud",
                query:{ id:this.pageData.situationId}
            });
        },
        //翻页
        changePage(page) {
            this.pageData.pageNo = page;
            this.getFileList();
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
        // 下载文件
        downloadReport(item) {
            let url = ajaxUrl + "/file/downloadFileByMQTTFileId";
            this.$store.commit("changeShowLoading", {
                status: true,
                text: "正在下载文件，请等待"
            });
            let fileName = item.fName;
            // if (fileName.indexOf("ofd") > -1) {
            //     fileName = fileName.replace("ofd", "pdf");
            // }
            this.$app.getFiles( url, { datumId: item.pkid}, fileName)
                .then(() => {
                    this.$store.commit("changeShowLoading", { status: false, text: "" });
                });
        },
        //删除取消
        cancel() {
            this.endSelectData = [];
            this.$refs.T1.selectAll(false);
        },
        sendNotice() {
            this.$app.sendNotice({ param: 'mqtt_file_reload',situationId:this.pageData.situationId}).then(res => {
                if (res.data.code == 0) {
                    console.log("已通知客户端")
                }
            })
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
                    .post("/mqtt/deleteIMqttFiles", {
                        deletes: delIds,
                    })
                    .then((res) => {
                        if (res.data.code == 0) {
                            this.$Message.success("删除成功");
                            this.sendNotice()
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