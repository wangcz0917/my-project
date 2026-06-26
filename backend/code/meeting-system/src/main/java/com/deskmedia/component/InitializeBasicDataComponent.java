package com.deskmedia.component;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import com.deskmedia.business.meeting.service.MeetingMinutesTemplateService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.entity.SystemFont;
import com.deskmedia.business.system.service.SerialPortConfigService;
import com.deskmedia.business.system.service.SystemFontService;
import com.deskmedia.business.system.service.TcpConfigService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.message.messagequeue.FontChangeMessage;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.ResourceFileUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 初始化数据库基础数据
 *
 * @author chenjc
 * @date 7/8/2024 13:37
 */
@Slf4j
@Component
public class InitializeBasicDataComponent {

    @Autowired
    private UserService userService;
    @Autowired
    private TenantService tenantService;
    @Autowired
    private SystemFontService systemFontService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private ModuleService moduleService;
    @Autowired
    private PermissionService permissionService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private TcpConfigService tcpConfigService;
    @Autowired
    private SerialPortConfigService serialPortConfigService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private MeetingMinutesTemplateService meetingMinutesTemplateService;
    @Autowired
    private MdmControlItemService mdmControlItemService;
    @Autowired
    private MenuService menuService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private FileUtils fileUtils;

    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;

    public void initialize() {

        File publicCertsFile = new File(uploadRoot + FilePathEnum.license_store_path.getValue().concat("/").concat("publicCerts.keystore"));
        if (!publicCertsFile.exists()) {
            //复制到文件根目录下
            ResourceFileUtils.copyFilesFromDir("basic/License", new File(uploadRoot + FilePathEnum.license_store_path.getValue()), false);
        }

        File test4jFile = new File(uploadRoot + FilePathEnum.test4j_path.getValue().concat("/").concat("chi_sim.traineddata"));
        if (!test4jFile.exists()) {
            //复制到文件根目录下
            ResourceFileUtils.copyFilesFromDir("basic/Test4j", new File(uploadRoot + FilePathEnum.test4j_path.getValue()), false);
        }

        //初始化会议室终端布局默认背景图
        String nodeLayoutBackgroundFolder = uploadRoot + FilePathEnum.node_layout_background.getValue();
        File defaultNodeLayoutBackgroundFile = new File(nodeLayoutBackgroundFolder + "/default.png");
        if (!defaultNodeLayoutBackgroundFile.exists()) {
            ResourceFileUtils.copyFilesFromDir("basic/NodeLayout/Background", new File(nodeLayoutBackgroundFolder), false);
        }

        //初始化会议导入模板
        String meetingImportTemplateFolder = uploadRoot + FilePathEnum.meeting_import_temp_path.getValue();
        File defaultMeetingImportTemplateFolder = new File(nodeLayoutBackgroundFolder + "/会议导入模板.zip");
        if (!defaultMeetingImportTemplateFolder.exists()) {
            ResourceFileUtils.copyFilesFromDir("basic/MeetingImport", new File(meetingImportTemplateFolder), false);
        }


        File emptyFrontImage = new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue().concat("/").concat("800-400.jpg"));
        if (!emptyFrontImage.exists()) {
            //复制到文件根目录下
            ResourceFileUtils.copyFileFromFile("basic/LayoutTemplate/Background/800-400.jpg", new File(uploadRoot + FilePathEnum.layout_template_background_path.getValue().concat("/").concat("800-400.jpg")), false);
        }

        File voteImportTemplatePath = new File(uploadRoot + FilePathEnum.vote_import_template_path.getValue());
        if (!voteImportTemplatePath.exists()) {
            //复制到文件根目录下
            ResourceFileUtils.copyFilesFromDir("basic/Vote/Template", voteImportTemplatePath, false);
        }
        //会议纪要模板图片
        File minutesImportTemplatePath = new File(uploadRoot + FilePathEnum.minutes_file_path.getValue());
        if (!minutesImportTemplatePath.exists()) {
            //复制到文件根目录下
            ResourceFileUtils.copyFilesFromDir("basic/MinutesTemplate", minutesImportTemplatePath, false);
        }

        //默认租户
        Tenant defaultTenant = new Tenant();
        defaultTenant.setPkid(Tenant.DEFAULT_TENANT_ID);
        SystemContextHelper.setContextTenant(defaultTenant);

        //初始化系统菜单
        menuService.saveInitializeDatabase();
        //初始化默认角色
        roleService.saveInitializeRole(Arrays.asList(DefaultRolePermissionEnum.values()));
        //初始化默认超管数据
        User user = userService.initDefaultSuperAdminData();
        SystemContextHelper.setContextUser(user);

        //初始化默认三员数据
        userService.initDefaultThreeAdminData();
        //初始化mdm控制项
        mdmControlItemService.initMdmControlItemToDatabase();
        //初始化系统参数
        paramConfigSystemService.initializeDatabase();
        //初始化默认websocket信息
        webSocketConfigService.initDefaultWebSocketConfigData();
        //初始化字体
        systemFontService.initDefaultSystemFontData(uploadRoot);
        //初始化TCP数据
        tcpConfigService.initDefaultTcpConfigData();
        //初始化串口数据
        serialPortConfigService.initDefaultSerialPortConfigData();
        //初始化会议纪要模板数据
//        meetingMinutesTemplateService.initDefaultMeetingMinutesTemplateData();

        //初始化默认租户数据
        Tenant tenant = tenantService.initDefaultTenantData(uploadRoot);
        SystemContextHelper.setContextTenant(tenant);

        //初始化静态资源
        File offlineFileFolder = new File(uploadRoot + FilePathEnum.offline_file.getValue());
        if(offlineFileFolder.listFiles() != null){

            List<ParamConfigSystem> offlinePageVersionList = paramConfigSystemService.findList(new HashSet<>(Arrays.asList(SystemParamConfig.OFFLINE_NODE_PAGE_VERSION.name(), SystemParamConfig.OFFLINE_BIGSCREEN_PAGE_VERSION.name(), SystemParamConfig.OFFLINE_DOORPLATE_PAGE_VERSION.name(), SystemParamConfig.WAITSCREEN_PAGE_VERSION.name(), SystemParamConfig.MOBILE_PAGE_VERSION.name())));
            Map<String, ParamConfigSystem> offlinePageVersionMap = offlinePageVersionList.stream().collect(Collectors.toMap(ParamConfigSystem::getConfigNo, e -> e, (e1, e2) -> e1));

            for (File file : offlineFileFolder.listFiles()) {
                ParamConfigSystem offlineNodePageVersion = offlinePageVersionMap.get(SystemParamConfig.OFFLINE_NODE_PAGE_VERSION.name());
                if (file.getName().contains("node") && offlineNodePageVersion != null) {
                    try {
                        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(offlineNodePageVersion.getConfigValue(), SystemParamConfig.FileVersionConfig.class);
                        if (StrUtil.isBlank(fileVersionConfig.getPath())) {
                            String fileName = file.getName().substring(0, file.getName().lastIndexOf("."));
                            String[] fileNames = fileName.split("-");
                            if (fileNames.length == 2) {
                                FileUtil.rename(file, fileNames[0].concat(".zip"), true);
                                fileVersionConfig.setVersion(fileNames[1]);
                                fileVersionConfig.setPath(FilePathEnum.offline_node_page_path.getValue());
                                offlineNodePageVersion.setConfigValue(JSONObject.toJSONString(fileVersionConfig));
                                paramConfigSystemService.updateById(offlineNodePageVersion);
                                    log.info("初始化终端静态资源及版本号，成功");
                                }

                        }
                    } catch (Exception e) {
                        log.error("初始化终端静态资源及版本号，失败", e);
                    }
                }

                ParamConfigSystem offlineBigscreenPageVersion = offlinePageVersionMap.get(SystemParamConfig.OFFLINE_BIGSCREEN_PAGE_VERSION.name());
                if (file.getName().contains("bigscreen") && offlineBigscreenPageVersion != null) {
                    try {

                        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(offlineBigscreenPageVersion.getConfigValue(), SystemParamConfig.FileVersionConfig.class);
                        if (StrUtil.isBlank(fileVersionConfig.getPath())) {
                            String fileName = file.getName().substring(0, file.getName().lastIndexOf("."));
                            String[] fileNames = fileName.split("-");
                            if (fileNames.length == 2) {
                                FileUtil.rename(file, fileNames[0].concat(".zip"), true);
                                fileVersionConfig.setVersion(fileNames[1]);
                                fileVersionConfig.setPath(FilePathEnum.offline_bigscreen_page_path.getValue());
                                offlineBigscreenPageVersion.setConfigValue(JSONObject.toJSONString(fileVersionConfig));
                                paramConfigSystemService.updateById(offlineBigscreenPageVersion);
                                    log.info("初始化大屏静态资源及版本号，成功");
                                }

                            }

                    } catch (Exception e) {
                        log.error("初始化大屏静态资源及版本号，失败", e);
                    }
                }

                ParamConfigSystem offlineDoorplatePageVersion = offlinePageVersionMap.get(SystemParamConfig.OFFLINE_DOORPLATE_PAGE_VERSION.name());
                if (file.getName().contains("doorplate") && offlineDoorplatePageVersion != null) {
                    try {
                        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(offlineDoorplatePageVersion.getConfigValue(), SystemParamConfig.FileVersionConfig.class);
                        if (StrUtil.isBlank(fileVersionConfig.getPath())) {
                            String fileName = file.getName().substring(0, file.getName().lastIndexOf("."));
                            String[] fileNames = fileName.split("-");
                            if (fileNames.length == 2) {
                                FileUtil.rename(file, fileNames[0].concat(".zip"), true);

                                    fileVersionConfig.setVersion(fileNames[1]);
                                    fileVersionConfig.setPath(FilePathEnum.offline_doorplate_page_path.getValue());
                                    offlineDoorplatePageVersion.setConfigValue(JSONObject.toJSONString(fileVersionConfig));
                                paramConfigSystemService.updateById(offlineDoorplatePageVersion);
                                log.info("初始化门牌静态资源及版本号，成功");
                            }
                        }
                    } catch (Exception e) {
                        log.error("初始化门牌静态资源及版本号，失败", e);
                    }
                }


                ParamConfigSystem waitscreenPageVersion = offlinePageVersionMap.get(SystemParamConfig.WAITSCREEN_PAGE_VERSION.name());
                if (file.getName().contains("waitscreen") && waitscreenPageVersion != null) {
                    try {
                        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(waitscreenPageVersion.getConfigValue(), SystemParamConfig.FileVersionConfig.class);
                        if (StrUtil.isBlank(fileVersionConfig.getPath())) {
                            String fileName = file.getName().substring(0, file.getName().lastIndexOf("."));
                            String[] fileNames = fileName.split("-");
                            if (fileNames.length == 2) {
                                FileUtil.rename(file, fileNames[0].concat(".zip"), true);

                                fileVersionConfig.setVersion(fileNames[1]);
                                fileVersionConfig.setPath(FilePathEnum.waitscreen_page_path.getValue());
                                waitscreenPageVersion.setConfigValue(JSONObject.toJSONString(fileVersionConfig));
                                paramConfigSystemService.updateById(waitscreenPageVersion);
                                log.info("初始化侯会屏静态资源及版本号，成功");
                            }
                        }
                    } catch (Exception e) {
                        log.error("初始化侯会屏静态资源及版本号，失败", e);
                    }
                }

                ParamConfigSystem mobilePageVersion = offlinePageVersionMap.get(SystemParamConfig.MOBILE_PAGE_VERSION.name());
                if (file.getName().contains("mobile") && mobilePageVersion != null) {
                    try {
                        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(mobilePageVersion.getConfigValue(), SystemParamConfig.FileVersionConfig.class);
                        if (StrUtil.isBlank(fileVersionConfig.getPath())) {
                            String fileName = file.getName().substring(0, file.getName().lastIndexOf("."));
                            String[] fileNames = fileName.split("-");
                            if (fileNames.length == 2) {
                                FileUtil.rename(file, fileNames[0].concat(".zip"), true);

                                fileVersionConfig.setVersion(fileNames[1]);
                                fileVersionConfig.setPath(FilePathEnum.mobile_page_path.getValue());
                                mobilePageVersion.setConfigValue(JSONObject.toJSONString(fileVersionConfig));
                                paramConfigSystemService.updateById(mobilePageVersion);
                                log.info("初始化手机端静态资源及版本号，成功");
                            }
                        }
                    } catch (Exception e) {
                        log.error("初始化手机端静态资源及版本号，失败", e);
                    }
                }
            }

            //保存离线文件至minio
            fileUtils.saveFolder(offlineFileFolder.getAbsolutePath());
        }

        List<SystemFont> systemFontList = systemFontService.list();
        new Thread(() -> {
            try {
                FontChangeMessage fontChangeMessage = new FontChangeMessage();
                fontChangeMessage.setUploadRootPath(uploadRoot);
                fontChangeMessage.setFontFilePaths(systemFontList.stream().map(SystemFont::getFontPath).collect(Collectors.toSet()));
                HttpResponse execute = HttpUtil.createPost(slicingServiceUrl.concat(ConstKit.SLICING_FONT_CHANGE_URL)).body(JSONObject.toJSONString(fontChangeMessage), MediaType.APPLICATION_JSON_VALUE).execute();


                if (execute.getStatus() != HttpStatus.OK.value()) {
                    throw new RuntimeException("向slicing服务注册字体失败");
                } else {
                    log.info("向slicing服务注册字体成功");
                }
            } catch (Exception e) {
                log.error("向slicing服务注册字体失败, {}", e.getMessage());
            }

        }).start();
    }


}
