package com.slicing.core;


import cn.hutool.core.util.ArrayUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.aspose.pdf.devices.JpegDevice;
import com.aspose.pdf.devices.Resolution;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.deskmedia.enumer.PdfSlicingTypeEnum;
import com.slicing.socket.SocketSend;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.icepdf.core.pobjects.Document;
import org.icepdf.core.pobjects.Page;
import org.icepdf.core.util.GraphicsRenderingHints;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created with IntelliJ IDEA.
 * Description: PDF具体切图过程
 * <p>
 * @Author:chenjiacheng
 * @Date:2019/3/2 14:05
 */
public class SlicingPdfProcess extends SlicingProcess {


    private static final Logger logger = LoggerFactory.getLogger(SlicingPdfProcess.class);

    private FileUtils fileUtils;

    public SlicingPdfProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    private static final ClassLoader loader;

    static {
        loader = Thread.currentThread().getContextClassLoader();
    }

    /**
     * 旋转
     */
    private static final float rotation = 0f;

    /**
     * zoom相当于图片放大多少
     */
    private static final float zoom = 2.5f;

    @Override
    public SlicingInfo get(){


        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        //必须需要转为PDF才能切图
        if (!slicingInfo.getIsSucceedConverPdf()) {
            return slicingInfo;
        }
        logger.info("pdf开始切图");
        /**
         * 说明：使用新版本的PDF切图时会导致ofd格式文件切图内容错位，使用旧版本的会导致dps格式文件切图内容错误，所以分开来处理
         */
        // 是否符合旧版本格式后缀的切图
        boolean isOld = ArrayUtil.contains(SlicingConstKit.SLICING_OLD_SUFFIX, slicingInfo.getSourceSuffix());
        // 判断是否使用旧版本的代码切图
        if (isOld) {

            Date currentDate = new Date();

            PDDocument document = null;

            long old = System.currentTimeMillis();

            try {

                //获取PDF文档
                document = fileUtils.getPDFDecryptDcument(slicingInfo);

                // 得到获取的文档总页数
                int pageCount = document.getNumberOfPages();



                //每个线程负责切图的页数 余数无限向上取整
                int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(slicingInfo.getSlicingSingleNumber()), 0, RoundingMode.UP).intValue();

                //切割上传文件 分成多个
                List<String> splitDocumentList = fileUtils.splitPdfDocument(threadSplitTotalPageNumber, document, slicingInfo.getConverPdfPath(), slicingInfo.getUploadRootPath());

                //创建定长线程池
                ExecutorService executorService = Executors.newFixedThreadPool(slicingInfo.getSlicingSingleNumber());

                AtomicInteger processedPage = new AtomicInteger(1);

                for (int splitIndex = 0; splitIndex < splitDocumentList.size(); splitIndex++) {

                    int splitIndexFinal = splitIndex;

                    //当前文档地址（绝对路径）
                    String currentDocumentPath = splitDocumentList.get(splitIndexFinal);

                    executorService.submit(() -> {


                        try  (FileInputStream splitStream = new FileInputStream(new File(currentDocumentPath));
                              PDDocument splitDocument = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(splitStream))){

                            PDFRenderer pdfRenderer = new PDFRenderer(splitDocument);


                            for (int page = 0; page < splitDocument.getNumberOfPages(); page++) {

                                //当前页
                                int currentPageNumber = (((splitIndexFinal) * threadSplitTotalPageNumber) + page);


                                //切图图片名称
                                String imageName = FileUtils.assembleImageName(slicingInfo.getSourceFileName(), currentPageNumber, slicingInfo.getSourceSuffix(), SlicingConstKit.SLICING_IMG_SUFFIX);

                                //切图（相对路径）
                                String slicingImageRelativePath = slicingInfo.getSlicingImagePath() + "/" + imageName;

                                //切图输出路径
                                String imagePath = slicingInfo.getUploadRootPath() + slicingImageRelativePath;

                                //缩略图（相对路径）
                                String thumbnailImageRelativePath = slicingInfo.getThumbnailImagePath() + "/" + imageName;

                                //缩略图输出路径
                                String imageThumbnailPath = slicingInfo.getUploadRootPath() + thumbnailImageRelativePath;

                                //创建切图输出父目录
                                File imageParentFile = new File(imagePath).getParentFile();

                                if (!imageParentFile.exists()) {
                                    imageParentFile.mkdirs();
                                }


                                //创建缩略图输出父目录
                                File imageThumbnailParentFile = new File(imageThumbnailPath).getParentFile();

                                if (!imageThumbnailParentFile.exists()) {
                                    imageThumbnailParentFile.mkdirs();
                                }


                                try {
                                    FileOutputStream imageOut = new FileOutputStream(imagePath);
                                    FileOutputStream imageThumbnailOut = new FileOutputStream(imageThumbnailPath);

                                    //读取PDF 若缺少字体则抛出警告EOFException (但不影响切图过程)
                                    BufferedImage image = pdfRenderer.renderImageWithDPI(page, slicingInfo.getDpi() == null ? 130 : slicingInfo.getDpi().get(currentPageNumber), ImageType.RGB);
                                    //切图源文件
                                    ImageIO.write(image, SlicingConstKit.SLICING_IMG_SUFFIX, imageOut);

                                    //得到图片大小
                                    File file = new File(imagePath);
                                    long imageSize = file.length();


                                    //缩略图
                                    BufferedImage imageThumbnail = new BufferedImage(128, 183, BufferedImage.TYPE_INT_BGR);
                                    imageThumbnail.getGraphics().drawImage(image.getScaledInstance(128, 183, BufferedImage.TYPE_INT_BGR), 0, 0, null);
                                    ImageIO.write(imageThumbnail, SlicingConstKit.SLICING_IMG_SUFFIX, imageThumbnailOut);

                                    imageThumbnail.flush();
                                    image.flush();
                                    // 创建当前页的数据对象
                                    SlicingResponse.SlicingPage slicingPage = new SlicingResponse.SlicingPage();
                                    slicingPage.setMeetingDatumId(slicingInfo.getMeetingDatumId());
                                    slicingPage.setPageNum(currentPageNumber + 1);
                                    slicingPage.setInitImgPath(slicingImageRelativePath);
                                    slicingPage.setImgPath(slicingImageRelativePath);
                                    slicingPage.setThumbnail(thumbnailImageRelativePath);
                                    slicingPage.setImgSize(imageSize);
                                    slicingPage.setImgHeight(new BigDecimal(image.getHeight()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                    slicingPage.setImgWidth(new BigDecimal(image.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                    slicingPage.setFillTime(currentDate);
                                    // 当前页数据放入集合中
                                    slicingInfo.getSlicingPages().add(slicingPage);

                                    logger.info("---------" + splitIndexFinal + "--" + page + "-----------" + currentPageNumber + "当前线程" + Thread.currentThread().getName() + "当前页: " + currentPageNumber + " 当前页数据对象：" + slicingPage);

                                    // 当前处理过几张文件数据
                                    int currentProcessedPage = processedPage.getAndIncrement();
                                    // 每五页发送一个进度
                                    boolean siRemainder = currentProcessedPage % 5 == 0;
                                    // 获取发送进度命令的websocket地址
                                    String progressSocket = slicingInfo.getProgressSocket();
                                    // 获取发送进度的回调地址
                                    String progressUrl = slicingInfo.getProgressUrl();
                                    // 符合每五页发送一个进度并且发送命令的地址至少有一个不为空
                                    boolean isConform = siRemainder && (StringUtils.isNotEmpty(progressSocket) || StringUtils.isNotEmpty(progressUrl));
                                    // 判断是否符合
                                    if (isConform) {
                                        JSONObject data = new JSONObject();
                                        data.put("meetingId", slicingInfo.getMeetingId());
                                        data.put("meetingDatumId", slicingInfo.getMeetingDatumId());
                                        data.put("processedPage", currentProcessedPage);
                                        data.put("totalPage", pageCount);
                                        // 创建一个单线程执行器
                                        ExecutorService progressService = Executors.newSingleThreadExecutor();
                                        // 线程执行
                                        progressService.execute(() -> {
                                            // 判断发送进度命令的websocket地址是否不为空
                                            if (StringUtils.isNotEmpty(progressSocket)) {
                                                // 发送websocket地址命令
                                                // 通知后台刷新进度
                                                String progressCommand = SocketSend.composeSendInfo("slicingProgress", data.toJSONString(), null, null, null, new Integer[]{1} );
                                                // 通知客户端加载资料
                                                SocketSend.sendSimple(progressSocket, progressCommand);
                                                // 判断发送切图进度地址不为空
                                            } else if (StringUtils.isNotEmpty(progressUrl)) {
                                                // 发送切图进度回调
                                                try {
                                                    logger.info("发送切图进度：{}", data.toJSONString());
                                                    //切图进度信息
                                                    HttpUtil.post(slicingInfo.getProgressUrl(), data.toJSONString(), SlicingConstKit.CALLBACK_TIMEOUT);
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                }
                                            }
                                        });
                                        progressService.shutdown();
                                    }
                                    // 关闭切图图片文件输出流
                                    imageOut.close();
                                    // 设置图片文件输出流为空
                                    imageOut = null;
                                    // 关闭缩略图图片文件输出流
                                    imageThumbnailOut.close();
                                    // 设置图片文件输出流为空
                                    imageThumbnailOut = null;
                                    // 垃圾回收,手动释放GC
                                    System.gc();

                                } catch (IOException e) {
                                    e.printStackTrace();
                                }
                            }
                            // 关闭读取的文件输入流
                            splitStream.close();
                            // 关闭读取的文档数据
                            splitDocument.close();
                            // 垃圾回收,手动释放GC
                            System.gc();

                        } catch (FileNotFoundException e) {

                            logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);

                        } catch (Exception e) {
                            logger.error(slicingInfo.setMessage("PDF切图失败"), e);
                        } finally {

                            logger.warn("+++++++++++++PDF切图关闭文档finally");


                            //删除小份PDF文件
                            fileUtils.delete(currentDocumentPath);
                        }

                    });

                }

                executorService.shutdown();

                //等待线程池中的线程执行完毕后在关闭PDF文档
                executorService.awaitTermination(1, TimeUnit.HOURS);

                //设置文件切图成功
                slicingInfo.setIsSucceedSlicing(true);

                slicingInfo.setMessage("切图成功");

                logger.info(MessageFormat.format("文档切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));

            } catch (InvalidPasswordException e) {
                logger.error(slicingInfo.setMessage("文档转PDF时失败，文档密码错误"), e);
            } catch (IOException e) {
                logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);
            } catch (InterruptedException e) {
                logger.error(slicingInfo.setMessage("PDF切图时，关闭线程池等待超时"), e);
            } catch (Exception e) {
                logger.error(slicingInfo.setMessage("PDF切图失败"), e);
            } finally {
                //将注入的bean清空
                fileUtils = null;
                if (document != null) {
                    try {
                        document.close();
                    } catch (IOException e) {
                        logger.warn("PDF切图时，关闭文档流失败", e);
                    }
                }

            }
            return slicingInfo;
        } else {
            // 否则使用新版的PDF切图片代码
            Date currentDate = new Date();

            PDDocument document = null;

            long old = System.currentTimeMillis();

            if ((slicingInfo.getPdfSlicingType()!=null?slicingInfo.getPdfSlicingType():PdfSlicingTypeEnum.ICEPDF.getType()).equals(PdfSlicingTypeEnum.ICEPDF.getType())){
                try {

                    //获取PDF文档
                    document = fileUtils.getPDFDecryptDcument(slicingInfo);

                    // 得到获取的文档总页数
                    int pageCount = document.getNumberOfPages();

                    //每个线程负责切图的页数 余数无限向上取整
                    int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(slicingInfo.getSlicingSingleNumber()), 0, RoundingMode.UP).intValue();

                    //切割上传文件 分成多个
                    List<String> splitDocumentList = fileUtils.splitPdfDocument(threadSplitTotalPageNumber, document, slicingInfo.getConverPdfPath(), slicingInfo.getUploadRootPath());

                    //创建定长线程池
                    ExecutorService executorService = Executors.newFixedThreadPool(slicingInfo.getSlicingSingleNumber());

                    AtomicInteger processedPage = new AtomicInteger(1);

                    for (int splitIndex = 0; splitIndex < splitDocumentList.size(); splitIndex++) {

                        int splitIndexFinal = splitIndex;

                        //当前文档地址（绝对路径）
                        String currentDocumentPath = splitDocumentList.get(splitIndexFinal);

                        executorService.submit(() -> {
                            // 切图的文件对象
                            Document splitDocument = null;
                            // 捕获异常
                            try {
                                FileInputStream splitStream = new FileInputStream(new File(currentDocumentPath));
                                // 创建切图的文件对象
                                splitDocument = new Document();
                                // 设置文件输入流
                                splitDocument.setInputStream(splitStream, currentDocumentPath);
                                // 获取文件页数量数据
                                int maxPages = splitDocument.getPageTree().getNumberOfPages();
                                // 循环每页数据
                                for (int page = 0; page < maxPages; page++) {

                                    //当前页
                                    int currentPageNumber = (((splitIndexFinal) * threadSplitTotalPageNumber) + page);


                                    //切图图片名称
                                    String imageName = FileUtils.assembleImageName(slicingInfo.getSourceFileName(), currentPageNumber, slicingInfo.getSourceSuffix(), SlicingConstKit.SLICING_IMG_SUFFIX);

                                    //切图（相对路径）
                                    String slicingImageRelativePath = slicingInfo.getSlicingImagePath() + "/" + imageName;

                                    //切图输出路径
                                    String imagePath = slicingInfo.getUploadRootPath() + slicingImageRelativePath;

                                    //缩略图（相对路径）
                                    String thumbnailImageRelativePath = slicingInfo.getThumbnailImagePath() + "/" + imageName;

                                    //缩略图输出路径
                                    String imageThumbnailPath = slicingInfo.getUploadRootPath() + thumbnailImageRelativePath;

                                    //创建切图输出父目录
                                    File imageParentFile = new File(imagePath).getParentFile();

                                    if (!imageParentFile.exists()) {
                                        imageParentFile.mkdirs();
                                    }


                                    //创建缩略图输出父目录
                                    File imageThumbnailParentFile = new File(imageThumbnailPath).getParentFile();

                                    if (!imageThumbnailParentFile.exists()) {
                                        imageThumbnailParentFile.mkdirs();
                                    }


                                    try {
                                        FileOutputStream imageOut = new FileOutputStream(imagePath);
                                        FileOutputStream imageThumbnailOut = new FileOutputStream(imageThumbnailPath);

                                        // 获取当前页的图片数据
                                        BufferedImage image = (BufferedImage) splitDocument.getPageImage(page, GraphicsRenderingHints.SCREEN, Page.BOUNDARY_CROPBOX, rotation, zoom);
                                        // 图片的格式
                                        Iterator iter = ImageIO.getImageWritersBySuffix("jpg");
                                        // 图像打印机对象
                                        ImageWriter writer = (ImageWriter) iter.next();
                                        // 创建图像输出流
                                        ImageOutputStream outImage = ImageIO.createImageOutputStream(imageOut);
                                        // 预置输出
                                        writer.setOutput(outImage);
                                        // 写入数据
                                        writer.write(new IIOImage(image, null, null));

                                        //得到图片大小
                                        File file = new File(imagePath);
                                        long imageSize = file.length();


                                        //缩略图
                                        BufferedImage imageThumbnail = new BufferedImage(128, 183, BufferedImage.TYPE_INT_BGR);
                                        imageThumbnail.getGraphics().drawImage(image.getScaledInstance(128, 183, BufferedImage.TYPE_INT_BGR), 0, 0, null);
                                        ImageIO.write(imageThumbnail, SlicingConstKit.SLICING_IMG_SUFFIX, imageThumbnailOut);

                                        imageThumbnail.flush();
                                        image.flush();
                                        // 创建当前页的数据对象
                                        SlicingResponse.SlicingPage slicingPage = new SlicingResponse.SlicingPage();
                                        slicingPage.setMeetingDatumId(slicingInfo.getMeetingDatumId());
                                        slicingPage.setPageNum(currentPageNumber + 1);
                                        slicingPage.setInitImgPath(slicingImageRelativePath);
                                        slicingPage.setImgPath(slicingImageRelativePath);
                                        slicingPage.setThumbnail(thumbnailImageRelativePath);
                                        slicingPage.setImgSize(imageSize);
                                        slicingPage.setImgHeight(new BigDecimal(image.getHeight()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                        slicingPage.setImgWidth(new BigDecimal(image.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue());
                                        slicingPage.setFillTime(currentDate);
                                        // 当前页数据放入集合中
                                        slicingInfo.getSlicingPages().add(slicingPage);

                                        logger.info("---------" + splitIndexFinal + "--" + page + "-----------" + currentPageNumber + "当前线程" + Thread.currentThread().getName() + "当前页: " + currentPageNumber + " 当前页数据对象：" + slicingPage);

                                        // 当前处理过几张文件数据
                                        int currentProcessedPage = processedPage.getAndIncrement();
                                        // 每五页发送一个进度
                                        boolean siRemainder = currentProcessedPage % 5 == 0;
                                        // 获取发送进度命令的websocket地址
                                        String progressSocket = slicingInfo.getProgressSocket();
                                        // 获取发送进度的回调地址
                                        String progressUrl = slicingInfo.getProgressUrl();
                                        // 符合每五页发送一个进度并且发送命令的地址至少有一个不为空
                                        boolean isConform = siRemainder && (StringUtils.isNotEmpty(progressSocket) || StringUtils.isNotEmpty(progressUrl));
                                        // 判断是否符合
                                        if (isConform) {
                                            JSONObject data = new JSONObject();
                                            data.put("meetingId", slicingInfo.getMeetingId());
                                            data.put("meetingDatumId", slicingInfo.getMeetingDatumId());
                                            data.put("processedPage", currentProcessedPage);
                                            data.put("totalPage", pageCount);
                                            // 创建一个单线程执行器
                                            ExecutorService progressService = Executors.newSingleThreadExecutor();
                                            // 线程执行
                                            progressService.execute(() -> {
                                                // 判断发送进度命令的websocket地址是否不为空
                                                if (StringUtils.isNotEmpty(progressSocket)) {
                                                    // 发送websocket地址命令
                                                    // 通知后台刷新进度
                                                    String progressCommand = SocketSend.composeSendInfo("slicingProgress", data.toJSONString(), null, null, null, new Integer[]{1} );
                                                    // 通知客户端加载资料
                                                    SocketSend.sendSimple(progressSocket, progressCommand);
                                                    // 判断发送切图进度地址不为空
                                                } else if (StringUtils.isNotEmpty(progressUrl)) {
                                                    // 发送切图进度回调
                                                    try {
                                                        logger.info("发送切图进度：{}", data.toJSONString());
                                                        //切图进度信息
                                                        HttpUtil.post(slicingInfo.getProgressUrl(), data.toJSONString(), SlicingConstKit.CALLBACK_TIMEOUT);
                                                    } catch (Exception e) {
                                                        e.printStackTrace();
                                                    }
                                                }
                                            });
                                            progressService.shutdown();
                                        }
                                        // 关闭切图图片文件输出流
                                        imageOut.close();
                                        // 设置图片文件输出流为空
                                        imageOut = null;
                                        // 关闭缩略图图片文件输出流
                                        imageThumbnailOut.close();
                                        // 设置图片文件输出流为空
                                        imageThumbnailOut = null;
                                        // 刷新图像输出流
                                        outImage.flush();

                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }
                                // 关闭读取的文件数据流
                                splitStream.close();
                                // 设置文件流对象为空值
                                splitStream = null;
                                // 销毁一下获取的文件数据
                                splitDocument.dispose();

                            } catch (FileNotFoundException e) {

                                logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);

                            } catch (Exception e) {
                                logger.error(slicingInfo.setMessage("PDF切图失败"), e);
                            } finally {

                                logger.warn("+++++++++++++PDF切图关闭文档finally");


                                //删除小份PDF文件
                                fileUtils.delete(currentDocumentPath);
                            }

                        });

                    }

                    executorService.shutdown();

                    //等待线程池中的线程执行完毕后在关闭PDF文档
                    executorService.awaitTermination(1, TimeUnit.HOURS);

                    // 如果是pdf文件，开始解析文件目录
                    if (SlicingConstKit.PDF_SUFFIX.equals(slicingInfo.getSourceSuffix())) {
                        List<SlicingResponse.SlicingCatalogue> catalogues = fileUtils.analysisFileCatalogue(slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath());
                        slicingInfo.setSlicingCatalogues(catalogues);
                    }

                    // 如果是word文件，开始解析文件目录
                    if (SlicingConstKit.DOCX_SUFFIX.equals(slicingInfo.getSourceSuffix()) || SlicingConstKit.DOC_SUFFIX.equals(slicingInfo.getSourceSuffix())) {
                        List<SlicingResponse.SlicingCatalogue> catalogues = fileUtils.analysisWordFileCatalogue(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
                        slicingInfo.setSlicingCatalogues(catalogues);
                    }

                    //设置文件切图成功
                    slicingInfo.setIsSucceedSlicing(true);

                    slicingInfo.setMessage("切图成功");

                    logger.info(MessageFormat.format("文档切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));

                } catch (IOException e) {
                    logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);
                } catch (InterruptedException e) {
                    logger.error(slicingInfo.setMessage("PDF切图时，关闭线程池等待超时"), e);
                } catch (Exception e) {
                    logger.error(slicingInfo.setMessage("PDF切图失败"), e);
                } finally {
                    File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                    fileUtils.saveFolder(file.getParent());
                    //将注入的bean清空
                    fileUtils = null;
                    if (document != null) {
                        try {
                            document.close();
                        } catch (IOException e) {
                            logger.warn("PDF切图时，关闭文档流失败", e);
                        }
                    }
                    // 垃圾回收,手动释放GC
                    System.gc();

                }
            }else if (slicingInfo.getPdfSlicingType().equals(PdfSlicingTypeEnum.ASPOSE.getType())){
                try {
                    InputStream resourceAsStream = loader.getResourceAsStream(SlicingConstKit.LICENSE_ALL);
                    com.aspose.pdf.License license = new com.aspose.pdf.License();
                    license.setLicense(resourceAsStream);

                    //获取PDF文档
                    document = fileUtils.getPDFDecryptDcument(slicingInfo);

                    // 得到获取的文档总页数
                    int pageCount = document.getNumberOfPages();

                    //每个线程负责切图的页数 余数无限向上取整
                    int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(slicingInfo.getSlicingSingleNumber()), 0, RoundingMode.UP).intValue();

                    //切割上传文件 分成多个
                    List<String> splitDocumentList = fileUtils.splitPdfDocument(threadSplitTotalPageNumber, document, slicingInfo.getConverPdfPath(), slicingInfo.getUploadRootPath());

                    //创建定长线程池
                    ExecutorService executorService = Executors.newFixedThreadPool(slicingInfo.getSlicingSingleNumber());
                    for (int splitIndex = 0; splitIndex < splitDocumentList.size(); splitIndex++) {

                        int splitIndexFinal = splitIndex;

                        //当前文档地址（绝对路径）
                        String currentDocumentPath = splitDocumentList.get(splitIndexFinal);

                        executorService.submit(() -> {

//                    PDDocument splitDocument = null;
//
//                    try (FileInputStream splitStream = new FileInputStream(new File(currentDocumentPath))) {
//
//                        splitDocument = PDDocument.load(splitStream, (String) null);
//
//                        PDFRenderer pdfRenderer = new PDFRenderer(splitDocument);
//
//
//                        for (int page = 0; page < splitDocument.getNumberOfPages(); page++) {


                            com.aspose.pdf.Document pdfDocument = new com.aspose.pdf.Document(currentDocumentPath);
                            try (FileInputStream splitStream = new FileInputStream(new File(currentDocumentPath))) {

                                for (int page = 1; page <= pdfDocument.getPages().size(); page++) {

                                    //当前页
                                    int currentPageNumber = (((splitIndexFinal) * threadSplitTotalPageNumber) + page);


                                    //切图图片名称
                                    String imageName = FileUtils.assembleImageName(slicingInfo.getSourceFileName(), currentPageNumber, slicingInfo.getSourceSuffix(), SlicingConstKit.SLICING_IMG_SUFFIX);

                                    //切图（相对路径）
                                    String slicingImageRelativePath = slicingInfo.getSlicingImagePath() + "/" + imageName;

                                    //切图输出路径
                                    String imagePath =  slicingInfo.getUploadRootPath() + slicingImageRelativePath;

                                    //缩略图（相对路径）
                                    String thumbnailImageRelativePath = slicingInfo.getThumbnailImagePath() + "/" + imageName;

                                    //缩略图输出路径
                                    String imageThumbnailPath =  slicingInfo.getUploadRootPath() + thumbnailImageRelativePath;

                                    //创建切图输出父目录
                                    File imageParentFile = new File(imagePath).getParentFile();

                                    if (!imageParentFile.exists()) {
                                        imageParentFile.mkdirs();
                                    }


                                    //创建缩略图输出父目录
                                    File imageThumbnailParentFile = new File(imageThumbnailPath).getParentFile();

                                    if (!imageThumbnailParentFile.exists()) {
                                        imageThumbnailParentFile.mkdirs();
                                    }


                                    try {
                                        //分辨率
                                        Resolution resolution = new Resolution(100);
                                        JpegDevice jpegDevice = new JpegDevice(resolution);
                                        File file = new File(imagePath);
                                        FileOutputStream fileOs = new FileOutputStream(file);
                                        jpegDevice.process(pdfDocument.getPages().get_Item(page), fileOs);

                                        //得到图片大小
                                        long imageSize = file.length();


                                        //缩略图
                                        Resolution thumbnailR = new Resolution(25);
                                        JpegDevice thumbnailJpegDevice = new JpegDevice(thumbnailR);
                                        File thumbnailfile = new File(  imageThumbnailPath);
                                        FileOutputStream thumbnailfileOs = new FileOutputStream(thumbnailfile);
                                        thumbnailJpegDevice.process(pdfDocument.getPages().get_Item(page),thumbnailfileOs);
                                        fileOs.close();
                                        thumbnailfileOs.close();

//                                //读取PDF 若缺少字体则抛出警告EOFException (但不影响切图过程)
//                                BufferedImage image = pdfRenderer.renderImageWithDPI(page, slicingInfo.getDpi()==null? 260 : slicingInfo.getDpi().get(currentPageNumber), ImageType.RGB);
//                                //切图源文件
//                                ImageIO.write(image, ConstKit.SLICING_IMG_SUFFIX, imageOut);
//
//                                //缩略图
//                                BufferedImage imageThumbnail = new BufferedImage(128, 183, BufferedImage.TYPE_INT_BGR);
//                                imageThumbnail.getGraphics().drawImage(image.getScaledInstance(128, 183, BufferedImage.TYPE_INT_BGR), 0, 0, null);
//                                ImageIO.write(imageThumbnail, ConstKit.SLICING_IMG_SUFFIX, imageThumbnailOut);
//
//                                imageThumbnail.flush();
//                                image.flush();
                                        BufferedImage bufferedImage = ImageIO.read(new FileInputStream(new File(imagePath)));
                                        slicingInfo.getSlicingPages().add(new SlicingResponse.SlicingPage(

                                                slicingInfo.getMeetingDatumId(), currentPageNumber,
                                                slicingImageRelativePath,
                                                slicingImageRelativePath,
                                                thumbnailImageRelativePath,
                                                imageSize,
                                                new BigDecimal(bufferedImage.getHeight()).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                                                new BigDecimal(bufferedImage.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                                                currentDate)
                                        );

                                        logger.info("---------" + splitIndexFinal + "--"+page+"-----------" + currentPageNumber + "当前线程" + Thread.currentThread().getName() + "当前页: " + currentPageNumber);

                                        // 每五页发送一个进度
                                        boolean siRemainder = page % 5 == 0;
                                        // 获取发送进度命令的websocket地址
                                        String progressSocket = slicingInfo.getProgressSocket();
                                        // 获取发送进度的回调地址
                                        String progressUrl = slicingInfo.getProgressUrl();
                                        // 符合每五页发送一个进度并且发送命令的地址至少有一个不为空
                                        boolean isConform = siRemainder && (StringUtils.isNotEmpty(progressSocket) || StringUtils.isNotEmpty(progressUrl));
                                        // 判断是否符合
                                        if (isConform) {
                                            JSONObject data = new JSONObject();
                                            data.put("meetingId", slicingInfo.getMeetingId());
                                            data.put("meetingDatumId", slicingInfo.getMeetingDatumId());
                                            data.put("processedPage", page);
                                            data.put("totalPage", pdfDocument.getPages().size());
                                            // 创建一个单线程执行器
                                            ExecutorService progressService = Executors.newSingleThreadExecutor();
                                            // 线程执行
                                            progressService.execute(() -> {
                                                // 判断发送进度命令的websocket地址是否不为空
                                                if (StringUtils.isNotEmpty(progressSocket)) {
                                                    // 发送websocket地址命令
                                                    // 通知后台刷新进度
                                                    String progressCommand = SocketSend.composeSendInfo("slicingProgress", data.toJSONString(), null, null, null, new Integer[]{1} );
                                                    // 通知客户端加载资料
                                                    SocketSend.sendSimple(progressSocket, progressCommand);
                                                    // 判断发送切图进度地址不为空
                                                } else if (StringUtils.isNotEmpty(progressUrl)) {
                                                    // 发送切图进度回调
                                                    try {
                                                        logger.info("发送切图进度：{}", data.toJSONString());
                                                        //切图进度信息
                                                        HttpUtil.post(slicingInfo.getProgressUrl(), data.toJSONString(), SlicingConstKit.CALLBACK_TIMEOUT);
                                                    } catch (Exception e) {
                                                        e.printStackTrace();
                                                    }
                                                }
                                            });
                                            progressService.shutdown();
                                        }


                                    } catch (IOException e) {
                                        e.printStackTrace();
                                    }
                                }

                            } catch (FileNotFoundException e) {

                                logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);

                            } catch (Exception e) {
                                logger.error(slicingInfo.setMessage("PDF切图失败"), e);
                            } finally {

                                logger.warn("+++++++++++++PDF切图关闭文档finally");

                                File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
                                fileUtils.saveFolder(file.getParent());
                                //将注入的bean清空
                                fileUtils = null;
                                pdfDocument.close();

                                // 垃圾回收,手动释放GC
                                System.gc();
//
//                        if (splitDocument != null) {
//
//                            try {
//
//                                logger.warn("+++++++++++++PDF切图关闭文档");
//                                splitDocument.close();
//                            } catch (IOException e) {
//                                logger.warn("PDF切图时，关闭文档流失败", e);
//                            }
//                        }else{
//
//                            logger.warn("+++++++++++++PDF切图未关闭文档");
//                        }

                                //删除小份PDF文件
                                fileUtils.delete(currentDocumentPath);
                            }

                        });

                    }

                    executorService.shutdown();

                    //等待线程池中的线程执行完毕后在关闭PDF文档
                    executorService.awaitTermination(1, TimeUnit.HOURS);

                    //设置文件切图成功
                    slicingInfo.setIsSucceedSlicing(true);

                    slicingInfo.setMessage("切图成功");

                    logger.info(MessageFormat.format("文档切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));

                } catch (IOException e) {
                    logger.error(slicingInfo.setMessage("PDF切图时，获取PDF文档失败，请检查文件是否存在"), e);
                } catch (InterruptedException e) {
                    logger.error(slicingInfo.setMessage("PDF切图时，关闭线程池等待超时"), e);
                } catch (Exception e) {
                    logger.error(slicingInfo.setMessage("PDF切图失败"), e);
                } finally {
                    if (document != null) {
                        try {
                            document.close();
                        } catch (IOException e) {
                            logger.warn("PDF切图时，关闭文档流失败", e);
                        }
                    }

                }
            }
            return slicingInfo;
        }
    }





}
