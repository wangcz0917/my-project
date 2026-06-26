<style lang="less">
  .frame {
    width: 100%;
    height: 100%;
    background: #fff;
    .headButton{
      padding: 1%;
    }
    .headButton>button{
      margin-right: 0.5%;
    }
    .content{
      display: flex;
      text-align: center;
      padding: 0.5% 0;
      line-height: 3em;
      border-bottom: 1px solid #e9e9e9;
    }
    .genre{
      display: flex;
      text-align: center;
      line-height: 3em;
      padding: 0.5% 0;
      background: #f8f8f9;
    }
    .id{
      font-weight: bold;
      width: 14%;
      text-align: left;
      margin-left: 1%;
    }
    .state{
      width: 8%;
      height: 3em;
    }
    .hostType{
      width: 8%;
      height: 3em;
    }
    .configuration{
      width: 24%;
      height: 3em;
    }
    .IPAddress{
      width: 8%;
      height: 3em;
    }
    .mac{
      width: 8%;
      height: 3em;
    }
    .operation{
      width: 30%;
      height: 3em;
    }
    .table{
      border-top: 1px solid #e9e9e9;
      border-bottom: 1px solid #e9e9e9;
      width: 100%;
      height: 85%;
    }
    .page{
      height: 4.5em;
      line-height: 4.5em;
      float: right

    }
    .pagetit{
      float: left;
      margin: 2em 0 0 1em;
    }
  }

</style>
<template>
  <div class="frame">
    <div class="headButton">
      <Button type="primary" icon="power">开机</Button>
      <Button type="error" icon="power">关机</Button>
      <Button type="warning" icon="refresh">重启</Button>
    </div>
    <div></div>
    <div class="table">
      <div class="genre" style="border-bottom: 1px solid #e9e9e9;">
        <Checkbox
            :indeterminate="indeterminate"
            :value="checkAll"
            @click.prevent.native="handleCheckAll"
            class="id">ID/实例</Checkbox>
        <div class="state">状态</div>
        <div class="hostType">主机类型</div>
        <div class="configuration">配置</div>
        <div class="IPAddress">IP地址类型</div>
        <div class="mac">MAC</div>
        <div class="operation">操作</div>
    </div>
    <CheckboxGroup class="check" v-model="checkAllGroup" @on-change="checkAllGroupChange">
      <div class="content">
        <Checkbox class="id" label="鲁迅"></Checkbox>
        <div class="state"><Icon type="play" color="#19be6b"></Icon>  运行中</div>
        <div class="hostType">标准类型</div>
        <div class="configuration">横眉冷对千夫指</div>
        <div class="IPAddress">127.168.11.44</div>
        <div class="mac">00:00:00:00</div>
        <div class="operation">
          <Button type="primary">备份</Button>
          <Button type="warning">还原</Button>
          <Button type="primary" icon="ios-reverse-camera-outline">快照</Button>
          <Button type="error" icon="ios-trash-outline">删除</Button>
        </div>
      </div>
      <div class="content">
        <Checkbox class="id" label="周树人"></Checkbox>
        <div class="state"><Icon type="stop" color="#ed3f14"></Icon> 停止中</div>
        <div class="hostType">标准类型</div>
        <div class="configuration">横眉冷对千夫指</div>
        <div class="IPAddress">127.168.11.44</div>
        <div class="mac">00:00:00:00</div>
        <div class="operation">
          <Button type="primary">备份</Button>
          <Button type="warning">还原</Button>
          <Button type="primary" icon="ios-reverse-camera-outline">快照</Button>
          <Button type="error" icon="ios-trash-outline">删除</Button>
        </div>
      </div>
      <div class="content">
        <Checkbox class="id" label="周作人"></Checkbox>
        <div class="state"><Icon type="pause" color="#ff9900"></Icon> 已暂停</div>
        <div class="hostType">标准类型</div>
        <div class="configuration">横眉冷对千夫指</div>
        <div class="IPAddress">127.168.11.44</div>
        <div class="mac">00:00:00:00</div>
        <div class="operation">
          <Button type="primary">备份</Button>
          <Button type="warning">还原</Button>
          <Button type="primary" icon="ios-reverse-camera-outline">快照</Button>
          <Button type="error" icon="ios-trash-outline">删除</Button>
        </div>
      </div>
    </CheckboxGroup>
    </div>
    <div class='pagetit'>以选<span>0</span>项,共<span>19</span>项</div>
    <Page class="page" :total="100" show-sizer></Page>
  </div>
</template>
<script>
export default {
        data () {
            return {
                indeterminate: true,
                checkAll: false,
                checkAllGroup: ['周树人', '鲁迅']
            }
        },
        methods: {
            handleCheckAll () {
                if (this.indeterminate) {
                    this.checkAll = false;
                } else {
                    this.checkAll = !this.checkAll;
                }
                this.indeterminate = false;

                if (this.checkAll) {
                    this.checkAllGroup = ['周树人', '鲁迅', '周作人'];
                } else {
                    this.checkAllGroup = [];
                }
            },
            checkAllGroupChange (data) {
                if (data.length === 3) {
                    this.indeterminate = false;
                    this.checkAll = true;
                } else if (data.length > 0) {
                    this.indeterminate = true;
                    this.checkAll = false;
                } else {
                    this.indeterminate = false;
                    this.checkAll = false;
                }
            }
        }
    }
</script>

