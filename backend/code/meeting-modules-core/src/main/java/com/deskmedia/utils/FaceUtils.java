package com.deskmedia.utils;


import com.deskmedia.dto.ImageInfoDTO;
import com.deskmedia.dto.FaceUserInfoDTO;
import com.deskmedia.business.other.service.impl.FaceEngineService;
import org.apache.commons.collections4.CollectionUtils;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;

/**
 * @name:
 * @description:
 * @author:huangjh
 * @date:2019/9/5 17:03
 * @return:
 */
public class FaceUtils {

    public static FaceUserInfoDTO faceSearch(byte[] bytes, List<FaceUserInfoDTO> faceInfoList) {
        try {

            if (bytes == null || bytes.length < 1) {
                return null;
            }
            //人脸比对，获取比对结果
            List<FaceUserInfoDTO> userFaceInfoList = FaceEngineService.compareFaceFeature(bytes, faceInfoList);
            if (CollectionUtils.isNotEmpty(userFaceInfoList)) {
                return userFaceInfoList.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static FaceUserInfoDTO faceLogin(byte[] bytes, List<FaceUserInfoDTO> faceInfoList) {
        try {

            if (bytes == null || bytes.length < 1) {
                return null;
            }
            //人脸比对，获取比对结果
            FaceUserInfoDTO userFaceInfo = FaceEngineService.compareFaceFeatureExt(bytes, faceInfoList);

                return userFaceInfo;

        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static byte[] getFaceFeature(InputStream inputStream) {
        try {
            if (inputStream == null) {
                return new byte[0];
            }
            ImageInfoDTO imageInfoDTO = ImageUtil.getRGBData(inputStream);

            //人脸特征获取
            return FaceEngineService.extractFaceFeature(imageInfoDTO);
        } catch (Exception e) {
            return new byte[0];
        }
    }

    public static FaceUserInfoDTO faceSearch(InputStream inputStream, List<FaceUserInfoDTO> faceInfoList) {
        try {
            BufferedImage bufImage = ImageIO.read(inputStream);
            ImageInfoDTO imageInfoDTO = ImageUtil.bufferedImage2ImageInfo(bufImage);
            if (inputStream != null) {
                inputStream.close();
            }
            //人脸特征获取
            byte[] bytes = FaceEngineService.extractFaceFeature(imageInfoDTO);

            if (bytes == null) {
                return null;
            }
            //人脸比对，获取比对结果
            List<FaceUserInfoDTO> userFaceInfoList = FaceEngineService.compareFaceFeature(bytes, faceInfoList);
            if (CollectionUtils.isNotEmpty(userFaceInfoList)) {
                return userFaceInfoList.get(0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }





    /**
     *功能描述 找出人脸
     * @author wbb
     * @date 2019/12/7
     * @param bytes
     * @param faceInfoList
     * @return java.lang.Integer
     */
    public static Integer faceSearchExt( byte[] bytes, List<FaceUserInfoDTO> faceInfoList) {
        Integer returnValue = -1;

        try {

            //人脸比对，获取比对结果
             returnValue = FaceEngineService.compareFaceFeatureReturnInt(bytes, faceInfoList);

            return returnValue;

        } catch (Exception e) {
            e.printStackTrace();
            return -2;
        }

    }
}
