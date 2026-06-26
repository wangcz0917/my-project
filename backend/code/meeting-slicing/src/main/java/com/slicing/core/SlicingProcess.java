package com.slicing.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.MessageFormat;
import java.util.function.Supplier;

public class SlicingProcess implements Supplier<SlicingInfo> {

    private static Logger logger = LoggerFactory.getLogger(SlicingPptProcess.class);

    /***
     * 切图信息
     */
    protected SlicingInfo slicingInfo;


    public SlicingProcess() {
    }

    public SlicingProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    @Override
    public SlicingInfo get() {

        if(!slicingInfo.getNeedSlicing()){
            logger.info(MessageFormat.format("当前文件不需要切图，文件所在位置 {0}", slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()));
        }

        return slicingInfo;
    }
}
