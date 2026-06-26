package com.deskmedia.api;


import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mqtt.entity.*;
import com.deskmedia.business.mqtt.service.*;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.node.service.NodeService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.BorrowReturnRegister;
import com.deskmedia.business.user.service.BorrowReturnRegisterService;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.mqtt.Command;
import com.deskmedia.mqtt.MQTTInit;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * mqtt控制类
 * @author : 2023/3/20 17:00
 * @version : v1.0.0
 */
@RestController
@RequestMapping("mqtt")
public class MqttController extends BaseApi {
    private static final Logger logger = LoggerFactory.getLogger(MqttController.class);
    @Autowired
    private IMqttAppService imqttAppService;
    @Autowired
    private IMqttFileService imqttFileService;
    @Autowired
    private IMqttMessageService imqttMessageService;
    @Autowired
    private IMqttMessageReadService imqttMessageReadService;
    @Autowired
    private BorrowReturnRegisterService borrowReturnRegisterService;
    @Autowired
    private NodeService nodeService;
    @Autowired
    private IMqttABSituationService imqttABSituationService;
    @Autowired
    private IMqttABSituationScanSafeService imqttABSituationScanSafeService;
    @Autowired
    private IMqttScanSafeService imqttScanSafeService;
    @Autowired
    private MQTTInit mqttInit;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    /**
     * 获取首页信息
     * @date 2023/3/20 17:00
     */
    @PostMapping("mainInfo")
    public ResultBean mainInfo(@RequestBody JSONObject params) {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        Integer pageSize = params.getInteger("pageSize");
        Integer pageNo = params.getInteger("pageNo");
        Long situationId = params.getLong("situationId");
        if(pageSize == null) {
            pageSize = 12;
        }
        if(pageNo == null) {
            pageNo = 1;
        }
        Map<String,Object> map = new HashMap<>();
        //快速启动应用
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'fastRun':"+1+"}");
        IPage<IMqttApp> applist = imqttAppService.findIMqttAppPage(params, pageNo, pageSize);
        //场景分发文件
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'situationId':"+situationId+"}");
        IPage<IMqttFile> filelist = imqttFileService.findIMqttFilePage(params, pageNo, pageSize);
        //终端系统消息
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'type':"+IMqttMessageTypeEnum.SYSTEM.getCode()+",'receiverMac':'"+authInfo.getNodeMac()+"'}");
        IPage<IMqttMessage> messagelist = imqttMessageService.findIMqttMessagePage(params, pageNo, pageSize);
        map.put("applist",applist);
        map.put("filelist",filelist);
        map.put("messagelist",messagelist);
        return new ResultBean(map);
    }

    /**
     * 获取应用首页信息
     * @date 2023/3/20 17:00
     */
    @PostMapping("appMainInfo")
    public ResultBean appMainInfo(@RequestBody JSONObject params) {
        Integer pageSize = params.getInteger("pageSize");
        Integer pageNo = params.getInteger("pageNo");
        if(pageSize == null) {
            pageSize = 12;
        }
        if(pageNo == null) {
            pageNo = 1;
        }
        Map<String,Object> map = new HashMap<>();
        //必装应用
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'aType':"+IMqttAppTypeEnum.MUSTTO.getCode()+"}");
        IPage<IMqttApp> mustAppList = imqttAppService.findIMqttAppPage(params, pageNo, pageSize);
        //选装应用
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'aType':"+IMqttAppTypeEnum.ISCAN.getCode()+"}");
        IPage<IMqttApp> chooseAppList = imqttAppService.findIMqttAppPage(params, pageNo, pageSize);
        //禁用应用
        params = JSONObject.parseObject("{'pageSize':"+pageSize+",'aType':"+IMqttAppTypeEnum.FORBIDDEN.getCode()+"}");
        IPage<IMqttApp> forbiddenAppList = imqttAppService.findIMqttAppPage(params, pageNo, pageSize);
        map.put("mustAppList",mustAppList);
        map.put("chooseAppList",chooseAppList);
        map.put("forbiddenAppList",forbiddenAppList);
        return new ResultBean(map);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 应用列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    @PostMapping("/imqttAppList")
    public ResultBean getIMqttAppList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return fail("参数为空！");
        }
        return new ResultBean(imqttAppService.findIMqttAppPage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 文件列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    @PostMapping("/imqttFileList")
    public ResultBean getIMqttFileList(@RequestBody JSONObject params) {
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return fail("参数为空！");
        }
        return new ResultBean(imqttFileService.findIMqttFilePage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 消息列表
     * @Author:yuanlingxiang
     * @Date:2023/3/25 16:04
     */
    @PostMapping("/imqttMessageList")
    public ResultBean getIMqttMessageList(@RequestBody JSONObject params) {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        Integer pageNo = params.getInteger("pageNo");
        Integer pageSize = params.getInteger("pageSize");
        if((pageNo == null && pageSize != null) || (pageNo != null && pageSize == null)){
            return fail("参数为空！");
        }
        params.put("receiverMac", authInfo.getNodeMac());
        return new ResultBean(imqttMessageService.findIMqttMessagePage(params, pageNo, pageSize));
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 验证消息是否可读
     * @Author:yuanlingxiang
     * @Date:2023/4/14 16:04
     */
    @PostMapping("/checkIMqttMessageByMac")
    public ResultBean checkIMqttMessageByMac(@RequestBody JSONObject params) {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        String mac = authInfo.getNodeMac();
        String messageId = params.getString("messageId");
        List<String> macs = imqttMessageService.findNodeMacByIMqttMessageId(messageId);
        //消息中无法查询指定终端，默认所有终端;否则判断mac是否是消息指定发送的终端
        if(macs == null || (StringUtils.isNotEmpty(mac) && macs.contains(mac))){
            return ok(imqttMessageService.getById(messageId));
        }else {
            return fail();
        }
    }

    /**
     * 读取消息
     * @param params
     * @return
     */
    @PostMapping("/messageRead")
    public ResultBean messageRead(@RequestBody JSONObject params) {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        String mqttMessageID = params.getString("mqttMessageID");
        String receiverMac = authInfo.getNodeMac();
        if (mqttMessageID == null) {
            return fail("通知id不能为空");
        }
        //通知已读
        imqttMessageReadService.updateMessageRead(mqttMessageID, receiverMac);
        return ok();
    }

    /**
     * 个人信息
     * @return
     */
    @PostMapping("/userDetails")
    public ResultBean userDetails() {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        String mac = authInfo.getNodeMac();
        //查询设备未归还记录
        List<BorrowReturnRegister> recordNodes = borrowReturnRegisterService.selectRecordByParams(new HashMap<String, Object>(){{
            put("status", BorrowReturnRegisterStatusEnum.inborrow.getValue());
            put("mac",mac);
        }});
        //终端信息
        Node node = nodeService.findNodeDetailInfoByMac(mac);
        //获取终端可以查看的场景
        IMqttABSituation situ = imqttABSituationService.findEffectiveSituationInfo(mac);
        //保存返回信息
        Map<String,Object> map = new HashMap<>();
        map.put("node",node);
        map.put("situation",situ);
        if(CollectionUtil.isNotEmpty(recordNodes)){
            map.put("borrowReturnRegister",recordNodes.get(0));
        }
        return ok(map);
    }

    /**
     * 获取当前终端的生效管控
     * @return
     */
    @PostMapping("/findEffective")
    public ResultBean findEffective() {
        //当前人员
        AuthInfo authInfo = getAuthInfo();
        if(authInfo == null || StringUtils.isEmpty(authInfo.getNodeMac())){
            return fail("当前终端未授权或授权信息已过期！");
        }
        String mac = authInfo.getNodeMac();
        //获取终端可以查看的场景
        IMqttABSituation situ = imqttABSituationService.findEffectiveSituationInfo(mac);
        //保存返回信息
        Map<String,Object> map = new HashMap<>();
        map.put("situationId", BaseEntity.invalidPrimaryKey(situ.getPkid()) ? 0L : situ.getPkid());
        map.put("situationName",StringUtils.isEmpty(situ.getSituationName()) ? "" : situ.getSituationName());
        map.put("hemSettingFlag", (StringUtils.isEmpty(situ.getHemSettingFlag())) ? "" : (situ.getHemSettingFlag()));
        //查询场景的安全扫描设置（围栏和WiFi可以关）
        List<IMqttScanSafe> scanSafe = new ArrayList<>();
        if(BaseEntity.validPrimaryKey(situ.getPkid())){
            JSONObject paramSitu = new JSONObject();
            paramSitu.put("situationId",situ.getPkid());
            IPage<IMqttABSituationScanSafe> list = imqttABSituationScanSafeService.findIMqttABSituationScanSafePage(paramSitu, null, null);
            if(list.getTotal()>0){
                List<String> scanSafeIds = list.getRecords().stream().map(IMqttABSituationScanSafe::getScanSafeId).collect(Collectors.toList());
                scanSafe = imqttScanSafeService.findByIds(scanSafeIds);
                if(CollectionUtil.isNotEmpty(scanSafe)){
                    boolean blue = situ.getBlueToothSwitch().equals(IMqttABSituationBlueToothSwitch.OPEN.getCode());
                    boolean wifi = situ.getWifiSwitch().equals(IMqttABSituationWifiSwitch.OPEN.getCode());
                    //电子围栏关闭
                    if(!blue){
                        scanSafe = scanSafe.stream().filter(s->!s.getType().equals(IMqttScanSafeTypeEnum.BLUETOOTH.getCode())).collect(Collectors.toList());
                    }
                    //wifi关闭
                    if(!wifi){
                        scanSafe = scanSafe.stream().filter(s->!s.getType().equals(IMqttScanSafeTypeEnum.WIFI.getCode())).collect(Collectors.toList());
                    }
                }
            }
        }
        map.put("scanSafe",scanSafe);
        return ok(map);
    }

    /**
     * 更新mqtt服务器配置
     * @return
     */
    @PostMapping("/reloadMqttConfig")
    public ResultBean reloadMqttConfig() {
        logger.info("--------------------修改设置后开启/关闭/重启mqtt服务--------------------");
        mqttInit.init(Command.MQTT_CLIENT_NAME);
        return ok();
    }

    /**
     * 获取mqtt系统设置
     * @return com.deskmedia.base.ResultBean
     * @author yuanlx
     * @since 2023/5/6 16:31
     */
    @PostMapping("/findMqttConfig")
    public ResultBean findMqttConfig() {
        String equmonitoringOfflineTime = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.EQUMONITORING_OFFLINE_TIME);

        //转map
        Map<String, Object> map = new HashMap<>();
        map.put("nowTime",new Date().getTime());
        map.put("uploadUrl",uploadUrl);
        //获取应用名单
        JSONObject params = new JSONObject();
        params.put("aType", IMqttAppTypeEnum.MUSTTO.getCode());
        map.put("mustAppList",imqttAppService.findIMqttAppPage(params, null, null));
        params.put("aType", IMqttAppTypeEnum.FORBIDDEN.getCode());
        map.put("forbiddenAppList",imqttAppService.findIMqttAppPage(params, null, null));
        map.put("equmonitoring_offline_time", equmonitoringOfflineTime);
        return new ResultBean(map);
    }
}
