package com.slicing.core;


import cn.hutool.core.util.ArrayUtil;
import com.aspose.slides.ISlide;
import com.aspose.slides.LoadFormat;
import com.aspose.slides.Presentation;
import com.aspose.words.Document;
import com.aspose.words.PageInfo;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SM4.SM4Utils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.common.PDRectangle;

import java.awt.geom.Dimension2D;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.text.MessageFormat;
import java.util.*;

/**
 * 针对不需要切图的文件进行处理
 * 注意：处理不需要切图的文件，不是不能切图的文件
 *
 *
 * @author chenjc
 * @date 4/7/2024 17:07
 */
@Slf4j
public class SlicingAnalysisFilePageProcess extends SlicingProcess {

    /**
     * 页面放大比例
     * @author chenjc
     * @date 2025-04-15 15:28
     */
    private static final double PAGE_ZOOM_SCALE = 1.3333;

    public SlicingAnalysisFilePageProcess(SlicingInfo slicingInfo) {
        super(slicingInfo);
    }





    @Override
    public SlicingInfo get(){

        try{

            //需要切图，不进行文件页分析
            if(slicingInfo.getNeedSlicing()){
                return slicingInfo;
            }

            log.info("分析文件页信息：因当文件只转PDF而不需要被切图，所以需要分析文件页的宽高，保证后续向原文档插图功能正常");

            String sourceSuffix = slicingInfo.getSourceSuffix();

            if(ArrayUtil.contains(SlicingConstKit.PPT_SUFFIX, sourceSuffix)){
                analysisPagePpt(slicingInfo);
            }
            else if(ArrayUtil.contains(SlicingConstKit.WORD_SUFFIX, sourceSuffix)){
                analysisPageWord(slicingInfo);
            }
            else if(SlicingConstKit.PDF_SUFFIX.equals(sourceSuffix) || SlicingConstKit.OFD_SUFFIX.equals(sourceSuffix)){
                analysisPagePdf(slicingInfo);
            }
            else{
                log.error("分析文件页信息失败：不支持的文件，源文件名={}", slicingInfo.getSourceFileName().concat("." + slicingInfo.getSourceSuffix()));
            }

            log.info("分析文件页信息结束：源文件名={}", slicingInfo.getSourceFileName().concat("." + slicingInfo.getSourceSuffix()));

        }catch (Exception e){
            log.error("分析文件页信息失败：可能导致后续向原文档插图异常，源文件名={}", slicingInfo.getSourceFileName().concat("." + slicingInfo.getSourceSuffix()));
        }

        return slicingInfo;
    }



    @SneakyThrows
    private void analysisPagePpt(SlicingInfo slicingInfo){

        String sourceFileAbsolutePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();
        File sourceFile = new File(sourceFileAbsolutePath);


        InputStream fileInput = null;
        Presentation pres = null;
        InputStream license = null;
        // aspose-slides依赖版本22.5不需要增加设置授权
        com.aspose.slides.License aposeLic = new com.aspose.slides.License();
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            aposeLic.setLicense(license);

            fileInput = Files.newInputStream(sourceFile.toPath(), StandardOpenOption.READ);
            com.aspose.slides.LoadOptions options = new com.aspose.slides.LoadOptions(LoadFormat.Auto);
            options.setPassword(slicingInfo.getPassword());
            pres = new Presentation(fileInput, options);

            List<SlicingResponse.SlicingPage> slicingPages = Optional.ofNullable(slicingInfo.getSlicingPages()).orElseGet(() -> Collections.synchronizedList(new ArrayList<>()));

            Date nowDate = new Date();

            for (int i = 0; i < pres.getSlides().size(); i++) {
                ISlide slide = pres.getSlides().get_Item(i);
                String text = slide.getNotesSlideManager().addNotesSlide().getNotesTextFrame().getText();
                Dimension2D pageSize = slide.getPresentation().getSlideSize().getSize();
                double width = pageSize.getWidth();
                double height = pageSize.getHeight();
                SlicingResponse.SlicingPage slicingPage = new SlicingResponse.SlicingPage();
                slicingPage.setMeetingDatumId(slicingInfo.getMeetingDatumId());
                slicingPage.setPageNum(i + 1);
                slicingPage.setFillTime(nowDate);
                slicingPage.setImgHeight(height * PAGE_ZOOM_SCALE);
                slicingPage.setImgWidth(width * PAGE_ZOOM_SCALE);
                slicingPages.add(slicingPage);
            }


            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(fileInput);
        } finally {
            FileUtils.closeInputStream(fileInput);
        }
    }

    @SneakyThrows
    private void analysisPageWord(SlicingInfo slicingInfo){


        InputStream fileInput = null;
        Document wordDoc = null;
        InputStream license = null;
        // aspose-slides依赖版本22.5不需要增加设置授权
        com.aspose.slides.License aposeLic = new com.aspose.slides.License();
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            aposeLic.setLicense(license);

            if (!org.springframework.util.StringUtils.isEmpty(slicingInfo.getPassword())) {
                com.aspose.words.LoadOptions options = new com.aspose.words.LoadOptions(slicingInfo.getPassword());
                wordDoc = new Document(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath(), options);
            } else {
                wordDoc = new Document(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
            }

            List<SlicingResponse.SlicingPage> slicingPages = Optional.ofNullable(slicingInfo.getSlicingPages()).orElseGet(() -> Collections.synchronizedList(new ArrayList<>()));

            Date nowDate = new Date();

            for (int i = 0; i < wordDoc.getPageCount(); i++) {
                PageInfo pageInfo = wordDoc.getPageInfo(i);

                float widthInPoints = pageInfo.getWidthInPoints();
                float heightInPoints = pageInfo.getHeightInPoints();
                SlicingResponse.SlicingPage slicingPage = new SlicingResponse.SlicingPage();
                slicingPage.setMeetingDatumId(slicingInfo.getMeetingDatumId());
                slicingPage.setPageNum(i + 1);
                slicingPage.setFillTime(nowDate);
                slicingPage.setImgWidth(new Double(widthInPoints * PAGE_ZOOM_SCALE));
                slicingPage.setImgHeight(new Double(heightInPoints * PAGE_ZOOM_SCALE));
                slicingPages.add(slicingPage);
            }

            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(fileInput);
        }finally {
            FileUtils.closeInputStream(fileInput);
        }
    }

    @SneakyThrows
    private void analysisPagePdf(SlicingInfo slicingInfo){

        //PDF文件地址
        String pdfFileAbsolutePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();
        //OFD文件使用转换后的地址PDF地址
        if(SlicingConstKit.OFD_SUFFIX.equals(slicingInfo.getSourceSuffix())){
            if(!slicingInfo.getIsSucceedConverPdf()){
                log.error(MessageFormat.format("由于ODF文件转PDF文件失败，无法解析文件页信息，odf文件地址={0}", slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()));
                return;
            }
            pdfFileAbsolutePath = slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath();
        }
        File sourceFile = new File(pdfFileAbsolutePath);

        try  (FileInputStream splitStream = new FileInputStream(sourceFile);
              PDDocument splitDocument = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(splitStream))){

            List<SlicingResponse.SlicingPage> slicingPages = Optional.ofNullable(slicingInfo.getSlicingPages()).orElseGet(() -> Collections.synchronizedList(new ArrayList<>()));
            Date nowDate = new Date();
            for (int i = 0; i < splitDocument.getNumberOfPages(); i++) {
                PDPage page = splitDocument.getPage(i);
                PDRectangle mediaBox = page.getMediaBox();
                float width = mediaBox.getWidth();
                float height = mediaBox.getHeight();
                SlicingResponse.SlicingPage slicingPage = new SlicingResponse.SlicingPage();
                slicingPage.setMeetingDatumId(slicingInfo.getMeetingDatumId());
                slicingPage.setPageNum(i + 1);
                slicingPage.setFillTime(nowDate);
                slicingPage.setImgWidth(new Double(width * PAGE_ZOOM_SCALE));
                slicingPage.setImgHeight(new Double(height * PAGE_ZOOM_SCALE));
                slicingPages.add(slicingPage);
            }

        }
    }



}
