package com.deskmedia.business.other.service.impl;

import com.arcsoft.face.*;
import com.arcsoft.face.enums.ImageFormat;
import com.deskmedia.dto.FaceUserInfoDTO;
import com.deskmedia.dto.ImageInfoDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.pool2.impl.GenericObjectPool;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class FaceEngineService
{

    private static Integer threadPoolSize = 5;


    private static Integer passRate = 80;

    private static ExecutorService executorService;

    private static GenericObjectPool<FaceEngine> extractFaceObjectPool;
    private static GenericObjectPool<FaceEngine> compareFaceObjectPool;


    private static FaceEngineFactory faceEngineFactory;

    private static  FaceEngine faceEngine;

    /**
     * @param appId               标识
     * @param sdkKey              sdk标识
     * @param passRateParam       匹配相似度 大于passRate匹配成功
     * @param threadPoolSizeParam 启动人脸识别库搜索线程数
     */
    public static void init(String appId, String sdkKey, Integer passRateParam, Integer threadPoolSizeParam) throws Exception {
        threadPoolSize = threadPoolSizeParam;
        passRate = passRateParam;
        executorService = Executors.newFixedThreadPool(threadPoolSize);
        GenericObjectPoolConfig poolConfig = new GenericObjectPoolConfig();
        poolConfig.setMaxIdle(threadPoolSize);
        poolConfig.setMaxTotal(threadPoolSize);
        poolConfig.setMinIdle(threadPoolSize);
        poolConfig.setLifo(false);


        faceEngineFactory = new FaceEngineFactory(appId, sdkKey, FunctionConfiguration.builder().supportFaceRecognition(true).build());
        //底层库算法对象池
        extractFaceObjectPool = new GenericObjectPool(new FaceEngineFactory(appId, sdkKey, FunctionConfiguration.builder().supportFaceDetect(true).supportFaceRecognition(true).supportAge(true).supportGender(true).build()), poolConfig);
        //底层库算法对象池
        compareFaceObjectPool = new GenericObjectPool(new FaceEngineFactory(appId, sdkKey, FunctionConfiguration.builder().supportFaceRecognition(true).build()), poolConfig);
    }

    private static int plusHundred(Float value)
    {
        BigDecimal target = new BigDecimal(value);
        BigDecimal hundred = BigDecimal.valueOf(100f);
        return target.multiply(hundred).intValue();

    }

    /**
     * 功能描述 获取FaceEngine对象
     *
     * @param
     * @return com.arcsoft.face.FaceEngine
     * @author wbb
     * @date 2019/12/6
     */
    public static FaceEngine getFaceEngine()
    {
        try
        {
            if (faceEngineFactory == null)
            {
                System.out.println("faceEngineFactory未初始化!");
                throw new Exception("请先初始化");

            }

            if(faceEngine == null)
            {
                faceEngine=  faceEngineFactory.create();
            }

            return faceEngine;
        }
        catch (Exception ex)
        {
            ex.printStackTrace();
        }

        return null;
    }

    /**
     *功能描述 人脸对比 0为匹配
     * @author wbb
     * @date 2019/12/7
     * @param feature1
     * @param feature2
     * @return int
     */
    public static Integer compare(FaceFeature feature1, FaceFeature feature2)
    {
        FaceSimilar faceSimilar = new FaceSimilar();
        faceSimilar.setScore(0.9f);
        int num = getFaceEngine().compareFaceFeature(feature1, feature2, faceSimilar);
        Integer resultNum = faceSimilar.getScore()>=0.90f? 0 : -1;
        return resultNum;
    }


    /**
     * 人脸特征
     *
     * @param imageInfoDTO
     * @return
     */
    public static byte[] extractFaceFeature(ImageInfoDTO imageInfoDTO)
    {
        FaceEngine faceEngine = null;
        try
        {
            //获取引擎对象
            faceEngine = extractFaceObjectPool.borrowObject();

            //人脸检测得到人脸列表
            List<FaceInfo> faceInfoList = new ArrayList<>();

            if (CollectionUtils.isNotEmpty(faceInfoList))
            {
                FaceFeature faceFeature = new FaceFeature();
                //提取人脸特征
                faceEngine.extractFaceFeature(imageInfoDTO.getRgbData(), imageInfoDTO.getWidth(), imageInfoDTO.getHeight(), ImageFormat.CP_PAF_BGR24, faceInfoList.get(0), faceFeature);

                return faceFeature.getFeatureData();
            }
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        finally
        {
            if (faceEngine != null)
            {
                //释放引擎对象
                extractFaceObjectPool.returnObject(faceEngine);
            }

        }

        return new byte[0];
    }

    public static Integer compareFaceFeatureReturnInt(byte[] faceFeature, List<FaceUserInfoDTO> faceInfoList) throws InterruptedException, ExecutionException
    {
        //识别到的人脸列表
//        List<FaceUserInfo> resultFaceInfoList = Lists.newLinkedList();

        FaceFeature targetFaceFeature = new FaceFeature();
        targetFaceFeature.setFeatureData(faceFeature);

        FaceFeature compareTargetFaceFeature = new FaceFeature();

        for(FaceUserInfoDTO item : faceInfoList )
        {
            compareTargetFaceFeature.setFeatureData(  item.getFaceFeature()   );
            Integer resultNum =  compare(targetFaceFeature,compareTargetFaceFeature);
            if(resultNum==0)
            {
                return     Integer.parseInt( item.getId());
            }
        }

        return -1;

    }


    public static FaceUserInfoDTO compareFaceFeatureExt(byte[] faceFeature, List<FaceUserInfoDTO> faceInfoList) throws InterruptedException, ExecutionException
    {
        //识别到的人脸列表
//        List<FaceUserInfo> resultFaceInfoList = Lists.newLinkedList();

        FaceFeature targetFaceFeature = new FaceFeature();
        targetFaceFeature.setFeatureData(faceFeature);

        FaceFeature compareTargetFaceFeature = new FaceFeature();

        for(FaceUserInfoDTO item : faceInfoList )
        {
            compareTargetFaceFeature.setFeatureData(  item.getFaceFeature()   );
           Integer resultNum =  compare(targetFaceFeature,compareTargetFaceFeature);
                if(resultNum==0)
                {

                    return   item;
                }
        }

        return null;
        //分成1000一组，多线程处理
//        List<List<FaceUserInfo>> faceUserInfoPartList = Lists.partition(faceInfoList, 1000);
//
//        for (List<FaceUserInfo> part : faceUserInfoPartList)
//        {
//            for (FaceUserInfo item : part)
//            {
//                FaceFeature compareTargetFaceFeature = new FaceFeature();
//                compareTargetFaceFeature.setFeatureData( item.getFaceFeature());
//
//                Integer returnValue = compare(targetFaceFeature, compareTargetFaceFeature );
//
//                if(returnValue== 0)
//                {
//                    return  Integer.parseInt( item.getId());
//                }
//            }
//        }




    }

    public static Integer hasFaceFeature(byte[] faceFeature, List<FaceUserInfoDTO> faceInfoList) throws InterruptedException, ExecutionException
    {
        //识别到的人脸列表
        FaceFeature targetFaceFeature = new FaceFeature();
        targetFaceFeature.setFeatureData(faceFeature);

        FaceFeature compareTargetFaceFeature = new FaceFeature();

        for(FaceUserInfoDTO item : faceInfoList )
        {
            compareTargetFaceFeature.setFeatureData(  item.getFaceFeature()   );
            Integer resultNum =  compare(targetFaceFeature,compareTargetFaceFeature);
            if(resultNum==0)
            {
                return   0;
            }
        }

        return -1;
    }


    public static List<FaceUserInfoDTO> compareFaceFeature(byte[] faceFeature, List<FaceUserInfoDTO> faceInfoList) throws InterruptedException, ExecutionException
    {
        //识别到的人脸列表
        List<FaceUserInfoDTO> resultFaceInfoList = Lists.newLinkedList();

        FaceFeature targetFaceFeature = new FaceFeature();
        targetFaceFeature.setFeatureData(faceFeature);

        //分成1000一组，多线程处理
        List<List<FaceUserInfoDTO>> faceUserInfoPartList = Lists.partition(faceInfoList, 1000);
        CompletionService<List<FaceUserInfoDTO>> completionService = new ExecutorCompletionService(executorService);
        for (List<FaceUserInfoDTO> part : faceUserInfoPartList)
        {
            completionService.submit(new CompareFaceTask(part, targetFaceFeature));
        }
        for (int i = 0; i < faceUserInfoPartList.size(); i++)
        {
            List<FaceUserInfoDTO> faceUserInfoDTOList = completionService.take().get();
            if (CollectionUtils.isNotEmpty(faceInfoList))
            {
                resultFaceInfoList.addAll(faceUserInfoDTOList);
            }
        }
        //从大到小排序
        resultFaceInfoList.sort((h1, h2) -> h2.getSimilarValue().compareTo(h1.getSimilarValue()));

        return resultFaceInfoList;
    }




    public static void vToImg()
    {

    }

    private static class CompareFaceTask implements Callable<List<FaceUserInfoDTO>>
    {

        private List<FaceUserInfoDTO> faceUserInfoDTOList;
        private FaceFeature targetFaceFeature;


        public CompareFaceTask(List<FaceUserInfoDTO> faceUserInfoDTOList, FaceFeature targetFaceFeature)
        {
            this.faceUserInfoDTOList = faceUserInfoDTOList;
            this.targetFaceFeature = targetFaceFeature;
        }

        @Override
        public List<FaceUserInfoDTO> call() throws Exception
        {
            FaceEngine faceEngine = null;
            //识别到的人脸列表
            List<FaceUserInfoDTO> resultFaceInfoList = Lists.newLinkedList();
            try
            {
                faceEngine = compareFaceObjectPool.borrowObject();
                for (FaceUserInfoDTO faceUserInfoDTO : faceUserInfoDTOList)
                {
                    FaceFeature sourceFaceFeature = new FaceFeature();
                    sourceFaceFeature.setFeatureData(faceUserInfoDTO.getFaceFeature());
                    FaceSimilar faceSimilar = new FaceSimilar();
                    faceEngine.compareFaceFeature(targetFaceFeature, sourceFaceFeature, faceSimilar);
                    //获取相似值
                    Integer similarValue = plusHundred(faceSimilar.getScore());
                    //相似值大于配置预期，加入到识别到人脸的列表
                    if (similarValue > passRate)
                    {

                        FaceUserInfoDTO info = new FaceUserInfoDTO();
                        info.setNickName(faceUserInfoDTO.getNickName());
                        info.setId(faceUserInfoDTO.getId());
                        info.setSimilarValue(similarValue);
                        resultFaceInfoList.add(info);
                    }
                }
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
            finally
            {
                if (faceEngine != null)
                {
                    compareFaceObjectPool.returnObject(faceEngine);
                }
            }

            return resultFaceInfoList;
        }

    }


}
