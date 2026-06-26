<template>
    <div class="h100">
        <!-- <meet-select></meet-select> -->
        <Card dis-hover :bordered="false" class="h100">
            <Row slot="title" class="mainHeader">
                <Col span="24">
                <Row type="flex" justify="end" class="mainHeaderR">
                    <div id="currentScene">
                        <span>当前场景：</span>
                        <Select v-model="sceneId" style="width:200px" clearable @on-change="chageScene">
                            <Option v-for="item in sceneList" :value="item.pkid" :key="item.pkid">{{ item.situationName }}
                            </Option>
                        </Select>
                    </div>
                </Row>
                </Col>
            </Row>
            <div class="appControl">
                <Menu active-name="a" class="configMenu" @on-select="changeMenu">
                    <Menu-item name="a">
                        设备指令
                    </Menu-item>
                    <Menu-item name="b">
                        壁纸 / 屏保
                    </Menu-item>
                </Menu>
                <div class="rightContent">
                    <div v-if="currentIndex == 'a'">
                        <Form class="params-form" ref="formValidate" :model="formValidate" :rules="ruleValidate" inline>
                            <div class="params-formCon">
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">系统时间</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="sendOrder('hemSetSysTime', 0)">同步</Button>
                                        </div>
                                        <p class="cardTitle">同步服务器时间</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">关机</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="sendOrder('hemShutdownDevice', 1)">关机</Button>
                                        </div>
                                        <p class="cardTitle">发送关机命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">重启</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="sendOrder('hemRebootDevice', 1)">重启</Button>
                                        </div>
                                        <p class="cardTitle">发送重启命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">亮屏</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="sendOrder(0, 2)">亮屏</Button>
                                        </div>
                                        <p class="cardTitle">发送亮屏命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">熄屏</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="sendOrder(1, 2)">熄屏</Button>
                                        </div>
                                        <p class="cardTitle">发送熄屏命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">打开应用</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="selectApp('appModal')">编辑</Button>
                                        </div>
                                        <p class="cardTitle">先选择第三方应用，发送打开命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">独占应用</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="selectTaskLock">编辑</Button>
                                        </div>
                                        <p class="cardTitle">先选择第三方应用，发送独占命令</p>
                                    </Card>
                                </Form-item>
                                <Form-item>
                                    <Card class="cardCon">
                                        <p slot="title">常驻应用</p>
                                        <div slot="extra">
                                            <Button type="primary" @click="selectPersistent">编辑</Button>
                                        </div>
                                        <p class="cardTitle">先选择第三方应用，发送常驻命令</p>
                                    </Card>
                                </Form-item>
                            </div>
                        </Form>
                        <!-- 打开应用 -->
                        <Modal v-model="appModal" :mask-closable="false" title="打开应用" @on-cancel="closeApp" width="360">
                            <Form :label-width="80">
                                <Form-item label="选择应用：">
                                    <Select v-model="quickLaunchApp">
                                        <Option v-for="item in appList" :value="item.packageName" :key="item.pkid">{{
                                            item.aName
                                        }}</Option>
                                    </Select>
                                </Form-item>
                            </Form>
                            <div slot="footer">
                                <Button type="text" @click="closeApp">取消</Button>
                                <Button type="primary" @click="sendOrder('quickLaunchApp', 3)">确定</Button>
                            </div>
                        </Modal>
                        <!-- 独占应用 -->
                        <Modal v-model="taskLockModal" :mask-closable="false" title="独占应用" @on-cancel="closeTaskLock">
                            <Form :label-width="80">
                                <Form-item label="选择应用：">
                                    <Select v-model="SystemTaskLockAppList" multiple>
                                        <Option v-for="item in appList" :value="item.packageName" :key="item.pkid">{{
                                            item.aName
                                        }}</Option>
                                    </Select>
                                </Form-item>
                            </Form>
                            <div slot="footer">
                                <Button type="text" @click="closeTaskLock">取消</Button>
                                <Button type="primary" @click="sendOrder('SystemTaskLockAppList', 4)">确定</Button>
                            </div>
                        </Modal>
                        <Modal v-model="persistentModal" :mask-closable="false" title="常驻应用" @on-cancel="closePersistent">
                            <Form :label-width="80">
                                <Form-item label="选择应用：">
                                    <Select v-model="SystemPersistentAppList" multiple>
                                        <Option v-for="item in appList" :value="item.packageName" :key="item.pkid">{{
                                            item.aName
                                        }}</Option>
                                    </Select>
                                </Form-item>
                            </Form>
                            <div slot="footer">
                                <Button type="text" @click="closePersistent">取消</Button>
                                <Button type="primary" @click="sendOrder('SystemPersistentAppList', 4)">确定</Button>
                            </div>
                        </Modal>
                    </div>
                    <div v-if="currentIndex == 'b'">
                        <Form class="wallpaperSetting" ref="wallpaperData" :model="wallpaperData" :label-width="80" inline>
                            <div class="imgBox">
                                <!-- 壁纸 -->
                                <Form-item label="壁纸:" class="publicStyle">
                                    <div class="padBg">
                                        <span class="wallpaperBtn">
                                            <Button type="success" @click="openPadbgUploadModal(0)">上传 </Button>
                                            <Button type="warning" style="margin-left:15px"
                                                @click="applyWallpaper(0)">应用</Button>
                                        </span>
                                    </div>
                                    <div class="demo-upload" v-if="visiable" style="position:relative;">
                                        <template>
                                            <img :src="sysWallpaperUrl">
                                            <div class="demo-upload-cover">
                                                <Icon type="ios-trash-outline" @click.native="romoveFile(0)">
                                                </Icon>
                                            </div>
                                        </template>
                                    </div>
                                    <div class="noData" v-else>
                                        <img :src="noImg">
                                        <p class="text">暂无图片</p>
                                    </div>
                                </Form-item>
                                <!-- 锁屏 -->
                                <Form-item label="锁屏:" class="publicStyle">
                                    <div class="padBg">
                                        <span class="wallpaperBtn">
                                            <Button type="success" @click="openPadbgUploadModal(1)">上传</Button>
                                            <Button type="warning" style="margin-left:15px"
                                                @click="applyWallpaper(1)">应用</Button>
                                        </span>

                                    </div>
                                    <div class="demo-upload" v-if="show" style="position:relative;">
                                        <template>
                                            <img :src="lockWallpaperUrl">
                                            <div class="demo-upload-cover">
                                                <Icon type="ios-trash-outline" @click.native="romoveFile(1)">
                                                </Icon>
                                            </div>
                                        </template>
                                    </div>
                                    <div class="noData" v-else>
                                        <img :src="noImg">
                                        <p class="text">暂无图片</p>
                                    </div>
                                </Form-item>
                            </div>
                        </Form>
                        <Modal :mask-closable="false" v-model.trim="uploadbgModal" width="450"
                            class-name="vertical-center-modal">
                            <upload-files ref="upload" name="图片" :formatArr="[4]" :multiple="false"
                                @beforeUpload="beforelogoUpload" :fileWidth="fileWidth" :fileHeight="fileHeight"
                                :editData="editData" @onRemove="editRembeFile"></upload-files>
                            <div slot="footer">
                                <Button type="text" @click="uploadbgModal = false">取消</Button>
                                <Button type="primary" :loading="loading" @click="confirmbgUpload">确定</Button>
                            </div>
                        </Modal>
                    </div>
                </div>
            </div>
        </Card>
    </div>
</template>
<script>
// import MeetSelect from "@/components/meet-modelsel/meetModeSel";
import UploadFiles from "@/components/upload-files/upload-files";
export default {
    components: {
        // MeetSelect,
        UploadFiles
    },
    mounted() {
        // this.sceneName = this.$route.query.name,
        this.sceneId = this.$route.query.id
    },
    data() {
        return {
            pageData: {
                pageNo: null,
                pageSize: null,
            },
            // 场景
            sceneId: this.$route.query.id,
            // sceneName: this.$route.query.name,
            pageNo: 1,
            pageSize: 12,
            sceneList: [],
            // 其他配置
            controlForm: {
                roomId: null, // 会议室id
                roomNo: this.$store.state.app.meetingRoomNo, // 会议室编号
                configurationName: "可立控配置", // 配置名称
                configurationNo: "appControl", // 配置编号
                configurationType: 1, // 参数类别,0:指值是平常值，1：指值是对象字符串值，需要转换才能使用的
                pkid: null,
            },
            wallpaperData: {
                setSysWallpaper: '',
                setLockWallpaper: '',
            },
            currentIndex: "a",
            appModal: false,
            taskLockModal: false,  //独占应用
            persistentModal: false, //常驻应用
            quickLaunchApp: '',
            appList: [], //第三方应用
            SystemTaskLockAppList: [],
            SystemPersistentAppList: [],
            formValidate: {},
            ruleValidate: {},
            fileWidth: 500,
            fileHeight: 150,
            imgType: null,
            loading: false,
            uploadbgModal: false,
            visiable: false,
            show: false,
            sysWallpaperUrl: '',
            lockWallpaperUrl: '',
            editData: {},
            noImg: require("../../../images/errorImg1.png"),
        }
    },
    mounted() {
        this.getAppList()
        this.getDatas()
        this.getSituationList()
    },
    computed: {
        getMeetingRoomNo() {
            return this.$store.state.app.meetingRoomNo;
        },

    },
    methods: {
        // 切换场景
        chageScene() {

        },
        // 场景列表
        getSituationList() {
            const params = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                roomNo: this.getMeetingRoomNo
            }
            this.$app.post("klk/imqttABSituationList", params).then(res => {
                if (res.data.code == 0) {
                    this.sceneList = res.data.data.records
                }
            })
        },
        // 应用列表
        getAppList() {
            this.$app.post("mqtt/imqttAppList", this.pageData).then(res => {
                if (res.data.code == 0) {
                    this.appList = res.data.data.records
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        // 独占/常驻 应用
        getSysApp(data) {
            this.$app.post("mqtt/controlByCommandEnum", data).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("应用命令发送成功")
                }
            })
        },
        // 获取鸿蒙其他配置
        getDatas() {
            this.controlForm.configurationValue = null
            // 配置数据
            this.$app.post("/boardroomConfiguration/getConfiguration", this.controlForm)
                .then(res => {
                    // 判断获取数据是否成功
                    if (res.data.code == 0) {
                        // 判断数据值是否有值
                        if (res.data.data && res.data.data != "") {
                            // 有值则使用数据
                            let data = res.data.data
                            this.controlForm.pkid = data.pkid;
                            this.configurationValue = data.configurationValue != '' ? JSON.parse(data.configurationValue) : {};
                            this.wallpaperData = this.configurationValue
                            // debugger
                            if (this.wallpaperData.setSysWallpaper && this.wallpaperData.setSysWallpaper != "") {
                                this.visiable = true
                                this.sysWallpaperUrl = ajaxUrl + this.configurationValue.setSysWallpaper
                            }
                            if (this.wallpaperData.setLockWallpaper && this.wallpaperData.setLockWallpaper != "") {
                                this.show = true
                                this.lockWallpaperUrl = ajaxUrl + this.configurationValue.setLockWallpaper
                            }
                        } else {
                            this.visiable = false
                            this.show = false
                        }
                    }
                });
        },
        updateConfiguration(data) {
            this.$app.post("/boardroomConfiguration/updateConfiguration", data).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("上传成功");
                } else {
                    // 提示
                    this.$Message.error(res.data.msg);
                }
            });
        },
        changeMenu(val) {
            this.currentIndex = val
        },
        selectApp() {
            this.appModal = true
        },
        selectTaskLock() {
            this.taskLockModal = true
        },
        selectPersistent() {
            this.persistentModal = true
        },
        closeTaskLock() {
            this.taskLockModal = false
        },
        closePersistent() {
            this.persistentModal = false
        },
        closeApp() {
            this.appModal = false
        },
        // 关机、重启
        controlDevice(data) {
            this.$app.post("mqtt/controlDevice", data).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("发送成功")
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        sendOrder(value, type) {
            // 系统时间
            if (type == 0) {
                this.$app.post("mqtt/controlSetSysTime", { situationId: this.sceneId }).then(res => {
                    if (res.data.code == 0) {
                        this.$Message.success("发送成功")
                    }
                })
            } else if (type == 1) {
                // 关机
                if (value == 'hemShutdownDevice') {
                    let data = { 'hemShutdownDevice': true, situationId: this.sceneId }
                    this.controlDevice(data)
                    // 重启
                } else {
                    let data = { 'hemRebootDevice': true, situationId: this.sceneId }
                    this.controlDevice(data)
                }
                // 亮屏熄屏
            } else if (type == 2) {
                this.$app.post("mqtt/controlScreen", { "screenControl": value, situationId: this.sceneId }).then(res => {
                    if (res.data.code == 0) {
                        this.$Message.success("发送成功")
                    }
                })
            } else if (type == 3) {
                if (this.quickLaunchApp == '') {
                    this.$Message.warning("请先选择要打开的应用")
                } else {
                    this.$app.post("mqtt/controlLaunchApp", { "quickLaunchApp": this.quickLaunchApp, situationId: this.sceneId }).then(res => {
                        if (res.data.code == 0) {
                            this.$Message.success("发送成功")
                            this.closeApp()
                        }
                    })
                }
            } else if (type == 4) {
                if (value == 'SystemTaskLockAppList') {
                    let data = {
                        "param": "SystemTaskLockAppList", "appList": this.SystemTaskLockAppList.toString(), situationId: this.sceneId
                    }
                    this.getSysApp(data)
                    this.closeTaskLock()
                } else {
                    let data = {
                        "param": "SystemPersistentAppList", "appList": this.SystemPersistentAppList.toString(), situationId: this.sceneId
                    }
                    this.getSysApp(data)
                    this.closePersistent()
                }
            }
        },
        openPadbgUploadModal(val) {
            this.imgType = val
            this.uploadbgModal = true;
            this.$refs.upload.clearFiles();
            this.loading = false;
        },
        // 上传背景图
        beforelogoUpload(file) {
            let that = this;
            //暂不设置图片大小限制
            this.checkedImgWidthHeight(file, function (width, height) {
                that.uploadFile = file;
                that.loginWidth = width;
                that.loginHeight = height;
            })
        },
        checkedImgWidthHeight(file, whenReady) {
            let reader = new FileReader;
            reader.onload = function (evt) {
                let image = new Image();
                image.onload = function () {
                    let width = this.width;
                    let height = this.height;
                    //待加载完成后，再回调；
                    if (whenReady) whenReady(width, height);
                };
                image.src = evt.target.result;
            };
            reader.readAsDataURL(file);
        },
        editRembeFile() {
            this.editData = {};
            this.uploadFile = null;
        },
        // 上传
        confirmbgUpload() {
            let that = this;
            if (this.uploadFile != null) {
                this.loading = true;
                let formData = new FormData();
                formData.append("file", this.uploadFile);
                formData.append("roomNo", this.getMeetingRoomNo);
                this.$app.post("system/uploadPadBackground?r=" + Math.random(), formData).then(res => {
                    if (res.data.code == 0) {
                        let data = res.data.data
                        if (this.imgType == 0) {
                            this.visiable = true;
                            this.wallpaperData.setSysWallpaper = data.background
                            this.sysWallpaperUrl = data.uploadUrl + data.background
                        } else if (this.imgType == 1) {
                            this.show = true;
                            this.wallpaperData.setLockWallpaper = data.background
                            this.lockWallpaperUrl = data.uploadUrl + data.background
                        } else {
                            this.visiable = false;
                            this.show = false;
                        }
                        if (this.visiable || this.show) {
                            this.controlForm.configurationValue = this.wallpaperData
                            this.updateConfiguration(this.controlForm)
                        }
                        this.loading = false
                        this.uploadbgModal = false

                    }
                })

            }
        },
        // 删除图片
        romoveFile(type) {
            if (type == 0) {
                this.visiable = false;
                this.wallpaperData.setSysWallpaper = ""
                this.sysWallpaperUrl = ""
            } else if (type == 1) {
                this.show = false;
                this.wallpaperData.setLockWallpaper = ""
                this.lockWallpaperUrl = ""
            }
        },
        // 壁纸、锁屏应用
        apply(data) {
            this.$app.post("mqtt/controlSetWallpaper", data).then(res => {
                if (res.data.code == 0) {
                    this.$Message.success("发送成功");
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        applyWallpaper(val) {
            if (val == 0) {
                let data = { "setSysWallpaper": this.wallpaperData.setSysWallpaper, situationId: this.sceneId }
                this.apply(data)
            } else {
                let data = { "setLockWallpaper": this.wallpaperData.setLockWallpaper, situationId: this.sceneId }
                this.apply(data)
            }
        }
    }
}
</script>
<style  lang="less" scoped>
.appControl {
    box-sizing: border-box;
    border: 1px solid #e5e5e5;
    border-radius: 4px;
    padding: 30px 0;
    overflow: hidden;
    vertical-align: top;
    position: relative;
    display: flex;

    .configMenu {
        width: 200px !important;
        flex-grow: 0;
        vertical-align: top;
        color: #999999;

        // display: inline-block;
        :global(.ivu-icon) {
            width: 15px;
            font-size: 15px;
        }

        :global(.ivu-menu-item) {
            font-size: 16px;
        }
    }

    .rightContent {
        flex-grow: 1;
        height: 100%;
        width: 100%;
        overflow: auto;
    }

    .wallpaperSetting /deep/ .ivu-form-item-label {
        font-size: 14px;
        font-weight: bold;
    }

    .params-form .cardCon {
        width: 250px;

        .ivu-card-body {
            padding: 12px;
        }
    }

    .params-form .ivu-card-head {
        display: flex;
        align-items: center;
        justify-content: center;

        p {
            font-size: 16px
        }
    }

    .params-formCon {
        padding-left: 30px;
        margin-bottom: 14px;

        :global(.ivu-card-extra) {
            top: 7px;
        }
    }

    .imgBox {
        display: flex;
        margin-top: 32px;

        .publicStyle {
            width: 720px;
        }

        .padBg {
            display: flex;
            justify-content: space-between;

            .wallpaperBtn {
                width: 135px;
                display: block;
            }
        }

        .demo-upload {
            text-align: center;
            border: 1px solid transparent;
            border-radius: 4px;
            background: #fff;
            position: relative;
            line-height: normal;
            margin-top: 15px;
            height: 337px;
            width: 595px;

            img {
                max-width: 100%;
                max-height: 100%;
                border-radius: 4px;
            }
        }

        .demo-upload-cover {
            display: none;
            position: absolute;
            top: 0;
            bottom: 0;
            left: 0;
            right: 0;
            background: rgba(0, 0, 0, .6);
        }

        .demo-upload:hover .demo-upload-cover {
            display: block;
        }

        .demo-upload-cover i {
            position: absolute;
            top: 50%;
            color: #fff;
            font-size: 25px;
            cursor: pointer;
            margin: 0 2px;
        }

        .noData {
            border: 1px dashed #d7dde4;
            border-radius: 4px;
            margin-top: 15px;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            padding: 30px 0;
            width: 595px;
            height: 337px;
            box-sizing: border-box;

            img {
                margin: 0 auto;
                width: 50px;
                border-radius: 4px
            }

            .text {
                color: #9ea7b4;
            }
        }
    }
}

#currentScene {
    position: relative;
    z-index: 999;
}</style>