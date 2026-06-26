<style lang="less">
    .iconList{ padding:10px 0;
        img{ height:55px;}
    }
    .relationImg{ height:55px; }
</style>

<template>
    <div>
      <Row>
          <Card>
              <p slot="title">
                <Icon type="ios-list"></Icon> 编辑终端图标信息
              </p>

            <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                <FormItem label="图标名称：" prop="iconName">
                    <Input v-model.trim="step.iconName" type="text" placeholder="请输入图标名称"></Input>
                </FormItem>

                <FormItem label="图标类型：">
                    <RadioGroup v-model.trim="step.iconType">
                        <Radio label="未启动">未启动</Radio>
                        <Radio label="运行中">运行中</Radio>
                        <Radio label="故障中">故障中</Radio>
                        <Radio label="禁用">禁用</Radio>
                    </RadioGroup>
                </FormItem>

                <FormItem label="关联图标：">
                    <Button type="primary" @click="addRelation" v-if="iconShow">添加关联</Button>
                    <img class="relationImg" :src="imgurl" @click="addRelation" v-else>
                </FormItem>

                <FormItem label="图标文件：">
                    <img :src="iconImg">
                </FormItem>

                <FormItem label="上传图标：">
                    <Upload multiple type="drag" action="//jsonplaceholder.typicode.com/posts/">
                        <div style="padding: 20px 0">
                            <Icon type="ios-cloud-upload" size="52" style="color: #3399ff"></Icon>
                            <p>点击或拖拽文件进行上传</p>
                        </div>
                    </Upload>
                </FormItem>

                <FormItem label="是否默认：">
                    <i-switch v-model.trim="step.iconDefault">
                        <span slot="open">是</span>
                        <span slot="close">否</span>
                    </i-switch>
                </FormItem>

                <FormItem label="排序：">
                    <InputNumber v-model.trim="step.orderId" :min="1"></InputNumber>
                </FormItem>

                <FormItem label="">
                    <Button @click="handleBack" style="width:100px; ">取消</Button>
                    <Button @click="handleSubmit" style="width:100px;margin-left:20px;" type="primary">保存</Button>
                </FormItem>

            </Form>

            <!--关联图标提示框-->
            <Modal :mask-closable="false" v-model.trim="modal2" width="600">
              <p slot="header" style="color:#57c5f7;text-align:center">
                <Icon type="checkmark-round"></Icon>
                <span>选择图标</span>
              </p>
              <div style="text-align:center">
                <Row>
                    <Col v-for="(item, index) in nodeicon" :key="index" span="6" :xs="10" :sm="8" :md="6" :lg="6" class="iconList" >
                        <img :src="item.url" @click="choose(index)"/>
                        <p>{{item.name}}</p >
                    </Col>
                </Row>
              </div>
              <div slot="footer">
                <Button type="text" size="large" @click="editNo">取消关联</Button>
              </div>
            </Modal>
          </Card>
        </Row>
    </div>
</template>

<script>
export default {
    data () {
        return {
            iconImg:"src/images/node/1478739265img.png",//默认图标文件
            iconShow: true,////是否显示添加的关联图标
            imgurl: "",//存储添加的关联图标路径
            //图标列表
            nodeicon: [
                {
                    name: "1478739265img",
                    url : "src/images/node/1455681177img.png"
                },
                {
                    name: "1478739265img",
                    url : "src/images/node/1478739265img.png"
                },
                {
                    name: "1478739265img",
                    url : "src/images/node/1478739275img.png"
                },
                {
                    name: "1478739265img",
                    url : "src/images/node/1478739297img.png"
                },
                {
                    name: "1478739265img",
                    url : "src/images/node/1478739355img.png"
                }
            ],
            modal2: false,//隐藏，显示关联图标提示框
            step: {
                iconName:"",
                iconType:"未启动",
                iconDefault:"",
                orderId: 1,
            },
            stepRules: {
                iconName: [
                    { required: true, message: '请输入图标名称', trigger: 'blur' }
                ]
            }
        };
    },
    methods: {
        handleSubmit () {
            this.$refs['step'].validate((valid) => {
                if (valid) {
                    this.$router.push({
                        name: 'system-icon'
                    });
                }
            });
        },
        handleBack () {
          this.$router.push({
              name: 'system-icon'
          });
        },
        //关联图标事件
        addRelation () {
            this.modal2 = true;
        },
        //取消关联事件
        editNo () {
            this.modal2 = false;
        },
        //获取关联图标
        choose (index) {
            this.imgurl = this.nodeicon[index].url;
            this.iconShow = false;
            this.modal2 = false;
        }
    }
};
</script>
