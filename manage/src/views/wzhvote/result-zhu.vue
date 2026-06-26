<template>
    <div style="width:100%;height:100%;" id="visite_volume_con"></div>
</template>

<script>
import echarts from 'echarts';
export default {
    name: 'visiteVolume',
    props:{
      dataItem:{
        type:Array,
        default:[],
      },
      dataHistory:{
        type:Array,
        default:[],
      }
    },
    data () {
        return {
            voteID:"",
        };
    },
    methods: {
        randomColor() {
            var rand = '#'+Math.floor(Math.random() * 0xFFFFFF).toString(16);
            if (rand.length == 7) {
                return rand;
            } else {
                return randomColor();
            }
        }
    },
    mounted () {
      let visiteVolume = echarts.init(document.getElementById('visite_volume_con'));
      let xAxisData = [];
      let data1 = [];
      let data2 = [];
      for (let i = 0; i < 20; i++) {
        xAxisData.push('类目' + i);
        data1.push((Math.sin(i / 5) * (i / 5 - 10) + i / 6) * 5);
        data2.push((Math.cos(i / 5) * (i / 5 - 10) + i / 6) * 5);
      }

      const option = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          top: 0,
          left: '2%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'value',
          splitLine:{
            lineStyle:{
              color:'#eee'
            }
          },
          boundaryGap: [0, 0.01]
        },
        yAxis: {
          type: 'category',
          data: this.dataItem,
          nameTextStyle: {
            color: '#c3c3c3'
          }
        },
        series: [
          {
            name: '访问量',
            type: 'bar',
            data:this.dataHistory
          }
        ]
      };

      visiteVolume.setOption(option);

      window.addEventListener('resize', function () {
        visiteVolume.resize();
      });
    }
};
</script>
