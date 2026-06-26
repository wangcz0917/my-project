package com.slicing.core;


import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.utils.SM4Utils;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.text.MessageFormat;


/**
 * 切图文件解密处理器
 * @author chenjc
 * @date 2025-03-05 14:28
 */
public class SlicingDecryptProcess extends SlicingProcess {


    private static Logger logger = LoggerFactory.getLogger(SlicingDecryptProcess.class);

    private FileUtils fileUtils;

    public SlicingDecryptProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    @Override
    public SlicingInfo get(){
        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = slicingInfo.getDatumEncryptConfig();
        if (datumEncryptConfig == null || !datumEncryptConfig.isEnable()) {
            return slicingInfo;
        }

        long old = System.currentTimeMillis();
        try {
            SM4Utils.decryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), new File(slicingInfo.getUploadRootPath()+slicingInfo.getSourceFilePath()), datumEncryptConfig);
            logger.info(MessageFormat.format("文档解密成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
        }catch (Exception e) {
            logger.error(slicingInfo.setMessage("文档解密失败"), e);
        }
        return slicingInfo;
    }
}
