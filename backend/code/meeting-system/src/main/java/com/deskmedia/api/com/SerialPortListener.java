package com.deskmedia.api.com;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.scheduler.utils.SpringContextUtil;
import com.fazecast.jSerialComm.SerialPort;
import com.fazecast.jSerialComm.SerialPortDataListener;
import com.fazecast.jSerialComm.SerialPortEvent;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 串口监听
 */
@Component
@Slf4j
public class SerialPortListener implements SerialPortDataListener, ApplicationRunner {

    private static final Logger logger = LoggerFactory.getLogger(SerialPortListener.class);

    @Autowired
    private final DataAvailableListenerImpl dataAvailableListener;
    public static SerialPort serialPort;
    private ParamConfigSystemService paramConfigSystemService;


    public SerialPortListener(DataAvailableListenerImpl dataAvailableListener) {
        this.dataAvailableListener = dataAvailableListener;
    }


    @Override
    public int getListeningEvents() {
        //必须是return这个才会开启串口工具的监听
        return SerialPort.LISTENING_EVENT_DATA_AVAILABLE;
    }

    @SneakyThrows
    @Override
    public void serialEvent(SerialPortEvent serialPortEvent) {
        if (dataAvailableListener != null) {
            dataAvailableListener.dataAvailable(serialPort);
        }
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        //获取com口监听配置
        paramConfigSystemService = SpringContextUtil.getBean(ParamConfigSystemService.class);

        SystemParamConfig.ComPortConfig tcpTimesConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.COM_PORT_CONFIG), SystemParamConfig.ComPortConfig.class);

        //是否开启监听
        Boolean enable = tcpTimesConfig.getEnable();

        if (enable){

            //端口名称
            String comName = tcpTimesConfig.getComPort();
            //波特率（默认9600）
            Integer baudRate = tcpTimesConfig.getBaudRate();

            try {

                //打开串口
                logger.info("打开指定com口："+comName);
                serialPort = SerialPortManager.openPort(comName, baudRate);
                logger.info("=========开始设置串口监听器=========");
                //给当前串口对象设置监听器
                SerialPortManager.addListener(serialPort, new DataAvailableListenerImpl() {{
                    dataAvailable(serialPort);
                }});

            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }
}
