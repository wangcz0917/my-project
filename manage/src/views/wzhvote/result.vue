<template>
  <div class="voteResult h100">
    <Card shadow="" class="h100">
    <Row v-if="isRefreshView">
        <Col span="12" style="padding-right:10px;">
            <div class="chartBox">
                <p class="chartTitle">
                    <Icon type="android-map"></Icon>
                    柱状图
                </p>
                <div class="data-source-row" style="height:580px">
                    <visite-volume v-if="loadingFlag" :dataItem="dataItem" :dataHistory="dataHistory"></visite-volume>
                </div>
              </div>
        </Col>
        <Col span="12" style="padding-left:10px">
            <div class="chartBox">
              <p class="chartTitle">
                    <Icon type="android-map"></Icon>
                    饼状图
                </p>
                <div class="data-source-row" style="height:580px">
                    <data-source-pie v-if="loadingFlag"  :dataItem="dataItem" :dataHistory="dataHistory"></data-source-pie>
                </div>
            </div>
        </Col>
    </Row>
    <div class="btnList">
      <Button type="primary" @click="getVoteResult(true)">刷新</Button>
      <Button @click="backList">返回</Button>
    </div>
    </Card>
  </div>
</template>
<script>
    import visiteVolume from './result-zhu.vue';
    import dataSourcePie from './result-bing.vue';
    export default {
        components: {
            visiteVolume,
            dataSourcePie
        },
        data () {
            return {
              dataItem:[],
              dataHistory:[],
              loadingFlag: false,
              isRefreshView: true
            }
        },
        methods: {
            getRandomColor() {
              const r = Math.floor(Math.random() * 256);
              const g = Math.floor(Math.random() * 256);
              const b = Math.floor(Math.random() * 256);
              return `rgb(${r}, ${g}, ${b})`;
            },
            getVoteResult(isRefresh){
              if (isRefresh) {
                this.isRefreshView = false;
              }
              this.voteID= this.$route.query.id;
              this.$app.post("/vote/findVoteItem",{
                "voteId": this.voteID,
              }).then(res => {
                if(res.data.code == 0) {
                  let listText = [];
                  
                  res.data.data.map((item)=>{
                    item.itemStyle = {};
                    item.itemStyle.normal = {};
                    item.itemStyle.normal.color = this.getRandomColor();
                    item.name = item.itemName;
                    item.value = item.voteCount;
                    listText.push(item.itemName);
                  })

                  this.dataItem = listText;
                  
                  this.dataHistory = res.data.data;

                  this.loadingFlag = true;
                  if (isRefresh) {
                    this.isRefreshView = true;
                    this.$Message.success("刷新成功！");
                  }
                }
              })
            },
            //添加
            addVote(){
              this.$router.push({
                  name: 'vote_edit'
              });
            },
            backList(){
                this.$router.push({name:"vote-list"});
            },
        },
        created() {
          this.getVoteResult();
        }
    }
</script>
<style lang="less" scoped>
.voteResult{
  position: relative;
  .chartBox{
    border: 1px solid #ddd;
    border-radius: 4px;
  }
  .chartTitle{
    color: #1c2438;
    font-weight: 700;
    padding: 14px 16px;
  }
  .btnList{
   position: absolute; bottom: 16px; right: 16px; display:flex; align-items:center; justify-content:flex-end;
     button {
      width: 100px;
      margin-left: 20px;
    }
  }
}
  
</style>
