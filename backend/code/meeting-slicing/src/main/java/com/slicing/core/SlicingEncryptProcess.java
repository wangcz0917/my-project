package com.slicing.core;


import cn.hutool.core.util.StrUtil;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.utils.SM4Utils;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SlicingConstKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.text.MessageFormat;


/**
 * 切图文件解密处理器
 * @author chenjc
 * @date 2025-03-05 14:28
 */
public class SlicingEncryptProcess extends SlicingProcess {


    private static Logger logger = LoggerFactory.getLogger(SlicingEncryptProcess.class);

    private FileUtils fileUtils;

    public SlicingEncryptProcess(SlicingInfo slicingInfo) {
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
            //源文件加密
            File sourceFile = new File(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
            if(sourceFile.exists()){
                SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), sourceFile, datumEncryptConfig);
            }

            //PDF加密（源文件不能是PDF，因为已经对源文件加密了）
            if(!SlicingConstKit.PDF_SUFFIX.equalsIgnoreCase(slicingInfo.getSourceSuffix()) && slicingInfo.getIsSucceedConverPdf() && StrUtil.isNotBlank(slicingInfo.getConverPdfPath())){
                File file = new File(slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath());
                if(file.exists()){
                    SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), file, datumEncryptConfig);
                    logger.info(MessageFormat.format("PDF文档加密成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
                }
            }
            //html压缩包加密
            if(slicingInfo.getIsSucceedConvertHtml() && StrUtil.isNotBlank(slicingInfo.getHtmlZipPath())){
                File file = new File(slicingInfo.getHtmlZipPath());
                if(file.exists()){
                    SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), file, datumEncryptConfig);
                    logger.info(MessageFormat.format("HTML压缩包文档加密成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
                }
            }
            //dzi压缩包加密
            if(slicingInfo.getIsSucceedConvertSmallPicture() && StrUtil.isNotBlank(slicingInfo.getDziZipPath())){
                File file = new File(slicingInfo.getDziZipPath());
                if(file.exists()){
                    SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), file, datumEncryptConfig);
                    logger.info(MessageFormat.format("DZI压缩包文档加密成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
                }
            }
            //针对DWG文件特殊处理，该类型文件会在转小图的过程中产生一张图片，需对该图片进行加密
            if(slicingInfo.getSourceFilePath().toLowerCase().endsWith(".dwg")){
                String dwgToImgPath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath().replaceAll("(?i)dwg", SlicingConstKit.SLICING_IMG_SUFFIX);
                File file = new File(dwgToImgPath);
                if(file.exists()){
                    SM4Utils.encryptFile(SM4Utils.encryptMeetingDatumKey(slicingInfo.getMeetingDatumId()).getBytes(), file, datumEncryptConfig);
                    logger.info(MessageFormat.format("dwg转图片加密成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
                }
            }

        }catch (Exception e) {
            logger.error(slicingInfo.setMessage("文档解密失败"), e);
        }
        return slicingInfo;
    }
}
