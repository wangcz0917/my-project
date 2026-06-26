package com.deskmedia.api.meeting;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.BooleanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.business.meeting.service.*;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.RoomMeetingService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.dto.DatumSaveControlInfoDTO;
import com.deskmedia.dto.DatumUploadFileDTO;
import com.deskmedia.dto.http.request.SlicingRequest;
import com.deskmedia.enumer.*;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.other.service.impl.DatumUploadService;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.FileUtils;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.security.PermitAll;
import javax.servlet.http.HttpServletRequest;
import java.io.FileNotFoundException;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Created with IntelliJ IDEA.
 * Description: 会议资料
 *
 * @Author:chenjiacheng
 * @Date:2018/11/27 15:38
 */
@Slf4j
@RestController
@RequestMapping("/meetingDatum")
public class MeetingDatumApi extends BaseApi {

    @Autowired
    private MeetingDatumService meetingDatumService;
    @Autowired
    private DatumService datumService;
    @Autowired
    private DatumUploadService datumUploadService;
    @Autowired
    private MeetingDatumUserAccesstLimitService meetingDatumUserAccesstLimitService;
    @Autowired
    private ThreadPoolTaskExecutor slicingThreadPool;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private WebSocketConfigService webSocketConfigService;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomMeetingService roomMeetingService;
    @Autowired
    private MeetingDatumPageService meetingDatumPageService;
    @Autowired
    private FileUtils fileUtils;
    @Autowired
    private MeetingTopicService meetingTopicService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private DatumCommentDataService datumCommentDataService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private MeetingDatumCatalogueService meetingDatumCatalogueService;
    @Autowired
    private CommentImageService commentImageService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;



    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Value("${upload.root}")
    private String uploadRoot;
    @Value("${slicing.service.url}")
    private String slicingServiceUrl;
    @Value("#{'${check-pwd.extensions:}'.split(',')}")
    private List<String> checkPwdExtensionList;
    @Value("${upload.url}")
    private String uploadUrl;

    @PostMapping("list")
    public ResultBean list(@RequestBody JSONObject params) {
        List<String> meetingDatumIds = Optional.ofNullable(params.getJSONArray("meetingDatumIds")).map(arr -> arr.toJavaList(String.class)).orElse(null);

        if(CollUtil.isEmpty(meetingDatumIds)){
            return new ResultBean(Collections.emptyList());
        }

        //查询并转为响应结构
        List<MeetingDatum> meetingDatumList = meetingDatumService.lambdaQuery().in(BaseEntity::getPkid, meetingDatumIds).list();
        Set<String> datumIds = meetingDatumList.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet());
        Map<Integer, String> meetingLevelConfigMap = paramConfigSystemService.findMeetingLevelConfigMap();
        Map<String, Datum> datumMap = datumService.getMapByIds(datumIds);
        List<JSONObject> meetingDatumJsonList = meetingDatumList.stream().filter(e -> ObjectUtil.isNotNull(datumMap.get(e.getDatumId()))).map(meetingDatum -> {
            JSONObject meetingDatumJson = new JSONObject();
            Datum datum = datumMap.get(meetingDatum.getDatumId());
            meetingDatumJson.put("id", meetingDatum.getPkid());
            meetingDatumJson.put("title", datum.getTitle());
            meetingDatumJson.put("encryptLevel", meetingDatum.getEncryptLevel());
            meetingDatumJson.put("encryptLevelText", meetingLevelConfigMap.get(meetingDatum.getEncryptLevel()));
            return meetingDatumJson;
        }).collect(Collectors.toList());

        return new ResultBean(meetingDatumJsonList);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 资料列表
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @Log(title = "资料列表", event = LogEvent.search, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/datumList")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean getDatumList(@RequestBody JSONObject params) {
        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String meetingId = params.getString("meetingID");
        String topicID = params.getString("topicID");
        String roomNo = params.getString("roomNo");
        String catalogueId = params.getString("catalogueId");

        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return new ResultBean();
        }

        //获取当前用户
        String userId = SystemContextHelper.getContextUser().getPkid();
        User user = userService.getById(userId);

        //验证是否有会议访问资格
        boolean browseQualifiedForUser = meetingService.validateUserMeetingOperationPermission(Collections.singleton(meetingId));
        if (!browseQualifiedForUser) {
            return error("您没有权限");
        }

        Meeting meeting = meetingService.getById(meetingId);

        // 获取当前会议室数据
        Boardroom boardroom = gethandleCurrentRoom(roomNo);
        params.put("roomNo", boardroom.getRoomNo());
        //超管或系统管理员，或会务管理员，会议发起人、会议创建人查看所有人的资料

        List<RoomUserRel> roomUserRelList = roomUserRelService.list(new LambdaQueryWrapperX<RoomUserRel>().eq(RoomUserRel::getRoomNo, boardroom.getRoomNo()));
        Set<String> roomUserIds = roomUserRelList.parallelStream().map(RoomUserRel::getUserId).collect(Collectors.toSet());
        if (UserType.superManager.getValue().equals(user.getUserType()) || UserType.systemManager.getValue().equals(user.getUserType()) || roomUserIds.contains(userId) || userId.equals(meeting.getCreator()) || userId.equals(meeting.getOriginator())) {
            params.put("creator", null);
        }
        //一般用户看自己的个人文件或源文件
        else {
            params.put("creator", userId);
        }

        //获取目录及子级目录
        if (StrUtil.isNotBlank(catalogueId)) {
            Set<String> catalogueIds = meetingDatumCatalogueService.findChildList(catalogueId, topicID).stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            catalogueIds.add(catalogueId);
            params.put("catalogueIds", catalogueIds);
        }

        // 获取分页集合数据
        IPage<MeetingDatum> meetingDatumPageList = meetingDatumService.findMeetingDatumPage(params, pageNo, pageSize);

        //获取文件格式
        Set<String> fileFormatIds = meetingDatumPageList.getRecords().parallelStream().filter(e -> e.getDatum() != null && BaseEntity.validPrimaryKey(e.getDatum().getFileFormatId())).map(MeetingDatum::getDatum).map(Datum::getFileFormatId).collect(Collectors.toSet());
        Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(fileFormatIds);

        //获取创建人
        Set<String> creatorIds = meetingDatumPageList.getRecords().parallelStream().map(BaseEntity::getCreator).collect(Collectors.toSet());
        Map<String, User> userMap = userService.getMapByIds(creatorIds);

        // 获取集合数据循环附加访问地址数据
        meetingDatumPageList.getRecords().forEach(item -> {
            // 获取文件资料的数据
            Datum datum = Optional.ofNullable(item.getDatum()).orElseGet(Datum::new);
            FileFormat fileFormat = Optional.ofNullable(fileFormatMap.get(datum.getFileFormatId())).orElseGet(FileFormat::new);

            datum.setLimitOpt(fileFormat.getLimitOperate());
            datum.setFileFormatThumb(fileFormat.getSmallIcon());
            // 设置后台访问ip地址
            datum.setUploadUrl(uploadUrl);

            User creatorUser = Optional.ofNullable(userMap.get(item.getCreator())).orElseGet(User::new);
            item.setCreatorUser(creatorUser);
        });
        // 返回数据
        return new ResultBean(meetingDatumPageList);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除资料
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @Log(title = "删除资料", event = LogEvent.del, module = MenuEnum.MEETING_MANAGE, methodFullName = "com.deskmedia.business.meeting.service.impl.MeetingDatumServiceImpl.delDatumLog")
    @PostMapping("/deleteDatum")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean deleteMeetingDatumByID(@RequestBody JSONObject params) {
        String deleteId = params.getString("deleteId");
        String[] deleteIdArray = deleteId.split(",");
        Set<String> deleteIdList = new HashSet<>();
        Collections.addAll(deleteIdList, deleteIdArray);

        //判断是否有资料操作的权限
        Boolean datumPermission = meetingDatumService.validateUserMeetingDatumPermission(deleteIdList);
        if (!datumPermission) {
            return error("您没有权限");
        }
        meetingDatumService.deleteByIds(deleteIdList);
        return new ResultBean();
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取资料信息
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @PostMapping("/getDatum")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean getMeetingDatumByID(@RequestBody JSONObject params) {
        String meetingDatumId = params.getString("meetingDatumId");

        if (meetingDatumId == null) {
            throw new OtherException("没有获取到该会议资料信息");
        }

        //判断是否有当前资料操作的权限
        Boolean datumPermission = meetingDatumService.validateUserMeetingDatumPermission(Collections.singleton(meetingDatumId));
        if (!datumPermission) {
            return error("您没有权限");
        }

        JSONObject info = new JSONObject();
        //获取会议资料信息
        MeetingDatum meetingDatum = meetingDatumService.getById(meetingDatumId);
        // 获取资料库信息
        Datum datum = datumService.getById(meetingDatum.getDatumId());
        // 设置后台访问ip地址
        datum.setUploadUrl(uploadUrl);
        // 设置资料库信息
        meetingDatum.setDatum(datum);

        //查询资料限制访问人员
        List<MeetingDatumUserAccessLimit> accessLimitList = meetingDatumUserAccesstLimitService.lambdaQuery().eq(MeetingDatumUserAccessLimit::getMeetingDatumId, meetingDatumId).list();
        info.put("meetingDatum", meetingDatum);
        info.put("accessLimitList", accessLimitList);
        info.put("encryptLevel", meetingDatum.getEncryptLevel());
        return new ResultBean(info);
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 保存资料并且处理
     *
     * @Author:guoxiongxiong
     * @Date:2018/11/27 15:39
     */
    @Log(title = "保存资料并且处理", event = LogEvent.save, module = MenuEnum.MEETING_MANAGE)
    @PostMapping("/saveDatum")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean saveDatumTopic(HttpServletRequest request, @RequestParam(required = false) MultipartFile[] files, Boolean isEditRemoveFile, MeetingDatum meetingDatum, String viewUserIds, String modifyUserIds, String datumMemo, String datumID, String catalogueId) {

        Tenant contextTenant = SystemContextHelper.getContextTenant();

        if (ArrayUtil.isEmpty(files) && meetingDatum.getDatumId() == null) {
            return error("没有要上传的文件");
        }

        if (meetingDatum.getMeetingId() == null) {
            return error("未获取到会议信息");
        }

        if (meetingDatum.getTopicId() == null) {
            return error("未获取到议题信息");
        }

        MeetingTopic meetingTopic = meetingTopicService.getById(meetingDatum.getTopicId());
        if (meetingTopic == null) {
            return error("未获取到议题信息");
        }


        if(StringUtils.isEmpty(meetingDatum.getDatumId())){
            //新增会议资料 判断是否当前议题操作的权限
            Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(meetingDatum.getTopicId()));
            if (!topicPermission) {
                return error("您没有权限");
            }
        }else {
            //修改会议资料 判断是否有当前资料操作的权限
            Boolean meetingDatumPermission = meetingDatumService.validateUserMeetingDatumPermission(Collections.singleton(meetingDatum.getDatumId()));
            if (!meetingDatumPermission) {
                return error("您没有权限");
            }
        }



        MeetingDatumCatalogue parentCatalogue = null;
        if (!MeetingDatumCatalogue.LEVEL_PARENT_ID.equals(catalogueId)) {
            parentCatalogue = meetingDatumCatalogueService.getById(catalogueId);
        }

        //封装文件控制信息
        DatumSaveControlInfoDTO datumSaveControlInfo = new DatumSaveControlInfoDTO();
        datumSaveControlInfo.setMeetingId(meetingDatum.getMeetingId());
        datumSaveControlInfo.setMeetingTopicId(meetingDatum.getTopicId());
        //设置文件上传到那个目录下
        datumSaveControlInfo.setCatalogueId(catalogueId);
        datumSaveControlInfo.setMeetingDatumId(meetingDatum.getDatumId());
        datumSaveControlInfo.setIsEditRemoveFile(isEditRemoveFile);
        datumSaveControlInfo.setModifyUserIds(modifyUserIds);
        datumSaveControlInfo.setViewUserIds(viewUserIds);
        datumSaveControlInfo.setDatumMemo(datumMemo);
        datumSaveControlInfo.setAccessLimit(meetingDatum.getAccessLimit());
        datumSaveControlInfo.setDatumId(datumID);
        datumSaveControlInfo.setEncryptLevel(meetingDatum.getEncryptLevel());
        datumSaveControlInfo.setHasRedHeaderFile(meetingDatum.getHasRedHeaderFile());
        datumSaveControlInfo.setClientNotDownLoad(meetingDatum.getClientNotDownLoad());


        List<MeetingDatum> meetingDatumList = new ArrayList<>();
        List<DatumUploadFileDTO> uploadFileInfoList = new ArrayList<>();
        if(ObjectUtil.isNotNull(files)){
            //验证会议资料目录深度
            Integer meetingDatumCatalogueMaxDepth = Integer.valueOf(paramConfigBusinessService.findValueOrEnumDefault(contextTenant.getPkid(), TenantParamConfig.MEETING_DATUM_CATALOGUE_MAX_DEPTH));

            //验证资料目录最大深度
            for (MultipartFile file : files) {
                List<String> folderDepth = Arrays.stream(Optional.ofNullable(parentCatalogue).map(MeetingDatumCatalogue::getPath).orElse("").concat(file.getOriginalFilename()).split("/")).filter(StrUtil::isNotBlank).collect(Collectors.toList());
                if ((folderDepth.size()) - 1 > meetingDatumCatalogueMaxDepth) {
                    return error(MessageFormat.format("资料目录深度最大{0}级", meetingDatumCatalogueMaxDepth));
                }
            }

            //上传资料
            uploadFileInfoList = datumUploadService.findUploadFileInfoList(files, meetingDatum.getMeetingId(), uploadRoot, FilePathEnum.cut_img_path.getValue(), checkPwdExtensionList);
        }



        //上传文件并返回文件列表
        meetingDatumList = meetingDatumService.saveMeetingDatumList(datumSaveControlInfo, uploadFileInfoList, currSysUser().getPkid());
        meetingDatumService.meetingDatumSlicing(meetingDatumList);


        //返回会议资料id
        List<String> meetingDatumIds = meetingDatumList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        return new ResultBean(meetingDatumIds);
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取资料最大sort
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 15:04
     */
    @PostMapping("/findMeetingDatumMaxSort")
    public ResultBean findMeetingDatumMaxSort(@RequestBody JSONObject params) {

        String topicId = params.getString("topicId");

        //议题ID不能为空
        if (topicId == null) {
            return new ResultBean(ConstKit.DEFAULT_SORT);
        }
        //修改 校验是否有当前议题的权限
        Boolean topicPermission = meetingTopicService.validateUserTopicOperationPermission(Collections.singleton(topicId));
        if (!topicPermission) {
            return error("您没有权限");
        }


        return new ResultBean(meetingDatumService.findMeetingDatumMaxSort(topicId));
    }

    /**
     * Description: 拖动后修改sort
     *
     * @Author Lidx -> 2018/12/5 11:37
     * @Return ResultBean
     */
    @PostMapping("updateSort")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean updateSort(@RequestBody JSONObject params) {
        meetingDatumService.updateSortList(params);
        return new ResultBean("修改成功");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 重新切图
     *
     * @Author:chenjiacheng
     * @Date:2019/4/28 14:34
     */
    @Transactional(rollbackFor = Exception.class)
    @PostMapping("retrySlicing")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean retrySlicing(HttpServletRequest request, @RequestBody JSONObject params) {

        //会议资料ID
        String meetingDatumId = params.getString("meetingDatumId");

        //判断是否有当前资料操作的权限
        Boolean datumPermission = meetingDatumService.validateUserMeetingDatumPermission(Collections.singleton(meetingDatumId));
        if (!datumPermission) {
            return error("您没有权限");
        }

        String password = params.getString("password");

        Boolean cleanPwd = Optional.ofNullable(params.getBoolean("cleanPwd")).orElse(false);
        // 是否是要处理红头文件
        Boolean hasRedHeaderFile = params.getBoolean("hasRedHeaderFile");

        //处理方式
        Integer processMethod = params.getInteger("processMethod");

        if (meetingDatumId == null) {
            return error("未获取到会议资料信息");
        }


        ResultBean res = new ResultBean();

        //获取会议资料信息 包含资料库信息
        MeetingDatum meetingDatumInfo = meetingDatumService.getById(meetingDatumId);
        if (meetingDatumInfo == null) {
            throw new OtherException("未获取到会议资料信息");
        }

        //请输入处理方式
        if (processMethod == null) {
            processMethod = meetingDatumInfo.getProcessMethod();
        }

        Datum datum = datumService.getById(meetingDatumInfo.getDatumId());
        if (datum == null) {
            throw new OtherException("未获取到资料信息");
        }

        // 是否需要切图
        boolean needSlicing = !FileProcessMethodEnum.NOT_PROCESS.getValue().equals(processMethod);
        FileFormat fileFormat = fileFormatService.getById(datum.getFileFormatId());
        if (fileFormat == null) {
            throw new OtherException("未获取到文件格式信息");
        }

        String ext = datum.getFileExt().toLowerCase();

        Meeting meeting = meetingService.getById(meetingDatumInfo.getMeetingId());
        //获取会议文件加密配置
        MeetingParamConfig.DatumEncryptConfig datumEncryptConfig = JSONObject.parseObject(paramConfigBusinessService.findValueOrEnumDefault(meeting.getPkid(), MeetingParamConfig.DATUM_ENCRYPT_CONFIG), MeetingParamConfig.DatumEncryptConfig.class);


        //更新文件处理方式
        meetingDatumInfo.setProcessMethod(processMethod);
        meetingDatumInfo.setProcessResult(0);
        meetingDatumInfo.setPassword(password);
        // 放入数据是否是红头文件
        meetingDatumInfo.setHasRedHeaderFile(hasRedHeaderFile);
        //更新切图状态
        meetingDatumInfo.setProcessStatus(needSlicing ? FileProcessStatusEnum.croping.getValue() : FileProcessStatusEnum.already.getValue());
        meetingDatumService.updateById(meetingDatumInfo);
        // 直接返回结果
        if (!needSlicing) {
            Boardroom primaryBoardroom = roomMeetingService.findPrimaryBoardroomByMeetingId(meeting.getPkid());

            //通知客户端加载资料
            JSONObject socketInfo = new JSONObject();
            socketInfo.put("topicId", meetingDatumInfo.getTopicId());
            socketInfo.put("isDownload", true);
            socketInfo.put("fileIds", new String[]{meetingDatumInfo.getPkid()});
            String socketDownloadCommand = SocketSend.composeSendInfo("datumReload", socketInfo.toJSONString(), null, meetingDatumInfo.getMeetingId(), null, new Integer[]{ClientType.ELEVATOR.getValue(), ClientType.ELEVATOR_BIG_SCREEN.getValue(), ClientType.PAD.getValue()});
            //获取websocket配置
            WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfig(primaryBoardroom.getPkid());
            if (defaultWebSocketConfig == null) {
                throw new OtherException("未获取到websocket配置");
            }
            // 请求的websocket地址
            String address = defaultWebSocketConfig.getAddress();
            // 判断是否开启了内部ip地址配置
            if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
                // 是开启则获取内部的websocketIP地址
                address = defaultWebSocketConfig.getInternalAddress();
            }
            // 发送命令
            SocketSend.sendSimple(address, socketDownloadCommand);
            return res;
        }

        //获取文件地址
        String initPath = datum.getInitPath();
        //验证文件是否存在
        if (minioEnabled) {
            fileUtils.downMinioFile(uploadRoot + initPath);
        }
        boolean exist = FileUtil.exist(uploadRoot + initPath);
        if (!exist) {
            throw new OtherException("未获取到资料信息, 请检查资料是否存在");
        }


        //封装装切图信息
        SlicingRequest.SlicingFile slicingFileDTO = new SlicingRequest.SlicingFile();
        slicingFileDTO.setMeetingId(meetingDatumInfo.getMeetingId());
        slicingFileDTO.setMeetingDatumId(meetingDatumInfo.getPkid());
        slicingFileDTO.setFileName(datum.getInitPath().substring(datum.getInitPath().lastIndexOf("/") + 1));
        slicingFileDTO.setHasPassword(meetingDatumInfo.getHasPassword());
        slicingFileDTO.setPassword(meetingDatumInfo.getPassword());
        slicingFileDTO.setClearPassword(cleanPwd);
        //是否是红头文件
        slicingFileDTO.setHasRedHeaderFile(hasRedHeaderFile);
        //文件处理方式
        slicingFileDTO.setProcessMethod(processMethod);
        //pdf转换方式
        slicingFileDTO.setPdfConvertType(fileFormat.getPdfConvertType());
        slicingFileDTO.setDatumEncryptConfig(datumEncryptConfig);

        //切图程序所需要的参数
        SlicingRequest slicingRequest = new SlicingRequest();
        //文件上传地址根路径
        slicingRequest.setUploadRootPath(uploadRoot);
        //切图文件夹路径
        slicingRequest.setSlicingFolderPath(FilePathEnum.cut_img_path.getValue());
        //上传的文件集合
        slicingRequest.setSlicingFileList(Collections.singletonList(slicingFileDTO));

        //加入切图线程池开始切图
        slicingThreadPool.submit(() -> {
            //调用切图程序
            HttpUtil.post(slicingServiceUrl.concat(ConstKit.SLICING_URL), JSONObject.toJSONString(slicingRequest));
        });


        res.setMsg("正在重新切图，请等待");
        return res;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取全部切图失败的资料（供切图服务启动时调用）
     *
     * @Author:chenjiacheng
     * @Date:2019/3/29 10:14
     */
    @PostMapping("/findAllSlicingProcessed")
    @PermitAll
    public ResultBean findAllSlicingProcessed(HttpServletRequest request) {

        //切图程序所需要的参数
        SlicingRequest slicingRequest = new SlicingRequest();
        //文件上传地址根路径
        slicingRequest.setUploadRootPath(uploadRoot);
        //切图文件夹路径
        slicingRequest.setSlicingFolderPath(FilePathEnum.cut_img_path.getValue());
        //获取全部切图失败的资料
        List<MeetingDatum> meetingDatumList = meetingDatumService.lambdaQuery().eq(MeetingDatum::getProcessStatus, FileProcessStatusEnum.croping.getValue()).list();
        Map<String, Datum> datumMap = datumService.getMapByIds(meetingDatumList.stream().map(MeetingDatum::getDatumId).collect(Collectors.toSet()));
        meetingDatumList.forEach(e -> e.setDatum(datumMap.get(e.getDatumId())));
        if (CollectionUtil.isNotEmpty(meetingDatumList)) {
            //转为切图所需信息
            List<SlicingRequest.SlicingFile> slicingFileDTOList = meetingDatumService.getToSlicingFileInfo(meetingDatumList);
            //上传的文件集合
            slicingRequest.setSlicingFileList(slicingFileDTOList);
        }

        return new ResultBean(slicingRequest);
    }

    /**
     * 根据文件id获取文件切图的预览图片地址信息
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author yangaodi
     * @date 2022/5/17 13:59:15
     */
    @Log(title = "查看文件预览图", event = LogEvent.file, module = MenuEnum.SYSTEM_MANAGE)
    @PostMapping("/viewFilePreview")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean viewFilePreview(@RequestBody JSONObject params) {
        // 获取会议资料id
        String meetingDatumId = params.getString("meetingDatumId");

        //判断是否有当前资料操作的权限
        Boolean datumPermission = meetingDatumService.validateUserMeetingDatumPermission(Collections.singleton(meetingDatumId));
        if (!datumPermission) {
            return error("您没有权限");
        }

        // 根据会议资料id查询资料页信息
        List<MeetingDatumPage> meetingDatumPages = meetingDatumPageService.getDatumPageOrderByPageNumber(meetingDatumId);
        // 判断会议资料页数据不为空
        if (CollectionUtil.isNotEmpty(meetingDatumPages)) {
            // 循环数据组装访问地址
            meetingDatumPages.forEach(item -> {
                // 设置初始化地址增加访问ip地址

                item.setInitImgPath(uploadUrl + item.getInitImgPath());
                // 设置缩略图地址增加访问ip地址
                item.setThumbnail(uploadUrl + item.getThumbnail());
                // 设置图地址增加访问ip地址
                item.setImgPath(uploadUrl + item.getImgPath());
            });
        }
        // 返回数据
        return new ResultBean(meetingDatumPages);
    }


    @PostMapping("/getAnnotationFileByUser")
    public ResultBean getAnnotationFileByUser(@RequestBody JSONObject params) {
        String userId = params.getString("userId");
        List<String> meetingDatumIds = datumCommentDataService.getMeetingDatumIdsByUserId(userId);
        return new ResultBean(meetingDatumIds);
    }


    @PostMapping("topicDatumList")
    @PreAuthorize("@ss.hasPermission('meeting:files:list')")
    public ResultBean topicDatumList(@RequestBody JSONObject params) {

        List<String> topicIds = Optional.ofNullable(params.getJSONArray("topicIds")).map(arr -> arr.toJavaList(String.class)).orElseGet(ArrayList::new);

        if (CollUtil.isEmpty(topicIds)) {
            return error("请输入议题id");
        }

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("topicIds", topicIds);
        List<MeetingDatum> meetingDatumList = meetingDatumService.findMeetingDatumListByParams(queryParam);

        //获取资料信息
        List<Datum> datumList = meetingDatumList.parallelStream().map(MeetingDatum::getDatum).filter(Objects::nonNull).collect(Collectors.toList());
        //获取文件格式
        Map<String, FileFormat> fileFormatMap = fileFormatService.getMapByIds(datumList.parallelStream().map(Datum::getFileFormatId).collect(Collectors.toSet()));

        //转为响应结构
        List<JSONObject> datumJsonList = new ArrayList<>();
        for (MeetingDatum meetingDatum : meetingDatumList) {

            Datum datum = meetingDatum.getDatum();
            if (datum == null) {
                continue;
            }

            FileFormat fileFormat = fileFormatMap.get(datum.getFileFormatId());
            JSONObject datumJson = new JSONObject();
            datumJson.put("meetingId", meetingDatum.getMeetingId());
            datumJson.put("topicId", meetingDatum.getTopicId());
            datumJson.put("meetingDatumId", meetingDatum.getPkid());
            datumJson.put("datumId", datum.getPkid());
            datumJson.put("datumTitle", datum.getTitle());
            datumJson.put("fileExt", datum.getFileExt());
            datumJson.put("fileFormatIcon", Optional.ofNullable(fileFormat).map(e -> uploadUrl + e.getSmallIcon()).orElse(null));
            datumJson.put("fileFormatLimitOperate", Optional.ofNullable(fileFormat).map(FileFormat::getLimitOperate).orElse(null));
            datumJson.put("processStatus", meetingDatum.getProcessStatus());
            datumJson.put("filePath", StrUtil.isBlank(datum.getInitPath()) ? null : uploadUrl.concat(datum.getInitPath()));
            datumJson.put("processResult", meetingDatum.getProcessResult());
            datumJson.put("processMethod", meetingDatum.getProcessMethod());
            datumJsonList.add(datumJson);
        }

        return new ResultBean(datumJsonList);
    }


    /**
     * 会议资料批注记录
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-12 14:47
     */
    @PostMapping("comment/page")
    public ResultBean commentPage(@RequestBody JSONObject params) throws NoSuchFieldException {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String search = params.getString("search");
        String meetingId = params.getString("meetingId");

        User contextUser = SystemContextHelper.getContextUser();

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("search", search);
        queryParam.put("userId", contextUser.getPkid());

        IPage<DatumCommentData> datumCommentDataPageInfo = new Page<>(pageNo, pageSize);
        List<DatumCommentData> datumCommentDataList = datumCommentDataService.findDatumCommentDataHistory(datumCommentDataPageInfo, queryParam);
        datumCommentDataPageInfo.setRecords(datumCommentDataList);
        Set<String> meetingDatumIds = datumCommentDataPageInfo.getRecords().stream().map(DatumCommentData::getMeetingDatumId).collect(Collectors.toSet());

        Map<String, Object> queryParam2 = new HashMap<>();
        queryParam2.put("meetingDatumIds", meetingDatumIds);
        Map<String, MeetingDatum> meetingDatumMap = meetingDatumService.findMeetingDatumListByParams(queryParam2).stream().collect(Collectors.toMap(BaseEntity::getPkid, e -> e, (e1, e2) -> e1));

        IPage<JSONObject> pageInfo = datumCommentDataPageInfo.convert(e -> {

            Optional<Datum> datum = Optional.ofNullable(meetingDatumMap.get(e.getMeetingDatumId())).flatMap(meetingDatum -> Optional.ofNullable(meetingDatum.getDatum()));
            JSONObject datumCommentDataJson = new JSONObject();
            datumCommentDataJson.put("id", e.getPkid());
            datumCommentDataJson.put("meetingDatumId", e.getMeetingDatumId());
            datumCommentDataJson.put("datumInitPath", datum.map(Datum::getInitPath).orElse(null));
            datumCommentDataJson.put("datumTitle", datum.map(Datum::getTitle).orElse(null));
            datumCommentDataJson.put("fileFormatId", datum.map(Datum::getFileFormatId).orElse(null));
            datumCommentDataJson.put("createTime", e.getCreateTime());
            datumCommentDataJson.put("uploadUrl", uploadUrl);
            return datumCommentDataJson;
        });


        return new ResultBean(pageInfo);
    }

    /**
     * 会议大图资料批注记录
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-12 14:47
     */
    @PostMapping("imageComment/page")
    public ResultBean imageCommentPage(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String search = params.getString("search");

        User contextUser = SystemContextHelper.getContextUser();

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("search", search);
        queryParam.put("userId", contextUser.getPkid());

        IPage<CommentImage> page = new Page<>(pageNo, pageSize);
        List<CommentImage> commentImageList = commentImageService.findListByParams(page, queryParam);
        page.setRecords(commentImageList);

        IPage<JSONObject> pageInfo = page.convert(e -> {

            CommentImage commentImage = (CommentImage) e;
            JSONObject commentImageJson = new JSONObject();
            commentImageJson.put("id", commentImage.getPkid());
            commentImageJson.put("name", commentImage.getName());
            commentImageJson.put("filePath", commentImage.getFilePath());
            commentImageJson.put("createTime", commentImage.getCreateTime());
            commentImageJson.put("uploadUrl", uploadUrl);
            return commentImageJson;
        });

        return new ResultBean(pageInfo);
    }


}
