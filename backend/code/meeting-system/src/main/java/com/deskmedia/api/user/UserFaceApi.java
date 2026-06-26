package com.deskmedia.api.user;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ZipUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.entity.UserFaceDiscern;
import com.deskmedia.business.user.service.UserFaceDiscernService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.FacePhotoCheckDTO;
import com.deskmedia.enumer.FilePathEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 用户相关结接口
 *
 * @Author:chenjiacheng
 * @Date:2018/8/24 13:14
 */
@Slf4j
@RestController
@RequestMapping("user/face")
public class UserFaceApi extends BaseApi {

    @Autowired
    private UserService userService;
    @Autowired
    private UserFaceDiscernService userFaceDiscernService;


    @Value("${upload.root}")
    private String rootPath;
    @Value("${upload.url}")
    private String uploadUrl;
    @Value("${luxand.licence.key}")
    private String luxandLicenceKey;


    /**
     * 导入面部识别压缩包 验证
     * 解压压缩包, 遍历文件得到文件名,根据文件名字匹配人,相同的文件名字,验证不通过,读取文件下的照片
     */
    @PostMapping("/examineUserFaceZip")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public ResultBean examineUserFaceZip(@RequestParam("file") MultipartFile file) {

        if (file == null) {
            return error("文件为空");
        }

        try {
            List<FacePhotoCheckDTO> facePhotoChecks = userFaceDiscernService.checkUserFaceZip(file, rootPath, FilePathEnum.face_filePath.getValue(), luxandLicenceKey);
            return new ResultBean(facePhotoChecks);
        } catch (Exception e) {
            log.error("验证导入的面部识别压缩包失败", e);
            return error("验证导入的面部识别压缩包失败");
        }

    }

    /**
     * 导入验证通过的面部照（同时分析面部特征）
     */
    @PostMapping("/importUserFace")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public ResultBean importUserFace(@RequestBody JSONObject params) {

        JSONArray importData = params.getJSONArray("importData");

        if (CollUtil.isEmpty(importData)) {
            return error("面部识别数据为空");
        }

        List<FacePhotoCheckDTO> facePhotoChecks = importData.toJavaList(FacePhotoCheckDTO.class);

        try {
            ArrayList<UserFaceDiscern> userFaceDiscerns = userFaceDiscernService.importUserFaceData(facePhotoChecks, luxandLicenceKey, rootPath, FilePathEnum.face_filePath.getValue());
            //添加到缓存中
            //userFaceDiscernService.saveUserFaceToCache(stringRedisTemplate, userFaceDiscerns);
            return success("导入成功");
        } catch (Exception e) {
            log.error("导入失败", e);
            return error("导入失败");
        }
    }

    /**
     * 导入验证通过的面部照（同时分析面部特征）
     */
    @PostMapping("/findUserFaces")
    public ResultBean findUserFaces(@RequestBody JSONObject params) {

        String userId = params.getString("userId");

        if (userId == null) {
            return error("用户id不能为空");
        }


        try {

//            UserFaceDiscern userFaceDiscern = new UserFaceDiscern();
//            userFaceDiscern.setUserId(userId);
            List<UserFaceDiscern> userFaceDiscerns = userFaceDiscernService.list(new LambdaQueryWrapperX<UserFaceDiscern>()
                    .eq(UserFaceDiscern::getUserId, userId));
            userFaceDiscerns.stream().forEach(item -> item.setImgPath(uploadUrl.concat(item.getImgPath())));
            return new ResultBean(userFaceDiscerns);

        } catch (Exception e) {
            log.error("导入失败", e);
            return error("导入失败");
        }
    }


    /**
     * 上传面部识别照
     */
    @PostMapping("/uploadUserFace")
    public ResultBean uploadUserFace(@RequestParam("file") MultipartFile file, String userId) {

        if (file == null) {
            return error("文件为空");
        }

        if (userId == null) {
            return error("用户id不能为空");
        }

        User user = userService.getById(userId);
        if (user == null) {
            return error("未获取到用户信息");
        }


        try {
            UserFaceDiscern userFaceDiscern = userFaceDiscernService.uploadUserFace(file, user, luxandLicenceKey, rootPath, FilePathEnum.face_filePath.getValue());
            //添加到缓存中
            //userFaceDiscernService.saveUserFaceToCache(stringRedisTemplate, Collections.singletonList(userFaceDiscern));
            return success("上传成功");
        } catch (Exception e) {
            log.error("上传面部识别照失败", e);
            return error("上传面部识别照失败");
        }

    }


    /**
     * 删除面部识别照
     */
    @PostMapping("/delUserFace")
    public ResultBean delUserFace(@RequestBody JSONObject params) {

        JSONArray userFaceIds = params.getJSONArray("userFaceIds");

        if (CollUtil.isEmpty(userFaceIds)) {
            return error("面部识别照id不能为空");
        }


        try {
            List<String> userFaceIdList = userFaceIds.toJavaList(String.class);

            List<UserFaceDiscern> userFaceDiscerns = userFaceDiscernService.findUserFaceDiscernByIds(userFaceIdList);
            userFaceDiscernService.deleteByUserFaceDiscerns(userFaceDiscerns, rootPath);

            //删除缓存中的识别照
            List<String> deleteIds = userFaceDiscerns.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
            //userFaceDiscernService.deleteUserFaceToCache(stringRedisTemplate, deleteIds);

            return success("删除成功");
        } catch (Exception e) {
            log.error("删除成功失败", e);
            return error("删除成功失败");
        }

    }


    /**
     * 下载面部识别照导入模板
     */
    @RequestMapping("downloadFaceZipTemplate")
    @PreAuthorize("@ss.hasPermission('user:user:list')")
    public void downloadFaceZipTemplate(HttpServletRequest request, HttpServletResponse response) throws IOException {

        final File faceZipDir = FileUtil.file(rootPath.concat(FilePathEnum.face_filePath.getValue()).concat("/FaceTempDir"));
        final File faceZipFile = FileUtil.file(rootPath.concat(FilePathEnum.face_filePath.getValue()).concat("/FaceTempZip.zip"));

        //如果模板压缩包不存在，则创建一个新的
        if (!faceZipFile.exists()) {

            if (faceZipDir.exists()) {
                faceZipDir.delete();
            }

            faceZipDir.mkdirs();
            File demoPeopleFaceDir1 = new File(faceZipDir.getPath().concat(File.separator).concat("张三"));
            demoPeopleFaceDir1.mkdirs();
            File demoPeopleFaceDirImg1 = new File(demoPeopleFaceDir1.getPath().concat(File.separator).concat("照片.png"));
            demoPeopleFaceDirImg1.createNewFile();

            File demoPeopleFaceDir2 = new File(faceZipDir.getPath().concat(File.separator).concat("李四"));
            demoPeopleFaceDir2.mkdirs();
            File demoPeopleFaceDirImg2 = new File(demoPeopleFaceDir2.getPath().concat(File.separator).concat("照片.png"));
            demoPeopleFaceDirImg2.createNewFile();

            ZipUtil.zip(faceZipDir.getPath(), faceZipFile.getPath());
        }

        response.setContentType("application/octet-stream;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=面部识别照导入模板.zip");
        response.setHeader("Pragma", "no-cache");
        response.setHeader("Cache-Control", "no-cache");
        response.setDateHeader("Expires", 0);

        try (FileInputStream inputStream = new FileInputStream(faceZipFile);
             OutputStream out = response.getOutputStream()) {
            byte[] bytes = new byte[1024];
            int readLen = -1;

            while ((readLen = inputStream.read(bytes)) != -1) {
                out.write(bytes, 0, readLen);
                out.flush();
            }
        }
    }

}
