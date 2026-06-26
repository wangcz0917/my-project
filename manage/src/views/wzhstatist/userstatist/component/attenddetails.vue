<style scoped>
/* @import "./attenddetails.less"; */
</style>

<template>
    <Modal
        v-model="modal1"
        @on-ok="remarkBol=false"
        @on-cancel="remarkBol=false"
        footer-hide width="1020"
        :styles="{top: '20%'}">
        <p style="font-size: 16px; color: #323333; padding: 0 5px;" slot="header">人员出席详情</p>
        <Table class="centerTable" stripe height="521" :columns="columns1" :data="data1" style="width: 980px; margin-left: 4px;"></Table>
    </Modal>
</template>

<script>

export default {
    props: {
        modal: false,
        detailIndex: 0,
        detailInfo: []
    },
    data() {
        return {
            // 判断弹出
            modal1: false,
            // 第几个详细被点击
            detailIndex1: 0,
            // 数据存储
            pageData: [],
            // 分页总数
            pageIndex: 0,
            // 当前分页数
            pageNow: 1,
            // 显示数据的数组
            data1: [],
            // 个人会议所有信息
            detailInfo1: [],
            columns1: [
                {
                    title: ' ',
                    width: 20,
                },
                {
                    title: '会议名称',
                    key: 'meetingName',
                    width: 418,
                },
                {
                    title: '会议日期',
                    key: 'openTime',
                    width: 220
                },
                {
                    title: '会议地点',
                    key: 'roomName',
                    width: 210,
                },
                {
                    title: '出席情况',
                    key: 'attend',
                    width: 110,
                    render: (h,params) => {
                        let color = "";
                        switch(params.row.attend) {
                            case '缺席':
                                color = '#FF0000';
                            break;
                            case '请假':
                              color = '#333';
                            break;
                            default:
                                color = '#19be6b';
                            break;
                        }
                        return h('p',{
                            style: {
                                color: color
                            }
                        },params.row.attend)
                    }

                }
            ],
        }
    },
    computed: {
        computeModal() {
            return this.modal;
        },
        // 监听弹框关闭
        computedModal1() {
            return this.modal1;
        },
        computeIndex() {
            return this.detailIndex;
        },
        computeInfo() {
            return this.detailInfo;
        }
    },
    watch: {
        //  监听弹框开启信息
        'modal': function(val) {
            this.modal1=val;

        },
        // 监听弹框关闭，上传弹框状态
        'modal1': function(val) {
          if (!val) {
            this.pageNow = 1
          }
            this.$emit('upModal',val);
        },
        // 监听详细被点击的下标
        'detailIndex': function(val) {
            this.detailIndex1 = val;
        },
        // 监听弹框信息
        'detailInfo': function(val) {
            this.detailInfo1 = val;
            // 处理数据
            this.dealMonthData();
            // 监听滚动条
            this.obtainTableWidth();
        }
    },
    methods: {
        // 滚动条出现时的处理
        obtainTableWidth() {
            if(this.detailInfo1.length > 10) {
                this.columns1[4].width = 100;
            } else {
                this.columns1[4].width = 110;
            }
        },
        // 处理个人会议的数据
        dealMonthData() {
            this.pageIndex = Math.ceil(this.detailInfo1.length/11);
            for(let i=0; i<this.pageIndex; i++) {
                if(i==(this.pageIndex-1)) {
                    this.pageData[i] = this.detailInfo1.slice(i*11,this.detailInfo1.length);
                } else {
                    this.pageData[i] = this.detailInfo1.slice(i*11,i*11+11);
                }
            }
            if (this.pageIndex==0){
              this.data1=[]
            }else{
              this.data1 = this.pageData[0]
            }
        },
        // 获得滚动条的位置
        obtainScroll() {
            let scrollTop = document.getElementsByClassName('attendClass')[0].scrollTop;
            let clientHeight = document.getElementsByClassName('attendClass')[0].clientHeight;
            let scrollHeight = document.getElementsByClassName('attendClass')[0].scrollHeight;

            if (scrollTop + clientHeight === scrollHeight) {//判断滚动条是否滚动到底部
                if(this.pageNow<this.pageIndex) {
                    let tmpData = this.data1.concat(this.pageData[this.pageNow]);
                    this.data1 = tmpData;
                    this.pageNow = this.pageNow + 1;
                }
            }
        }
    },
    mounted() {
        $(".centerTable>div.ivu-table>div.ivu-table-body").addClass("attendClass");
        document.getElementsByClassName('attendClass')[0].addEventListener('scroll', this.obtainScroll);
    }
}
</script>
