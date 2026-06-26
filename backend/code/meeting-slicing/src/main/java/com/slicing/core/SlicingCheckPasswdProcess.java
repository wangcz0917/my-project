package com.slicing.core;


import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.base.ConstKit;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.FileHasPasswdException;
import com.deskmedia.utils.SM4Utils;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SlicingConstKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.MessageFormat;


/**
 * 切图文件密码检查处理器
 * @author chenjc
 * @date 2025-12-18 16:34
 */
public class SlicingCheckPasswdProcess extends SlicingProcess {

    /**
     * WORD格式
     */
    static String[] WORD_EXTENSION = {"doc", "docx"};

    /**
     * PPT格式
     */
    static String[] PPT_EXTENSION = {"ppt", "pptx"};

    /**
     * EXCEL格式
     */
    static String[] EXCEL_EXTENSION = {"xls", "xlsx"};


    private static Logger logger = LoggerFactory.getLogger(SlicingCheckPasswdProcess.class);

    private FileUtils fileUtils;

    public SlicingCheckPasswdProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    @Override
    public SlicingInfo get(){
        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);

        try {

            if(StrUtil.isBlank(slicingInfo.getPassword()) && slicingInfo.getClearPassword()){
                //设置失败切图
                slicingInfo.setIsSucceedSlicing(false);
                slicingInfo.setIsSucceedConverPdf(false);
                slicingInfo.setMessage("文档转PDF时失败，文档密码错误");
                throw new FileHasPasswdException(slicingInfo.setMessage("文档转PDF时失败，文档密码错误"));
            }
            if(StrUtil.isNotBlank(slicingInfo.getPassword()) && slicingInfo.getClearPassword()){
                //解密文件
                fileUtils.cleanPassword(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath(), slicingInfo.getSourceSuffix().toLowerCase(), slicingInfo.getPassword());
                //清除成功，设置密码为null
                slicingInfo.setPassword(null);
                return slicingInfo;
            }

            //判断是否已输入密码，但不清除文件
            if(StrUtil.isNotBlank(slicingInfo.getPassword())){
                return slicingInfo;
            }



            String sourceSuffix = slicingInfo.getSourceSuffix();
            boolean hasPassword = false;
            try(InputStream ins = Files.newInputStream(Paths.get(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()))){
                // 判断文档是否带密码
                if (ArrayUtil.contains(WORD_EXTENSION, sourceSuffix.toLowerCase())) {
                    hasPassword = fileUtils.checkWordHasPassword(ins);
                } else if (ArrayUtil.contains(PPT_EXTENSION, sourceSuffix.toLowerCase())) {
                    hasPassword = fileUtils.checkPptHasPassword(ins);
                } else if (ArrayUtil.contains(EXCEL_EXTENSION, sourceSuffix.toLowerCase())) {
                    hasPassword = fileUtils.checkExcelHasPassword(ins);
                } else if ("pdf".equalsIgnoreCase(sourceSuffix)) {
                    hasPassword = fileUtils.checkPdfHasPassword(ins);
                }
            }

            if (hasPassword) {
                //设置失败切图
                slicingInfo.setIsSucceedSlicing(false);
                slicingInfo.setIsSucceedConverPdf(false);
                slicingInfo.setMessage("文档携带密码");
                throw new FileHasPasswdException(MessageFormat.format("文件密码检查处理器：文档携带密码, 文件名={0}，文件地址={1}", slicingInfo.getSourceFileName(), slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()));
            }
        }catch (FileHasPasswdException passwdException){
            throw passwdException;
        } catch (Exception e) {
            throw new RuntimeException(MessageFormat.format("文件密码检查处理器：检查文件是否携带密码失败, 文件名={0}，文件地址={1}", slicingInfo.getSourceFileName(), slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()), e);
        }
        return slicingInfo;
    }
}
