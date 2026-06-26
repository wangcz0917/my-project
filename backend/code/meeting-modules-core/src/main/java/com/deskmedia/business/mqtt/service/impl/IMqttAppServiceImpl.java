package com.deskmedia.business.mqtt.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.mapper.MeetingTopicMapper;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.mqtt.entity.IMqttApp;
import com.deskmedia.business.mqtt.mapper.IMqttAppMapper;
import com.deskmedia.business.mqtt.service.IMqttAppService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.enumer.IMqttAppTypeEnum;
import com.deskmedia.mqtt.APKUtils;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.StringTools;
import com.deskmedia.utils.UUIDUtils;


import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Service
public class IMqttAppServiceImpl extends BaseServiceImpl<IMqttAppMapper, IMqttApp> implements IMqttAppService {

    @Resource
    private IMqttAppMapper imqttAppMapper;
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private FileUtils fileUtils;

    @Override
    public IPage<IMqttApp> findIMqttAppPage(JSONObject params, Integer pageNo, Integer pageSize) {
        IPage<IMqttApp> page = new Page<>(1, -1);
        if (pageNo != null && pageSize != null) {
            page = new Page<>(pageNo, pageSize);
        }
        return imqttAppMapper.findIMqttAppParams(page, params);
    }

    @Override
    public ResultBean saveOrUpdateIMqttApp(IMqttApp imqttApp, MultipartFile file, String uploadRoot, String appFile) {
        //修改
        if (imqttApp != null) {
            //包名与名称不能为空
            if (imqttApp.getPackageName().equals("")) {
                imqttApp.setPackageName(null);
            }
            if (imqttApp.getName().equals("")) {
                imqttApp.setName(null);
            }
            Date date = new Date();
            //是修改还是保存
            if (BaseEntity.validPrimaryKey(imqttApp.getPkid())) {
                //修改
                IMqttApp imqttAppQuery = getById(imqttApp.getPkid());
                if (imqttAppQuery != null) {
                    try {
                        //保存文件和图标信息
                        imqttApp = saveApk(imqttApp, file, uploadRoot, appFile);
                    } catch (Exception e) {

                    }
                    //上传文件，但是未上传成功
                    if (file != null && StringUtils.isEmpty(imqttApp.getPath())) {
                        return new ResultBean().setCode(ResultBean.FAIL).setMsg("文件上传失败或文件已存在！");
                    }
                    //保存后，源文件与新文件路径不同，原文件删除
                    if (StringUtils.isNotEmpty(imqttAppQuery.getPath()) && file != null && !imqttApp.getPath().equals(imqttAppQuery.getPath())) {
                        int index = imqttAppQuery.getPath().lastIndexOf("/");
                        // 删除文件夹与文件夹中的文件
                        fileUtils.deleteFoldersAndFiles(new File(uploadRoot.concat(imqttAppQuery.getPath().substring(0, index))));
                    }
                    imqttApp.setUpdateTime(date);
                    updateById(imqttApp);
                    return new ResultBean().setCode(ResultBean.SUCCESS).setMsg("修改成功！");
                } else {
                    return new ResultBean().setCode(ResultBean.FAIL).setMsg("修改原数据不存在！");
                }
            } else {
                try {
                    //保存文件和图标信息
                    imqttApp = saveApk(imqttApp, file, uploadRoot, appFile);
                } catch (Exception e) {

                }
                //上传文件，但是未上传成功
                if (file != null && StringUtils.isEmpty(imqttApp.getPath())) {
                    return new ResultBean().setCode(ResultBean.FAIL).setMsg("文件上传失败或文件已存在！");
                }
                imqttApp.setUpdateTime(date);
                //包名不能为空
                if (StringUtils.isEmpty(imqttApp.getPackageName())) {
                    return new ResultBean().setCode(ResultBean.FAIL).setMsg("包名不能为空！");
                }
                //名称不能为空
                if (StringUtils.isEmpty(imqttApp.getName())) {
                    return new ResultBean().setCode(ResultBean.FAIL).setMsg("应用名称不能为空！");
                }
                save(imqttApp);
                return new ResultBean().setCode(ResultBean.SUCCESS).setMsg("保存成功！");
            }
        } else {
            return new ResultBean().setCode(ResultBean.FAIL).setMsg("上传数据不存在！");
        }
    }

    //保存apk和图标到对象中
    public IMqttApp saveApk(IMqttApp imqttApp, MultipartFile file, String uploadRoot, String appFile) throws IOException {
        Map<String, String> app = null;
        //上传文件
        if (file != null) {
            InputStream inputStream = null;
            try {
                inputStream = file.getInputStream();
                String originalFilename = file.getOriginalFilename();
                String suffix = originalFilename.substring(originalFilename.lastIndexOf(".") + 1);
                if (suffix.equals(FileUtils.ANDROID_FILE_EXTENSION)) {
                    //文件夹与文件名
                    String fileID = UUIDUtils.getUUID();
                    //保存的文件夹名称
                    String floderPath = uploadRoot + appFile.concat(fileID);
                    //上传文件
                    String apkPathName = attachmentService.upload(inputStream, suffix, fileID, floderPath);
                    //读取apk，保存图标
                    app = APKUtils.findApkDetails(floderPath.concat("/").concat(apkPathName), floderPath.concat("/").concat(fileID).concat(".").concat("png"));
                    app.put("iconPath", appFile.concat(fileID).concat("/").concat(fileID).concat(".").concat("png"));
                    app.put("path", appFile.concat(fileID).concat("/").concat(apkPathName));
                    //查询包名是否存在
                    IMqttApp newIMqttApp = new IMqttApp();
                    newIMqttApp.setPackageName(app.get("packageName"));
                    newIMqttApp = getOne(new LambdaQueryWrapper<IMqttApp>().eq(IMqttApp::getPackageName, app.get("packageName")));
                    //包名已存在
                    if (newIMqttApp != null) {
                        int index = app.get("path").lastIndexOf("/");
                        // 删除文件夹与文件夹中的文件
                        fileUtils.deleteFoldersAndFiles(new File(uploadRoot.concat(app.get("path").substring(0, index))));
                        return imqttApp;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (inputStream != null) {
                    //关闭流
                    inputStream.close();
                }
            }
        }
        if (app != null) {
            imqttApp.setIconPath(app.get("iconPath"));
            //原有名称
            if (StringUtils.isEmpty(imqttApp.getName())) {
                imqttApp.setName(app.get("name"));
            }
            //原有包名
            if (StringUtils.isEmpty(imqttApp.getPackageName())) {
                imqttApp.setPackageName(app.get("packageName"));
            }
            imqttApp.setPath(app.get("path"));
            imqttApp.setVersionCode(app.get("versionCode"));
            imqttApp.setVersionName(app.get("versionName"));
            imqttApp.setFileSize(Long.valueOf(app.get("fileSize")));
        }
        return imqttApp;
    }

    @Override
    public void deleteIMqttApps(String ids, String uploadRoot) {
        if (StringUtils.isNotEmpty(ids)) {
            List<String> list = StringTools.converStringToList(ids);
            for (int i = 0; i < list.size(); i++) {
                IMqttApp obj = getById(list.get(i));
                //原文件需要删除
                if (StringUtils.isNotEmpty(obj.getPath())) {
                    int index = obj.getPath().lastIndexOf("/");
                    // 删除文件夹与文件夹中的文件
                    fileUtils.deleteFoldersAndFiles(new File(uploadRoot.concat(obj.getPath().substring(0, index))));
                }
            }
            removeByIds(list);
        }
    }

    @Override
    public Integer updateTypeByIds(List<String> ids, Integer aType) {
        List<IMqttApp> list = findByIds(ids);
        //修改类型时的限制，必装与选装一定要有安装包
        if (aType.equals(IMqttAppTypeEnum.MUSTTO.getCode()) || aType.equals(IMqttAppTypeEnum.ISCAN.getCode())) {
            if (CollectionUtil.isEmpty(list)) {
                return 0;
            }
            List<String> nList = list.stream().filter(e -> StringUtils.isNotEmpty(e.getPath())).map(IMqttApp::getPkid).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(nList)) {
                return 0;
            }
            if (nList.size() != list.size()) {
                return imqttAppMapper.updateTypeByIds(nList, aType);
            }
        }
        return imqttAppMapper.updateTypeByIds(ids, aType);
    }

    @Override
    public List<IMqttApp> findByIds(List<String> ids) {
        return imqttAppMapper.findByIds(ids);
    }
}
