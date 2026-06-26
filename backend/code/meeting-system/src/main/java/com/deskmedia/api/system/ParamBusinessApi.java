package com.deskmedia.api.system;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseEnum;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.MeetingStatus;
import com.deskmedia.enumer.MeetingTypeEnum;
import com.deskmedia.enumer.ParamConfigBusinessType;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;


/**
 * 业务参数配置接口
 */
@RestController
@RequestMapping("paramBusiness")
public class ParamBusinessApi extends BaseApi {

    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private MeetingService meetingService;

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
    @PostMapping("getConfig")
    public ResultBean getConfig(@RequestBody JSONObject params) {

        String businessId = params.getString("businessId");
        String configNo = params.getString("configNo");

        if(BaseEntity.invalidPrimaryKey(businessId)){
            return error("请输入业务id");
        }

        if(StrUtil.isBlank(configNo)){
            return error("请输入要查询的配置项编号");
        }


        //获取业务id获取指定的配置
        List<ParamConfigBusiness> paramConfigBusinessList = paramConfigBusinessService.findList(businessId, Collections.singletonList(configNo));

        JSONObject configJson = new JSONObject();
        if(CollUtil.isNotEmpty(paramConfigBusinessList) && paramConfigBusinessList.get(0) != null){
            ParamConfigBusiness paramConfigBusiness = paramConfigBusinessList.get(0);
            configJson = ParamConfigBusiness.entityBackendJson(paramConfigBusiness);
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
    @PostMapping("getConfigList")
    public ResultBean getConfigList(@RequestBody JSONObject params) {

        String businessId = params.getString("businessId");

        List<String> configNos = Optional.ofNullable(params.getJSONArray("configNos")).map(jsonArray -> jsonArray.toJavaList(String.class)).orElseGet(ArrayList::new);

        if(BaseEntity.invalidPrimaryKey(businessId)){
            return error("请输入业务id");
        }

        if(CollUtil.isEmpty(configNos)){
            return error("请输入要查询的配置项编号");
        }


        //获取业务id获取指定的配置
        List<ParamConfigBusiness> paramConfigBusinessList = Optional.ofNullable(paramConfigBusinessService.findList(businessId, configNos)).orElseGet(ArrayList::new);
        List<JSONObject> paramConfigBusinessJsonList = paramConfigBusinessList.parallelStream().map(ParamConfigBusiness::entityBackendJson).collect(Collectors.toList());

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
        String configId = params.getString("configId");
        String businessId = params.getString("businessId");
        Integer businessType = params.getInteger("businessType");
        String configNo = params.getString("configNo");
        String configValue = params.getString("configValue");
        String configName = params.getString("configName");
        String configDescription = params.getString("configDescription");

        if(BaseEntity.invalidPrimaryKey(businessId)){
            return error("请输入业务id");
        }

        if(businessType == null){
            return error("请输入业务类型");
        }

        ParamConfigBusinessType typeEnum = Optional.ofNullable(BaseEnum.getEnumByValue(ParamConfigBusinessType.class, businessType)).map( baseEnum -> baseEnum).orElse(null);
        if(typeEnum == null){
            return error("请输入正确的业务类型");
        }

        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }

        Enum configItem = ParamConfigBusiness.getConfigItemByNo(ParamConfigBusiness.getConfigItemClassByType(typeEnum), configNo);
        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        //修改会议配置时，会议不能处于进行中
        if(ParamConfigBusinessType.meeting.equals(typeEnum)){
            Meeting meeting = meetingService.getById(businessId);
            if(MeetingTypeEnum.ORDINARY.getValue().equals(meeting.getType())){
                if(MeetingStatus.progress.getValue().equals(meeting.getStatus()) || MeetingStatus.prepare.getValue().equals(meeting.getStatus())){
                    return error("修改失败，请先结束会议");
                }
            }

        }


        // 查询数据为空并添加，不为空则修改会议室参数配置
        ParamConfigBusiness configBusiness = Optional.ofNullable(paramConfigBusinessService.findOne(businessId, configNo)).orElseGet(ParamConfigBusiness::new);
        configBusiness.setBusinessId(businessId);
        configBusiness.setBusinessType(businessType);
        configBusiness.setConfigNo(configNo);
        configBusiness.setConfigValue(configValue);
        configBusiness.setConfigName(configName);
        configBusiness.setConfigDescription(configDescription);
        paramConfigBusinessService.saveParamConfigBusiness(configBusiness);

        //转为JSON
        JSONObject configJson = ParamConfigBusiness.entityBackendJson(configBusiness);

        //返回数据
        return new ResultBean(configJson);
    }


    /**
     * 保存文件参数配置
     * @param file
     * @param businessType
     * @param configNo
     * @param businessId
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/5/9 13:47
     */
    @PostMapping("uploadConfigFile")
    public ResultBean uploadConfigFile(@RequestParam(required = false) MultipartFile file, Integer businessType, String configNo, String businessId) {


        if(businessType == null){
            return error("请输入参数业务类型");
        }


        if(BaseEntity.invalidPrimaryKey(businessId)){
            return error("请输入参数业务id");
        }


        ParamConfigBusinessType typeEnum = Optional.ofNullable(BaseEnum.getEnumByValue(ParamConfigBusinessType.class, businessType)).map( baseEnum -> baseEnum).orElse(null);
        if(typeEnum == null){
            return error("请输入正确的参数业务类型");
        }

        if(StrUtil.isBlank(configNo)){
            return error("请输入配置编号");
        }

        Enum configEnum = ParamConfigBusiness.getConfigItemByNo(ParamConfigBusiness.getConfigItemClassByType(typeEnum), configNo);
        if(configEnum == null){
            return error("请输入正确的配置编号");
        }

        BaseEnum configItem = null;
        if(configEnum instanceof BaseEnum){
            configItem = (BaseEnum) configEnum;
        }

        if(configItem == null){
            return error("请输入正确的配置编号");
        }

        //不同的参数，文件存储的位置不同
        String fileStoragePath = null;
        //保存的文件名
        String fileStorageName = null;

        if(file != null){

            try (InputStream inputStream = file.getInputStream()){

                String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);


                //租户logo
                if(TenantParamConfig.TENANT_LOGO_CONFIG.name().equals(configEnum.name())){
                    fileStoragePath = FilePathEnum.tenant_logo_path.getValue();
                }
                //租户平板壁纸和屏保图片
                else if(TenantParamConfig.DEVICE_PAD_WALLPAPER_IMAGE.name().equals(configEnum.name()) || TenantParamConfig.DEVICE_PAD_SCREENSAVERS_IMAGE.name().equals(configEnum.name())){
                    fileStoragePath = FilePathEnum.pad_background_image_path.getValue() + businessId;
                }
                //租户设备启动背景图
                else if (TenantParamConfig.APP_LAUNCH_BACKGROUND_IMG.name().equals(configEnum.name())) {
                    fileStoragePath = FilePathEnum.app_launch_background_path.getValue() + "/" + businessId;
                }
                else if(TenantParamConfig.WHITE_BOARD_BACKGROUND.name().equals(configEnum.name())){
                    fileStoragePath = FilePathEnum.white_board_background.getValue() + "/" + businessId;
                }

                if(StrUtil.isBlank(fileStoragePath)){
                    return error("保存失败，未知的文件存储路径");
                }

                fileStorageName = attachmentService.upload(inputStream, ext, uploadRoot + fileStoragePath);

            } catch (OtherException otherException) {
                throw otherException;
            } catch (Exception e) {
                throw new OtherException("上传文件失败", e);
            }
        }


        //保存到租户参数配置
        ParamConfigBusiness configBusiness = Optional.ofNullable(paramConfigBusinessService.findOne(businessId, configEnum.name())).orElseGet(ParamConfigBusiness::new);
        //删除原文件
        if(StrUtil.isNotBlank(configBusiness.getConfigValue())){
            File oldFile = new File(uploadRoot + configBusiness.getConfigValue());
            if(oldFile.exists()){
                oldFile.delete();
            }
        }

        configBusiness.setBusinessId(businessId);
        configBusiness.setBusinessType(businessType);
        configBusiness.setConfigNo(configEnum.name());
        configBusiness.setConfigValue(file == null ? null : fileStoragePath + "/" + fileStorageName);
        configBusiness.setConfigName(String.valueOf(configItem.getName()));
        paramConfigBusinessService.saveParamConfigBusiness(configBusiness);

        // 创建返回数据对象
        JSONObject result = new JSONObject();
        // 设置返回文件访问地址
        result.put("fileUrl", file == null ? null : uploadUrl + fileStoragePath + "/" + fileStorageName);
        // 返回数据
        return new ResultBean(result);
    }

}