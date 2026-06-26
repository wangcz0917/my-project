//package com.slicing.main;
//
//import cn.hutool.core.util.ArrayUtil;
//import cn.hutool.core.util.StrUtil;
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONException;
//import com.alibaba.fastjson.JSONObject;
//import com.slicing.core.*;
//import com.slicing.exception.OtherException;
//import com.slicing.utils.ConstKit;
//import com.sun.deploy.net.HttpRequest;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.util.List;
//import java.util.concurrent.CompletableFuture;
//import java.util.concurrent.ExecutorService;
//import java.util.concurrent.Executors;
//import java.util.stream.Collectors;
//
///**
// * Created with IntelliJ IDEA.
// * Description: 切图应用主方法
// *
// * @Author:chenjiacheng
// * @Date:2019/3/1 10:40
// */
//public class Main {
//
//    private final static Logger logger = LoggerFactory.getLogger(Main.class);
//
//    public static void main(String[] args) {
//
//        logger.info("传入的参数：" + ArrayUtil.toString(args));
//
//
//        try {
//
//
//            //参数不能为空
//            if (ArrayUtil.isEmpty(args)) {
//                throw new OtherException("未获取到切图参数...");
//            }
//
//            //将参数转为JSON对象
//            JSONObject paramJson = JSONObject.parseObject(args[0]);
//
//            //文件上传根路径
//            String uploadRootPath = paramJson.getString("uploadRootPath");
//
//            //切图存放路径
//            String slicingFolderPath = paramJson.getString("slicingFolderPath");
//
//            //需要切图的文件信息
//            JSONArray slicingFiles = paramJson.getJSONArray("slicingFiles");
//
//            //判断切图文件列表是否为空
//            if (slicingFiles.isEmpty()) {
//
//                throw new OtherException("未获取到需要切图的文件，请检查文件列表参数：slicingFiles");
//            }
//
//            //封装切图信息
//            List<SlicingInfo> slicingInfos = slicingFiles.stream().map(v -> {
//
//                JSONObject fileJson = (JSONObject) v;
//
//                Long meetingId = fileJson.getLong("meetingId");
//
//                String fileNameTemp = fileJson.getString("fileName");
//
//                String fileName = fileNameTemp.substring(0, fileNameTemp.lastIndexOf("."));
//
//                String fileSuffix = fileNameTemp.substring(fileNameTemp.lastIndexOf(".") + 1);
//
//                //会议资料ID (tMeetingDatum表主键)
//                Long meetingDatumId = fileJson.getLong("meetingDatumId");
//
//                //小写文件后缀
//                String fileSuffixLowerCase = fileSuffix.toLowerCase();
//
//                String tempPath = StrUtil.concat(true,slicingFolderPath , "/" , meetingId.toString() , "/" , fileName);
//
//                //拼装源文件相对路径
//                String sourceFilePath = StrUtil.concat(true,tempPath, "/", fileName, "." , fileSuffix);
//
//                //拼装pdf文件相对路径
//                String converPdfPath = StrUtil.concat(true,tempPath , "/", fileName, "." , ConstKit.PDF_SUFFIX);
//
//                //拼装切图存放文件夹路径
//                String slicingImageFolderPath = StrUtil.concat(true,tempPath , "/" , ConstKit.SLICING_IMA_FOLDER);
//
//                //拼装缩略图存放文件夹路径
//                String thumbnailImageFolderPath = StrUtil.concat(true,slicingImageFolderPath , "/" , ConstKit.THUMBNAIL_IMA_FOLDER);
//
//                //创建切图信息
//                SlicingInfo slicingInfo = new SlicingInfo(uploadRootPath, slicingFolderPath, sourceFilePath, fileName, fileSuffix, slicingImageFolderPath, thumbnailImageFolderPath, converPdfPath, fileName,meetingDatumId);
//
//                //判断是否需要转为PDF
//                if(ArrayUtil.contains(ConstKit.NEED_CONVER_PDF_SUFFIX, fileSuffixLowerCase)){
//
//                    //设置需要转为PDF
//                    slicingInfo.setIsConverPdf(true);
//                }
//
//                //判断是否能被切图
//                if(!ArrayUtil.contains(ConstKit.ALLOW_SLICING_IMG_SUFFIX, fileSuffixLowerCase)){
//
//                    //设置该文件不能被切图
//                    slicingInfo.setIsSlicing(false);
//                }
//
//                //判断该文件是否已经是PDF
//                if(ConstKit.PDF_SUFFIX.equals(fileSuffixLowerCase)){
//
//                    //设置改文件已经是PDF 需要使用PDF服务切图 但不需要转换
//                    slicingInfo.setIsSucceedConverPdf(true);
//                    slicingInfo.setIsConverPdf(true);
//                }
//
//
//                return slicingInfo;
//
//            })
//
//            //过滤不能被切图的文件
//            .filter(SlicingInfo::getIsSlicing).collect(Collectors.toList());
//
//            //创建线程池 其核心线程大小为文件数量
//
//            ExecutorService cachedThreadPool = Executors.newFixedThreadPool(slicingInfos.size() * 2);
//
//            List<CompletableFuture<SlicingInfo>> collect = slicingInfos.stream().map(slicingInfo -> CompletableFuture.supplyAsync(new ConvertPdf(slicingInfo), cachedThreadPool)).map(future -> future.thenApply(slicingInfo -> {
//
//                //根据文档类型创建具体的切图服务
//                SlicingProcess slicingProcess;
//
//
//                //如果该文件需要转为PDF则使用PDF切图
//                if(slicingInfo.getIsConverPdf()){
//
//                    //必须需要转为PDF才能切图
//                    if(!slicingInfo.getIsSucceedConverPdf()){
//
//                        logger.error("该文档转为PDF失败，无法继续进行切图操作。文件所在路径：" + slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath());
//                    }
//
//                    slicingProcess = new SlicingPdfProcess(slicingInfo);
//                }
//                //否则使用PPT切图
//                else{
//
//                    slicingProcess = new SlicingPptProcess(slicingInfo);
//                }
//
//                return slicingProcess;
//
//            })).map((booleanCompletableFuture) -> booleanCompletableFuture.thenCompose(slicingProcess -> CompletableFuture.supplyAsync(slicingProcess, cachedThreadPool))).collect(Collectors.toList());
//
//
//
//            //获取切图成功的文件信息
//            System.out.println(JSONArray.toJSONString(collect.stream().map(CompletableFuture::join).collect(Collectors.toList())));
//
//            //关闭线程池
//            cachedThreadPool.shutdown();
//
//
//
//        } catch (OtherException e){
//
//            logger.error("切图失败", e);
//
//        } catch (JSONException e) {
//
//            logger.error("将参数转为JSON数据失败，请检查参数是否符合JSON格式", e);
//
//        }
//
//    }
//
//}
