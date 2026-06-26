<template>
    <div id="meetMode">
        <label for>当前会议室：</label>
        <Select v-model="meetingRoomId" style="width:200px" @on-change="chageMode">
            <Option v-for="item in meetingRoomList" :value="item.id" :key="item.pkid">{{ item.roomName }}</Option>
        </Select>
    </div>
</template>
<script>
    export default {
        data() {
            return {};
        },
        computed: {
            meetingRoomId: {
                get() {
                    return this.$store.state.app.meetingRoomId;
                },
                set(value) {
                //    //console.log(value)
                }
            },
            meetingRoomList() {
                return this.$store.state.app.meetingRoomList;
            }
        },

        mounted(){
            // console.log(this.meetingRoomList)
            this.$route.query['rType']=this.meetingRoomList.length>0?this.meetingRoomList[0].rType:null
        },
        methods: {
            chageMode(value) {
                let that = this;
                let roomNo = "";
                for (let i = 0; i < this.meetingRoomList.length; i++) {
                    if (value == this.meetingRoomList[i].id) {
                        roomNo = this.meetingRoomList[i].roomNo;
                        break
                    }
                }
                //修改当前操作的会议室
                this.$misc.editCurrBoardRoom(that,value,roomNo,(res) => {
                    if(res.code == 0){
                        that.meetingRoomList.forEach(el => {
                            if(el.pkid==value &&el.rType==1){
                                that.$route.query['rType']=1
                            }
                        });
                        localStorage.setItem("currentMeetingId", "");
                        localStorage.setItem("currentRoom", JSON.stringify(res.data));
                        this.$store.commit("setMeetingRoomId", res.data.pkid);
                        this.$store.commit("setMeetingRoomNo", res.data.roomNo);
                        this.$store.commit("setMeetingRoomName", res.data.roomName);
                        //重新获取websocket地址
                        this.$misc.getSocketInfo(that, res => {

                            if(res.code == 0){
                               this.$store.commit("setServicePath", {address:res.data.wAddress,vm:this});
                            }
                            else{
                                // this.$store.commit("setServicePath", "") ;
                                   this.$store.commit("setServicePath", {address:"",vm:this});
                            }
                            this.$store.commit("toggleReload",{vm:that,fn:()=>{
                                //如果是在终端切换会议室 也要刷新数据，强制将id改为0
                                if(that.$route.query.id){
                                    that.$route.query.id = 0;
                                }
                            }});

                        });

                    }else{}

                },);


            }
        },
    };
</script>
<style lang="less">
    #meetMode {
        position: absolute;
        top: 10px;
        right: 10px;
    }
</style>


