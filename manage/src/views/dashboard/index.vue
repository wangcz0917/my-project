<template>
     <div id="index-main"></div>
    <!-- <div class="dashboard">
        <Row :gutter="16">
            <Col :span="4">
                <Card>
                    <p slot="title">基本情况</p>
                </Card>
            </Col>
            <Col :span="4">
                <Card>
                    <p slot="title">当前状态</p>
                    <EchartStatus :chartData='indexData'></EchartStatus>
                </Card>
            </Col>
            <Col :span="16">
                <Card>
                    <p slot="title">使用率分析</p>
                    <span slot="extra" @click.prevent="">
                        <Date-picker type="year" placeholder="选择年" style="width: 100px" size="small"></Date-picker>
                    </span>
                </Card>
            </Col>
        </Row>
        
    </div> -->
</template>

<script>
// import EchartStatus from '../../components/echarts/EchartStatus'
export default {
    // components:{
    //     EchartStatus
    // },
    data(){
        return {
            indexData:null
        }
    }
}
</script>
<style lang="less" scoped>
#index-main {
  height: 100%;
  width: 100%;
  background: url("../../images/item/index-backgroud.png") no-repeat top center;
  background-size: 100% 100%;

}
</style>