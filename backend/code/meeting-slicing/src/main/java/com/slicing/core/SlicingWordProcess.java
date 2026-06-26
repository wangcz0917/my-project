package com.slicing.core;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.aspose.words.*;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.enums.FileProcessMethodEnum;
import com.slicing.socket.SocketSend;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SlicingWordProcess extends SlicingProcess{
    private static final Logger logger = LoggerFactory.getLogger(SlicingWordProcess.class);

    /***
     * 切图信息
     */
    protected SlicingInfo slicingInfo;

    private FileUtils fileUtils;

    private static final ClassLoader loader;

    static {

        loader = Thread.currentThread().getContextClassLoader();
    }


    public SlicingWordProcess() {
    }

    public SlicingWordProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    public SlicingInfo get() {

        //是否需要转切图
        if(!FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_SLICING, slicingInfo.getProcessMethod())){
            logger.info("该文件处理方式规定不需要切图");
            return slicingInfo;
        }

        Date currentDate = new Date();
        String licenseXml = SlicingConstKit.LICENSE_ALL;
        InputStream license = loader.getResourceAsStream(licenseXml);
        long old = System.currentTimeMillis();
        com.aspose.words.License word = new com.aspose.words.License();
        try {
            word.setLicense(license);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        logger.info("word开始切图");
        fileUtils.downMinioFile(slicingInfo.getSourceFilePath());
        Document wordDoc;
        try {
            if (!org.springframework.util.StringUtils.isEmpty(slicingInfo.getPassword())) {
                com.aspose.words.LoadOptions options = new com.aspose.words.LoadOptions(slicingInfo.getPassword());
                wordDoc = new Document(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath(), options);
            } else {
                wordDoc = new Document(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
            }
            //Document wordDoc = new Document(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
            ImageSaveOptions wordDocOptions = new ImageSaveOptions(SaveFormat.JPEG);
            for (Run run : (Iterable<Run>) wordDoc.getChildNodes(NodeType.RUN, true)) {
                run.getFont().setName("Arial");
                //run.getFont().setBold(true);
            }

            for (int page = 0; page < wordDoc.getPageCount(); page++){

                //当前页
                int currentPageNumber = page;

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
                    wordDocOptions.setResolution(200);
                    wordDocOptions.setPrettyFormat(true);
                    wordDocOptions.setUseAntiAliasing(true);
                    wordDocOptions.setPageSet(new PageSet(page));
                    wordDoc.save(imagePath, wordDocOptions);
                    File file = new File(imagePath);
                    long imageSize = file.length();
                    //缩略图
                    wordDocOptions.setResolution(25);
                    wordDoc.save(imageThumbnailPath, wordDocOptions);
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
                    slicingInfo.setIsSucceedSlicing(true);
                    logger.info("---------" + page + "--"+page+"-----------" + currentPageNumber + "当前线程" + Thread.currentThread().getName() + "当前页: " + currentPageNumber);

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
                        data.put("totalPage", wordDoc.getPageCount());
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
        }catch (Exception e){
            e.printStackTrace();
        }finally {
            File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
            fileUtils.saveFolder(file.getParent());
            //将注入的bean清空
            fileUtils = null;
            // 垃圾回收,手动释放GC
            System.gc();

        }

        //设置文件切图成功
        slicingInfo.setIsSucceedSlicing(true);

        slicingInfo.setMessage("切图成功");

        logger.info(MessageFormat.format("文档切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));


        return slicingInfo;
    }
}
