package com.slicing.core;


import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.aspose.slides.ISlide;
import com.aspose.slides.Presentation;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.enums.FileProcessMethodEnum;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Created with IntelliJ IDEA.
 * Description: PPT具体切图过程
 * <p>
 * 1.
 *
 * @Author:chenjiacheng
 * @Date:2019/3/2 14:05
 */
public class SlicingPptProcess extends SlicingProcess {

    private static final Logger logger = LoggerFactory.getLogger(SlicingPptProcess.class);

    public SlicingPptProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }

    private FileUtils fileUtils;

    @Override
    public SlicingInfo get() {

        //是否需要转切图
        if(!FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_SLICING, slicingInfo.getProcessMethod())){
            logger.info("该文件处理方式规定不需要切图");
            return slicingInfo;
        }

        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        long old = System.currentTimeMillis();

//        //源文件地址
//        String sourceFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();

        //获取PPT文档
        Presentation document = fileUtils.getPPTDocumentUtil(slicingInfo);

        logger.info("获取PPT文档共耗时：" + ((System.currentTimeMillis() - old) / 1000.0) + "秒啊啊啊啊啊啊");


        try {

            Date currentDate = new Date();

            int pageCount = document.getSlides().size();

            //获取每组线程需要切图的数量
            Set<List<Integer>> eachGroupPageNumber = FileUtils.calculatEachGroupPageNumberUtil(slicingInfo.getSlicingSingleNumber(), pageCount);

            //创建定长线程池
            ExecutorService executorService = Executors.newFixedThreadPool(slicingInfo.getSlicingSingleNumber());

            AtomicInteger processedPage = new AtomicInteger(1);

            eachGroupPageNumber.forEach(pageNumberList -> {

                executorService.submit(() -> {

                    pageNumberList.forEach(pageNumber -> {

                        int currentPageNumber = pageNumber - 1;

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

                        try (ByteArrayOutputStream imageOutStteam = new ByteArrayOutputStream();

                             FileOutputStream imageOut = new FileOutputStream(imagePath);

                             FileOutputStream imageThumbnailOut = new FileOutputStream(imageThumbnailPath)) {

                            //获取PPT文档
                            ISlide slide = document.getSlides().get_Item(currentPageNumber);

                            //生成切图图片
                            BufferedImage image = slide.getThumbnail(1.6f, 1.6f);

                            //切图
                            ImageIO.write(image, SlicingConstKit.SLICING_IMG_SUFFIX, imageOutStteam);
                            imageOut.write(imageOutStteam.toByteArray());
                            imageOut.flush();

                            //得到图片大小
                            File file = new File(imagePath);
                            long imageSize = file.length();


                            //生成缩略图
                            BufferedImage imageThumbnail = new BufferedImage(128, 183, BufferedImage.TYPE_INT_BGR);
                            imageThumbnail.getGraphics().drawImage(image.getScaledInstance(128, 183, BufferedImage.TYPE_INT_BGR), 0, 0, null);
                            ImageIO.write(imageThumbnail, SlicingConstKit.SLICING_IMG_SUFFIX, imageThumbnailOut);
                            imageThumbnail.flush();
                            image.flush();

                            slicingInfo.getSlicingPages().add(new SlicingResponse.SlicingPage(

                                    slicingInfo.getMeetingDatumId(),
                                    pageNumber,
                                    slicingImageRelativePath,
                                    slicingImageRelativePath,
                                    thumbnailImageRelativePath,
                                    imageSize,
                                    new BigDecimal(image.getHeight()).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                                    new BigDecimal(image.getWidth()).setScale(2, RoundingMode.HALF_UP).doubleValue(),
                                    currentDate)
                            );

                            logger.info("----------------------" + pageNumber + "当前线程" + Thread.currentThread().getName() + "当前页: " + pageNumber);

                            // 每五页发送一个进度
                            int currentProcessedPage = processedPage.getAndIncrement();
                            if (currentProcessedPage % 5 == 0) {
                                ExecutorService progressService = Executors.newSingleThreadExecutor();
                                progressService.execute(() -> {
                                    JSONObject data = new JSONObject();
                                    data.put("meetingId", slicingInfo.getMeetingId());
                                    data.put("meetingDatumId", slicingInfo.getMeetingDatumId());
                                    data.put("processedPage", currentProcessedPage);
                                    data.put("totalPage", pageCount);
                                    try {
                                        logger.info("发送切图进度：{}", data.toJSONString());
                                        //切图进度信息
                                        HttpUtil.post(slicingInfo.getProgressUrl(), data.toJSONString(), SlicingConstKit.CALLBACK_TIMEOUT);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                });
                                progressService.shutdown();
                            }

                        } catch (FileNotFoundException e) {
                            logger.error(slicingInfo.setMessage("PPT切图时，获取PPT文档失败，请检查文件是否存在"), e);
                        }catch (Exception e) {

                            logger.error("PPT切图失败，负责切图的线程：" + Thread.currentThread().getName() + "，失败的页数" + currentPageNumber + " ，失败原因：", e);
                        }

                    });

                });

            });


            executorService.shutdown();

            //等待线程池中的线程执行完毕后在关闭PDF文档
            executorService.awaitTermination(1, TimeUnit.HOURS);

            //设置文件切图成功
            slicingInfo.setIsSucceedSlicing(true);

            slicingInfo.setMessage("切图成功");

            logger.info(MessageFormat.format("文档切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
        } catch (InterruptedException e) {
            logger.error(slicingInfo.setMessage("PDF切图时，关闭线程池等待超时"), e);
        } catch (Exception e){
            logger.error(slicingInfo.setMessage("PDF切图失败"), e);
        }finally {
            File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
            fileUtils.saveFolder(file.getParent());
            fileUtils = null;
            if (document != null) {
                document.dispose();
            }

        }

        return slicingInfo;

    }


}
