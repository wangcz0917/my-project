package com.slicing.core;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpException;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.enums.FileProcessMethodEnum;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SM4.SM4Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.function.BiConsumer;

/**
 * 文件处理完成处理器
 *
 * @author chenjc
 * @date 2024/1/24 19:33
 */
public class CompleteProcess implements BiConsumer<SlicingInfo, Throwable> {

    private static final Logger logger = LoggerFactory.getLogger(CompleteProcess.class);

    private SlicingInfo slicingInfo;
    private Boolean minioEnabled;
    private FileUtils fileUtils;


    public CompleteProcess() {
    }

    public CompleteProcess(SlicingInfo slicingInfo, Boolean minioEnabled, FileUtils fileUtils) {
        this.slicingInfo = slicingInfo;
        this.minioEnabled = minioEnabled;
        this.fileUtils = fileUtils;
    }


    @Override
    public void accept(SlicingInfo slicingInfo, Throwable throwable) {

        //防止文件处理过程中出现异常，导致处理对象丢失，所以直接使用构造函数中的对象
        slicingInfo = this.slicingInfo;


        try {

            if (throwable != null) {
                //回调切图信息
                HttpUtil.post(slicingInfo.getCallbackUrl(), JSONObject.toJSONString(SlicingResponse.error(slicingInfo.getIsSuccessCompression(), slicingInfo.getMeetingDatumId(), slicingInfo.getMessage())), SlicingConstKit.CALLBACK_TIMEOUT);
                logger.error("文件处理完成，但出现异常", throwable);
                return;
            }

            int processResult = FileProcessMethodEnum.NOT_PROCESS.getValue();

            if (slicingInfo.getIsSucceedConverPdf()) {
                processResult += FileProcessMethodEnum.CONVERT_PDF.getValue();
            }
            if (slicingInfo.getIsSucceedSlicing()) {
                processResult += FileProcessMethodEnum.CONVERT_SLICING.getValue();
            }
            if (slicingInfo.getIsSucceedConvertHtml()) {
                processResult += FileProcessMethodEnum.CONVERT_HTML.getValue();
            }
            if (slicingInfo.getIsSucceedConvertSmallPicture()) {
                processResult += FileProcessMethodEnum.CONVERT_SMALL_PICTURE.getValue();
            }


            logger.info("文件处理完成");

            if (StrUtil.isEmpty(slicingInfo.getCallbackUrl())) {

                throw new HttpException("未获取到回调地址");
            }

            //判断是否处理成功
            if (!FileProcessMethodEnum.NOT_PROCESS.getValue().equals(processResult)) {

                if (minioEnabled) {
                    fileUtils.saveFolder(slicingInfo.getUploadRootPath() + slicingInfo.getSlicingFolderPath() + "/" + slicingInfo.getMeetingId() + "/" + slicingInfo.getSourceFileName());
                    try {
                        File newFile = FileUtil.newFile(slicingInfo.getUploadRootPath() + slicingInfo.getSlicingImagePath());
                        FileUtils.deleteLocalFolder(newFile.getParent());
                    } catch (Exception e) {
                        logger.error("切图成功，但将切图文件上传至minio时失败", e);
                    }
                }

                logger.info("切图成功:{}", slicingInfo.getSourceFileName());

                //回调切图信息
                SlicingResponse slicingResponse = SlicingResponse.success(slicingInfo.getIsSuccessCompression(), slicingInfo.getMeetingDatumId(), slicingInfo.getSlicingPages(), slicingInfo.getSlicingCatalogues());
                //设置处理结果
                slicingResponse.setProcessResult(processResult);
                slicingResponse.setClearPassword(slicingInfo.getClearPassword());
                logger.info("切图成功回调地址:{},回调请求参数：{}", slicingInfo.getCallbackUrl(), JSONObject.toJSONString(slicingResponse));
                String callbackResult = HttpUtil.post(slicingInfo.getCallbackUrl(), JSONObject.toJSONString(slicingResponse), SlicingConstKit.CALLBACK_TIMEOUT);
                logger.info("切图成功回调结果:{}", callbackResult);
                /*logger.error("《记录文件切图少一页的问题》循环回调切图页数据:");
                for (int i = 0; i < slicingInfo.getSlicingPages().size(); i++) {
                    String data = slicingInfo.getSlicingPages().get(i) == null ? "null" : slicingInfo.getSlicingPages().get(i).toString();
                    logger.error("切图页数据:" + data);
                }*/


            } else {

                logger.info("切图失败回调地址:{},回调请求参数：{}", slicingInfo.getCallbackUrl(),JSONObject.toJSONString(SlicingResponse.error(slicingInfo.getIsSuccessCompression(), slicingInfo.getMeetingDatumId(), slicingInfo.getMessage())));
                //回调切图信息
                String callbackResult =  HttpUtil.post(slicingInfo.getCallbackUrl(), JSONObject.toJSONString(SlicingResponse.error(slicingInfo.getIsSuccessCompression(), slicingInfo.getMeetingDatumId(), slicingInfo.getMessage())), SlicingConstKit.CALLBACK_TIMEOUT);
                logger.info("切图失败回调结果:{}", callbackResult);
            }


        }

        //回调失败
        catch (HttpException e) {
            logger.warn("回调失败", e);
        } catch (Exception e) {
            //切图失败
            logger.error("切图获取结果失败", e);
        } finally {

            //手动释放GC
            System.gc();
        }

    }

}
