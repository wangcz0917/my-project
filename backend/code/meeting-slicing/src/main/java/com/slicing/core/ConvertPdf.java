package com.slicing.core;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RuntimeUtil;
import com.alibaba.fastjson.JSONObject;
import com.aspose.cells.*;
import com.aspose.cells.License;
import com.aspose.slides.*;
import com.aspose.slides.LoadFormat;
import com.aspose.slides.SaveFormat;
import com.aspose.words.Document;
import com.aspose.words.IncorrectPasswordException;
import com.aspose.words.UnsupportedFileFormatException;
import com.slicing.enums.PdfConvertTypeEnum;
import com.slicing.enums.SlicingSystemEnum;
import com.slicing.exception.OtherException;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import com.slicing.utils.SM4.SM4Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.plugins.jpeg.JPEGImageWriteParam;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.io.*;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Supplier;

/**
 * Created with IntelliJ IDEA.
 * Description: 转换为PDF
 * <p>
 * 1.调用构造函数将需要转换的切图信息传入
 * 2.将文件转为PDF，并将转换后的PDF信息储存到切图信息中
 *
 * @Author:chenjiacheng
 * @Date:2019/3/2 14:05
 * @see SlicingInfo
 */
public class ConvertPdf implements Supplier<SlicingInfo> {

    private static final ClassLoader loader;

    private static final Logger logger = LoggerFactory.getLogger(ConvertPdf.class);

    static {

        loader = Thread.currentThread().getContextClassLoader();
    }


    /***
     * 切图信息
     */
    private final SlicingInfo slicingInfo;

    private FileUtils fileUtils;

    private String file2pdfPath;

    public ConvertPdf(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    public ConvertPdf(SlicingInfo slicingInfo, String file2pdfPath) {
        this.slicingInfo = slicingInfo;
        this.file2pdfPath = file2pdfPath;
    }

    @Override
    public SlicingInfo get() {

        //是否需要转PDF
        if (!slicingInfo.getNeedConvertPdf()) {
            logger.info(MessageFormat.format("该文件处理方式规定不需要转为PDF, 文件名：{0}", slicingInfo.getSourceFilePath()));
            return slicingInfo;
        }

        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        logger.info(MessageFormat.format("开始将文档转换成PDF文件, 文件名：{0}", slicingInfo.getSourceFilePath()));


        //判断是否需要转为PDF 并且判断该文件是已经是PDF文件
        String suffix = slicingInfo.getSourceSuffix();

        slicingInfo.setIsSucceedConverPdf(true);

        if (SlicingConstKit.PDF_SUFFIX.equals(suffix)) {

            // 判断是否是红头文件
            if (slicingInfo.getHasRedHeaderFile() != null && slicingInfo.getHasRedHeaderFile()) {
                // 打印日志
                logger.info("PDF红头文件开始转换黑白文件");
                // 开始时间戳
                long l = System.currentTimeMillis();
                // 红头文件转黑白文件
                String pdfPath = fileUtils.redFilesConvertedBlackWhiteFiles(slicingInfo);
                // 打印日志
                logger.info(MessageFormat.format("PDF红头文件转黑白成功，共耗时：{0}，PDF文档另存在：{1}", ((System.currentTimeMillis() - l) / 1000.0), pdfPath));
            }
            //如果不需要转为PDF则直接返回成功
            logger.info(MessageFormat.format("该文件不需要转为PDF，文件名地址：{0}", slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath()));
            return slicingInfo;
        }


        //源文件地址
        String sourceFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();

        //转换后的PDF地址
        String converPdfPath = slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath();

        //创建切图输出父目录
        File imageParentFile = new File(converPdfPath).getParentFile();
        if (!imageParentFile.exists()) {
            imageParentFile.mkdirs();
        }

        //PDF文件存放路径
        File outputFile = new File(converPdfPath);

        boolean isExcel = ArrayUtil.contains(new String[]{"xlsx", "xls", "et"}, suffix);

        boolean isOFD = "ofd".equals(suffix);

        //根据后缀获取注册文件
        String licenseXml = SlicingConstKit.LICENSE_ALL;
//        String licenseXml = isExcel ? ConstKit.LICENSE_CELLS : ConstKit.LICENSE_WORD;
//        licenseXml = ArrayUtil.contains(ConstKit.PPT_TO_PDF_SUFFIX, suffix) ? ConstKit.LICENSE_SLIDES :licenseXml;
        InputStream sourceInputStream = null;

        // cad文件图片对象
        com.aspose.cad.Image load = null;


        InputStream license = null;
        FileOutputStream convertPdfFileOut = null;

        try {
            license = loader.getResourceAsStream(licenseXml);
            convertPdfFileOut = new FileOutputStream(outputFile);

            long old = System.currentTimeMillis();

            if (isOFD) {
                // ofd转pdf
                //ConvertHelper.toPdf(Paths.get(sourceFilePath), Paths.get(converPdfPath));
                Boolean isChange = FileUtils.convertToPdf(sourceFilePath, converPdfPath);
                if (!isChange) {
                    logger.info("ofd转换失败");
                }
            } else if (isExcel) {
                {
                    /**
                     * Excel转pdf时文件处理成图片
                     */
                    License cellLicense = new License();
                    cellLicense.setLicense(license);

                    //Workbook wb = new Workbook(sourceFilePath);

                    sourceInputStream = new FileInputStream(sourceFilePath);
                    Workbook wb;
                    if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                        com.aspose.cells.LoadOptions options = new com.aspose.cells.LoadOptions();
                        options.setPassword(slicingInfo.getPassword());
                        wb = new Workbook(sourceInputStream, options);
                    } else {
                        wb = new Workbook(sourceInputStream);
                    }


                    // Jun-> 2019-5-15 添加excel切图 开始------

                    PdfSaveOptions op = new PdfSaveOptions();
                    op.setOnePagePerSheet(true);
                    // Jun-> 2019-5-15 添加excel切图 结束-------
                    wb.save(convertPdfFileOut, op);
                    //每页分辨率
                    List<Integer> dpiList = new ArrayList<>(10);
                    double sqrt = 0D;
                    //循环遍历worksheet
                    for (Object o : wb.getWorksheets()) {
                        Worksheet ws = (Worksheet) o;

                        //最大数据列
                        Cells cells = ws.getCells();
                        int maxDataColumn = cells.getMaxDataColumn();
                        //最大数据行
                        int maxDataRow = cells.getMaxDataRow();

                        PageSetup ps = ws.getPageSetup();
                        ps.setOrientation(PageOrientationType.PORTRAIT);
                        ps.setFitToPages(1, 1);
                        //设置纸张大小->这个并没有什么卵用，暂且先留着
                        ps.setPaperSize(PaperSizeType.CUSTOM);
                        //设置打印质量->测试过程中显示这个也并没有卵用，所以先去掉了
                        //ps.setPrintQuality(1200);
                        //设置起始页面
                        ps.setFirstPageNumber(1);
                        if (maxDataColumn >= 0 && maxDataRow >= 0) {
                            //设置打印区域
                            //ps.setPrintArea("A1:" + FileUtils.numberToLetter(maxDataColumn) + (maxDataRow+1));

                            //总列宽(像素)
                            int columnTotalPixels = 0;
                            //总行宽(像素)
                            int rowTotalPixels = 0;
                            //获取column像素总和
                            for (int i = 0; i < maxDataColumn; i++) {
                                columnTotalPixels += cells.getColumnWidthPixel(i);
                            }
                            //获取row像素总和
                            for (int i = 0; i < maxDataRow; i++) {
                                rowTotalPixels += cells.getRowHeightPixel(i);
                            }
                            sqrt = Math.sqrt(columnTotalPixels * columnTotalPixels + rowTotalPixels * rowTotalPixels);
                        }
                        if (sqrt > 1000) {
                            dpiList.add((int) sqrt / 10);
                            sqrt = 0D;
                        } else {
                            dpiList.add(120);
                        }

                        //设置边距
                        ps.setBottomMargin(0D);
                        ps.setTopMargin(0D);
                        ps.setLeftMargin(0D);
                        ps.setRightMargin(0D);
                    }
                    //设置每页dpi
                    slicingInfo.setDpi(dpiList);
                    wb.dispose();
                }
            }

            //验证是否为PPT
            else if (ArrayUtil.contains(SlicingConstKit.PPT_SUFFIX, suffix)) {
                if (slicingInfo.getPdfConvertType().equals(PdfConvertTypeEnum.ASPOSE.getType())) {
                    // aspose-slides依赖版本22.5不需要增加设置授权
                    com.aspose.slides.License aposeLic = new com.aspose.slides.License();
                    aposeLic.setLicense(license);

                    sourceInputStream = new FileInputStream(sourceFilePath);
                    Presentation pres;
                    com.aspose.slides.LoadOptions options = new com.aspose.slides.LoadOptions(LoadFormat.Auto);
                    options.setDefaultRegularFont("Arial");
                    options.setDefaultAsianFont("Arial");
                    options.setDefaultSymbolFont("Arial");
                    if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                        //com.aspose.slides.LoadOptions options = new com.aspose.slides.LoadOptions();
                        options.setPassword(slicingInfo.getPassword());
                        pres = new Presentation(sourceInputStream, options);
                    } else {
                        pres = new Presentation(sourceInputStream, options);
                    }
                    PdfOptions pdfOptions = new PdfOptions();
                    pdfOptions.setSaveMetafilesAsPng(true);
                    pdfOptions.setTextCompression(PdfTextCompression.None);
                    pdfOptions.setCompliance(com.aspose.slides.PdfCompliance.Pdf15);
                    pres.save(convertPdfFileOut, com.aspose.slides.SaveFormat.Pdf);
                    // 判断是否需要压缩PPT源文件
                    if (slicingInfo.getIsCompression()) {
                        logger.info("开始压缩PPT文档");
                        // 开始时间
                        long l = System.currentTimeMillis();
                        // 是则进行ppt文件压缩并保存压缩后的文件，用于客户端打开源文件使用压缩后的文件，源文件则不做操作
                        // PPT对象描述
//                    Presentation pres = null;
                        // 捕获异常
                        try {
                            // 获取PPT文档
//                        pres = FileUtils.getPPTDocument(slicingInfo);
                            // 获取ppt页码集合数据
                            IImageCollection images = pres.getImages();
                            // 执行第几张图片
                            int i = 1;
                            // 循环缩放图片占用内存的大小
                            for (IPPImage imag : images) {
                                // 临时存放图片文件
                                File dir = null;
                                // 文件输出流
                                FileOutputStream fos = null;
                                // 缓冲输出流
                                BufferedOutputStream bos = null;
                                // 字节输出流
                                ByteArrayOutputStream outStream = null;
                                // jpeg图像打印机
                                ImageWriter jpegImgWriter = null;
                                // 读取图片文件缓冲区
                                BufferedImage jpegRead = null;
                                // 文件放入文件输出流
                                FileOutputStream jpegFileOutputStream = null;
                                // png图像打印机
                                ImageWriter pngImageWriter = null;
                                // 读取图片文件缓冲区
                                BufferedImage pngRead = null;
                                // 文件放入文件输出流
                                FileOutputStream pngFileOutputStream = null;
                                // PPT图片二进制数据
                                byte[] binaryData = null;
                                // 捕获处理ppt异常信息
                                try {
                                    // 输入压缩的信息
//                                logger.info("开始执行第" + (i++) + "张图片压缩,共有" + images.size());
                                    // PPT图片二进制数据
                                    binaryData = imag.getBinaryData();
                                    // 创建一个临时文件
                                    dir = File.createTempFile("PPT", "test.png");
                                    // 文件输出流
                                    fos = new FileOutputStream(dir);
                                    // 缓冲输出流
                                    bos = new BufferedOutputStream(fos);
                                    // 写入文件中
                                    bos.write(binaryData);
                                    // 输入文件大小信息
//                                logger.info("文件大小：" + dir.length());
                                    // 判断文件导大小是否等于零或者小于1M
                                    if (dir.length() == 0 || dir.length() < 1024 * 1000) {
                                        // 是则跳出本循环不在执行
                                        continue;
                                    }
                                    // 先JPEG图片类型压缩质量
                                    // 指定写图片的方式为 JPEG
                                    jpegImgWriter = ImageIO.getImageWritersByFormatName("JPEG").next();
                                    // JPEG图像写入参数
                                    JPEGImageWriteParam jpegImageWriteParam = new JPEGImageWriteParam(null);
                                    // 要使用压缩，必须指定压缩方式为MODE_EXPLICIT
                                    jpegImageWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                                    // 这里指定压缩的程度，参数qality是取值0~1范围内，
                                    jpegImageWriteParam.setCompressionQuality(0f);
                                    // 设置先进模式
                                    jpegImageWriteParam.setProgressiveMode(ImageWriteParam.MODE_DISABLED);
                                    // 读取图片文件，得到颜色模型
                                    ColorModel jpegColorModel = ImageIO.read(dir).getColorModel();
                                    // 设置目的地类型
                                    jpegImageWriteParam.setDestinationType(new javax.imageio.ImageTypeSpecifier(
                                            // 创建兼容的示例模型
                                            jpegColorModel, jpegColorModel.createCompatibleSampleModel(32, 32)));
                                    // 判断图片文件是否存在
                                    if (!dir.exists()) {
                                        logger.info("Not Found Img File,文件不存在");
                                        throw new FileNotFoundException("Not Found Img File,文件不存在");
                                    } else {
                                        // 读取图片文件
                                        jpegRead = ImageIO.read(dir);
                                        // 文件放入文件输出流
                                        jpegFileOutputStream = new FileOutputStream(dir);
                                        // 重置
                                        jpegImgWriter.reset();
                                        // 必须先指定 out值，才能调用write方法, ImageOutputStream可以通过任何
                                        // OutputStream构造
                                        jpegImgWriter.setOutput(ImageIO.createImageOutputStream(jpegFileOutputStream));
                                        // 调用write方法，就可以向输入流写图片
                                        jpegImgWriter.write(null, new IIOImage(jpegRead, null, null),
                                                jpegImageWriteParam);
                                        /**
                                         * 翻转压缩程度修改参数，解决压缩之后背景黑色的问题
                                         */
                                        // 指定写图片的方式为 png
                                        pngImageWriter = ImageIO.getImageWritersByFormatName("PNG").next();
                                        // JPEG图像写入png参数
                                        JPEGImageWriteParam pngImageWriteParam = new JPEGImageWriteParam(null);
                                        // 要使用压缩，必须指定压缩方式为MODE_EXPLICIT
                                        pngImageWriteParam.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                                        // 这里指定压缩的程度，参数qality是取值0~1范围内，
                                        pngImageWriteParam.setCompressionQuality(1f);
                                        // 设置先进模式
                                        pngImageWriteParam.setProgressiveMode(ImageWriteParam.MODE_DISABLED);
                                        // 读取图片文件，得到颜色模型
                                        ColorModel pngColorModel = ImageIO.read(dir).getColorModel();
                                        // 设置目的地类型
                                        pngImageWriteParam.setDestinationType(new javax.imageio.ImageTypeSpecifier(
                                                // 创建兼容的示例模型
                                                pngColorModel, pngColorModel.createCompatibleSampleModel(16, 16)));
                                        // 读取图片文件
                                        pngRead = ImageIO.read(dir);
                                        // 文件放入文件输出流
                                        pngFileOutputStream = new FileOutputStream(dir);
                                        // 重置
                                        pngImageWriter.reset();
                                        // 必须先指定 out值，才能调用write方法, ImageOutputStream可以通过任何
                                        // OutputStream构造
                                        pngImageWriter.setOutput(ImageIO.createImageOutputStream(pngFileOutputStream));
                                        // 调用write方法，就可以向输入流写图片
                                        pngImageWriter.write(null, new IIOImage(pngRead, null, null),
                                                pngImageWriteParam);
                                    }
                                    //输入文件流
                                    outStream = new ByteArrayOutputStream();
                                    // 读取图片文件到输入流中
                                    ImageIO.write(ImageIO.read(dir), "PNG", outStream);
                                    // 替换当前PPT中图片文件
                                    imag.replaceImage(outStream.toByteArray());
                                } catch (Exception e) {
                                    logger.info("个别图片压缩失败，跳过继续压缩");
//                                InputStream in = new ByteArrayInputStream(binaryData);
//                                File file = new File("D:/1/Exception/", "Exception"+ i++ +".png");
//                                FileOutputStream fos1 = new FileOutputStream(file);
//                                byte[] b = new byte[1024];
//                                int nRead = 0;
//                                while ((nRead = in.read(b)) != -1) {
//                                    fos1.write(b, 0, nRead);
//                                }
//                                fos1.flush();
//                                fos1.close();
//                                in.close();
                                    e.printStackTrace();
                                    // 有异常跳出本次循环
                                    continue;
                                } finally {
                                    // 判断流是否为空
                                    if (bos != null) {
                                        // 不为空关闭流
                                        try {
                                            bos.close();
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                    // 判断临时文件是否为空
                                    if (dir != null) {
                                        // 不为空则删除临时文件
                                        dir.delete();
                                    }
                                    // 判断流是否为空
                                    if (fos != null) {
                                        // 不为空关闭流
                                        try {
                                            fos.close();
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                    // 判断流是否为空
                                    if (outStream != null) {
                                        // 不为空关闭流
                                        try {
                                            outStream.close();
                                        } catch (IOException e) {
                                            e.printStackTrace();
                                        }
                                    }
                                    // 判断jpeg图像打印机是否为空
                                    if (jpegImgWriter != null) {
                                        // 不可空则销毁
                                        jpegImgWriter.dispose();
                                    }
                                    // 判断读取图片文件缓冲区是否为空
                                    if (jpegRead != null) {
                                        // 不为空则刷新
                                        jpegRead.flush();
                                    }
                                    // 判断文件放入文件输出流是否为空
                                    if (jpegFileOutputStream != null) {
                                        // 不为空则关闭
                                        jpegFileOutputStream.close();
                                    }
                                    //判断png图像打印机是否为空
                                    if (pngImageWriter != null) {
                                        // 不为空则销毁
                                        pngImageWriter.dispose();
                                    }
                                    //判断读取图片文件缓冲区是否为空
                                    if (pngRead != null) {
                                        // 不可空则销毁
                                        pngRead.flush();
                                    }
                                    //判断文件放入文件输出流是否为空
                                    if (pngFileOutputStream != null) {
                                        // 不为空则关闭
                                        pngFileOutputStream.close();

                                    }
                                }
                            }
                            // TODO 先修改源文件的名称，放一边，如：原本名字为：123.ppt，修改之后为：123-source.ppt
                            // ppt源文件的地址 如：D:/aaa/bbb/ccc.ppt
                            String filePath = slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath());
                            // 创建更改源文件名称的PPT文件路径与名称 如：D:/aaa/bbb/ccc-source.ppt
                            String zipPath = sourceFilePath.replace(slicingInfo.getSourceFileName().concat(".").concat(slicingInfo.getSourceSuffix()), slicingInfo.getSourceFileName().concat("-source").concat(".").concat(slicingInfo.getSourceSuffix()));
                            // 获取源文件数据
                            File sourceFile = new File(filePath);
                            // 获取修改的名称路径地址文件
                            File modifyFile = new File(zipPath);
                            // 拷贝源文件到新的名称下
                            FileUtil.copyFile(sourceFile, modifyFile);
                            // 文件输入流
                            OutputStream outputStream = new FileOutputStream(new File(filePath));
                            // 保存压缩后的PPT文件
                            pres.save(outputStream, SaveFormat.Pptx);
                            // 修改压缩成功状态
                            slicingInfo.setIsSuccessCompression(true);
                            logger.info("PPT文档压缩成功，耗时：" + ((System.currentTimeMillis() - l) / 1000) + "秒");
                        } catch (Exception e) {
                            e.printStackTrace();
                            logger.info("PPT文件压缩失败》》》");
                        } finally {
                            // 判断ppt描述对象是否为空
                            if (pres != null) {
                                // 不可空则销毁
                                pres.dispose();
                            }
                        }
                    }
                } else if (slicingInfo.getPdfConvertType().equals(PdfConvertTypeEnum.WPS.getType())) {
                    if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                        com.aspose.slides.License slide = new com.aspose.slides.License();
                        slide.setLicense(license);
                        com.aspose.slides.LoadOptions options = new com.aspose.slides.LoadOptions(LoadFormat.Auto);
                        options.setPassword(slicingInfo.getPassword());
                        // 创建演示文稿对象
                        Presentation presentation = new Presentation(sourceFilePath, options);
                        presentation.getProtectionManager().removeEncryption();
                        // 保存为新的文件
                        presentation.save(sourceFilePath, LoadFormat.Auto);

                        // 释放资源
                        presentation.dispose();
                    }
                    File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                    if (file.exists()) {
                        logger.info("开始转换文件：{}", slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                        if (getSystemType().equals(SlicingSystemEnum.WINDOWS.getType())) {
                            logger.info("开始调用wps转换pdf:" + sourceFilePath);
                            String str = RuntimeUtil.execForStr(file2pdfPath, sourceFilePath);
                            logger.info("返回值:" + str);
                            JSONObject jsonObject = JSONObject.parseObject(str);
                            int state = jsonObject.getInteger("State");
                            if (state != 0) {
                                throw new OtherException(sourceFilePath + "转pdf失败");
                            }
                        } else {
                            try {
                                String virtualEnvPath = "/home/abc/venv";

                                String wppToRun = "/config/wpp_convert.py";

                                String convertto = "/config/convertto.py";

                                String activateScript = virtualEnvPath + "/bin/activate";

                                String pythonExecutable = virtualEnvPath + "/bin/python3";

                                // 执行activate脚本以激活虚拟环境
                                Process activateProcess = Runtime.getRuntime().exec(activateScript);
                                activateProcess.waitFor();

                                logger.info("开始转换pdf");

                                String executeStr;
                                if ("ppt".equals(slicingInfo.getSourceSuffix()) || "pptx".equals(slicingInfo.getSourceSuffix()) || "dps".equals(slicingInfo.getSourceSuffix())) {
                                    executeStr = pythonExecutable + "  " + wppToRun + " -f pdf " + sourceFilePath;
                                } else {
                                    //executeStr = "/home/abc/venv/bin/python3 convertto.py -f pdf "+datum.getRealPath()+datum.getfTitle()+"."+datum.getFileExt();
                                    executeStr = pythonExecutable + "  " + convertto + " -f pdf " + sourceFilePath;
                                }
                                logger.info("执行命令：{}", executeStr);
                                Process process = Runtime.getRuntime().exec(executeStr);

                                // 读取命令执行结果
                                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    logger.info(line);
                                }
                                // 等待命令执行完成
                                process.waitFor();
                                // 获取退出值
                                int exitValue = process.exitValue();
                                logger.info("Exit value: " + exitValue);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    } else {
                        slicingInfo.setIsSucceedConverPdf(false);
                        slicingInfo.setIsSucceedSlicing(false);
                        logger.error(slicingInfo.setMessage("文档转PDF时失败，未获取到源文件"));
                    }

                }


                // 验证是否是DWG格式文件
            } else if (ArrayUtil.contains(SlicingConstKit.DWG_TO_PDF_SUFFIX, suffix)) {
                // 文件许可对象 DWG格式文件没有许可
                com.aspose.cad.License licenseCad = new com.aspose.cad.License();
                // 设置许可
                licenseCad.setLicense(license);
                // 获取cad文件图片对象信息
                load = com.aspose.cad.Image.load(sourceFilePath);
                // Cad光栅化选项
                com.aspose.cad.imageoptions.CadRasterizationOptions rasterizationOptions = new com.aspose.cad.imageoptions.CadRasterizationOptions();
                // 设置背景颜色
                rasterizationOptions.setBackgroundColor(com.aspose.cad.Color.getWhite());
                // 设置页面宽度
                rasterizationOptions.setPageWidth(load.getWidth());
                // 设置页面的高度
                rasterizationOptions.setPageHeight(load.getHeight());
                // 设置画类型
                rasterizationOptions.setDrawType(com.aspose.cad.fileformats.cad.CadDrawTypeMode.UseObjectColor);
                // 创建一个PdfOptions实例
                com.aspose.cad.imageoptions.PdfOptions pdfOptions = new com.aspose.cad.imageoptions.PdfOptions();
                // 设置Cad光栅化选项属性
                pdfOptions.setVectorRasterizationOptions(rasterizationOptions);
                // 将图纸导出为PDF
                load.save(convertPdfFileOut, pdfOptions);

            } else {
                if (slicingInfo.getPdfConvertType().equals(PdfConvertTypeEnum.ASPOSE.getType())) {
                    com.aspose.words.License word = new com.aspose.words.License();

                    word.setLicense(license);

//                Document document = new Document(sourceFilePath);
                    //解密后转为PDF
                    sourceInputStream = new FileInputStream(sourceFilePath);
                    Document document;
                    if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                        com.aspose.words.LoadOptions options = new com.aspose.words.LoadOptions(slicingInfo.getPassword());
                        document = new Document(sourceInputStream, options);
                    } else {
                        document = new Document(sourceInputStream);
                    }
                    document.updateWordCount();
                    // 注释掉修改表格布局代码 L → D
//                document.updateTableLayout();
                    document.save(convertPdfFileOut, com.aspose.words.SaveFormat.PDF);
                    convertPdfFileOut.flush();
                } else if (slicingInfo.getPdfConvertType().equals(PdfConvertTypeEnum.WPS.getType())) {
                    if (!StringUtils.isEmpty(slicingInfo.getPassword())) {
                        com.aspose.words.License word = new com.aspose.words.License();
                        word.setLicense(license);
                        com.aspose.words.LoadOptions options = new com.aspose.words.LoadOptions(slicingInfo.getPassword());
                        Document document = new Document(sourceFilePath, options);
                        // 保存为新的无密码文档
                        document.save(sourceFilePath);
                    }

                    File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                    if (file.exists()) {
                        logger.info("开始转换文件：{}", slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                        if (getSystemType().equals(SlicingSystemEnum.WINDOWS.getType())) {
                            String str = RuntimeUtil.execForStr(file2pdfPath, sourceFilePath);
                            logger.info(str);
                            JSONObject jsonObject = JSONObject.parseObject(str);
                            int state = jsonObject.getInteger("State");
                            if (state != 0) {
                                throw new OtherException(sourceFilePath + "转pdf失败");
                            }
                        } else {
                            try {
                                String virtualEnvPath = "/home/abc/venv";

                                String wppToRun = "/config/wpp_convert.py";

                                String convertto = "/config/convertto.py";

                                String activateScript = virtualEnvPath + "/bin/activate";

                                String pythonExecutable = virtualEnvPath + "/bin/python3";

                                // 执行activate脚本以激活虚拟环境
                                Process activateProcess = Runtime.getRuntime().exec(activateScript);
                                activateProcess.waitFor();

                                logger.info("开始转换pdf");

                                String executeStr;
                                if ("ppt".equals(slicingInfo.getSourceSuffix()) || "pptx".equals(slicingInfo.getSourceSuffix()) || "dps".equals(slicingInfo.getSourceSuffix())) {
                                    executeStr = pythonExecutable + "  " + wppToRun + " -f pdf " + sourceFilePath;
                                } else {
                                    //executeStr = "/home/abc/venv/bin/python3 convertto.py -f pdf "+datum.getRealPath()+datum.getfTitle()+"."+datum.getFileExt();
                                    executeStr = pythonExecutable + "  " + convertto + " -f pdf " + sourceFilePath;
                                }
                                Process process = Runtime.getRuntime().exec(executeStr);

                                // 读取命令执行结果
                                BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
                                String line;
                                while ((line = reader.readLine()) != null) {
                                    System.out.println(line);
                                }
                                // 等待命令执行完成
                                process.waitFor();
                                // 获取退出值
                                int exitValue = process.exitValue();
                                System.out.println("Exit value: " + exitValue);
                            } catch (Exception e) {
                                e.printStackTrace();
                            } finally {
                                //删除多余文件
                                Process process1 = Runtime.getRuntime().exec(" ps -ef |grep automation |grep -v grep  | awk '{print $2}'  | xargs kill -9\n");

                                Process process2 = Runtime.getRuntime().exec(" ls |grep core | xargs rm -rf");
                            }
                        }
                    } else {
                        slicingInfo.setIsSucceedConverPdf(false);
                        slicingInfo.setIsSucceedSlicing(false);
                        logger.error(slicingInfo.setMessage("文档转PDF时失败，未获取到源文件"));
                    }

                }
            }


            // 判断是否是红头文件
            if (slicingInfo.getHasRedHeaderFile() != null && slicingInfo.getHasRedHeaderFile()) {
                // 打印日志
                logger.info("PDF红头文件开始转换黑白文件");
                // 开始时间戳
                long l = System.currentTimeMillis();
                // 红头文件转黑白文件
                String pdfPath = fileUtils.redFilesConvertedBlackWhiteFiles(slicingInfo);
                // 打印日志
                logger.info(MessageFormat.format("PDF红头文件转黑白成功，共耗时：{0}，PDF文档另存在：{1}", ((System.currentTimeMillis() - l) / 1000.0), pdfPath));
            }

            logger.info(MessageFormat.format("文档转PDF成功，共耗时：{0}，文件名：{1}，PDF文档另存在：{2}", ((System.currentTimeMillis() - old) / 1000.0), MessageFormat.format("开始将文档转换成PDF文件, 文件名：{0}", slicingInfo.getSourceFileName()), converPdfPath));

        } catch (InvalidPasswordException | IncorrectPasswordException | CellsException e) {
            //设置失败切图
            slicingInfo.setIsSucceedSlicing(false);
            slicingInfo.setIsSucceedConverPdf(false);
            if (slicingInfo.getHasPassword()) {
                logger.error(slicingInfo.setMessage("文档转PDF时失败，文档密码错误"), e);
            } else {
                logger.error(slicingInfo.setMessage("文档携带密码"), e);
            }
        } catch (FileNotFoundException e) {
            //设置失败切图
            slicingInfo.setIsSucceedSlicing(false);
            slicingInfo.setIsSucceedConverPdf(false);
            logger.error(slicingInfo.setMessage("文档转PDF时失败，未获取到源文件"), e);
        } catch (UnsupportedFileFormatException e) {
            //设置失败切图
            slicingInfo.setIsSucceedSlicing(false);
            slicingInfo.setIsSucceedConverPdf(false);
            logger.error(slicingInfo.setMessage("获取不到文件类型，文件可能破损"), e);
        } catch (Exception e) {
            //设置失败切图
            slicingInfo.setIsSucceedSlicing(false);
            slicingInfo.setIsSucceedConverPdf(false);
            logger.error(slicingInfo.setMessage("文档转PDF时失败"), e);
        } finally {

            if (convertPdfFileOut != null) {
                // 关闭读取的文件数据流
                try {
                    convertPdfFileOut.close();
                } catch (IOException e) {
                    logger.error("转为PDF时 关闭PDF输出流失败", e);
                }
            }

            // 关闭读取的授权文件流
            if (license != null) {
                try {
                    license.close();
                } catch (IOException e) {
                    logger.error("转为PDF时 关闭读取的授权文件流失败", e);
                }
            }

            // 设置读取的文件数据流为空值
            convertPdfFileOut = null;
            // 设置授权文件流为空值
            license = null;

            if (sourceInputStream != null) {
                try {
                    sourceInputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (load != null) {
                load.close();
            }
            File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));

            fileUtils.saveFolder(file.getParent());
            fileUtils = null;
            // 垃圾回收,手动释放GC
            System.gc();
        }

        return slicingInfo;

    }

    public Integer getSystemType() {
        String osName = System.getProperty("os.name").toLowerCase();
        logger.info("此系统名称为:{}", osName);
        // 判断操作系统
        if (osName.contains("windows")) {
            //windows
            return SlicingSystemEnum.WINDOWS.getType();
        } else {
            //linux
            return SlicingSystemEnum.LINUX.getType();
        }
    }

}
