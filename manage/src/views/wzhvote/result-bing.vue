<template>
    <div style="width:100%;height:100%;" id="data_source_con"></div>
</template>

<script>
import echarts from 'echarts';

export default {
    name: 'dataSourcePie',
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
      var dataSourcePie = echarts.init(document.getElementById('data_source_con'));
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b} : {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          right: 15,
          data: this.dataItem
        },
        series: [
          {
            name: '访问来源',
            type: 'pie',
            radius: '66%',
            center: ['50%', '60%'],
            data: this.dataHistory,
            itemStyle: {
              emphasis: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      };
      dataSourcePie.setOption(option);
      window.addEventListener('resize', function () {
        dataSourcePie.resize();
      });
    }
};
</script>
