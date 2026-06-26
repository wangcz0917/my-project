package com.deskmedia.api.com;


import com.fazecast.jSerialComm.SerialPort;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * @author zhouxiong
 * @date 2023/3/24
 */
public interface DataAvailableListener {
    /**
     * 串口存在有效数据
     */
    void dataAvailable(SerialPort serialPort) throws IOException, InterruptedException;
}
