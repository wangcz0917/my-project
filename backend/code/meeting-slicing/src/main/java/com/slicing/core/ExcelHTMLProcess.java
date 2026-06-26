package com.slicing.core;

import cn.hutool.core.util.ZipUtil;
import com.aspose.cells.License;
import com.aspose.cells.LoadOptions;
import com.aspose.cells.Workbook;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SM4.SM4Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.*;

/**
 * Excel转HTML处理程序
 * @author chenjc
 * @date 2024/1/26 11:09
 */
public class ExcelHTMLProcess extends SlicingProcess {

    private static final Logger logger = LoggerFactory.getLogger(ExcelHTMLProcess.class);
    private static final ClassLoader loader;

    static {
        loader = Thread.currentThread().getContextClassLoader();
    }

    private FileUtils fileUtils;

    public ExcelHTMLProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    @Override
    public SlicingInfo get() {

        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);

        logger.info("Excel转HTML处理程序：开始将excel文件转为html");

        InputStream license = null;
        InputStream sourceInputStream = null;

        //源文件后缀
        String suffix = slicingInfo.getSourceSuffix();
        //源文件地址
        String sourceFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();


        // 当前源文件地址去掉后缀,替换成html后缀，并替换创建的Pdf文件的地址
        String converHTMLPath = org.apache.commons.lang3.StringUtils.removeEnd(sourceFilePath, suffix).concat(SlicingConstKit.HTML_SUFFIX);
        String htmlPath = org.apache.commons.lang3.StringUtils.removeEnd(slicingInfo.getSourceFilePath(), suffix).concat(SlicingConstKit.HTML_SUFFIX);
        //将HTML相对输出路径保存到切图信息中
        slicingInfo.setConverHtmlPath(htmlPath);

        try{

            license = loader.getResourceAsStream(SlicingConstKit.LICENSE_ALL);

            /**
             * Excel转pdf时文件处理成HTML文件
             */
            // 获取授权对象
            License cellLicense = new License();
            // 设置授权文件
            cellLicense.setLicense(license);
            // 判断是否加密
            // 没有加密获取源文件输入流
            sourceInputStream = new FileInputStream(sourceFilePath);
            // Excel工作簿对象
            Workbook wb;
            // 判断文件是否有密码
            if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                // 是则设置密码,创建文件属性对象
                LoadOptions loadOptions = new LoadOptions();
                // 设置密码数据
                loadOptions.setPassword(slicingInfo.getPassword());
                // 创建表格对象读取数据
                wb = new Workbook(sourceInputStream, loadOptions);
            } else {
                // 否则创建普通表格对象读取数据
                wb = new Workbook(sourceInputStream);
            }
            // 保存Excel文件为html格式文件
            wb.save(converHTMLPath, com.aspose.cells.SaveFormat.HTML);
            // 源文件名称
            String sourceFileName = "/".concat(slicingInfo.getSourceFileName()).concat(".").concat(slicingInfo.getSourceSuffix());
            // 获取资料文件夹目录路径
            String fileFolderPath = org.apache.commons.lang3.StringUtils.removeEnd(sourceFilePath, sourceFileName);
            // 组装多工作表单样式的路径
            String stylePath = fileFolderPath.concat("/").concat(slicingInfo.getSourceFileName()).concat("_files").concat("/stylesheet.css");
            // 创建文件对象
            File stylePathFile = new File(stylePath);
            // 判断多工作表单样式文件是否存在
            if (stylePathFile.exists()) {
                // 存在在文件的第一行增加样式
                fileUtils.addContainsToFile(stylePath, "", "body{\nline-height: 24pt;\n-moz-user-select:none;\n-webkit-user-select:none;\n-ms-user-select:none;\n-khtml-user-select:none;\nuser-select:none;\n}");
                // 组装多工作表单htm文件的路径
                String tabstripPath = fileFolderPath.concat("/").concat(slicingInfo.getSourceFileName()).concat("_files").concat("/tabstrip.htm");
                // 创建文件对象
                File tabstripPathFile = new File(tabstripPath);
                // 判断文件是否存在
                if (tabstripPathFile.exists()) {
                    // 存在在文件的第一行增加样式
                    fileUtils.addContainsToFile(tabstripPath, "<style>", "body{\noverflow-y: hidden !important;\noverflow-x: auto !important;\n}");
                }
            } else {
                // 不存在则获取html文件
                File file = new File(converHTMLPath);
                // 判断文件是否存在
                if (file.exists()) {
                    // 存在文件增加样式
                    // 存在在文件指定的字符下增加样式
                    fileUtils.addContainsToFile(converHTMLPath, "<style>", "body{\nline-height: 24pt;\n-moz-user-select:none;\n-webkit-user-select:none;\n-ms-user-select:none;\n-khtml-user-select:none;\nuser-select:none;\n}");
                }
            }

            //html文件打包
            String outFolder = slicingInfo.getUploadRootPath() + slicingInfo.getSlicingFolderPath() + "/" + slicingInfo.getMeetingId() + "/" + slicingInfo.getSourceFileName();
            String htmlResourceFolderPath = outFolder + "/" + slicingInfo.getSourceFileName() +"_files";
            String htmlZipPath = outFolder + "/" + slicingInfo.getSourceFileName() + "_html.zip";


            File zipFile = new File(htmlZipPath);
            File htmlFilePathFile = new File(converHTMLPath);
            File htmlResourceFolderPathFile = new File(htmlResourceFolderPath);
            //如果excel转HTML后files文件夹不存在则创建 PS：修复单sheet文件打包问题
            if(!htmlResourceFolderPathFile.exists()){
                htmlResourceFolderPathFile.mkdirs();
            }

            ZipUtil.zip(zipFile, true, htmlFilePathFile, htmlResourceFolderPathFile);
            slicingInfo.setHtmlZipPath(htmlZipPath);
            slicingInfo.setIsSucceedConvertHtml(true);
            logger.info("Excel转HTML处理程序：文件转换成功，html路径={}", slicingInfo.getConverHtmlPath());
        } catch (Exception e) {
            logger.error("Excel转为HTML失败", e);
        } finally {


            if(sourceInputStream != null){
                // 关闭读取的文件数据流
                try {
                    sourceInputStream.close();
                } catch (IOException e) {
                    logger.error("Excel转为HTML时 关闭源文件输入流失败", e);
                }
            }

            // 关闭读取的授权文件流
            if(license != null){
                try {
                    license.close();
                } catch (IOException e) {
                    logger.error("Excel转为HTML时 关闭读取的授权文件流失败", e);
                }
            }


            // 设置读取的文件数据流为空值
            sourceInputStream = null;
            // 设置授权文件流为空值
            license = null;

        }

        return this.slicingInfo;
    }
}
