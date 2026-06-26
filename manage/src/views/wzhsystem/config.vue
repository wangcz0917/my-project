<template>
    <div>
      <Row>
          <Card>
              <p slot="title" style="height:34px;line-height:34px;">
                许可号配置
              </p>

            <Form class="step-form" ref="step" :model="step" :rules="stepRules" :label-width="100">

                <FormItem label="机器码：" prop="code">
                    <Input v-model.trim="step.code" type="text" placeholder="请输入机器码"></Input>
                </FormItem>

                <FormItem label="许可号：" prop="num">
                    <Input v-model.trim="step.num" type="text" placeholder="请输入许可号"></Input>
                </FormItem>

                <FormItem label="">
                    <Button @click="handleSubmit" style="width:100px;" type="primary">保存</Button>
                    <!-- <Button @click="handleBack" style="width:100px; margin-left:20px;">取消</Button> -->
                </FormItem>

            </Form>
          </Card>
        </Row>
    </div>
</template>

<script>
export default {
    data () {
        return {
            step: {
                code:"",//机器码
                num:""//许可号
            },
            stepRules: {
                code: [
                    { required: true, message: '请输入机器码', trigger: 'blur' }
                ],
                num: [
                    { required: true, message: '请输入许可号', trigger: 'blur' }
                ],
            }
        };
    },
    methods: {
        handleSubmit () {
            this.$refs['step'].validate((valid) => {
                if (valid) {
                	this.$Modal.confirm({
	                    title: "保存许可码",
                        content: "设置许可码中...",
	                    loading: true,
	                    onOk: () => {
	                        setTimeout(() => {
	                            this.$Modal.remove();
	                            this.$Message.success('保存成功');
	                        }, 2000);
	                    }
	                });
                }
            });
        }
        /*handleBack(){
          this.$router.push({
              name: 'user-list'
          });
        }*/
    }
};
</script>
