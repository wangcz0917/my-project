<style lang="less">
// @import "./login.less";
</style>

<template>
  <div class="login">
    <Spin size="large" fix>
      <Icon
        type="load-c"
        size="18"
        class="demo-spin-icon-load"
        v-show="spinShow"
      ></Icon>
      <div>{{ text }}</div>
    </Spin>
  </div>
</template>

<script>
import Cookies from "js-cookie";
export default {
  data() {
    return {
      spinShow: true,
      text: "登录信息获取中",
    };
  },
  created() {
  },
  methods: {},
  computed: {
    userImgUrl() {
      return this.$store.state.app.userImgUrl;
    },
  },
  watch: {},
  mounted() {
    let str = window.location.href;
    if (str.indexOf("?") > -1) {
      let arr = str.split("?")[1].split("&"); //先通过？分解得到？后面的所需字符串，再将其通过&分解开存放在数组里
      let obj = {};
      for (let i of arr) {
        obj[i.split("=")[0]] = i.split("=")[1]; //对数组每项用=分解开，=前为对象属性名，=后为属性值
      }
      // console.log(obj);
      if (obj["userName"]&&obj["token"]) {
        this.$app
          .post("/login_user_code", { userName: obj["userName"],token: obj["token"] })
          .then((res) => {
            if (res.data.code == 0) {
              // Cookies.set("setUserId", res.data.data.userId);
              sessionStorage.setItem("setUserId", res.data.data.userId);
              sessionStorage.setItem("userEncryptLevel", res.data.data.encryptLevel);
              sessionStorage.setItem("userName", res.data.data.userName);

              localStorage.setItem("setUserIds",  res.data.data.userId);
              localStorage.setItem("userNames",  res.data.data.userName);
              // 设置头像
              let avatar = res.data.data.avatar;
              avatar = avatar == "" ? "/static/avatar.jpg" : this.userImgUrl + avatar;
              this.$store.commit("setAvator", avatar);
              this.$app.setHeader(res.data.data.authCode);
              //util.setHeader(res.data.data.authCode);
              Cookies.set("user", res.data.data.userName);
              Cookies.set("access", 0);

              //开启websocket
              if (this.$_commSocket) {
                this.$_commSocket.open();
              }
              this.$router.push({
                name: "wizard-index",
              });

            } else {
              this.$Message.error(res.data.    msg);
              this.$router.push({
                name: "login",
              });
            }
          }).catch((error) => {
            this.$Message.error("接口请求失败");
            this.$router.push({
              name: "error-500",
            });
          });
      } else {
        this.spinShow = false;
        this.text = "第三方参数错误";
      }
    } else {
      this.spinShow = false;
      this.text = "第三方参数错误";
    }

  },
};
</script>

<style>
.activationInfoClass {
  font-size: 18px;
  margin: 20px 14px;
}

.activationInfoClass > button {
  margin-left: 10px;
}

.activationInfoClass > span:first-child {
  width: 78px;
  display: inline-block;
  text-align: right;
}
</style>
