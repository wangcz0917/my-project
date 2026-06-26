<template>
    <div>
        <Row>
            <Card>
                <p slot="title">
                    <Icon type="ios-list"></Icon> {{ headTitle }}
                </p>
                <Row>
                    <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
                        <FormItem label="标题：" prop="mTitle">
                            <Input v-model.trim="step.mTitle" type="text" placeholder="请输入标题" />
                        </FormItem>

                        <FormItem label="内容：" prop="mContent">
                            <Input v-model.trim="step.mContent" type="textarea" :autosize="{ minRows: 4 }"
                                placeholder="请输入内容" />
                        </FormItem>
                        <FormItem label="类型：">
                            <Select v-model.trim="step.mType" placeholder="请选择类型">
                                <Option v-for="item in typeList" :value="item.value" :key="item.value">{{ item.label }}
                                </Option>
                            </Select>
                        </FormItem>
                        <FormItem label="通知用户：">
                        <RadioGroup v-model.trim="noticeType" @on-change="changeNotice">
                            <Radio :label="1">
                                <span>所有人</span>
                            </Radio>
                            <Radio :label="2">
                                <span>选择组织人员</span>
                            </Radio>
                            <Radio :label="3">
                                <span>选择场景人员</span>
                            </Radio>
                            <Radio :label="4">
                                <span>选择分组人员</span>
                            </Radio>
                        </RadioGroup>
                    </FormItem>
                        <FormItem label="组织：" v-if="noticeType == 2">
                            <Select v-model="step.roomNo" placeholder="请选择组织">
                                <Option v-for="item in roomList" :value="item.roomNo" :key="item.roomNo">{{ item.roomName }}
                                </Option>
                            </Select>
                        </FormItem>
                        <FormItem label="场景：" v-if="noticeType == 3">
                            <Select v-model="step.situationId" placeholder="请选择场景">
                                <Option v-for="item in sceneList" :value="item.pkid" :key="item.pkid">{{ item.situationName
                                }}</Option>
                            </Select>
                        </FormItem>
                        <FormItem label="人员分组：" v-if="noticeType == 4">
                            <Select v-model="step.usergroupId" placeholder="请选择人员分组">
                                <Option v-for="item in groupList" :value="item.pkid" :key="item.pkid">{{ item.gName }}
                                </Option>
                            </Select>
                        </FormItem>
                        <FormItem label="" class="last-item-btn">
                            <Button @click="handleBack" style="width:100px;">返回</Button>
                            <Button @click="handleSubmit" style="width:100px;margin-left:20px;" type="primary">保存</Button>
                        </FormItem>

                    </Form>
                </Row>
            </Card>
        </Row>
    </div>
</template>

<script>

export default {
    data() {
        return {
            headTitle: "添加消息",
            noticeType:1,
            step: {
                mTitle: '',
                mContent: "",
                mType: 1,
                roomNo: '', // 已选下拉框数
                situationId: '',
                usergroupId: '',
            },
            typeList: [
                {
                    value: 1,
                    label: '系统消息'
                },
                {
                    value: 2,
                    label: '普通消息'
                },
            ],
            roomList: [],
            groupList: [],
            sceneList: [],
            pageNo: null,
            pageSize: null,
            stepRules: {
                mTitle: [
                    { required: true, message: '请输入标题', trigger: 'blur' },
                    { type: 'string', max: 100, message: '最多100字', trigger: 'blur' },
                    { trigger: 'blur', validator: this.$misc.validateInput },
                ],
                mContent: [
                    { required: true, message: '请输入内容', trigger: 'blur' },
                    { type: 'string', max: 255, message: '最多255字', trigger: 'blur' },
                ]
            }
        };
    },
    mounted() {
        this.step.pkid = this.$route.query.id;
        if (this.step.pkid) {
            this.headTitle = "修改信息"
            this.$app.post('/mqtt/imqttMessage', this.step).then(res => {
                this.step = res.data.data
            })
        }
        this.getRoomList()
        this.getUserGroupList()
        this.getSituationList()
    },
    methods: {

        handleSubmit() {
            let that = this
            this.$refs['step'].validate((valid) => {
                if (valid) {
                    // 修改
                    if (this.step.pkid) {
                        that.$app.post("/mqtt/updateIMqttMessage", that.step).then(res => {
                            if (res.data.code == 0) {
                                that.$Message.success("修改成功");
                                that.$router.push({
                                    name: 'message-list'
                                });
                            } else {
                                that.$Message.error(res.data.msg)
                            }
                        });
                    } else {
                        // 添加
                        that.$app.post("/mqtt/saveIMqttMessage", that.step).then(res => {
                            if (res.data.code == 0) {
                                that.$Message.success("保存成功");
                                that.$router.push({
                                    name: 'message-list'
                                });

                            } else {
                                that.$Message.error(res.data.msg)
                            }
                        });
                    }

                }
            });
        },
        // 获取分组
        getUserGroupList() {
            this.$app.post("/klk/imqttUserGroupList", {}).then(res => {
                if (res.data.code == 0) {
                    this.groupList = res.data.data.records
                } else {
                    this.$Message.error(res.data.msg)
                }
            })
        },
        // 获取场景
        getSituationList() {
            const params = {
                pageNo: this.pageNo,
                pageSize: this.pageSize,
                controlSwitch:1
            }
            this.$app.post("klk/imqttABSituationList", params).then(res => {
                if (res.data.code == 0) {
                    this.sceneList = res.data.data.records
                }
            })
        },
        // 获取组织
        getRoomList() {
            this.$app.post("/boardroom/findBoardRoomAll")
                .then((response) => {
                    if (response.data.code == 0) {
                        this.roomList = response.data.data;
                    }
                })
                .catch((response) => {
                    //console.log(response);
                });
        },
        changeNotice(){
            if(this.noticeType == 1) {
                this.step.roomNo = ''
                this.step.situationId = ''
                this.step.usergroupId=''
            } else if(this.noticeType == 2){
                this.step.situationId = ''
                this.step.usergroupId=''
            } else if(this.noticeType == 3){
                this.step.roomNo = ''
                this.step.usergroupId=''
            } else if(this.noticeType == 4){
                this.step.roomNo = ''
                this.step.situationId = ''
            }
        },
        handleBack() {
            this.$router.push({
                name: 'message-list'
            });
        },
    }
};
</script>
