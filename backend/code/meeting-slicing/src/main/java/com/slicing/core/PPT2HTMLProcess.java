package com.slicing.core;


import cn.hutool.core.util.ZipUtil;
import com.ispringsolutions.ispringsdk.ClassFactory;
import com.ispringsolutions.ispringsdk.IPresentationConverter;
import com.ispringsolutions.ispringsdk.PresentationType;
import com.slicing.utils.SlicingConstKit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.File;
import java.text.MessageFormat;

/**
 * Created with IntelliJ IDEA.
 * Description: PPT转换为HTML
 *
 * 1.调用构造函数将需要转换的切图信息传入
 * 2.将文件转为HTML，并将转换后的HTML信息储存到切图信息中
 * @see SlicingInfo
 *
 * @Author:chenjh
 * @Date:2019/8/9 14:41
 */
public class PPT2HTMLProcess  extends SlicingProcess {

    private static final Logger logger = LoggerFactory.getLogger(PPT2HTMLProcess.class);

    public PPT2HTMLProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }


    public SlicingInfo get() {

        //是否需要转HTML
        if(!slicingInfo.getNeedConvertHtml()){
            logger.info("该文件处理方式规定不需要转为HTML");
            return slicingInfo;
        }


        logger.info("开始转换文档为HTML");

        //源文件后缀
        String suffix = slicingInfo.getSourceSuffix();
        //源文件地址
        String sourceFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();

        System.out.println("------sourceFilePath:"+sourceFilePath);
        // 当前源文件地址去掉后缀,替换成html后缀，并替换创建的Pdf文件的地址
        String converHTMLPath = org.apache.commons.lang3.StringUtils.removeEnd(sourceFilePath, suffix).concat(SlicingConstKit.HTML_SUFFIX);
        String htmlPath = org.apache.commons.lang3.StringUtils.removeEnd(slicingInfo.getSourceFilePath(), suffix).concat(SlicingConstKit.HTML_SUFFIX);
        //将HTML相对输出路径保存到切图信息中
        slicingInfo.setConverHtmlPath(htmlPath);
        //将HTML相对输出路径保存到切图信息中
        slicingInfo.setConverHtmlPath(htmlPath);

        long old = System.currentTimeMillis();
        IPresentationConverter pc = ClassFactory.createPresentationConverter();

        //PPT转html不能传入InputStream,故生成临时文件解密后传给 IPresentationConverter;
//        File sourceFile=new File(sourceFilePath);
//        String decryptFileName=sourceFile.getName();
//        try {
//            //生成临时文件
//            sourceFile=File.createTempFile(decryptFileName.substring(0,decryptFileName.lastIndexOf(".")), decryptFileName.substring(decryptFileName.lastIndexOf(".")));//创建临时文件
//            //解密
//            SM4Utils.decryptFileCreateNewFile(sourceFilePath,sourceFile.getPath());
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        sourceFile.deleteOnExit();
//        //替换原本被加密文件的路径
//        sourceFilePath=sourceFile.getPath();
        try {
            pc.licenseManager().licenseKey("GEWK1-5MT06-80H08-1K641-N291E-1S4VX-7GDEC-VNJYS-WF4C7-7DWEC");
            pc.openPresentation(sourceFilePath);
            pc.presentation().presenters().company().removeLogo();
            /* 设置页面生成的宽高*/
            if(!StringUtils.isEmpty(slicingInfo.getHtmlHiget()) && !StringUtils.isEmpty(slicingInfo.getHtmlWidth())){
                pc.presentation().slideHeight(slicingInfo.getHtmlHiget());
                pc.presentation().slideWidth(slicingInfo.getHtmlWidth());
            }
            /*设置HTML的背景色*/
            pc.settings().appearance().backgroundColor(7631988);
//            pc.settings().appearance().screenHeight(1080);
//            pc.settings().appearance().screenWidth(1920);
            /*页面标题*/
//            pc.presentation().title("");
            /*允许外部调用*/
            pc.settings().html5().presentationPlayer().corePlugins().enablePresentationConnector(true);
            /*因谷歌不允许自动播放 遂设置为false*/
            pc.settings().playback().autoStart(false);

            pc.generateHtml5Presentation(converHTMLPath, PresentationType.PT_COMPOUND, "", null);
            pc.presentation().close();


            //html文件打包
            String outFolder = slicingInfo.getUploadRootPath() + slicingInfo.getSlicingFolderPath() + "/" + slicingInfo.getMeetingId() + "/" + slicingInfo.getSourceFileName();
            String htmlResourceFolder = outFolder + "/data";
            String htmlZipPath = outFolder + "/" + slicingInfo.getSourceFileName() + "_html.zip";

            File zipFile = new File(htmlZipPath);
            File htmlFilePathFile = new File(converHTMLPath);
            File htmlResourceFolderPathFile = new File(htmlResourceFolder);
            ZipUtil.zip(zipFile, true, htmlFilePathFile, htmlResourceFolderPathFile);
            slicingInfo.setHtmlZipPath(htmlZipPath);

            slicingInfo.setIsSucceedConvertHtml(true);
        } catch (Exception var7) {
            logger.error("转换HTML出错: " + var7.getMessage());
            System.out.println("Error: " + var7.getMessage());
            return slicingInfo;
        } finally {
//            sourceFile.delete();
            pc.dispose();
            System.gc();
        }

        //保存html文件
        slicingInfo.setHtmlFolderPath(htmlPath);

        logger.info(MessageFormat.format("文档转HTML成功，共耗时：{0}，HTML文档另存在：{1}", ((System.currentTimeMillis() - old) / 1000.0), converHTMLPath));


        return slicingInfo;

    }
}
