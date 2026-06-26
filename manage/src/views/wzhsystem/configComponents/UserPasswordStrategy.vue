<template>
  <Card
    shadow=""
    class="base-config-card"
  >
    <div style="height: 34px">
      <span class="base-config-name" id="user_password_strategy"
        >人员口令策略配置</span
      >
      <span>{{ userLevelConfig.levelConfigName+'：' }}</span>
      <Select transfer v-model="userLevelValue" :disabled="mannerSelectStatus"  style="width: 90px;">
        <Option 
          v-for="item in userLevelConfig.levelConfigOptinosList" 
          :value="item.optionValue" 
          :key="item.optionValue"
        >
          {{ item.optionName }}
        </Option>
      </Select>

      <div v-for="item in passwordStrategyList.configValue" :key="item.level" style="display: inline-block;">
        <div v-if="item.level == userLevelValue" style="display: inline-block;">
          &nbsp;
          <span>数字：</span>
          <Select transfer v-model="item.number" :disabled="mannerSelectStatus" style="width: 90px;">
            <Option value="true">开启</Option>
            <Option value="false">关闭</Option>
          </Select>
          &nbsp;
          <span>字母：</span>
          <Select transfer v-model="item.letter" :disabled="mannerSelectStatus" style="width: 90px;">
            <Option value="true">开启</Option>
            <Option value="false">关闭</Option>
          </Select>
          &nbsp;
          <span>特殊字符：</span>
          <Select transfer v-model="item.special" :disabled="mannerSelectStatus" style="width: 90px;">
            <Option value="true">开启</Option>
            <Option value="false">关闭</Option>
          </Select>
          &nbsp;
          <span>最小长度：</span>
          <InputNumber :disabled="mannerSelectStatus" :min="6" :max="10" v-model.trim="item.minLength" style="width: 90px;"></InputNumber>
          &nbsp;
          <span>最大长度：</span>
          <InputNumber :disabled="mannerSelectStatus" :min="16" :max="20" v-model.trim="item.maxLength" style="width: 90px;"></InputNumber>
        </div>
      </div>
      &nbsp;
      <span 
        v-if="$misc.getSecrecySystem() && passwordStrategyList.authorizedStatus != statusEnums.unauthorized.value" 
        :style="'color:' + setStatusFun(passwordStrategyList).color"
      >
        ({{ setStatusFun(passwordStrategyList).text }})
      </span>
      <Tooltip 
        v-if="$misc.getSecrecySystem() && passwordStrategyList.authorizedStatus == statusEnums.unauthorized.value" 
        transfer 
        placement="top" 
        :content="passwordStrategyList.authorizedRemark"
        >
        <span :style="'color:' + setStatusFun(passwordStrategyList).color">({{ setStatusFun(passwordStrategyList).text }})</span>
      </Tooltip>
      <div v-if="$_isSqAdmin()" style="display: inline">
        <Button
          v-if="isSystemLevelSwitch"
          @click="changeAuthorize"
          style="width: 100px; float: right; margin-left: 20px"
          type="warning"
          :disabled="passwordStrategyList.authorizedStatus != statusEnums.authorizing.value"
        >
          授权
        </Button>
      </div>
      <div v-else style="display: inline">
        <Button
          v-if="mannerHeader"
          @click="setSystemList"
          style="width: 100px; float: right; margin-left: 20px"
          type="primary"
        >
          保存
        </Button>
        <Button
          v-if="mannerHeader"
          @click="mannerHeaderBack"
          style="width: 100px; float: right"
          >取消</Button
        >
        <Button
          v-else
          type="primary"
          style="width: 100px; float: right"
          @click="mannerHeaderEdit"
          icon="arrow-right-c"
          :disabled="passwordStrategyList.authorizedStatus == statusEnums.authorizing.value"
          >编辑
        </Button>
      </div>
    </div>
    <!-- 授权 -->
    <AuthorizeModal
      ref="authorizeModal"
      @handleStatusChange="handleStatusChange"
      :statusEnums="statusEnums"
      :systemObj="passwordStrategyList"
      modalWidth="610">
    </AuthorizeModal>
  </Card>
</template>

<script>
import AuthorizeModal from "@/components/authorizeModal/authorizeModal";
export default {
  name: "UserPasswordStrategy",
  components: {
    AuthorizeModal
  },
  data() {
    return {
      // 选择的密级
      userLevelValue: "1",
      // 策略配置列表
      passwordStrategyList:{},
      // 人员等级
      userLevelConfig:{},
      mannerSelectStatus: true,
      mannerHeader: false, //编辑/取消/保存状态
      statusEnums: {}, // 参数配置授权状态
    };
  },
  props: {
    configObject: {
      type: Object,
      default: () => ({}),
    },
    isSystemLevelSwitch: {
      type: Boolean,
      default: false,
    },
  },
  methods: {
    // 点击授权按钮
    changeAuthorize(){
      this.$refs.authorizeModal.authModal = true;
    },
    // 改变参数配置授权状态
    handleStatusChange(formValidate){
      let params = {
        configNo: this.$store.state.configNos.systemConfigNos.user_password_strategy,
        authorizedValue: this.passwordStrategyList.authorizedValue,
        authorizedStatus: formValidate.status,
        authorizedRemark: formValidate.authorizedRemark,
      }
      this.$app.post("/paramSystem/authorize", params).then(res =>{
        if (res.data.code == 0) {
          this.$Message.success("操作成功");
          this.getSystemList();
        } else {
          this.$Message.error(res.data.msg);
        }
      })
    },
    setStatusFun(item) {
      let statusObj = {
        color:"#19be6b",
        text:"正常",
      }
      switch (item.authorizedStatus) {
        case this.statusEnums.authorizing.value:
          statusObj.color = "#f90";
          statusObj.text = this.statusEnums.authorizing.name;
          break;

        case this.statusEnums.unauthorized.value:
          statusObj.color = "#ed3f14";
          statusObj.text = this.statusEnums.unauthorized.name;
          break;
    
        default:
          break;
      }

      return statusObj
    },
    setSystemList() {
      let systemObj = JSON.parse(JSON.stringify(this.passwordStrategyList.configValue));
      systemObj.map((item)=>{
        for (const key in item) {
          const val = item[key];
          try {
            item[key] = JSON.parse(val);
          } catch (error) {
            
          }
        }
      })
      this.$app
        .post("/paramSystem/updateConfig", {
          configNo:
            this.$store.state.configNos.systemConfigNos.user_password_strategy,
          configValue: JSON.stringify(systemObj),
          configName: $("#user_password_strategy").text(),
        })
        .then((res) => {
          if (res.data.code == 0) {
            localStorage.setItem('userPasswordStrategy',JSON.stringify(systemObj));
            this.$Message.success("保存成功");
          } else {
            this.$Message.error("保存失败");
          }
          this.mannerHeaderBack();
        });
    },

    //头部返回按钮
    getSystemList() {
      this.$app
        .post("/paramSystem/getConfigList ", {
          configNos: [ 
            // 系统密级
            this.$store.state.configNos.systemConfigNos.user_password_strategy,
          ]
        }).then(res => {
          if (res.data.code == 0 && res.data.data) {
            this.passwordStrategyList = res.data.data[0];
            this.passwordStrategyList.configValue = JSON.parse( res.data.data[0].configValue);
            this.userLevelValue = this.passwordStrategyList.configValue[this.passwordStrategyList.configValue.length-1].level;
            this.passwordStrategyList.configValue.map((item)=>{
              for (const key in item) {
                if (typeof item[key] === 'boolean') {
                  item[key] = String(item[key]);
                }
              }
            })
          }
        });
    },
    //显示名称方式配置头部返回按钮
    mannerHeaderBack() {
      this.mannerHeader = false;
      this.mannerSelectStatus = true;
      this.getSystemList();
    },
    //显示名称方式配置头部编辑按钮
    mannerHeaderEdit() {
      this.mannerHeader = true;
      this.mannerSelectStatus = false;
    },
    setSystemText(){
      this.passwordStrategyList.systemText = "";
      this.passwordStrategyList.configValue.forEach(item => {
        let { letter, number, special, minLength, maxLength, level } = item;
        
        // 通过find快速匹配level配置
        let levelConfig = this.userLevelConfig.levelConfigOptinosList
          .find(list => list.optionValue == level);
        let leveltext = (levelConfig && levelConfig.optionName) || "非密";

        // 使用对象映射状态文本
        let statusMap = { true: "开启", false: "关闭" };
        let textParts = [
          `${this.userLevelConfig.levelConfigName}:${leveltext}`,
          `  数字:${statusMap[number]}`,
          `  英文:${statusMap[letter]}`,
          `  特殊字符:${statusMap[special]}`,
          `  最小长度:${minLength}`,
          `  最大长度:${maxLength}`
        ];

        this.passwordStrategyList.systemText += textParts.join(" ") + "\n";
      });

      if (!this.passwordStrategyList.authorizedValue) {
        this.passwordStrategyList.authorizedValue = "暂无";
        return
      }
      this.passwordStrategyList.authorizedValue = JSON.parse(this.passwordStrategyList.authorizedValue);
      this.passwordStrategyList.originallyText = "";
      this.passwordStrategyList.authorizedValue.forEach(item => {
        let { letter, number, special, minLength, maxLength, level } = item;
        
        // 通过find快速匹配level配置
        let levelConfig = this.userLevelConfig.levelConfigOptinosList
          .find(list => list.optionValue == level);
        let leveltext = (levelConfig && levelConfig.optionName) || "非密";

        // 使用对象映射状态文本
        let statusMap = { true: "开启", false: "关闭" };
        let textParts = [
          `${this.userLevelConfig.levelConfigName}:${leveltext}`,
          `  数字:${statusMap[number]}`,
          `  英文:${statusMap[letter]}`,
          `  特殊字符:${statusMap[special]}`,
          `  最小长度:${minLength}`,
          `  最大长度:${maxLength}`
        ];

        this.passwordStrategyList.originallyText += textParts.join(" ") + "\n";
      });
      
    },
  },
  created() {
    this.statusEnums = JSON.parse(sessionStorage.getItem('emums')).systemConfigStatusEnums;
    if (this.configObject[this.$store.state.configNos.systemConfigNos.user_password_strategy]) {
      this.passwordStrategyList = this.configObject[this.$store.state.configNos.systemConfigNos.user_password_strategy];

      this.passwordStrategyList.configValue = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.user_password_strategy].configValue);

      this.userLevelValue = this.passwordStrategyList.configValue[this.passwordStrategyList.configValue.length-1].level;

      this.passwordStrategyList.configValue.map((item)=>{
        for (const key in item) {
          if (typeof item[key] === 'boolean') {
            item[key] = String(item[key]);
          }
        }
      })

    }

    if (this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config]) {
      this.userLevelConfig = JSON.parse(this.configObject[this.$store.state.configNos.systemConfigNos.user_level_config].configValue);
    }
  
    for (let i = 0; i < this.userLevelConfig.levelConfigOptinosList.length; i++) {
      let element = this.userLevelConfig.levelConfigOptinosList[i];
      
      // 检查元素是否存在于数组中
      let found = this.passwordStrategyList.configValue.some(item => item.level === element.optionValue);
      if (!found) {
        this.passwordStrategyList.configValue.push({
          special:'false',
          number:'false',
          level: element.optionValue,
          letter:'false',
          minLength:6,
          maxLength:16,
        });
      }
    }
    
    this.setSystemText();
  },
};
</script>

<style scoped lang="less">
@import "config.less";
.base-config-name{
  width: 190px;
}
</style>
