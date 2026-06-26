<template>
  <div>
    <div v-if="isShowLog">
      <sysloglist v-if="user == '系统管理员'"></sysloglist>
      <otherloglist v-else></otherloglist>
    </div>
  </div>
</template>

<script>
  import sysloglist from "@/views/wzhlog/sysloglist.vue";
  import otherloglist from "@/views/wzhlog/otherloglist.vue";
  import Cookies from 'js-cookie';

  export default {
    name: "loglist",
    components: {
      sysloglist,
      otherloglist,
      Cookies
    },
    data() {
      return {
        user: "", // 当前登陆用户名称
        isShowLog:false,    // 是否显示日志，防止多次请求日志
      }
    },
    mounted(){
      this.user = Cookies.get('user');
      this.isShowLog = true;
    }
  }
</script>

<style scoped>

</style>
