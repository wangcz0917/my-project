package com.slicing.core;


import lombok.extern.slf4j.Slf4j;

/**
 * 针对不支持切图的文件进行处理
 *
 * @author chenjc
 * @date 4/7/2024 17:07
 */
@Slf4j
public class SlicingNonsupportSlicingProcess extends SlicingProcess {



    @Override
    public SlicingInfo get(){
        log.error("切图程序构造器：不支持的文件，源文件名={}", slicingInfo.getSourceFileName());
        return slicingInfo;
    }





}
