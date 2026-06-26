package com.slicing.core;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ZipUtil;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 切图程序构造器
 * 根据切图信息返回相应的切图处理程序
 * @author chenjc
 * @date 2024/1/26 11:36
 */
public class SlicingProcessBuilder {

    private static final Logger logger = LoggerFactory.getLogger(SlicingProcessBuilder.class);

    private static final Function<SlicingInfo, SlicingProcess> needlessSlicingProcess = (slicingInfo -> new SlicingProcess(slicingInfo){
        @Override
        public SlicingInfo get() {
            logger.info("切图程序构造器：该文件的处理方式规定，不需要切图");
            return slicingInfo;
        }
    });

    private static final Function<SlicingInfo, SlicingProcess> nonsupportSlicingProcess = (slicingInfo -> new SlicingProcess(slicingInfo){
        @Override
        public SlicingInfo get() {
            logger.error("切图程序构造器：不支持的文件，源文件名={}", slicingInfo.getSourceFileName());
            return slicingInfo;
        }
    });


    public static SlicingProcess build(SlicingInfo slicingInfo){

        //不需要切图，也不需要转转小图
        if(!slicingInfo.getNeedSlicing()){
            return needlessSlicingProcess.apply(slicingInfo);
        }

        //根据文档类型创建具体的切图服务
        SlicingProcess slicingProcess = null;
        //获取文档文件小写后缀
        String lowerCaseSuffix = slicingInfo.getSourceSuffix().toLowerCase();



        //如果需要切图则返回相应的处理器
        //根据需要与能够来决定切图程序

        //如果该文件需要转为PDF则优先使用PDF切图
        if (slicingInfo.getNeedConvertPdf() || slicingInfo.getIsSucceedConverPdf()) {
            slicingProcess = new SlicingPdfProcess(slicingInfo);
        }
        //如果文件需要切图且能够直接切图，则直接切图
        else {

            //word直接切图
            if (ArrayUtil.contains(SlicingConstKit.WORD_SUFFIX, lowerCaseSuffix)) {
                slicingProcess = new SlicingWordProcess(slicingInfo);
            }
            //ppt直接切图
            else if (ArrayUtil.contains(SlicingConstKit.PPT_SUFFIX, lowerCaseSuffix)) {
                slicingProcess = new SlicingPptProcess(slicingInfo);
            }
        }

        //不支持切图的文件后缀
        if(slicingProcess == null){
            slicingProcess = nonsupportSlicingProcess.apply(slicingInfo);
        }

        return slicingProcess;
    }

    /**
     * 切图完成
     * @author chenjc
     * @date 2024/1/30 15:16
     */
    public static class CompleteFuture implements BiFunction<SlicingInfo, Throwable, SlicingInfo> {

        @Override
        public SlicingInfo apply(SlicingInfo slicingInfo, Throwable throwable) {
            //将异常抛出，直至链尾统一处理
            if(throwable != null){
                throw new RuntimeException(throwable);
            }
            //成功
            if(throwable == null && slicingInfo != null && slicingInfo.getIsSucceedSlicing()){
                slicingInfo.setIsSucceedSlicing(true);
                //切图文件打包
                String outFolder = slicingInfo.getUploadRootPath() + slicingInfo.getSlicingFolderPath() + "/" + slicingInfo.getMeetingId() + "/" + slicingInfo.getSourceFileName();
                String pageZipPath = outFolder + "/" + slicingInfo.getSourceFileName() + "_page.zip";

                String slicingAbsoluteImagePath = slicingInfo.getUploadRootPath() + "/" + slicingInfo.getSlicingImagePath();
                File zipFile = new File(pageZipPath);
                ZipUtil.zip(slicingAbsoluteImagePath,zipFile.getPath(), true);
            }

            return slicingInfo;
        }

    }


}
