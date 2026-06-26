package com.deskmedia.api.system;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.enumer.*;
import com.deskmedia.dto.EnumInfoDTO;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.entity.LicenseVerifyParam;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.mdmcontrol.MdmControlItemValueTypeEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.license.LicenseVerify;
import com.deskmedia.util.SystemUtil;
import com.deskmedia.utils.FileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import static com.deskmedia.utils.EnumInfoUtils.getEnumValueMap;

/**
 * @author 叶振东
 * @date 2019/9/3
 */
@Slf4j
@RestController
@RequestMapping("system")
public class SystemApi extends BaseApi {
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private BoardroomService boardroomService;

    @Value("${upload.root}")
    private String uploadRoot;




    @Value("${upload.url}")
    private String uploadUrl;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * 系统版本
     */
    @PermitAll
    @PostMapping("version")
    public ResultBean version() {
        return new ResultBean(ConstKit.version);
    }

    /**
     * 后台枚举类接口
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/9/3
     */
    @PostMapping("enums")
    public ResultBean enums() {

        List<EnumInfoDTO> enumInfoDTOList = new ArrayList<>();

        //会议状态（meetingStatus）
        enumInfoDTOList.add(getEnumValueMap("meetingStatus", MeetingStatus.class));

        //议题状态（topicStatus）
        enumInfoDTOList.add(getEnumValueMap("topicStatus", MeetingTopicStatus.class));

        //投票状态（voteStatus）
        enumInfoDTOList.add(getEnumValueMap("voteStatus", VoteStatus.class));

        //投票类型（voteType）
        enumInfoDTOList.add(getEnumValueMap("voteType", VoteItemTypeEnum.class));

        //终端类型（nodeType）
        enumInfoDTOList.add(getEnumValueMap("nodeType", NodeTypeEnum.class));

        //呼叫状态（shoutStatus）
        enumInfoDTOList.add(getEnumValueMap("shoutStatus", ShoutStatus.class));

        //呼叫类型（shoutType）
        enumInfoDTOList.add(getEnumValueMap("shoutType", ShoutType.class));

        //文件格式类型（fileModel）
        enumInfoDTOList.add(getEnumValueMap("fileModel",FileFormatModel.class));

        //用户性别（userSex）
        enumInfoDTOList.add(getEnumValueMap("userSex",MeetingStatus.class));

        //切图结果（slicingResult）
        enumInfoDTOList.add(getEnumValueMap("slicingResult",MeetingStatus.class));

        //切图状态（cropStatus）
        enumInfoDTOList.add(getEnumValueMap("cropStatus", FileProcessStatusEnum.class));

        //文件操作限制（datumAllowOpt）
        enumInfoDTOList.add(getEnumValueMap("datumAllowOpt",DatumAllowOpt.class));

        //注册类型
        enumInfoDTOList.add(getEnumValueMap("clientType",ClientType.class));

        //会议提醒类型
        enumInfoDTOList.add(getEnumValueMap("remindType", NotificationMethod.class));

        //会议预约状态
        enumInfoDTOList.add(getEnumValueMap("meetingAppointStatus",MeetingAppointStatus.class));

        //会议审核状态状态
        enumInfoDTOList.add(getEnumValueMap("meetingAuditStatus",MeetingAuditStatus.class));

        //通知类型
        enumInfoDTOList.add(getEnumValueMap("noticeType", NoticeType.class));

        //热词类型
        enumInfoDTOList.add(getEnumValueMap("voiceHotWordType", VoiceHotWordType.class));

        //热词状态
        enumInfoDTOList.add(getEnumValueMap("voiceHotWordStatus", VoiceHotWordStatus.class));

        //平板运行系统枚举
        enumInfoDTOList.add(getEnumValueMap("runningSystemVersion", RunningSystemVersion.class));
        //用户类型枚举
        enumInfoDTOList.add(getEnumValueMap("userType", UserType.class));
        //拓展信息分组类型枚举
        enumInfoDTOList.add(getEnumValueMap("extendFieldUseType", ExtendFieldUseType.class));
        //拓展信息属性类型枚举
        enumInfoDTOList.add(getEnumValueMap("extendFieldDataType", ExtendFieldDataType.class));
        //业务参数配置类型
        enumInfoDTOList.add(getEnumValueMap("paramConfigBusinessType", ParamConfigBusinessType.class));
        //文件处理方式
        enumInfoDTOList.add(getEnumValueMap("fileProcessMethodEnum", FileProcessMethodEnum.class));
        //离线页面类型
        enumInfoDTOList.add(getEnumValueMap("offlinePageType", OfflinePageType.class));
        //终端操作系统枚举
        enumInfoDTOList.add(getEnumValueMap("nodeSystemEnum", NodeSystemEnum.class));
        //文件格式操作限制枚举
        enumInfoDTOList.add(getEnumValueMap("fileFormatLimitOpt", FileFormatLimitOpt.class));
        // mdm控制项值类型
        enumInfoDTOList.add(getEnumValueMap("mdmItemValueTypeEnum", MdmControlItemValueTypeEnum.class));
        // 会议室状态
        enumInfoDTOList.add(getEnumValueMap("boardRoomStatus", BoardRoomStatus.class));



        return new ResultBean(enumInfoDTOList);
    }

    /**
     * linux桌牌上报数据
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/11/26
     */
    @PostMapping("reportStatus")
    @PermitAll
    public ResultBean reportStatus(@RequestBody JSONObject params) {
        String state = params.getString("state");
        String number = params.getString("number");
        String ip = params.getString("ip");
        String batteryLevel = params.getString("batteryLevel");
        System.out.println(params);
        return new ResultBean();
    }

    /**
     * 客户端刷新前屏调用方法
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2019/12/19
     */
    @PostMapping("refreshTablePlate")
    public ResultBean refreshTablePlate(String meetingId, boolean isStart) {
        if(meetingId == null) {
            throw new OtherException("会议id不为空");
        }
        // 刷新桌牌
        layoutTemplateService.asynchronousExecutionRefreshTablePlate(meetingId, isStart, uploadUrl);
        return new ResultBean();
    }

    /**
     * 激活信息
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author yezhendong
     * @date 2021/2/3
     */
    @GetMapping("activationInfo")
    @PermitAll
    public ResultBean activeInfo() {
        JSONObject activeJson = new JSONObject();
        List<String> cpuId;
        if (SystemUtil.isWindows()) {
            cpuId = getWindowsCpuIds();
        } else {
            cpuId = getLinuxCpuIds();
        }
        activeJson.put("cpuIds", cpuId.stream().collect(Collectors.joining(",")));
        try {
            LicenseVerifyParam param = new LicenseVerifyParam();
            //公钥别名
            param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
            //公钥密码
            param.setStorePass(ConstKit.LICENSE_STORE_PASS);
            //公钥文件
            param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
            //授权文件
            param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
            //下载临时文件到本地
            if (minioEnabled) {
                String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                fileUtils.downMinioFile(publicKeysPath);
                fileUtils.downMinioFile(licensesPath);
            }
            LicenseVerify licenseVerify = new LicenseVerify();
            Map<String, Object> verifyResult = licenseVerify.verify(param);
            boolean result = MapUtil.getBool(verifyResult, "result");
            //到期时间
            Date expiryTime = MapUtil.get(verifyResult, "expiryTime", Date.class);
            activeJson.put("isActive", result);
            String expiryTimeString = null;
            if (expiryTime != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                expiryTimeString = sdf.format(expiryTime);
            }
            activeJson.put("expiryTime", expiryTimeString);
        } catch (Exception ignored) {
            activeJson.put("isActive", false);
        }finally {
            if (minioEnabled){
                File exfile = new File(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                File newFile = new File(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());
                if (exfile.isFile() && exfile.exists()){
                    exfile.delete();
                }
                if (newFile.isFile() && newFile.exists()){
                    newFile.delete();
                }
            }
        }
        return new ResultBean(activeJson);
    }

    private List<String> getWindowsCpuIds() {
        String res = SystemUtil.execStr("wmic", "cpu", "get", "ProcessorId");
        String[] strs = res.split("(\r|\n|\r\n)");
        return Arrays.stream(strs)
                .filter(str -> !str.contains("ProcessorId") && str.length() > 0)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
    }

    private List<String> getLinuxCpuIds() {
        String res = SystemUtil.execStr("/bin/sh", "-c", "dmidecode -t processor | grep 'ID'");
        String[] strs = res.split("(\r|\n|\r\n)");
        return Arrays.stream(strs)
                .map(str -> res.substring(res.indexOf(":") + 1).replace(" ", "").trim())
                .distinct()
                .collect(Collectors.toList());
    }
    /**
     * 上传平板会议室背景图
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @author yuanlx
     * @date 2022-10-27
     */
    @PostMapping("uploadPadBackground")
    public ResultBean uploadPadBackground(@RequestParam(required = false) MultipartFile file,@RequestParam(required = false) String roomId,@RequestParam(required = false) String roomNo) {
        String url;
        //文件不能为空
        if (file == null) {
            throw new OtherException("文件不能为空");
        }
        if (roomId == null && roomNo == null) {
            throw new OtherException("会议室不能为空");
        }
        Boardroom boardroom;
        if(roomId != null){
            boardroom = boardroomService.getById(roomId);
        }else {
            boardroom = boardroomService.findBoardroomByRoomNo(roomNo);
        }
        if(boardroom == null){
            throw new OtherException("会议室不存在");
        }
        //重新获取会议室id
        roomId = boardroom.getPkid();
        try (InputStream inputStream = file.getInputStream()){
            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);
            //验证格式 只能是图片类型
            if (!Arrays.asList(FileUtils.IMAGE_EXTENSION).contains(ext)) {
                throw new OtherException("只能上传图片类型的文件");
            }
            //保存的路径
            url = attachmentService.upload(inputStream, ext, uploadRoot + FilePathEnum.pad_background_image_path.getValue() + roomId);
        } catch (OtherException otherException) {
            throw otherException;
        } catch (Exception e) {
            throw new OtherException("上传背景图失败", e);
        }
        // 创建返回数据对象
        JSONObject result = new JSONObject();
        // 设置返回background数据值
        result.put("background", FilePathEnum.pad_background_image_path.getValue() + roomId + "/" + url);
        // 设置后台访问ip地址
        result.put("uploadUrl", uploadUrl);
        // 返回数据
        return new ResultBean(result);
    }

    /**
     * 获取系统文件路径
     *
     * @return com.deskmedia.base.ResultBean
     * @author zhouxiong
     * @date 2022年10月19日14:36:31
     */
    @PostMapping("findUploadUrl")
    public ResultBean findUploadUrl() {
        return new ResultBean(uploadUrl);
    }



    /**
     * 上传激活码文件
     *
     * @param file
     * @return com.deskmedia.base.ResultBean
     * @author yhb
     * @date 2019/4/8
     */
    @PostMapping("uploadLicense")
    public ResultBean uploadLicense(@RequestParam(required = false) MultipartFile file) {

        //文件不能为空
        if (file == null) {
            throw new OtherException("文件不能为空");
        }
        try (InputStream inputStream = file.getInputStream()) {

            String ext = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".") + 1);

            //验证格式 只能是激活码类型的文件
            if (!Arrays.asList(FileUtils.LICENSE_EXTENSION).contains(ext)) {
                throw new OtherException("只能上传激活码类型的文件");
            }

            // 如果后缀是lic
            if (FileUtils.LICENSE_EXTENSION[0].equals(ext)) {
                // 上传lic文件
                attachmentService.upload(inputStream, "lic", "license", uploadRoot + FilePathEnum.license_store_path.getValue());
            } else if (FileUtils.LICENSE_EXTENSION[1].equals(ext)) {
                // 上传keystore文件
                attachmentService.upload(inputStream, "keystore", "publicCerts", uploadRoot + FilePathEnum.license_store_path.getValue());
            }

            try {

                log.info("++++++++ 开始安装证书 ++++++++");

                LicenseVerifyParam param = new LicenseVerifyParam();

                //公钥别名
                param.setPublicAlias(ConstKit.LICENSE_PUBLIC_ALIAS);
                //公钥密码
                param.setStorePass(ConstKit.LICENSE_STORE_PASS);
                //公钥文件
                param.setPublicKeysStorePath(uploadRoot + FilePathEnum.license_public_keys_file_path.getValue());
                //授权文件
                param.setLicensePath(uploadRoot + FilePathEnum.license_private_keys_file_path.getValue());

                //下载临时文件到本地
                if (minioEnabled) {
                    String publicKeysPath = uploadRoot + FilePathEnum.license_public_keys_file_path.getValue();
                    String licensesPath = uploadRoot + FilePathEnum.license_private_keys_file_path.getValue();
                    fileUtils.downMinioFile(publicKeysPath);
                    fileUtils.downMinioFile(licensesPath);
                }
                LicenseVerify licenseVerify = new LicenseVerify();
                //安装证书
                licenseVerify.install(param);

                log.info("++++++++ 证书安装结束 ++++++++");

            } catch (Exception e) {

                log.error("重新安装证书失败", e);
            }

        } catch (OtherException otherException) {

            throw otherException;

        } catch (Exception e) {
            throw new OtherException("上传激活码类型的文件失败", e);
        }

        return new ResultBean();
    }

    /**
     * 日志转存
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2025-06-12 11:39
     */
    @PostMapping("logTransferDump")
    public ResultBean logTransferDump() {
        String logBackupPath = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.LOG_BACKUP_PATH);
        String logDumpPath = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.LOG_DUMP_PATH);
        if(StrUtil.isBlank(logBackupPath) || StrUtil.isBlank(logDumpPath)){
            return error("参数错误，请检查日志参数配置");
        }
        File logBackupFile = new File(logBackupPath);
        if(!logBackupFile.exists()){
            return error("日志备份路径不存中，请检查日志参数配置");
        }
        File logDumpFile = new File(logDumpPath);
        if(!logDumpFile.exists()){
            logDumpFile.mkdirs();
        }

        List<File> logBackupFileList = FileUtil.loopFiles(new File(logBackupPath), (e) -> e.getName().endsWith(".gz"));
        for (File logBackup : logBackupFileList) {
            try {
                FileUtil.move(logBackup, logDumpFile, true);
            } catch (Exception e) {
                throw new RuntimeException("日志转存失败");
            }
        }

        return new ResultBean();
    }

}
