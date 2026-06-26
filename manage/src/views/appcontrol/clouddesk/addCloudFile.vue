<template>
    <div>
        <Row>
            <Card>
                <p slot="title">
                    <Icon type="ios-list"></Icon>
                    {{ pageTitle }}
                </p>
                <Row>
                    <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">
                        <FormItem label="场景名称：" prop="situationId">
                            <Select v-model="step.situationId"  clearable @on-change="getSituationList"
                                placeholder="请选择查看的场景">
                                <Option v-for="item in sceneList" :value="item.pkid" :key="item.pkid">{{item.situationName}}
                                </Option>
                            </Select>
                        </FormItem>
                        <FormItem label="选择文件：" prop="files">
                            <Upload-files name="资料" :multiple="multiple" ref="upload"
                                v-model.trim="step.files" @onRemove="editRemobeFile" @beforeUpload="handleUpload"
                                :editData='uploadEdit' :fileHeight="61" :initial="true" :maxSize="1000000"></Upload-files>
                        </FormItem>
                        <FormItem label="" class="last-item-btn">
                            <Button @click="handleBack" style="width:100px;">返回</Button>
                            <Button @click="handleSubmit" style="width:100px;margin-left:20px;" :loading="modal_loading"
                                type="primary">保存
                            </Button>
                        </FormItem>
                    </Form>
                </Row>
            </Card>
        </Row>
    </div>
</template>
<script>
import UploadFiles from '@/components/upload-files/upload-files';
//验证文件
const validateDatums = (rule, value, callback) => {
    if (value.length == 0 && rule.required) {
        callback(new Error('请选择文件'));
    } else {
        callback();
    }
};
export default {
    components: {
        UploadFiles
    },
    data() {
        return {
            pageTitle: "添加云盘文件",
            modal_loading: false,
            multiple: true, //是否上传多个文件 默认true
            uploadEdit: {},//编辑数据
            filesObj: {},//本地存储的影像集合（显示）
            postfiles: {},//本地存储的影像集合（上传）
            isEditRemoveFile: false,
            step: {
                files: new Array(),
                names: []
            },
            stepRules: {
                files: [
                    { required: true, trigger: 'blur', validator: validateDatums }
                ]
            },
            sceneList:[], //场景列表
        }
    },
    mounted(){
        this.getSituationList()
    },
    getMeetingRoomNo() {
            return this.$store.state.app.meetingRoomNo;
        },
    methods: {
        handleUpload(file, files) {
            // 选择文件后 这里判断文件类型 保存文件 自定义一个keyid 值 方便后面删除操作
            if (this.multiple) {
                let keyID = Math.random().toString().substr(2);
                file["keyID"] = keyID;
                this.step.files.push(file);
                this.step.names.push({ name: file.name.split(".")[0] });
            } else {
                this.step.isEditRemoveFile = true;
                this.step.files = [];
                this.step.files.push(file);
            }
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
                    this.step.situationId = this.$route.query.id;
                }
            })
        },
        editRemobeFile(i) {
            this.step.files.splice(i, 1);
            if ((this.multiple == false)) {
                this.step.isEditRemoveFile = true;
            }
        },
        handleBack() {
            this.$router.push({
                name: 'cloud-desk'
            });
        },
        // 通知文件刷新
        sendNotice() {
            this.$app.sendNotice({ param: 'mqtt_file_reload',situationId:this.step.situationId}).then(res => {
                if (res.data.code == 0) {
                    console.log("已通知客户端")
                }
            })
        },
        handleSubmit() {
            this.$refs['step'].validate(valid => {
                if (valid) {
                    this.modal_loading = true
                    let formData = new FormData();
                    formData.append('situationId', this.step.situationId);
                    formData.append('imqttFiles', JSON.stringify(this.step.names)); //上传附件name,数组必须用JSON.stringify
                    for (let i = 0; i < this.step.files.length; i++) {
                        formData.append('files', this.step.files[i]); //上传附件文件
                    }
                    this.$app.post("mqtt/saveIMqttFile", formData).then(res => {
                        if (res.data.code == 0) {
                            this.modal_loading = false
                            this.$Message.success('添加成功');
                            this.sendNotice()
                            this.handleBack()
                        } else {
                            this.$Message.error(res.data.msg)
                        }
                    })
                }
            })

        }
    }
}
</script>