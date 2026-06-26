package com.deskmedia.api.mqtt;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.IMqttApp;
import com.deskmedia.business.mqtt.entity.IMqttFile;
import com.deskmedia.business.mqtt.entity.IMqttMessage;
import com.deskmedia.business.mqtt.entity.IMqttNode;
import com.deskmedia.business.mqtt.service.*;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.mqtt.Command;
import com.deskmedia.mqtt.MQTTInit;
import com.deskmedia.mqtt.MQTTMessage;
import com.deskmedia.utils.StringTools;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * mqtt控制类
 * @author : yuanlingxiang 2023/3/20 17:00
 * @version : v1.0.0
 */
@RestController
@RequestMapping("mqtt")
@SuppressWarnings("raytypes")
public class MqttController extends BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(MqttController.class);

    @Autowired
    private MQTTMessage mqttMessage;
    @Autowired
    private IMqttAppService imqttAppService;
    @Autowired
    private IMqttFileService imqttFileService;
    @Autowired
    private IMqttMessageService imqttMessageService;
    @Autowired
    private IMqttMessageReadService imqttMessageReadService;
    @Autowired
    private IMqttNodeService imqttNodeService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private MQTTInit mqttInit;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;
    /**
     * Created with IntelliJ IDEA.
     * Description: 应用列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "应用列表", event = LogEvent.search, module = "IMqttApp")
    @PostMapping("/imqttAppList")
    public ResultBean findIMqttAppList(@RequestBody JSONObject params) {
        Integer pageSize = (Integer) params.get("pageSize");
        Integer pageNo = (Integer) params.get("pageNo");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        // 获取分页集合数据
        IPage<IMqttApp> page = imqttAppService.findIMqttAppPage(params, pageNo, pageSize);
        // 设置返回数据
        return new ResultBean(page);
    }

    /**
     * Description: 获取应用
     */
    //@Log(title = "获取应用", event = LogEvent.search, module = "IMqttApp")
    @PostMapping("/imqttApp")
    public ResultBean findIMqttApp(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        if(pkid == null){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttAppService.getById(pkid));
    }

    /**
     * Description: 保存或修改应用
     */
    //@Log(title = "保存或修改应用", event = LogEvent.save, module = "IMqttApp")
    @PostMapping("/saveOrUpdateIMqttApp")
    public ResultBean saveOrUpdateIMqttApp(IMqttApp imqttApp,@RequestParam(required = false) MultipartFile file) {
        ResultBean rb;
        //保存
        if(imqttApp != null){
            rb = imqttAppService.saveOrUpdateIMqttApp(imqttApp, file, uploadRoot, FilePathEnum.app_launch_background_path.getValue());
        }else {
            rb = new ResultBean().setCode(ResultBean.FAIL).setMsg("上传数据不存在！");
        }
        // 设置返回数据
        return rb;
    }

    /**
     * Description: 删除应用
     */
    //@Log(title = "删除应用", event = LogEvent.del, module = "IMqttApp")
    @PostMapping("/deleteIMqttApps")
    public ResultBean deleteIMqttApps(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttAppService.deleteIMqttApps(ids,uploadRoot);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Description: 批量修改应用类型
     */
    //@Log(title = "批量修改应用类型", event = LogEvent.save, module = "IMqttApp")
    @PostMapping("/changeTypeByIds")
    public ResultBean changeTypeByIds(@RequestBody JSONObject params){
        String ids = params.getString("ids");
        Integer aType = params.getInteger("aType");
        if(aType != null && StringUtils.isNotEmpty(ids)){
            return new ResultBean(imqttAppService.updateTypeByIds(StringTools.convertString2List(ids), aType));
        }
        return new ResultBean().fail().setMsg("参数为空");
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 文件列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "文件列表", event = LogEvent.search, module = "IMqttFile")
    @PostMapping("/imqttFileList")
    public ResultBean findIMqttFileList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttFileService.findIMqttFilePage(params, pageNo, pageSize));
    }

    /**
     * Description: 获取文件
     */
    //@Log(title = "获取文件", event = LogEvent.search, module = "IMqttFile")
    @PostMapping("/imqttFile")
    public ResultBean findIMqttFile(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        if(pkid == null){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttFileService.getById(pkid));
    }

    /**
     * Description: 保存文件
     */
    //@Log(title = "保存文件", event = LogEvent.save, module = "IMqttFile")
    @PostMapping("/saveIMqttFile")
    public ResultBean saveIMqttFile(@RequestParam(required = false) MultipartFile[] files,String imqttFiles,String situationId) {
        //文件是否为空
        if (StringUtils.isEmpty(imqttFiles)) {
            return new ResultBean().fail().setMsg("参数为空！");
        }
        if(situationId == null){
            return new ResultBean().fail().setMsg("场景参数为空！");
        }
        JSONArray fileArray = JSONArray.parseArray(imqttFiles);
        //文件是否为空
        if (ArrayUtil.isEmpty(files)) {
            return new ResultBean().fail().setMsg("没有要上传的文件");
        }
        //保存
        if(fileArray != null && fileArray.size()>0){
            //转list
            List<IMqttFile> imqttFileList = fileArray.toJavaList(IMqttFile.class);
            //上传资料
            List<DatumUploadFileDTO> uploadFileInfoList = datumUploadService.findUploadFileInfoList(files, situationId, uploadRoot, FilePathEnum.cut_hemController_path.getValue(), checkPwdExtensionList);
            if(uploadFileInfoList.size() == imqttFileList.size()){
                Date date = new Date();
                //保存文件信息
                for (int i = 0; i < imqttFileList.size(); i++) {
                    DatumUploadFileDTO info = uploadFileInfoList.get(i);
                    IMqttFile file = imqttFileList.get(i);
                    file.setSituationId(situationId);
                    Long size = Optional.ofNullable(info.getSize()).orElse(0L);
                    String sourceName = Optional.ofNullable(info.getSourceName()).orElse("");
                    String path = Optional.ofNullable(info.getPath()).orElse("");

                    file.setFileSize(size);
                    file.setName(sourceName);
                    file.setFilePath(path);
                }
                imqttFileService.saveBatch(imqttFileList);
            }
        }else {
            return new ResultBean().fail().setMsg("参数为空！");
        }
        // 设置返回数据
        return new ResultBean().ok();
    }

    /**
     * Description: 删除文件
     */
    //@Log(title = "删除文件", event = LogEvent.del, module = "IMqttFile")
    @PostMapping("/deleteIMqttFiles")
    public ResultBean deleteIMqttFiles(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttFileService.deleteIMqttFiles(ids);
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 消息列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "消息列表", event = LogEvent.search, module = "IMqttMessage")
    @PostMapping("/imqttMessageList")
    public ResultBean findIMqttMessageList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttMessageService.findIMqttMessagePage(params, pageNo, pageSize));
    }
    /**
     * Description: 获取消息
     */
    //@Log(title = "获取消息", event = LogEvent.search, module = "IMqttMessage")
    @PostMapping("/imqttMessage")
    public ResultBean findIMqttMessage(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        if(pkid == null){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttMessageService.getById(pkid));
    }
    /**
     * Description: 保存消息
     */
    //@Log(title = "保存消息", event = LogEvent.save, module = "IMqttMessage")
    @PostMapping("/saveIMqttMessage")
    public ResultBean saveIMqttMessage(@RequestBody IMqttMessage imqttMessage) {
        // 设置返回数据
        return new ResultBean(imqttMessageService.saveIMqttMessage(imqttMessage));
    }

    /**
     * Description: 删除消息
     */
    //@Log(title = "删除消息", event = LogEvent.del, module = "IMqttMessage")
    @PostMapping("/deleteIMqttMessages")
    public ResultBean deleteIMqttMessages(@RequestBody JSONObject params) {
        String ids = params.getString("deletes");
        imqttMessageService.deleteIMqttMessages(ids);
        // 设置返回数据
        return new ResultBean(0);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 消息阅读列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "消息阅读列表", event = LogEvent.search, module = "IMqttMessageRead")
    @PostMapping("/imqttMessageReadList")
    public ResultBean findIMqttMessageReadList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttMessageReadService.findIMqttMessageReadPage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 连接列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "连接列表", event = LogEvent.search, module = "IMqttNode")
    @PostMapping("/imqttNodeList")
    public ResultBean findIMqttNodeList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return new ResultBean(imqttNodeService.findIMqttNodePage(params, pageNo, pageSize));
    }

    /**
     * Description: 获取连接
     */
    //@Log(title = "获取连接", event = LogEvent.search, module = "IMqttNode")
    @PostMapping("/imqttNode")
    public ResultBean findIMqttNode(@RequestBody JSONObject params) {
        String pkid = params.getString("pkid");
        if(pkid == null){
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("参数为空！");
        }
        return imqttNodeService.findIMqttNode(pkid);
    }
    /**
     * Description: 删除连接信息
     */
    //@Log(title = "删除连接", event = LogEvent.del, module = "IMqttNode")
    @PostMapping("/deleteIMqttNodes")
    public ResultBean deleteIMqttNodes(@RequestBody JSONObject params) {
        imqttNodeService.removeByIds(StringTools.convertString2List(params.getString("deletes")));
        // 设置返回数据
        return new ResultBean(0);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 修改mqtt的配置(系统方法)
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    //@Log(title = "修改mqtt服务器配置", event = LogEvent.edit, module = "IMqtt")
    @PostMapping("/updateMqttConfig")
    public ResultBean updateMqttConfig(@RequestBody JSONObject params) {
        imqttNodeService.updateMqttConfig(params);
        logger.info("--------------------修改设置后开启/关闭/重启mqtt服务--------------------");
        mqttInit.init(Command.MQTT_SYSTEM_NAME);
        mqttMessage.sendPadCode(Command.MQTT_SEND_CONFIG, params.toJSONString());

        return new ResultBean(0);
    }
    //MDM设置系统属性(多个)
    @PostMapping("controlMDMs")
    public ResultBean controls(@RequestBody JSONObject params) {
        //params 为属性：值的格式{"turnOnEyeComfort":true,"":""......}
        Long situId = params.getLong("situationId");
        if(situId == null){
            params.remove("situationId");
        }
        mqttMessage.sendPadCode(Command.SYSTEM_MDM_CONTROL, params.toJSONString());
        return new ResultBean(0);
    }
    //同步服务器时间
    @PostMapping("controlSetSysTime")
    public ResultBean controlSetSysTime(@RequestBody JSONObject params) {
        params.put(Command.SystemMDMSetTime.PARAM.key,System.currentTimeMillis());
        mqttMessage.sendPadCode(Command.SystemMDMSetTime.COMMAND.key, JSONObject.toJSONString(params));
        return new ResultBean(0);
    }
    //设置壁纸/锁屏
    @PostMapping("controlSetWallpaper")
    public ResultBean controlSetSysWallpaper(@RequestBody JSONObject params) {
        String wall = params.getString(Command.SystemSetWallpaper.COMMAND.key);
        String lock = params.getString(Command.SystemSetLockWallpaper.COMMAND.key);
        if(StringUtils.isNotEmpty(wall)){
            params.put(Command.SystemSetWallpaper.PARAM.key,wall);
            params.remove(Command.SystemSetWallpaper.COMMAND.key);
            mqttMessage.sendPadCode(Command.SystemSetWallpaper.COMMAND.key, JSONObject.toJSONString(params));
        }
        if(StringUtils.isNotEmpty(lock)){
            params.put(Command.SystemSetLockWallpaper.PARAM.key,lock);
            params.remove(Command.SystemSetLockWallpaper.COMMAND.key);
            mqttMessage.sendPadCode(Command.SystemSetLockWallpaper.COMMAND.key, JSONObject.toJSONString(params));
        }
        return new ResultBean(0);
    }
    //设置关机/重启
    @PostMapping("controlDevice")
    public ResultBean controlDevice(@RequestBody JSONObject params) {
        String off = params.getString(Command.MDM_ACTION_HEM_SHUT_DOWN_DEVICE);
        String reOn = params.getString(Command.MDM_ACTION_HEM_REBOOT_DEVICE);
        if(StringUtils.isNotEmpty(off)){
            params.remove(Command.MDM_ACTION_HEM_SHUT_DOWN_DEVICE);
            mqttMessage.sendPadCode(Command.MDM_ACTION_HEM_SHUT_DOWN_DEVICE, JSONObject.toJSONString(params));
        }
        if(StringUtils.isNotEmpty(reOn)){
            params.remove(Command.MDM_ACTION_HEM_REBOOT_DEVICE);
            mqttMessage.sendPadCode(Command.MDM_ACTION_HEM_REBOOT_DEVICE, JSONObject.toJSONString(params));
        }
        return new ResultBean(0);
    }
    //设置熄屏/亮屏
    @PostMapping("controlScreen")
    public ResultBean controlScreen(@RequestBody JSONObject params) {
        params.put(Command.SystemManageScreen.PARAM.key,params.getString(Command.SystemManageScreen.COMMAND.key));
        params.remove(Command.SystemManageScreen.COMMAND.key);
        mqttMessage.sendPadCode(Command.SystemManageScreen.COMMAND.key, JSONObject.toJSONString(params));
        return new ResultBean(0);
    }
    //快速打开第三方应用
    @PostMapping("controlLaunchApp")
    public ResultBean controlLaunchApp(@RequestBody JSONObject params) {
        params.put(Command.SystemLaunchApp.PARAM.key,params.getString(Command.SystemLaunchApp.COMMAND.key));
        params.remove(Command.SystemLaunchApp.COMMAND.key);
        mqttMessage.sendPadCode(Command.SystemLaunchApp.COMMAND.key, params.toJSONString());
        return new ResultBean(0);
    }

    //单独设置有参数的控制(无条件，慎用！！！)
    @PostMapping("controlByFree")
    public ResultBean controlByFree(@RequestBody JSONObject params) {
        String param = params.getString(Command.DEFAULT_KYE_RECORD);
        params.remove(Command.DEFAULT_KYE_RECORD);
        mqttMessage.sendPadCode(param, JSONObject.toJSONString(params));
        return new ResultBean(0);
    }

    //单独设置有参数的控制（根据枚举）
    @PostMapping("controlByCommandEnum")
    public ResultBean controlByCommandEnum(@RequestBody JSONObject params) {
        String param = params.getString(Command.DEFAULT_KYE_RECORD);
        Map<String, String> map = Command.findEnumValueMap(param);
        JSONObject nParam = new JSONObject();
        //枚举中的对象
        for (String key : map.keySet()) {
            if(key.equals("COMMAND")){
                continue;
            }
            nParam.put(map.get(key),params.get(map.get(key)));
        }
        //枚举中的对象 COMMAND
        mqttMessage.sendPadCode(map.get("COMMAND"), nParam.toJSONString());
        return new ResultBean(0);
    }
}
