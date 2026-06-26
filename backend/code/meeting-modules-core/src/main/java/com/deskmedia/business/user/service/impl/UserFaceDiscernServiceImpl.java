package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import com.deskmedia.business.user.mapper.UserFaceDiscernMapper;
import com.deskmedia.business.user.service.UserFaceDiscernService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.FacePhotoCheckDTO;
import com.deskmedia.enumer.UserFaceDiscernStatus;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Slf4j
@Service
public class UserFaceDiscernServiceImpl extends BaseServiceImpl<UserFaceDiscernMapper, UserFaceDiscern> implements UserFaceDiscernService {

    @Autowired
    private UserFaceDiscernMapper faceDiscernMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private LogCenterService logCenterService;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Autowired
    private FileUtils fileUtils;



    @Override
    public List<FacePhotoCheckDTO> checkUserFaceZip(MultipartFile file, String uploadRoot, String userFaceDirPath, String luxandKey) throws IOException {

        String fileSuffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        String uploadFileName = UUID.randomUUID().toString().replaceAll("-", "");

        //上传的压缩包地址
        File userFaceZipFile = new File(uploadRoot.concat("/").concat(userFaceDirPath).concat("/").concat(uploadFileName).concat(".").concat(fileSuffix));
        //面部识别照验证结果
        List<FacePhotoCheckDTO> faceCheckList = new LinkedList<>();

        try {

            //保存压缩包
            file.transferTo(userFaceZipFile);
            //面部压缩包解压目录
            File userFaceZipDir = new File(uploadRoot.concat("/").concat(userFaceDirPath).concat("/").concat(uploadFileName));
            ZipUtil.unzip(userFaceZipFile, userFaceZipDir, CharsetUtil.CHARSET_GBK);

            //开始校验解压后的文件  1数据库姓名是否存在或多个人，2导入列表中姓名不能重复，3图片不能多余5张，4图片格式png，jpg
            File[] userFaceDirs = userFaceZipDir.listFiles();
            if (userFaceDirs == null || userFaceDirs.length == 0) {
                return Collections.emptyList();
            }

            Set<String> faceDirNameSet = new HashSet<>();
            List<String> faceDirNameList = new ArrayList<>();
            for (File f : userFaceDirs) {
                int nameSetSize = faceDirNameSet.size();
                // 如果是目录
                if (f.isDirectory()) {
                    //判断名字是否相同
                    faceDirNameSet.add(f.getName());
                    if (nameSetSize == faceDirNameSet.size()) {
                        //如果现在的数量高于原先的数量，则前面没有相同的
                        faceDirNameList.add(f.getName());
                    }
                }
            }

            for (File userFaceDir : userFaceDirs) {

                //如果是目录则开始判断
                if (userFaceDir.isDirectory()) {
                    FacePhotoCheckDTO FacePhotoCheckDTO = new FacePhotoCheckDTO();
                    //存入姓名
                    FacePhotoCheckDTO.setName(userFaceDir.getName());
                    //存入照片数量
                    FacePhotoCheckDTO.setPhotoNum(userFaceDir.listFiles().length);
                    FacePhotoCheckDTO.setResToFolder(userFaceDirPath.concat(uploadFileName));

                    /** 先验证姓名 */
                    if (faceDirNameList.contains(userFaceDir.getName())) {
                        FacePhotoCheckDTO.setErrorMsg("导入的压缩包中存在相同的姓名");
                        FacePhotoCheckDTO.setSucceed(false);

                    } else if (FacePhotoCheckDTO.getPhotoNum() > UserFaceDiscern.FACE_DISCERN_MAX || FacePhotoCheckDTO.getPhotoNum() == 0) {
                        FacePhotoCheckDTO.setErrorMsg(MessageFormat.format("0张/超过{0}张", UserFaceDiscern.FACE_DISCERN_MAX));
                        FacePhotoCheckDTO.setSucceed(false);

                    } else {
                        //遍历里面的图片
                        File[] arr = userFaceDir.listFiles();
                        for (int i = 0; i < arr.length; i++) {
                            String an = arr[i].getName();
                            an = an.toLowerCase();
                            if (!an.contains(".jpg") && !an.contains(".jpeg") && !an.contains(".png")) {
                                FacePhotoCheckDTO.setErrorMsg("图片格式不符合要求");
                                FacePhotoCheckDTO.setSucceed(false);
                            }

                        }
                    }
                    if (StringUtils.isBlank(FacePhotoCheckDTO.getErrorMsg())) {

//                        User userParam = new User();
//                        userParam.setNickname(userFaceDir.getName());
                        List<User> userList = userService.list(new LambdaQueryWrapperX<User>()
                                .eq(User::getNickname, userFaceDir.getName()));

                        if (userList != null && userList.size() == 1) {
                            FacePhotoCheckDTO.setUserId(userList.get(0).getPkid());
                        } else {
                            FacePhotoCheckDTO.setErrorMsg("人员列表不存在/存在多个人员");
                            FacePhotoCheckDTO.setSucceed(false);
                        }
                    }

                    //如果验证信息为空,证明验证通过,赋值:成功
                    if (StringUtils.isBlank(FacePhotoCheckDTO.getErrorMsg())) {
                        if (FacePhotoCheckDTO.getPhotoNum() > UserFaceDiscern.FACE_DISCERN_MAX) {
                            FacePhotoCheckDTO.setErrorMsg(MessageFormat.format("最多上传{0}张识别照", UserFaceDiscern.FACE_DISCERN_MAX));
                            FacePhotoCheckDTO.setSucceed(false);
                        } else {
                            FacePhotoCheckDTO.setSucceed(true);
                        }
                    }
                    faceCheckList.add(FacePhotoCheckDTO);
                }
            }

        } finally {

            if (userFaceZipFile.exists()) {
                FileUtil.del(userFaceZipFile);
            }
        }

        return faceCheckList;
    }


    @Override
    public ArrayList<UserFaceDiscern> importUserFaceData(List<FacePhotoCheckDTO> facePhotoChecks, String luxandKey, String uploadRoot, String userFaceDirPath) {

        if (CollUtil.isEmpty(facePhotoChecks)) {
            return new ArrayList<>();
        }

        ArrayList<UserFaceDiscern> waitSaveFaceDiscerns = new ArrayList<>();

        for (FacePhotoCheckDTO facePhotoCheck : facePhotoChecks) {

            //只添加验证成功的面部数据
            if (!facePhotoCheck.isSucceed()) {
                continue;
            }

            //用户自己识别照目录的相对路径
            String userOwnFaceDirRelativePath = userFaceDirPath.concat("/").concat(String.valueOf(facePhotoCheck.getUserId()));
            File userOwnFaceDirRelativeFile = new File(uploadRoot.concat(userOwnFaceDirRelativePath));
            //创建当前用户的识别照目录
            if (!userOwnFaceDirRelativeFile.exists()) {
                userOwnFaceDirRelativeFile.mkdirs();
            }


            //解压后的用户人脸识别照文件夹
            File userOwnFaceZipDir = new File(uploadRoot.concat(facePhotoCheck.getResToFolder().concat("/").concat(facePhotoCheck.getName())));
            for (File userOwnFaceZipInFile : userOwnFaceZipDir.listFiles()) {

                //将压缩包中的识别照移动到以用户id命名的文件夹中
                String suffix = userOwnFaceZipInFile.getName().substring(userOwnFaceZipInFile.getName().indexOf(".") + 1);
                String userOwnFaceRelativePath = userOwnFaceDirRelativePath.concat("/").concat(FileUtils.getFileName(suffix));
                File userOwnFaceFile = new File(uploadRoot.concat(userOwnFaceRelativePath));
                FileUtil.copyFile(userOwnFaceZipInFile, userOwnFaceFile);

                if(minioEnabled){
                    try(InputStream is = Files.newInputStream(userOwnFaceFile.toPath())){
                        fileUtils.saveFile(is, userOwnFaceFile.getAbsolutePath());
                    }catch (Exception e){
                        log.error("上传人脸图片到minio失败", e);
                    }
                }

                //识别面部特征
                UserFaceDiscern userFaceDiscern = new UserFaceDiscern();
                userFaceDiscern.setUserId(facePhotoCheck.getUserId());
                userFaceDiscern.setImgPath(userOwnFaceRelativePath);
                userFaceDiscern.setStatus(UserFaceDiscernStatus.verifying_success.getValue());
                waitSaveFaceDiscerns.add(userFaceDiscern);
            }

            //将压缩包中的以用户姓名命名的文件夹删除
            FileUtil.del(userOwnFaceZipDir);
        }

        super.saveBatch(waitSaveFaceDiscerns);

        //记录操作日志
        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String msg = MessageFormat.format("更新用户：{0}的面部识别照", CollUtil.join(userService.lambdaQuery().in(BaseEntity::getPkid, waitSaveFaceDiscerns.stream().map(UserFaceDiscern::getUserId).collect(Collectors.toSet())).list().stream().map(User::getNickname).collect(Collectors.toList()), "、"));
        //如果系统等级开关为开启状态，修改用户角色后需要审核
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        if(systemLevelSwitch){
            userService.update(new LambdaUpdateWrapper<User>().set(User::getUserStatus, UserStatus.authorizing.getValue()).set(User::getAuthorizedContent, msg).in(BaseEntity::getPkid, waitSaveFaceDiscerns.stream().map(UserFaceDiscern::getUserId).collect(Collectors.toSet())));
        }

        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "用户面部识别照更新", msg);
        return waitSaveFaceDiscerns;
    }

    @Override
    public UserFaceDiscern uploadUserFace(MultipartFile file, User user, String luxandKey, String uploadRoot, String userFaceDirPath) throws IOException {


        String fileSuffix = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
        String uploadFileName = UUID.randomUUID().toString().replaceAll("-", "");
        String userFaceImagePath = userFaceDirPath.concat(String.valueOf(user.getPkid())).concat("/").concat(uploadFileName).concat(".").concat(fileSuffix);

        File userFaceImageFile = new File(uploadRoot.concat(userFaceImagePath));
        //用户人脸识别照目录不存在则创建
        if (!userFaceImageFile.getParentFile().exists()) {
            userFaceImageFile.getParentFile().mkdirs();
        }
        file.transferTo(userFaceImageFile);

        if(minioEnabled){
            try(InputStream is = Files.newInputStream(userFaceImageFile.toPath())){
                fileUtils.saveFile(is, userFaceImageFile.getAbsolutePath());
            }catch (Exception e){
                log.error("上传人脸图片到minio失败", e);
            }
        }

        UserFaceDiscern userFaceDiscern = Optional.ofNullable(super.getOne(new LambdaQueryWrapperX<UserFaceDiscern>().eq(UserFaceDiscern::getUserId, user.getPkid()))).orElseGet(UserFaceDiscern::new);
        userFaceDiscern.setUserId(user.getPkid());
        userFaceDiscern.setImgPath(userFaceImagePath);
        userFaceDiscern.setStatus(UserFaceDiscernStatus.verifying_success.getValue());
        this.saveOrUpdate(userFaceDiscern);
        //插入操作日志
        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        String msg = MessageFormat.format("更新用户：{0}的面部识别照", user.getNickname());
        //如果系统等级开关为开启状态，修改用户角色后需要审核
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        if(systemLevelSwitch){
            userService.update(new LambdaUpdateWrapper<User>().set(User::getUserStatus, UserStatus.authorizing.getValue()).set(User::getAuthorizedContent, msg).in(BaseEntity::getPkid, Collections.singletonList(user.getPkid())));
        }


        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.USER_MANAGE.getPermission(), "用户面部识别照更新", msg);
        return userFaceDiscern;

    }


    @Override
    public void deleteByUserFaceDiscerns(List<UserFaceDiscern> userFaceDiscerns, String uploadRoot) {
        if (CollUtil.isEmpty(userFaceDiscerns)) {
            return;
        }

        List<String> deleteIds = userFaceDiscerns.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        //先删除文件
        userFaceDiscerns.parallelStream().forEach(userFaceDiscern -> {
            if (userFaceDiscern != null) {
                File file = new File(uploadRoot.concat(userFaceDiscern.getImgPath()));
                if (file.exists()) {
                    FileUtil.del(file);
                }

            }
        });
        //删除数据
        faceDiscernMapper.deleteByIds(deleteIds);
    }

    @Override
    public List<UserFaceDiscern> findUserFaceDiscernByUserIds(List<String> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return new ArrayList<>();
        }

        return faceDiscernMapper.findUserFaceDiscernByUserIds(userIds);
    }

    @Override
    public List<UserFaceDiscern> findUserFaceDiscernByIds(List<String> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return faceDiscernMapper.findUserFaceDiscernByIds(ids);
    }

    @Override
    public void deleteByUserIds(List<String> userIds, String uploadRoot) {

        List<UserFaceDiscern> userFaceDiscerns = faceDiscernMapper.findUserFaceDiscernByUserIds(userIds);
        this.deleteByUserFaceDiscerns(userFaceDiscerns, uploadRoot);
    }

    @Override
    public void initFaceToCache(StringRedisTemplate stringRedisTemplate) {

        //清空清空所有的识别照缓存
        stringRedisTemplate.delete(UserFaceDiscern.CACHE_MAP_KEY);
        //读取数据库中所有的识别照并重新放入缓存
        List<UserFaceDiscern> userFaceDiscerns = this.list();
        Map<String, UserFaceDiscern> userFaceMap = userFaceDiscerns.parallelStream().collect(Collectors.toMap(UserFaceDiscern::getPkid, item -> item, (oldItem, newItem) -> newItem));
        userFaceMap.forEach((userFaceDiscernId, userFaceDiscern) -> {
            stringRedisTemplate.opsForHash().put(UserFaceDiscern.CACHE_MAP_KEY, String.valueOf(userFaceDiscernId), JSONObject.toJSONString(userFaceDiscern));
        });
    }


    @Override
    public void saveUserFaceToCache(StringRedisTemplate stringRedisTemplate, List<UserFaceDiscern> userFaceDiscerns) {
        Map<String, UserFaceDiscern> userFaceMap = userFaceDiscerns.parallelStream().collect(Collectors.toMap(UserFaceDiscern::getPkid, item -> item, (oldItem, newItem) -> newItem));
        userFaceMap.forEach((userFaceDiscernId, userFaceDiscern) -> {
            stringRedisTemplate.opsForHash().put(UserFaceDiscern.CACHE_MAP_KEY, String.valueOf(userFaceDiscernId), JSONObject.toJSONString(userFaceDiscern));
        });
    }

    @Override
    public void deleteUserFaceToCache(StringRedisTemplate stringRedisTemplate, List<String> userFaceDiscernIds) {
        stringRedisTemplate.opsForHash().delete(UserFaceDiscern.CACHE_MAP_KEY, userFaceDiscernIds.parallelStream().map(Object::toString).toArray());

    }


    @Override
    public void updateUserFaceFail(String userId) {

        if (userId == null) {
            return;
        }

        LambdaQueryWrapperX<UserFaceDiscern> userFaceDiscernLambdaQueryWrapperX = new LambdaQueryWrapperX<>();
        userFaceDiscernLambdaQueryWrapperX.eq(UserFaceDiscern::getUserId, userId);

        UserFaceDiscern udateUserFaceDiscernParam = new UserFaceDiscern();
        udateUserFaceDiscernParam.setStatus(UserFaceDiscernStatus.verifying_failed.getValue());
        super.update(udateUserFaceDiscernParam, userFaceDiscernLambdaQueryWrapperX);

    }

}
