package com.slicing.core;


import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.FileUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.Date;


/**
 * 不切图处理器具体过程
 * @author chenjiacheng
 * @since 2020/6/1 17:54
 */
public class SlicingNeverProcess extends SlicingProcess {


    private static Logger logger = LoggerFactory.getLogger(SlicingNeverProcess.class);

    private FileUtils fileUtils;

    public SlicingNeverProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    @Override
    public SlicingInfo get(){
        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        //必须需要转为PDF才能被处理
        if (!slicingInfo.getIsSucceedConverPdf()) {
            return slicingInfo;
        }

        Date currentDate = new Date();

        PDDocument document = null;

        long old = System.currentTimeMillis();

        try {

            //获取PDF文档
            document = fileUtils.getPDFDecryptDcument(slicingInfo);

            // 得到获取的文档总页数
            int pageCount = document.getNumberOfPages();

            //生成每页数据
            for (int splitIndex = 0; splitIndex < pageCount; splitIndex++) {
                slicingInfo.getSlicingPages().add(new SlicingResponse.SlicingPage(slicingInfo.getMeetingDatumId(), splitIndex + 1,null,null,null,null,0d,0d,currentDate));
            }

            //设置文件切图成功
            slicingInfo.setIsSucceedSlicing(true);
            slicingInfo.setMessage("处理成功");

            logger.info(MessageFormat.format("文档处理成功，不切图模式生成每页数据，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));

        } catch (IOException e) {
            logger.error(slicingInfo.setMessage("PDF处理时，获取PDF文档失败，请检查文件是否存在"), e);
        } catch (Exception e) {
            logger.error(slicingInfo.setMessage("PDF处理失败"), e);
        } finally {
            fileUtils = null;
              if (document != null) {
                try {
                    document.close();
                } catch (IOException e) {
                    logger.warn("PDF处理时，关闭文档流失败", e);
                }
            }

        }
        return slicingInfo;
    }





}
