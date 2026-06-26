<template>
  <div style="">
    <Cascader
      :data="end_codes"
      placeholder="请选择区域"
      change-on-select
      style="width: 2rem; margin-right: 10px;float:left;min-width:120px"
      @on-change="cascaderChange"
      v-model="checkAreaId"
    ></Cascader>
    <Select
      clearable
      style="width:2rem; margin-right: 10px;float:left;min-width:120px"
      placeholder="请选择会议室"
      @on-change="roomCheck"
      v-model="roomId"
    >
      <Option v-for="item in roomList" :value="item.roomNo" :key="item.roomNo">{{ item.roomName }}</Option>
    </Select>
  </div>
</template>
<script>
export default {
  data() {
    return {
      end_codes: [], //区域数据
      checkAreaId: [], //区域id
      roomId: [], //选择的会议室
      roomList: [
      ] //会议室数据
    };
  },
  methods: {
    getDataList() {
      let boardroomId = this.boardroomId===null ?  'none':this.boardroomId;
        this.$emit("change", boardroomId);
    },
    cascaderChange(value, selectedData) {
      // console.log(selectedData);
      this.roomId=''
      if(selectedData.length<=0){
        this.boardroomId='';
        this.initRoomList();
        this.getDataList();
      }else{
        
        this.$app.post("/boardroom/list", {
          areaId: selectedData[selectedData.length - 1].value?selectedData[selectedData.length - 1].value:null,
          statuses: [JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled],
        }).then(res => {
          if (res.data.code == 0) {
            this.roomList = res.data.data;
            let ids=this.roomList.map(item=>{
              return item.roomNo;
            })
            this.boardroomId = ids.join(",");
            if(this.boardroomId==""){
              this.boardroomId=null
              this.getDataList();
            }else{
              this.getDataList();
            }

          }
        })
      }
    },
    //会议室选择
    roomCheck(item) {
      if(item==undefined&&this.checkAreaId.length>0){

        this.$app.post("/boardroom/list", {
          areaId: null,
          statuses: [JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled],
        }).then(res => {
          if (res.data.code == 0) {
            this.roomList = res.data.data;
            let ids=this.roomList.map(item=>{
              return item.roomNo;
            })
            this.boardroomId = ids.join(",");
            this.getDataList();

          }
        })
      }else{
        this.boardroomId = item;
        this.getDataList();
      }
    },
    initRoomList() {
      this.$app.post("/boardroom/list", {
        areaId: null,
        statuses: [JSON.parse(sessionStorage.getItem('emums')).boardRoomStatus.enabled],
      }).then(res => {
        this.roomList = res.data.data;
      })
    },
    convertTree(tree) {
      const result = [];
      var map = {
        value: "id",
        label: "text",
        children: "children"
      };
      tree.forEach(item => {
        const value = item[map.value];
        const label = item[map.label];
        let children = item[map.children];
        if (children) {
          children = this.convertTree(children, map);
        }
        result.push({
          value,
          label,
          children
        });
      });
      return result;
    },
    getCascader() {
      this.$app.get("/admin/area/list", {}).then(res => {
        this.end_codes=res.data.data;
        // console.log(res.data.data);
        if (res.data.code == 100) {
          // console.log(res.data.data)
          this.end_codes = this.convertTree(res.data.data);
          // console.log(this.end_codes);
        } else {
          console.log(res.data);
        }
      });
    }
  },
  created() {
    this.initRoomList();
    // this.getCascader();
  }
};
</script>
