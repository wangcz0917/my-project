package com.slicing.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.resource.ClassPathResource;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RuntimeUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.dto.http.request.SlicingRequest;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.slicing.core.*;
import com.slicing.enums.FileProcessMethodEnum;
import com.slicing.exception.OtherException;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.function.Supplier;

@RestController
@RequestMapping("/slicing")
public class SlicingApi {

    @Autowired
    private ThreadPoolTaskExecutor convertPdfThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor convertHTMLThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor callbackThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor slicingCadThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor decryptFileThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor encryptFileThreadPool;
    @Autowired
    private ThreadPoolTaskExecutor checkPasswdThreadPool;



    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Value("${system.url}")
    private String systemUrl;
    @Value("${slicing.file2pdf.path}")
    private String file2pdfPath;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${cover.pdf.time}")
    private Integer coverPdfTime;

    /***
     * 单个文件使用多少线程切图
     */
    @Value("${slicing.single.number}")
    private Integer slicingSingleNumber;

    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    private final static Logger logger = LoggerFactory.getLogger(SlicingApi.class);

    @PostMapping
    public JSONObject slicing(@RequestBody String param) {
        try {

            logger.info("传入的参数：" + param);

            String callbackUrl = systemUrl + SlicingConstKit.SLICING_PROCESS_CALLBACK_URL;

            //将参数转为JSON对象
            JSONObject paramJson = JSONObject.parseObject(param);
            SlicingRequest slicingRequest = JSONObject.parseObject(param, SlicingRequest.class);

            //文件上传根路径
            String uploadRootPath = uploadRoot;
            //切图存放路径
            String slicingFolderPath = slicingRequest.getSlicingFolderPath();

            // 进度地址
            String progressUrl = slicingRequest.getProgressUrl();

            Integer pdfSlicingType = slicingRequest.getPdfSlicingType();

            // 发送进度命令websocket地址，兼容进度地址数据，当这个websocket地址为空时使用进度地址回调
            String progressSocket = slicingRequest.getProgressSocket();


            //需要切图的文件信息
            List<SlicingRequest.SlicingFile> slicingFileList = slicingRequest.getSlicingFileList();

            if (StrUtil.isEmpty(uploadRootPath)) {
                throw new OtherException("未获取到文件上传根路径，请检查参数");
            }

            if (StrUtil.isEmpty(slicingFolderPath)) {
                throw new OtherException("未获取到切图存放路径，请检查参数");
            }

            //判断切图文件列表是否为空
            if (CollUtil.isEmpty(slicingFileList)) {
                throw new OtherException("未获取到需要切图的文件，请检查文件列表参数：slicingFiles");
            }


            List<SlicingInfo> slicingInfos = new ArrayList<>();

            for (SlicingRequest.SlicingFile slicingFile : slicingFileList) {


                String meetingId = slicingFile.getMeetingId();

                String fileNameTemp = slicingFile.getFileName();

                String fileName = fileNameTemp.substring(0, fileNameTemp.lastIndexOf("."));

                String fileSuffix = fileNameTemp.substring(fileNameTemp.lastIndexOf(".") + 1);

                //会议资料ID (tMeetingDatum表主键)
                String meetingDatumId = slicingFile.getMeetingDatumId();


                //小写文件后缀
                String fileSuffixLowerCase = fileSuffix.toLowerCase();

                String tempPath = StrUtil.concat(true, slicingFolderPath, "/", meetingId, "/", fileName);

                //拼装源文件相对路径
                String sourceFilePath = StrUtil.concat(true, tempPath, "/", fileName, ".", fileSuffix);

                //拼装pdf文件相对路径
                String converPdfPath = StrUtil.concat(true, tempPath, "/", fileName, ".", SlicingConstKit.PDF_SUFFIX);

                //拼装切图存放文件夹路径
                String slicingImageFolderPath = StrUtil.concat(true, tempPath, "/", SlicingConstKit.SLICING_IMA_FOLDER);

                //拼装缩略图存放文件夹路径
                String thumbnailImageFolderPath = StrUtil.concat(true, slicingImageFolderPath, "/", SlicingConstKit.THUMBNAIL_IMA_FOLDER);

                // 是否进行PPT源文件压缩
                Boolean isCompression = Optional.ofNullable(paramJson.getBoolean("isCompression")).orElse(Boolean.FALSE);

                // 文档密码
                String password = slicingFile.getPassword();
                Boolean clearPassword = slicingFile.getClearPassword();

                Boolean hasPassword = slicingFile.getHasPassword();
                // 是否是红头文件
                Boolean hasRedHeaderFile = slicingFile.getHasRedHeaderFile();
                //文件处理方式
                Integer processMethod = slicingFile.getProcessMethod();
                //文件转pdf的方式
                Integer pdfConvertType = Optional.ofNullable(slicingFile.getPdfConvertType()).orElse(2);
                //文件是否加密
                MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = slicingFile.getDatumEncryptConfig();

                SlicingInfo slicingInfo = new SlicingInfo();

                slicingInfo.setPdfSlicingType(pdfSlicingType != null ? pdfSlicingType : 1);
                slicingInfo.setPdfConvertType(pdfConvertType);
                slicingInfo.setUploadRootPath(uploadRootPath);
                slicingInfo.setSlicingFolderPath(slicingFolderPath);
                slicingInfo.setSourceFilePath(sourceFilePath);
                slicingInfo.setSourceFileName(fileName);
                slicingInfo.setSourceSuffix(fileSuffixLowerCase);
                slicingInfo.setSlicingImagePath(slicingImageFolderPath);
                slicingInfo.setThumbnailImagePath(thumbnailImageFolderPath);
                slicingInfo.setConverPdfPath(converPdfPath);
                slicingInfo.setConverPdfName(fileName);
                slicingInfo.setMeetingDatumId(meetingDatumId);
                slicingInfo.setCallbackUrl(callbackUrl);
                slicingInfo.setSlicingSingleNumber(slicingSingleNumber);
                slicingInfo.setDatumEncryptConfig(datumEncryptConfig);
                slicingInfo.setHasPassword(hasPassword);
                slicingInfo.setPassword(password);
                slicingInfo.setClearPassword(Optional.ofNullable(clearPassword).orElse(false));
                slicingInfo.setIsCompression(isCompression);
                slicingInfo.setProgressUrl(progressUrl);
                slicingInfo.setMeetingId(meetingId);
                slicingInfo.setHasRedHeaderFile(hasRedHeaderFile);
                slicingInfo.setProgressSocket(progressSocket);

                slicingInfo.setHtmlFolderPath(tempPath);

                //根据处理方式决定处理过程
                slicingInfo.setProcessMethod(processMethod);
                slicingInfo.setNeedConvertPdf(FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_PDF, slicingInfo.getProcessMethod()));
                slicingInfo.setNeedSlicing(FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_SLICING, slicingInfo.getProcessMethod()));
                slicingInfo.setNeedConvertHtml(FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_HTML, slicingInfo.getProcessMethod()));
                slicingInfo.setNeedConvertSmallPicture(FileProcessMethodEnum.contain(FileProcessMethodEnum.CONVERT_SMALL_PICTURE, slicingInfo.getProcessMethod()));
                slicingInfos.add(slicingInfo);
            }

            //转PDF换处理器
            //切图处理程序（PDF切图）
            //转HTML处理器

            for (SlicingInfo slicingInfo : slicingInfos) {

                if (minioEnabled) {
                    fileUtils.downMinioFile(slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
                }

                //判断是否是CAD文件格式
                boolean contains = ArrayUtil.contains(SlicingConstKit.DWG_TO_PDF_SUFFIX, slicingInfo.getSourceSuffix());
                //文件解密
                CompletableFuture<SlicingInfo> decryptFuture = CompletableFuture.supplyAsync(new SlicingDecryptProcess(slicingInfo), decryptFileThreadPool);
                //检查文件是否携带密码
                CompletableFuture<SlicingInfo> checkPasswdFuture = decryptFuture.thenCompose(slicingInfoTemp -> CompletableFuture.supplyAsync(new SlicingCheckPasswdProcess(slicingInfoTemp), checkPasswdThreadPool));
                //转换为PDF，当为CAD文件转换的时候则使用单线程
                CompletableFuture<SlicingInfo> convertPdfFuture = checkPasswdFuture
                        .thenCompose(slicingInfoTemp ->
                                withTimeout(
                                        new ConvertPdf(slicingInfoTemp, file2pdfPath),
                                        coverPdfTime, TimeUnit.MINUTES,
                                        contains ? slicingCadThreadPool : convertPdfThreadPool,
                                        () -> { // 超时返回值：对原对象打标
                                            slicingInfoTemp.setIsSucceedSlicing(false);
                                            slicingInfoTemp.setIsSucceedConverPdf(false);
                                            slicingInfoTemp.setMessage("文件转pdf超时");
                                            logger.warn("文件转pdf超时：{}{}",
                                                    slicingInfoTemp.getUploadRootPath(),
                                                    slicingInfoTemp.getSourceFilePath());
                                            try {
                                                ProcessBuilder processBuilder = new ProcessBuilder("bash", "-c", "ps -ef | grep wps | grep -v grep | awk '{print $2}' | xargs kill -9");
                                                Process process = processBuilder.start();
                                                logger.info("执行命令：ps -ef | grep wps | grep -v grep | awk '{print $2}' | xargs kill -9");
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                            return slicingInfoTemp;
                                        }
                                )
                        );

                //转换为小图
                CompletableFuture<SlicingInfo> slicingSmallPicture = convertPdfFuture.thenCompose(slicingInfoTemp -> CompletableFuture.supplyAsync(new SlicingImageProcess(slicingInfoTemp)));
                //仅分析文件页
                CompletableFuture<SlicingInfo> slicingAnalysisFuture = slicingSmallPicture.thenCompose(slicingInfoTemp -> CompletableFuture.supplyAsync(new SlicingAnalysisFilePageProcess(slicingInfo), slicingThreadPool));
                //准备切图处理程序并开始将文件页切图
                CompletableFuture<SlicingInfo> slicingProcessFuture = slicingAnalysisFuture.thenApply(slicingInfoTemp -> SlicingProcessBuilder.build(slicingInfo)).thenCompose(slicingProcess -> CompletableFuture.supplyAsync(slicingProcess, slicingThreadPool)).handle(new SlicingProcessBuilder.CompleteFuture());
                //转为HTML-与切图串行
                CompletableFuture<SlicingInfo> combineFuture = slicingProcessFuture.thenCompose((slicingInfoTemp -> CompletableFuture.supplyAsync(HtmlProcessBuilder.build(slicingInfo), convertHTMLThreadPool)));
                //文件加密
                CompletableFuture<SlicingInfo> encryptFuture = combineFuture.thenCompose(slicingInfoTemp -> CompletableFuture.supplyAsync(new SlicingEncryptProcess(slicingInfo), encryptFileThreadPool));
                //一切处理完成
                encryptFuture.whenCompleteAsync(new CompleteProcess(slicingInfo, minioEnabled, fileUtils), callbackThreadPool);

            }

        } catch (JSONException e) {

            logger.error("将参数转为JSON数据失败，请检查参数是否符合JSON格式", e);
        }

        return new JSONObject();
    }

    public static <T> CompletableFuture<T> withTimeoutOrDefault(
            Supplier<T> task, T defaultValue, long timeout, TimeUnit unit, Executor executor) {
        CompletableFuture<T> future = CompletableFuture.supplyAsync(task, executor);
        CompletableFuture<T> timeoutFuture = new CompletableFuture<>();
        Executors.newScheduledThreadPool(1).schedule(
                () -> timeoutFuture.complete(defaultValue), timeout, unit);
        return future.applyToEither(timeoutFuture, Function.identity());
    }

    /**
     * 执行异步任务，如果超时就执行超时回调（可以打标、做副作用并返回结果）
     *
     * @param task           主任务
     * @param timeout        超时时间
     * @param unit           时间单位
     * @param executor       执行任务的线程池
     * @param timeoutHandler 超时回调，返回一个默认值或执行副作用
     * @param <T>            任务结果类型
     * @return CompletableFuture<T>
     */
    public static <T> CompletableFuture<T> withTimeout(
            Supplier<T> task,
            long timeout,
            TimeUnit unit,
            Executor executor,
            Supplier<T> timeoutHandler
    ) {
        CompletableFuture<T> future = new CompletableFuture<>();

        executor.execute(() -> {
            // 在任务真正开始时再启动计时
            ScheduledFuture<?> scheduled = scheduler.schedule(() -> {
                if (!future.isDone()) {
                    future.complete(timeoutHandler.get());
                }
            }, timeout, unit);

            try {
                T result = task.get();
                if (!future.isDone()) {
                    future.complete(result);
                }
            } catch (Throwable ex) {
                if (!future.isDone()) {
                    future.completeExceptionally(ex);
                }
            } finally {
                scheduled.cancel(false); // 任务完成后取消调度
            }
        });

        return future;
    }


    @PostConstruct
    public void monit() {

        new Thread(() -> {

            ThreadPoolExecutor tpe = slicingThreadPool.getThreadPoolExecutor();

            while (true) {

                try {

                    Thread.sleep(3000);

                } catch (InterruptedException e) {

                    e.printStackTrace();
                }

                int queueSize = tpe.getQueue().size();
                logger.debug("当前排队线程数：" + queueSize);

                int activeCount = tpe.getActiveCount();
                logger.debug("当前活动线程数：" + activeCount);

                long completedTaskCount = tpe.getCompletedTaskCount();
                logger.debug("执行完成线程数：" + completedTaskCount);

                long taskCount = tpe.getTaskCount();
                logger.debug("总线程数：" + taskCount);
            }

        }).start();
    }

    public void slicingOfd(){
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream template = classLoader.getResourceAsStream("file/ofd.ofd")) {
            FileUtils.convertToPdf(template);
        } catch (Exception e) {
            throw new com.deskmedia.exception.OtherException("读取文件失败", e);
        }
    }


}
