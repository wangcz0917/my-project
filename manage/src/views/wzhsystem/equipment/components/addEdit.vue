<!--  -->
<template>
  <div class="">
    <Modal id="equipment_layer"
           v-model="layerState"
           :title="titleText=='edit' ? '编辑' : '添加'"
           :mask-closable="false"
           @on-cancel="closeFc"
           >
      <Form ref="formValidate"
            class="form_box"
            :model="formValidate"
            :rules="ruleValidate"
            :label-width="92">
        <FormItem label="图标："
                  prop="img">
          <div class="demo-upload-list"
               v-for="(src, index) in visibleFile"
               :key="index">
            <div>
              <img :src="src"
                   class="view_img" />
              <div class="demo-upload-list-cover">
                <!-- <Icon
                  type="ios-eye-outline"
                  @click.native="handleView(src)"
                ></Icon> -->
                <Icon type="ios-trash-outline"
                      @click.native="handleRemove(index)"></Icon>
              </div>
            </div>
          </div>
          <Upload
                  action
                  type="drag"
                  ref="upload"
                  accept="image/gif, image/jpeg, image/jpg, image/png, image/svg"
                  :format="['jpg', 'jpeg', 'png', 'gif', 'svg']"
                  style="display: inline-block; width: 58px"
                  :before-upload="handleUpload">
            <div style="width: 58px; height: 58px; line-height: 58px">
              <Icon type="ios-camera"
                    size="20"></Icon>
            </div>
          </Upload>
        </FormItem>
        <FormItem label="设备名称："
                  prop="nodeName">
          <Input v-model.trim="formValidate.nodeName"
                 placeholder="请输入设备名称"></Input>
        </FormItem>
      </Form>
      <div slot="footer">
        <Button type="text"
                @click="closeFc">取消</Button>
        <Button type="primary"
                :loading="loading"
                @click="pubModalOk">确定</Button>
      </div>
    </Modal>
    <!-- 图片预览 -->
    <Modal title="图片预览"
           v-model="visible"
           class="preloading_img">
      <img :src="imgUrl"
           v-if="visible"
           style="width: 100%">
    </Modal>
  </div>
</template>

<script>
//这里可以导入其他文件（比如：组件，工具js，第三方插件js，json文件，图片文件等等）
//例如：import 《组件名称》 from '《组件路径》';
import axios from 'axios'
export default {
  //import引入的组件需要注入到对象中才能使用
  components: {},
  props: {
    value: {
      type: Boolean,
      default: true,
    },
    titleText: {
      type: String,
      default: 'add',
    },
    editObj: {
      type: Object
    }
  },
  data () {
    //这里存放数据
    return {
      layerState: false,
      visibleFile: [],//回显图标
      formValidate: { //上传数据集合
        pkid: "",
        img: [],
        nodeName: ''
      },
      visible: false,//是否展示预览图片
      imgUrl: "",//预览图片展示路径

      ruleValidate: {
        nodeName: [
          { required: true, message: "请填写设备名称", trigger: "blur" },
          { max: 20, message: '最多输入20个字符', trigger: 'blur' },
        ]
      },
      //防止快速点击
      loading:false,
    };
  },
  //监听属性 类似于data概念
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  //监控data中的数据变化
  watch: {
    layerState (newV, oldV) {
      if (!newV) {
        this.$emit("input", false)
      }
    }
  },
  //方法集合
  methods: {
    closeFc () {// 弹窗关闭事件
      this.$emit("input", false)
    },
    //图片预览
    handleView (url) {
      this.imgUrl = url;
      this.visible = true;
    },
    //删除图片
    handleRemove (index) {
      this.formValidate.img.splice(index, 1);
      this.visibleFile.splice(index, 1);
    },
    pubModalOk () {//确定事件
      //  console.log(this.formValidate)
      this.$refs["formValidate"].validate(async valid => {
        if (valid) {
          this.loading = true;
          let img = await this.upFileToServer();

          //当用户没有更换图片且为编辑状态时则选择后台所传的图片
          if (!img && this.titleText === 'edit') img = this.formValidate.img[0];
          let url = this.titleText === "edit"
            ? "/admin/publicNode/update"

            : "/admin/publicNode/add";
          const { pkid, nodeName } = this.formValidate;
          if (!img) {
            this.loading = false;
            this.$Message.error('请上传图标');
            return
          }
          if (this.titleText === 'edit') {
            if (img.indexOf('http:') > -1 || img.indexOf('https:') > -1
            ) {
              img = img.split(this.userImgUrl)[1]
            }
            img = img.split('?')[0]
          }
          const res = await this.$app.post(url, {
            pkid,
            img,
            nodeName
          });

          if (res.data.code == 0) {
            this.loading = true;
            this.$Message.success("保存成功");
            this.$emit('onOk')
          } else {
            this.$Message.error(res.data.msg);
          }

          this.loading = false;
        }
      });
    },
    //将file文件转换为blob
    filetoUrl (file) {
      let url = null;
      if (window.createObjectURL != undefined) {
        url = wirunndow.createObjectURL(file);
      } else if (window.URL != undefined) {
        url = window.URL.createObjectURL(file);
      } else if (window.webkitURL != undefined) {
        url = window.webkitURL.createObjectURL(file);
      }
      return url;
    },
    //文件上传阻止默认上传，设置手动上传点
    handleUpload (file) {
      let fileUrl = this.filetoUrl(file);
      if (this.visibleFile.length > 0) {
        this.$set(this.formValidate.img, 0, file)
        this.$set(this.visibleFile, 0, fileUrl)
      } else {
        this.formValidate.img.push(file);
        this.visibleFile.push(fileUrl);
      }
      return false;
    },
    //图片上传
    async upFileToServer () {
      const fromData = new FormData();
      fromData.append("file", this.formValidate.img[0]);
      const { data } = await this.$app.post('/file/uploadMeetingImg?rand=' + Math.random(), fromData).catch(ero => {
        this.$Message.error("图片上传失败");
      })

      // const { data } = axios.request({
      //   method: 'POST',
      //   url,
      //   data,
      //   headers: {
      //     'Content-Type': 'multipart/form-data'
      //   }
      // })
      // const { data } = await self.$uploadFile(
      //   "/admin/file/upload",
      //   fromData
      // ).catch(erro => {
      //   this.$Message.error("图片上传失败");
      // });
      return data.data;
    },
  },
  //生命周期 - 创建完成（可以访问当前this实例）
  created () { },
  //生命周期 - 挂载完成（可以访问DOM元素）
  mounted () {
    this.layerState = this.value// 初始化传值
    if (this.titleText == 'edit') {
      const editImgUrl = this.editObj.uploadUrl + this.editObj.img + '?' + (Math.random() * 10).toFixed(4);
      this.formValidate.img.push(editImgUrl)
      this.visibleFile.push(editImgUrl)
      this.formValidate.nodeName = this.editObj.nodeName
      this.formValidate.pkid = this.editObj.pkid
    }
  },
};
</script>
<style lang='less' scoped>
//@import url(); 引入公共css类
#equipment_layer {
  .form_box {
    .ivu-form-item-content {
      & > div {
        display: inline-block;
        position: relative;
        .demo-upload-list-cover {
          box-sizing: border-box;
          opacity: 0;
          overflow: hidden;
          width: 58px;
          height: 58px;
          position: absolute;
          border-radius: 5px;
          left: 0;
          top: 0;
          font-size: 0;
          text-align: center;
          color: rgb(216, 216, 216);
          line-height: 80px;
          background-color: rgba(0, 0, 0, 0.6);
          &:hover {
            opacity: 1;
          }
          & > i {
            text-align: center;
            font-size: 16px;
            display: inline-block;
            width: 50%;
          }
        }
        .view_img {
          width: 58px;
          height: 58px;
          border-radius: 5px;
        }
      }
    }
  }
}
</style>
