package com.deskmedia.config;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.device.entity.CommandType;
import com.deskmedia.business.device.entity.DeviceCommand;
import com.deskmedia.business.device.entity.DeviceProtocol;
import com.deskmedia.business.device.service.ICommandTypeService;
import com.deskmedia.business.device.service.IDeviceCommandService;
import com.deskmedia.business.device.service.IDeviceProtocolService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.component.InitializeBasicDataComponent;
import com.deskmedia.core.EsClient;
import com.deskmedia.enumer.DeviceCommandTypeEnum;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.iotKeyBoard.InitializeIotKeyBoard;
import com.deskmedia.rocketmq.consumer.VoiceCustomer;
import com.deskmedia.thread.AddSocketThread;
import com.deskmedia.utils.SocketUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.util.ResourceUtils;

import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 初始化配置
 * 备注：可以在这里做一些初始化配置
 *
 * @author chenjiacheng
 * @since 2020/6/12 14:38
 */
@Slf4j
@Component
public class InitializeConfig implements ApplicationListener<ContextRefreshedEvent> {

    @Value("${wx.ma.open}")
    private Boolean wxMaOpen;
    @Value("${wx.mp.open}")
    private Boolean wxMpOpen;
    @Value("${ding.open}")
    private Boolean dingOpen;
    @Value("${device.listener.open}")
    private Boolean deviceListener;
    @Value("${elasticsearch.uris}")
    private String elasticsearchUris;
    @Value("${luxand.licence.key}")
    public String luxandLicenceKey;
    @Value("${upload.root}")
    public String uploadRoot;

    @Autowired
    private ICommandTypeService commandTypeService;

    @Autowired
    private IDeviceCommandService deviceCommandService;

    @Autowired
    private IDeviceProtocolService deviceProtocolService;
    @Autowired
    private InitializeIotKeyBoard initializeIotKeyBoard;

    @Autowired
    private InitializeBasicDataComponent initializeBasicDataComponent;
    @Autowired
    private SystemFontService systemFontService;
	@Autowired
	private VoiceCustomer voiceCustomer;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {

        //将需要监听的socket加载到内存
        if(deviceListener != null && deviceListener){
            initSocket();
        }
        // 增加监听iot按键板设备，是否监听根据查询数据进行增加监听
        initializeIotKeyBoard.init();
        //初始化卢锡安识别
        //LuxAndInit.init(luxandLicenceKey);
        //初始化ES客户端连接
        EsClient.initClient(elasticsearchUris);

        //初始化基础数据
        initializeBasicDataComponent.initialize();

        try{
            //初始化默认接口参数名
            ConstKit.ApiParamExplainMap = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.API_PARAM_EXPLAIN)).getInnerMap().entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().toString()));
        }catch (Exception e){
            log.warn("初始化默认接口参数名失败", e);
        }

        initAsposeLicense();
    }


    public void initSocket() {
//		DeviceCommand d = new DeviceCommand();
//		d.setIsLongConnection(true);
        List<DeviceCommand> deviceCommands = deviceCommandService.list(new LambdaQueryWrapperX<DeviceCommand>()
                .eq(DeviceCommand::getIsLongConnection, true));
        List<String> deviceIds = deviceCommands.stream().map(DeviceCommand::getDeviceId).distinct().collect(Collectors.toList());
        if (!deviceIds.isEmpty()) {
//            CommandType c = new CommandType();
//            c.setCommandId(DeviceCommandTypeEnum.DEVICE.getValue());
            List<CommandType> commandTypes = commandTypeService.list(new LambdaQueryWrapperX<CommandType>()
                    .eq(CommandType::getCommandId, DeviceCommandTypeEnum.DEVICE.getValue()));
            Map<String, String> map = commandTypes.stream().filter(commandType -> ObjectUtil.isNotNull(commandType.getControlDeviceId())).collect(Collectors.toMap(CommandType::getPkid, CommandType::getControlDeviceId));
            Set<String> set = new HashSet<>();
            for (String deviceId : deviceIds) {
                set.add(map.get(deviceId));
            }

            List<DeviceProtocol> deviceProtocols = deviceProtocolService.list();
            Map<String, DeviceProtocol> deviceProtocolMap = deviceProtocols.stream().collect(Collectors.toMap(DeviceProtocol::getPkid, v -> v));

            for (String id : set) {
                DeviceProtocol deviceProtocol = deviceProtocolMap.get(id);
                if (ObjectUtil.isNotNull(deviceProtocol)) {
                    String key = deviceProtocol.getIp() + "#" + deviceProtocol.getPort();
                    if (!SocketUtils.socketMap.containsKey(key)) {
                        new Thread(new AddSocketThread(deviceProtocol.getIp(), deviceProtocol.getPort())).start();
                    }
                }
            }

		}
	}

	private void initAsposeLicense(){

		try {
			Resource resources = new PathMatchingResourcePatternResolver().getResource(ResourceUtils.CLASSPATH_URL_PREFIX + "/license/Aspose.Total.Java.lic");
			InputStream license = resources.getInputStream();
			com.aspose.words.License word = new com.aspose.words.License();
			word.setLicense(license);
		} catch (Exception e) {
			log.error("注册Aspose Word失败", e);
        }
    }


}
