package com.deskmedia.business.user.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import com.deskmedia.dto.FacePhotoCheckDTO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public interface UserFaceDiscernService extends BaseService<UserFaceDiscern> {

    /**
     * 验证导入的人脸压缩包
     * @param file
     * @return
     */
    List<FacePhotoCheckDTO> checkUserFaceZip(MultipartFile file, String uploadRoot, String userFaceDirPath, String luxandKey) throws IOException;


    /**
     * 导入验证通过的人脸照（同时分析人脸特征）
     *
     * @author chenjiacheng
     * @date 2023/7/27
     */
    ArrayList<UserFaceDiscern> importUserFaceData(List<FacePhotoCheckDTO> facePhotoChecks, String luxandKey, String uploadRoot, String userFaceDirPath) throws IOException;

    /**
     * 上传面部识别照
     * @param file
     * @return
     */
    UserFaceDiscern uploadUserFace(MultipartFile file, User user,String luxandKey, String uploadRoot, String userFaceDirPath) throws IOException;

    /**
     * 删除识别照
     *
     * @author chenjiacheng
     * @date 2023/7/28
     */
    void deleteByUserFaceDiscerns(List<UserFaceDiscern> userFaceDiscerns, String uploadRoot);

    /**
     * 删除指定用户的识别照
     * @param userIds
     * @param uploadRoot
     * @return void
     * @author chenjc
     * @date 2023/8/23 11:26
     */
    void deleteByUserIds(List<String> userIds, String uploadRoot);

    /**
     * 获取用户的人脸识别照
     * @param userIds
     * @return java.util.List<com.deskmedia.core.entity.UserFaceDiscern>
     * @author chenjc
     * @date 2023/8/7 10:06
     */
    List<UserFaceDiscern> findUserFaceDiscernByUserIds(List<String> userIds);

    /**
     * 获取识别照列表
     * @param ids
     * @return java.util.List<com.deskmedia.core.entity.UserFaceDiscern>
     * @author chenjc
     * @date 2023/8/23 11:39
     */
    List<UserFaceDiscern> findUserFaceDiscernByIds(List<String> ids);


    /**
     * 初始化用户识别照到缓存中
     * @author chenjc
     * @date 2023/8/24 15:55
     */
    void initFaceToCache(StringRedisTemplate stringRedisTemplate);

    /**
     * 保存用户识别照到缓存中
     * @param stringRedisTemplate
     * @param userFaceDiscerns
     * @return void
     * @author chenjc
     * @date 2023/8/24 15:55
     */
    void saveUserFaceToCache(StringRedisTemplate stringRedisTemplate, List<UserFaceDiscern> userFaceDiscerns);

    /**
     * 删除缓存中的识别照
     * @param stringRedisTemplate
     * @param userFaceDiscernIds
     * @return void
     * @author chenjc
     * @date 2023/8/24 16:10
     */
    void deleteUserFaceToCache(StringRedisTemplate stringRedisTemplate, List<String> userFaceDiscernIds);

    /**
     * 将用户人脸识别照更新为检验失败
     * @param userId
     * @return void
     * @author chenjc
     * @date 22/7/2024 15:27
     */
    void updateUserFaceFail(String userId);
}
