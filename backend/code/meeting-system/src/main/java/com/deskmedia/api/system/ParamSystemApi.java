package com.deskmedia.api.system;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.DepartmentStatus;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.ParamConfigSystemAuthorizedStatus;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 业务参数配置接口
 */
@RestController
@RequestMapping("paramSystem")
public class ParamSystemApi extends BaseApi {

    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private AttachmentService attachmentService;

    @Value("${upload.url}")
    private String uploadUrl;
    @Value("${upload.root}")
    private String uploadRoot;



    /**
     * 获取指定业务参数配置
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/1/17 19:14
     */
    @PermitAll
    @PostMapping("getConfig")
    public ResultBean getConfig(@RequestBody JSONObject params) {

        String configNo = params.getString("configNo");

        if(StrUtil.isBlank(configNo)){
            return error("请输入要查询的配置项编号");
        }

        //获取业务id获取指定的配置
        List<ParamConfigSystem> paramConfigBusinessList = paramConfigSystemService.findList(Collections.singleton(configNo));
        JSONObject configJson = new JSONObject();
        if(CollUtil.isNotEmpty(paramConfigBusinessList) && paramConfigBusinessList.get(0) != null){
            ParamConfigSystem paramConfigBusiness = paramConfigBusinessList.get(0);
            configJson = ParamConfigSystem.entityBackendJson(paramConfigBusiness, uploadUrl);
        }

        //返回数据
        return new ResultBean(configJson);
    }


    /**
     * 获取业务参数配置列表
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/1/17 19:14
     */
    @PermitAll
    @PostMapping("getConfigList")
    public ResultBean getConfigList(@RequestBody JSONObject params) {

        Set<String> configNos =params.getJSONArray("configNos").toJavaList(String.class).stream()
                .map(Object::toString)
                .collect(Collectors.toSet());

        if(CollUtil.isEmpty(configNos)){
            return error("请输入要查询的配置项编号");
        }


        //获取业务id获取指定的配置
        List<ParamConfigSystem> paramConfigBusinessList = Optional.ofNullable(paramConfigSystemService.findList(configNos)).orElseGet(ArrayList::new);
        List<JSONObject> paramConfigBusinessJsonList = paramConfigBusinessList.parallelStream().map(e -> ParamConfigSystem.entityBackendJson(e, uploadUrl)).collect(Collectors.toList());

        //返回数据
        return new ResultBean(paramConfigBusinessJsonList);
    }


    /**
     * 修改业务参数配置
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/1/17 19:14
     */
    @PostMapping("/updateConfig")
    public ResultBean updateConfig(@RequestBody JSONObject params) {
        String configNo = params.getString("configNo");
        String configValue = params.getString("configValue");
        String configName = params.getString("configName");

        User contextUser = SystemContextHelper.getContextUser();

        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }

        SystemParamConfig configItem = ParamConfigSystem.getConfigItemByNo(SystemParamConfig.class, configNo);
        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        if(configNo.equals(SystemParamConfig.API_PARAM_EXPLAIN.name())){
            try{
                JSONObject.parseObject(configValue);
            }catch (Exception e){
                return error("请输入正确的配置值");
            }
        }

        // 查询数据为空并添加，不为空则修改会议室参数配置
        ParamConfigSystem configBusiness = Optional.ofNullable(paramConfigSystemService.findOne(configNo)).orElseGet(ParamConfigSystem::new);
        configBusiness.setConfigNo(configNo);
        configBusiness.setConfigName(configName);
        //系统开启审核且该参数需要审核的情况下，先将配置内容存储的授权值中，等待授权
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();
        if(!User.DEFAULT_SUPER_ADMIN_ID.equals(contextUser.getPkid()) && (SystemParamConfig.SYSTEM_LEVEL_SWITCH.equals(configItem) || (systemLevelSwitch && configItem.getNeedAuthorize()))){
            configBusiness.setAuthorizedStatus(ParamConfigSystemAuthorizedStatus.authorizing.getValue());
            configBusiness.setAuthorizedValue(configValue);
        }
        //直接修改配置内容
        else{
            configBusiness.setAuthorizedStatus(ParamConfigSystemAuthorizedStatus.normal.getValue());
            configBusiness.setConfigValue(configValue);
        }

        paramConfigSystemService.saveParamConfigSystem(configBusiness);

        //转为JSON
        JSONObject configJson = ParamConfigSystem.entityBackendJson(configBusiness, uploadUrl);
        //返回数据
        return new ResultBean(configJson);
    }

    /**
     * 参数授权
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-05-16 11:37
     */
    @PostMapping("authorize")
    public ResultBean authorize(@RequestBody JSONObject params) {
        String configNo = params.getString("configNo");

        String authorizedValue = params.getString("authorizedValue");
        Integer authorizedStatus = params.getInteger("authorizedStatus");
        String authorizedRemark = params.getString("authorizedRemark");


        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }

        if(authorizedValue == null){
            return error("请输入配置内容");
        }


        SystemParamConfig configItem = ParamConfigSystem.getConfigItemByNo(SystemParamConfig.class, configNo);
        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        // 查询数据为空并添加，不为空则修改会议室参数配置
        ParamConfigSystem configBusiness = Optional.ofNullable(paramConfigSystemService.findOne(configNo)).orElseGet(ParamConfigSystem::new);
        configBusiness.setConfigNo(configNo);
        configBusiness.setAuthorizedStatus(authorizedStatus);
        configBusiness.setAuthorizedRemark(authorizedRemark);
        //审核通过将审核配置值另存实际值中
        if(ParamConfigSystemAuthorizedStatus.normal.getValue().equals(authorizedStatus)){
            configBusiness.setConfigValue(authorizedValue);
        }

        paramConfigSystemService.authorize(configBusiness);
        return new ResultBean();
    }


    /**
     * 保存文件参数配置
     * @param file
     * @param configNo
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/9 13:47
     */
    @PostMapping("uploadConfigFile")
    public ResultBean uploadConfigFile(@RequestParam(required = false) MultipartFile file, String configNo) {

        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }


        SystemParamConfig configItem = ParamConfigSystem.getConfigItemByNo(SystemParamConfig.class, configNo);
        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        //不同的参数，文件存储的位置不同
        String fileStoragePath = null;
        //旧的配置文件地址
        String oldFilePath = null;
        //保存到租户参数配置
        ParamConfigSystem configBusiness = Optional.ofNullable(paramConfigSystemService.findOne(configItem.name())).orElseGet(ParamConfigSystem::new);
        configBusiness.setConfigNo(configItem.name());
        configBusiness.setConfigName(String.valueOf(configItem.getName()));
        oldFilePath = configBusiness.getConfigValue();

        if(file != null){

            try (InputStream inputStream = file.getInputStream()){

                String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
                //不同配置对应的存储路径
                switch (configItem){
                    default:{
                        break;
                    }
                }

                if(StrUtil.isBlank(fileStoragePath)){
                    return error("保存失败，未知的文件存储路径");
                }
                //保存的文件名
                String fileStorageName = attachmentService.upload(inputStream, ext, uploadRoot + fileStoragePath);

                //更新配置版本号
                SystemParamConfig.FileVersionConfig fileVersionConfig = Optional.ofNullable(configBusiness.getConfigValue()).map(e -> JSONObject.parseObject(e, SystemParamConfig.FileVersionConfig.class)).orElse(SystemParamConfig.FileVersionConfig.defaultConfig);
                configBusiness.setConfigValue(fileStoragePath + "/" + fileStorageName);

            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("上传文件失败", e);
            }
        }

        //更新数据库配置信息
        paramConfigSystemService.saveParamConfigSystem(configBusiness);

        //删除旧文件
        if(StrUtil.isNotBlank(oldFilePath)){
            File oldFile = new File(uploadRoot + oldFilePath);
            if(oldFile.exists()){
                oldFile.delete();
            }
        }

        // 返回数据
        return success("上传成功");
    }



    /**
     * 保存文件参数配置
     * @param file
     * @param configNo
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/9 13:47
     */
    @PostMapping("uploadConfigFileVersion")
    public ResultBean uploadConfigFileVersion(@RequestParam(required = false) MultipartFile file, String configNo, String fileVersion) {



        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }


        SystemParamConfig configItem = ParamConfigSystem.getConfigItemByNo(SystemParamConfig.class, configNo);
        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        //不同的参数，文件存储的位置不同
        String fileStoragePath = null;
        //有些文件为了便于识别需要以固定的文件名存储
        boolean fixedFileName = false;
        //含文件版本得配置项，一般的配置文件只需要将文件路径存储到配置值中，但有些需要在配置值中包含文件版本
        boolean haveVersionConfig = false;

        //保存到租户参数配置
        ParamConfigSystem configBusiness = Optional.ofNullable(paramConfigSystemService.findOne(configItem.name())).orElseGet(ParamConfigSystem::new);
        configBusiness.setConfigNo(configItem.name());
        configBusiness.setConfigName(String.valueOf(configItem.getName()));

        if(file != null){

            try (InputStream inputStream = file.getInputStream()){

                String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
                //不同配置对应的存储路径
                switch (configItem){
                    case OFFLINE_NODE_PAGE_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.offline_node_page_path.getValue();
                        break;
                    }
                    case OFFLINE_BIGSCREEN_PAGE_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.offline_bigscreen_page_path.getValue();
                        break;
                    }
                    case WAITSCREEN_PAGE_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.waitscreen_page_path.getValue();
                        break;
                    }
                    case MOBILE_PAGE_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.mobile_page_path.getValue();
                        break;
                    }
                    case OFFLINE_DOORPLATE_PAGE_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.offline_doorplate_page_path.getValue();
                        break;
                    }
                    case ANDROID_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.android_app_path.getValue();
                        break;
                    }
                    case MOBILE_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.mobile_app_path.getValue();
                        break;
                    }
                    case WINDOWS_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.windows_app_path.getValue();
                        break;
                    }
                    case WINDOWS_QT_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.windows_qt_app_path.getValue();
                        break;
                    }
                    case LINUX_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.linux_app_path.getValue();
                        break;
                    }
                    case BIGSCREEN_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.bigscreen_app_path.getValue();
                        break;
                    }
                    case DOORPLATE_APP_VERSION:{
                        fixedFileName = true;
                        haveVersionConfig = true;
                        fileStoragePath = FilePathEnum.doorplate_app_path.getValue();
                        break;
                    }
                    default:{
                        break;
                    }
                }

                //含版本号的文件
                if(haveVersionConfig){
                    //更新配置版本号
                    SystemParamConfig.FileVersionConfig fileVersionConfig = Optional.ofNullable(configBusiness.getConfigValue()).map(e -> JSONObject.parseObject(e, SystemParamConfig.FileVersionConfig.class)).orElse(SystemParamConfig.FileVersionConfig.defaultConfig);
                    fileVersionConfig.setPath(fileStoragePath);
                    //指定版本号
                    if(StrUtil.isNotBlank(fileVersion)){
                        fileVersionConfig.setVersion(fileVersion);
                    }else{
                        int newVersion = Integer.parseInt(Optional.ofNullable(fileVersionConfig.getVersion()).orElse("0")) + 1;
                        fileVersionConfig.setVersion(String.valueOf(newVersion));
                    }
                    configBusiness.setConfigValue(JSONObject.toJSONString(fileVersionConfig));

                }
                //一般的配置文件，直接存文件地址
                else{
                    switch (configItem){
                        default:{
                            break;
                        }
                    }
                }

                if(StrUtil.isBlank(fileStoragePath)){
                    return error("保存失败，未知的文件存储路径");
                }

                if(fixedFileName){
                    attachmentService.upload(inputStream, uploadRoot + fileStoragePath);
                }else{

                    //保存的文件名
                    String fileStorageName = attachmentService.upload(inputStream, ext, uploadRoot + fileStoragePath);
                }
            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("上传文件失败", e);
            }
        }

        //更新数据库配置信息
        paramConfigSystemService.saveParamConfigSystem(configBusiness);

        //文件名不固定的配置文件，需删除原文件
        if(fixedFileName && StrUtil.isNotBlank(configBusiness.getConfigValue())){
            File oldFile = new File(uploadRoot + configBusiness.getConfigValue());
            if(oldFile.exists()){
                oldFile.delete();
            }
        }

        // 返回数据
        return success("上传成功");
    }


}