package com.slicing.core;


import cn.hutool.core.util.ArrayUtil;
import com.slicing.utils.SlicingConstKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * html转换构造器
 * 根据切图信息返回相应的html处理程序
 * @author chenjc
 * @date 2024/1/26 11:36
 */
public class HtmlProcessBuilder {

    private static final Logger logger = LoggerFactory.getLogger(HtmlProcessBuilder.class);

    private static final Function<SlicingInfo, SlicingProcess> needlessHtmlProcess = (slicingInfo -> new SlicingProcess(slicingInfo){
        @Override
        public SlicingInfo get() {
            logger.info("html转换构造器：该文件的处理方式规定，不需要转为html");
            return slicingInfo;
        }
    });

    private static final Function<SlicingInfo, SlicingProcess> nonsupportHtmlProcess = (slicingInfo -> new SlicingProcess(slicingInfo){
        @Override
        public SlicingInfo get() {
            logger.warn("html转换构造器：不支持的文件，源文件名={}", slicingInfo.getSourceFileName());
            return slicingInfo;
        }
    });

    public static SlicingProcess build(SlicingInfo slicingInfo){

        if(!slicingInfo.getNeedConvertHtml()){
            return needlessHtmlProcess.apply(slicingInfo);
        }


        SlicingProcess slicingProcess = null;
        //源文件后缀
        String suffix = slicingInfo.getSourceSuffix();


        if(ArrayUtil.contains(SlicingConstKit.PPT_SUFFIX, suffix)){
            slicingProcess = new PPT2HTMLProcess(slicingInfo);
        }else if(ArrayUtil.contains(SlicingConstKit.EXCEL_SUFFIX, suffix)){
            slicingProcess = new ExcelHTMLProcess(slicingInfo);
        }

        //文档无法转为HTML
        if(slicingProcess == null){
            slicingProcess = nonsupportHtmlProcess.apply(slicingInfo);
        }

        return slicingProcess;
    }



}
