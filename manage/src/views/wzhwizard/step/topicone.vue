<template>
    <div class="step-div">
        <div class="step-header-con">
            <!--<h2>单议题</h2>-->
        </div>

        <Form class="topic-form" ref="topic" :model="topic" :rules="topicRules" :label-width="100">

            <FormItem label="议题名称：" prop="title">
                <Input v-model.trim="topic.title" type="text" placeholder="请输入议题名称"/>
            </FormItem>

            <FormItem label="议题内容：" prop="content">
                <Input v-model.trim="topic.content" type="textarea" :autosize="{minRows: 4, maxRows: 7}" placeholder="请输入议题内容" />
            </FormItem>

            <div class="wizardBottom">
                <Button @click="handleSubmit('prev')" type="primary">上一步</Button>
                <Button @click="handleSubmit('next')" style="float:right;" type="primary">下一步</Button>
            </div>

        </Form>

    </div>
</template>

<script>
  // 议题名称特殊字符验证
  const topicNameVerify = (rule, value, callback) => {
    if(/["\\/'“”‘\\/<>]/im.test(value)) {
      return callback(new Error("包含特殊字符"));
    }else{
      return callback();
    }
  };
    export default {
        props: ["stepNum"],
        data () {
            return {
                modal_loading:false,
                topicFromTitle: "添加议题",
                topic: {
                    pkid:null,
                    tType:null,
                    title:null,
                    content: '',
                    topicTypeArray: new Array(),
                    meetingId:this.$store.state.app.navigationMeetingId

                },
                topicRules: {
                    topicTypeArray:[
                        {required: true, message: '请选择议题类型', trigger: 'blur',type: 'array'}
                    ],
                    title: [
                        { required: true, message: '请输入议题名称', trigger: 'blur' },
                        {trigger: 'blur', validator: topicNameVerify},
                        { type: 'string', max: 100, message: '最多100字', trigger: 'blur'}
                    ],
                    company: [
                        { type: 'string', max: 100, message: '最多100字', trigger: 'blur'}
                    ],
                    content:[
                        { type: 'string', max: 200, message: '最多200字', trigger: 'blur'}
                    ]
                }
            };
        },
        methods: {
            handleSubmit (num) {

                if(num == "next"){
                    this.$refs['topic'].validate((valid) => {

                        if (valid) {

                            //获取选中的会议类型
                            this.topic.tType = this.topic.topicTypeArray[this.topic.topicTypeArray.length - 1];

                            this.$app.post("/navigation/topic/add", this.topic).then(res => {

                                if(res.data.code == 0){

                                    //跳转到指定位置
                                    this.goBack(num);

                                }else{
                                    this.$Message.error(res.data.msg);
                                }
                            });

                        }
                    });

                }else{
                    this.goBack(num);
                }
            },

            goBack(num){

                //跳转到指定位置
                let stepTemp=this.$store.state.app.wizardStepNumTemp;
                if(stepTemp>this.stepNum){
                    //事件监听到父级执行
                    this.$emit("submitFun",stepTemp);
                }
                else{
                    //事件监听到父级执行
                    this.$emit("submitFun",num);
                }
            }
        },
        mounted () {

            this.$app.post("/navigation/topic/defaultInfo",{"meetingId":this.$store.state.app.navigationMeetingId}).then(res => {

                if(res.data.code == 0){

                    this.topic = {
                        pkid:res.data.data.pkid,
                        tType:res.data.data.tType,
                        title:res.data.data.title,
                        content: res.data.data.content,
                        topicTypeArray:res.data.data.topicTypeArray,
                        meetingId:this.$store.state.app.navigationMeetingId
                    };
                }
            });
        }
    };
</script>
