<template>
  <div>
    <div style="margin-bottom: 15px">
      <Button
        icon="folder"
        type="warning"
        style="margin-right: 10px"
        @click="clickFolder"
      >
        上传文件夹
      </Button>

      <input
        ref="fileInput"
        type="file"
        id="folderFileList"
        name="fileList"
        webkitdirectory
        multiple
        @change="folderChange"
        style="display: none"
      />

      <!-- <Button class="fileBoxBtn" icon="ios-cloud-upload" type="primary">
        上传文件
        <Upload-files
          name="资料"
          action=""
          :multiple="true"
          ref="upload"
          @beforeUpload="handleUpload"
          :editData="{}"
          :maxSize="1000000"
          :isShowPreview="false"
          :formatData="formatData"
          :isNotRequest="false"
        ></Upload-files>
      </Button> -->
    </div>
    <div></div>
    <div class="eleTreeBox">
      <ele-tree
        :data="folderData"
        :props="defaultProps"
        show-checkbox
        node-key="id"
        ref="tree"
        empty-text="暂无文件数据"
        @check="currentChange"
        v-model="checkedKeys"
      >
        <template #default="{ node, data }" v-if="$misc.getSecrecySystem()">
          <span class="custom-node">
            <Select
              :disabled="data.isFlieDisabled" 
              style="width:70px"
              v-if="data.isExceedLevel == 1"
              v-model="selectedValue"
              class="selectFileLevel">
              <Option 
                value="超出限制"
                label="超出限制"
              >
                超出限制
              </Option>
            </Select>
            <Select 
              :disabled="data.isFlieDisabled" 
              v-if="data.type != 'directory' && data.isExceedLevel != 1" 
              transfer 
              v-model="data.encryptLevel" 
              style="width:70px">
              <Option 
                v-for="item,index in encryptLevelList" 
                :value="item.optionValue"
                :key="index" 
                :disabled="item.isDisabled" 
                :label="item.optionName"
              >
                {{ item.optionName }}
              </Option>
            </Select>
            <span>{{ node.label }}</span>
          </span>
        </template>
      </ele-tree>
    </div>
  </div>
</template>

<script>
import UploadFiles from "@/components/upload-files/upload-files";
export default {
  name: "folderAdd",

  data() {
    return {
      originalFileList: [], // 所有上传的文件夹文件file列表
      allowLevel: 5, // 限制允许的层数
      formatData: {
        accept: "",
        format: "",
      },
      allowExt: "", // 文件上传限制的格式
      maxFileNum: 20, // 上传文件的最大数量
      newDataFileList: new DataTransfer(), // 提交后端的文件列表
      folderData: [],
      defaultProps: {
        children: "children",
        label: "label",
      },
      waitUploadFiles: [],
      checkedKeys:[],
      selectedValue:"超出限制",
    };
  },
  props: {
    encryptLevelList:{
      type: Array,
      default: () => []
    }
  },
  components: {
    UploadFiles,
  },

  mounted() {
    this.getFileLimit();
  },
  created() {
    
  },
  methods: {
    // 选择上传的文件
    currentChange(data,checkData){
      var checkFileList = checkData.checkedNodes.filter((item) => {
        if (item.type != "directory") {
          return item;
        }
      });
      if (checkFileList.length > this.maxFileNum) {
        this.$Message.error("文件数量不可超过"+ this.maxFileNum +"个");
      } else{
        this.$emit("currentChange",checkData);
      }
    },
    // 获取可以上传的格式
    getFileLimit() {
      this.$app
        .post("/file/getFileFormatsByModel", [1, 2, 3, 4, 5])
        .then((res) => {
          if (res.data.code == 0) {
            this.formatData = res.data.data;
            this.allowExt = this.formatData.format;
          }
        });
    },
    // 获取文件夹最大深度
    getAllowLevel(){
      let tenantId = localStorage.getItem("tenantId");
      var param={}
      param.businessConfigList=[{ 
        businessId:tenantId, 
        configNos: [
          this.$store.state.configNos.tenantonfigNos.meeting_datum_catalogue_max_depth,
        ] 
      }]
      this.$app.post("/config", param).then(res => {
          var businessConfigList=res.data.data.businessConfigList 
          if (res.data.code == 0 && businessConfigList.length>0) {
            businessConfigList.map((item)=>{
              switch (item.configNo) {
                // 资料目录最大深度
                case this.$store.state.configNos.tenantonfigNos.meeting_datum_catalogue_max_depth:
                  if (item.configValue) {
                    this.allowLevel = item.configValue;
                  }
                  break;
              
                default:
                  break;
              }
            })
          }
        })
    },
    
    // 点击文件夹
    clickFolder() {
      this.$refs.fileInput.click();
    },
    // 生成一个长度为length的随机字符串
    generateRandomString(length) {
      var result = "";
      var characters =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
      var charactersLength = characters.length;
      for (var i = 0; i < length; i++) {
        result += characters.charAt(
          Math.floor(Math.random() * charactersLength)
        );
      }
      return result;
    },
    folderChange(e) {
      let that = this;
      let encryptLevel = that.$misc.getSecrecySystem()? that.encryptLevelList.find(item => item.isDisabled == false).optionValue : "";

      let allEncryptLevelList = JSON.parse(JSON.stringify(this.$store.state.app.allEncryptLevelList));
      function buildDirectoryTree(fileList) {
        // 创建一个根目录对象
        const root = {
          level: 0,
          encryptLevel: encryptLevel,
          label: "根目录",
          type: "directory", // 添加类型属性以区分目录和文件
          children: [],
        };


        // 辅助函数，用于在树中查找或创建目录，并添加文件
        function findOrCreateDir(pathParts, file, currentDir = root) {
          let current = currentDir;
          for (let i = 0; i < pathParts.length - 1; i++) {
            // 遍历到文件名之前的部分
            const dirName = pathParts[i];

            let found = false;

            // 查找当前目录下的子目录
            for (let j = 0; j < current.children.length; j++) {
              if (
                current.children[j].label === dirName &&
                current.children[j].type === "directory"
              ) {
                found = true;
                current = current.children[j];
                break;
              }
            }

            let encryptLevel = that.$misc.getSecrecySystem()? that.encryptLevelList.find(item => item.isDisabled == false).optionValue : "";
            
            // 如果没有找到目录，则创建它
            if (!found) {
              var newLevel = current.level;
              
              const newDir = {
                id: that.generateRandomString(10),
                level: parseInt(newLevel) + 1,
                encryptLevel: encryptLevel,
                label: dirName,
                type: "directory",
                children: [],
                disabled: current.level > that.allowLevel,
              };
              current.children.push(newDir);
              current = newDir;
            }
          }

          // 此时current指向了文件所属的目录，添加文件对象
          const fileName = pathParts[pathParts.length - 1];
          
          var fileArr = fileName.split(".");
          var fileExt = fileArr[fileArr.length - 1];
          let encryptLevel = that.$misc.getSecrecySystem()? that.encryptLevelList.find(item => item.isDisabled == false).optionValue : "";
          var isDisabled = false;
          let isExceedLevel = 0;

          allEncryptLevelList.map((item)=>{
            if (fileName.indexOf(item.optionName) != -1) {
              isExceedLevel = 1;
            }
          })

          that.encryptLevelList.map((item)=>{
            if (!item.isDisabled && fileName.indexOf(item.optionName) != -1) {
              encryptLevel = item.optionValue;
              isDisabled = true;
              isExceedLevel = 2;
            }
          })
          
          let newFileName = pathParts[pathParts.length-1] + "|" +(pathParts.length <= 2 ? "" : "/") + pathParts.slice(1, -1).join("/");
          const fileObj = {
            id: file.id,
            fid: current.id,
            label: fileName,
            encryptLevel: encryptLevel,
            // 修改文件名称传给后端，名称为资料名称|文件夹名称|资料密级
            fileName: newFileName,
            type: file.type, // 添加类型属性以区分目录和文件
            disabled:
              !that.allowExt.includes(fileExt.toLowerCase()) ||
              current.level > that.allowLevel || 
              isExceedLevel == 1,
            isFlieDisabled: isDisabled || isExceedLevel == 1,
            isExceedLevel: isExceedLevel

            // size: file.size,
            // lastModifiedDate: file.lastModifiedDate,
            // lastModified: file.lastModified,
          };
          current.children.push(fileObj);
        }
        
        // 遍历FileList并构建树
        for (let i = 0; i < fileList.length; i++) {
          fileList[i].id = that.generateRandomString(10);
          const filePath = fileList[i].webkitRelativePath || fileList[i].name; // 使用webkitRelativePath（如果存在）或文件名
          if (filePath) {
            const pathParts = filePath.split("/");
            findOrCreateDir(pathParts, fileList[i]);
          }
        }

        return root;
      }

      if (e.target.files.length > 0) {
        let isFlag = true;
        this.folderData.map((item) => {
          if (
            item.type == "directory" &&
            item.label == e.target.files[0].webkitRelativePath.split("/")[0]
          ) {
            isFlag = false;
          }
        });
        if (isFlag) {
          var fileList = e.target.files;
          const directoryTree = buildDirectoryTree(fileList);
          var treeData = directoryTree;
          this.folderData = treeData.children;

          // 上传的每一个文件夹的文件
          const originalFileList =
            document.getElementById("folderFileList").files;

          this.originalFileList = originalFileList;
        }
      }
    },
    submitFolder() {
      var nowCheckList = this.$refs.tree.getCheckedNodes();
      var checkFileList = nowCheckList.filter((item) => {
        if (item.type != "directory") {
          return item;
        }
      });

      if (checkFileList.length > this.maxFileNum) {
        this.$Message.error("文件数量不可超过"+ this.maxFileNum +"个");
        return {
          maxFileFlag: true
        };
      }

      let mergedFiles = Array.from(this.originalFileList).concat(
        this.waitUploadFiles
      );

      // 新建DataTransfer集合
      this.newDataFileList = new DataTransfer();

      // 遍历mergedFiles数组
      for (let i = 0; i < mergedFiles.length; i++) {
        // 查找是否有匹配的ID
        for (let j = 0; j < checkFileList.length; j++) {
          if (checkFileList[j].id == mergedFiles[i].id) {
            
            const newName = checkFileList[j].fileName + "|" + checkFileList[j].encryptLevel;
            // 创建一个新的Blob对象
            const blob = mergedFiles[i].slice(
              0,
              mergedFiles[i].size,
              mergedFiles[i].type
            );
            const newFile = new File([blob], newName, {
              type: mergedFiles[i].type,
            });
            // 将新文件添加到newDataFileList
            this.newDataFileList.items.add(newFile);

            break;
          }
        }
      }

      return this.newDataFileList;
    },
    handleUpload(file) {
      this.waitUploadFiles.push(file);
      this.folderData.push({
        children: [],
        disabled: false,
        id: file.id,
        label: file.name,
        fileName: file.name,
        level: 1,
        type: file.type,
      });
    },
  },
};
</script>

<style lang="less" scoped>
.fileBoxBtn {
  position: relative;

  #uploadFiles {
    position: absolute;
    left: 0;
    top: 0;
    opacity: 0;

    /deep/.ivu-upload {
      width: 100%;
      height: 100%;
    }
  }
}
.eleTreeBox {
  border: 1px solid #dddee1;
  border-radius: 5px;
  overflow: hidden;

}

/deep/.el-tree-node__content{
  height: 40px;
}

.selectFileLevel{
  /deep/.ivu-select-selected-value{
    padding-right: 12px !important;
  }
}

</style>