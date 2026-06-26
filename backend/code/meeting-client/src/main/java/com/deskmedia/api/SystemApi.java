package com.deskmedia.api;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.conditions.query.LambdaQueryChainWrapper;
import com.deskmedia.api.login.convert.AuthConvert;
import com.deskmedia.api.request.SystemBusinessParamConfigsRequest;
import com.deskmedia.api.request.SystemConfigurationRequest;
import com.deskmedia.api.request.SystemPublicNodeListRequest;
import com.deskmedia.api.request.SystemRolePermissRequest;
import com.deskmedia.api.response.*;
import com.deskmedia.base.*;
import com.deskmedia.business.node.entity.PublicNode;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.other.service.impl.AliyunSmsService;
import com.deskmedia.business.other.service.impl.EmailService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.system.entity.FileFormat;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.Permission;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.*;
import com.deskmedia.dto.MenuDTO;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.enumer.mdmcontrol.MdmControlItemValueTypeEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.enums.EsCommentObjectType;
import com.deskmedia.enums.EsDataTypeEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.CacheUtils;
import com.deskmedia.utils.EnumInfoUtils;
import org.ehcache.CacheManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统模块
 *
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("system")
public class SystemApi extends BaseApi {


	@Autowired
	private WebSocketConfigService webSocketConfigService;
	@Autowired
	private BoardroomService boardroomService;
	@Autowired
	private FileFormatService fileFormatService;
	@Autowired
	private CacheManager cacheManager;

	@Autowired
	private AliyunSmsService aliyunSmsService;
	@Autowired
	private EmailService emailService;
	@Autowired
	private RoleService roleService;
	@Autowired
	private RolePermissRelService rolePermissRelService;
	@Autowired
	private PermissionService permissionService;
	@Autowired
	private ParamConfigBusinessService paramConfigBusinessService;
	@Autowired
	private ParamConfigSystemService paramConfigSystemService;
	@Resource
	private RoleMenuService roleMenuService;
	@Resource
	private MenuService menuService;
	@Resource
	private UserService userService;
    @Autowired
    private PublicNodeService publicNodeService;


	/**
	 * 系统版本
	 */
	@PostMapping("version")
	public ResultBean version() {
		return new ResultBean(ConstKit.version);
	}

	/**
	 * 获取服务器时间
	 * @author chenjiacheng
	 * @since 2020/6/28 10:23
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("dateTime")
	public ResultBean dateTime() {
		return ok(new Date().getTime());
	}

	/**
	 * 获取前端页面所需要的全部枚举信息
	 *
	 * @param
	 * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.EnumInfoInfo>
	 * @Author chenjiacheng
	 * @Date 2019/7/11 20:03
	 */
	@GetMapping("enums")
	public ResultBean getEnums() {

		Map<String, Class> enumMap = new HashMap<>();


		enumMap.put("meetingStatus", MeetingStatus.class);

		//议题状态（topicStatus）
		enumMap.put("topicStatus", MeetingTopicStatus.class);

		//投票状态（voteStatus）
		enumMap.put("voteStatus", VoteStatus.class);

		//投票类型（voteType）
		enumMap.put("voteType", VoteItemTypeEnum.class);

		//终端类型（nodeType）
		enumMap.put("nodeType", NodeTypeEnum.class);

		//呼叫状态（shoutStatus）
		enumMap.put("shoutStatus", ShoutStatus.class);

		//呼叫类型（shoutType）
		enumMap.put("shoutType", ShoutType.class);

		//文件格式类型（fileModel）
		enumMap.put("fileModel", FileFormatModel.class);

		enumMap.put("userSex", UserSex.class);

		//切图状态
		enumMap.put("cropStatus", FileProcessStatusEnum.class);

		//终端信号控制类型（signalType）
		enumMap.put("signalType", SignalType.class);
		//注册类型
		enumMap.put("clientType", ClientType.class);

		//文件访问限制
		enumMap.put("datumAccessLimit", DatumAccessLimitEnum.class);

		//资料允许操作权限
		enumMap.put("datumAllowOpt", DatumAllowOpt.class);

		//文件格式操作限制
		enumMap.put("fileFormatLimitOpt", FileFormatLimitOpt.class);

		//批注文件保存方式
		enumMap.put("datumSaveWay", DatumSaveWay.class);

		//用户关联类型
		enumMap.put("userRelationType", UserRelationType.class);

		//会预约数据类型
		enumMap.put("meetingAppointDataType", MeetingAppointDataType.class);

		//会议预约状态
		enumMap.put("meetingAppointStatus", MeetingAppointStatus.class);

		//会议审核状态状态
		enumMap.put("meetingAuditStatus", MeetingAuditStatus.class);

		//通知类型
		enumMap.put("noticeType", NoticeType.class);

		//发送邮箱类型
		enumMap.put("sendEmailType", SendEmailType.class);

		//发送短信类型
		enumMap.put("sendSmsType", SendSmsType.class);

		//会议提醒类型
		enumMap.put("remindType", NotificationMethod.class);

		enumMap.put("doorLockStatus",DoorLockStatus.class);

		// 项目版本类型枚举类
		enumMap.put("versionType",VersionTypeEnum.class);

		// 会议密级类型枚举类
//		enumMap.put("encryptLevel",EncryptLevelEnum.class);

		// 平板系统枚举类
		enumMap.put("runningSystemVersion",RunningSystemVersion.class);
		// 平板系统枚举类Code值（实体枚举ConstKit）
		enumMap.put("runningSystemVersionCode",RunningSystemVersion.class);
		// 平板系统枚举类Name值
		enumMap.put("runningSystemVersionName",RunningSystemVersion.class);
		// 主题配置枚举
		enumMap.put("themeType",ThemeType.class);

		// 文件处理方式
		enumMap.put("fileProcessMethod", FileProcessMethodEnum.class);
		// 演示模式
		enumMap.put("demonstrateMethodEnum", DemonstrateModeEnum.class);
		// 翻页方式
		enumMap.put("pageTurnMethodEnum", PageTurnMethodEnum.class);
		// 源文件查看方式
		enumMap.put("sourceViewMethodEnum", SourceViewMethodEnum.class);
		// 全文检索数据类型
		enumMap.put("esDataTypeEnum", EsDataTypeEnum.class);



		JSONArray objects = new JSONArray();


		enumMap.forEach((k,v) -> {

			JSONObject jsonObject = new JSONObject();
			JSONArray objects1 = new JSONArray();


			for (Object enumConstant : v.getEnumConstants()) {

				Enum ee = (Enum) enumConstant;

				BaseEnum baseEnum = (BaseEnum) enumConstant;


				JSONObject jsonObject1 = new JSONObject();
				jsonObject1.put("key", ee.name());
				jsonObject1.put("value", baseEnum.getValue());
				jsonObject1.put("discript", baseEnum.getName());

				objects1.add(jsonObject1);

			}

			jsonObject.put("name", k);
			jsonObject.put("enums", objects1);

			objects.add(jsonObject);

		});





		return ok(objects);
	}

	/**
	 * 获取前端页面所需要的全部枚举信息
	 *
	 * @param
	 * @return com.deskmedia.base.ResultBean<com.deskmedia.vo.EnumInfoInfo>
	 * @Author chenjiacheng
	 * @Date 2019/7/11 20:03
	 */
	@PostMapping("enums")
	public ResultBean enums() {

		List<SystemEnumsResponse> enumsResponses = new ArrayList<>();

/*

		HashMap<String, Map<String, Object>> stringHashMapHashMap = new HashMap<>();


		Map<String, Object> enums = new HashMap<>();
		for (Enum enumConstant : MeetingStatus.class.getEnumConstants()) {
			BaseEnum baseEnum = (BaseEnum) enumConstant;
			enums.put(enumConstant.name(), baseEnum.getValue());
		}

		stringHashMapHashMap.put("meetingStatus", enums);
*/



		//会议状态（meetingStatus）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("meetingStatus", MeetingStatus.class));

		//议题状态（topicStatus）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("topicStatus", MeetingTopicStatus.class));

		//投票状态（voteStatus）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("voteStatus", VoteStatus.class));

		//投票选择类型（voteMultiple）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("voteMultiple", VoteMultiple.class));

		//投票生效类型（voteDoneType）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("voteDoneType", VoteDoneType.class));

		//投票类型（voteType）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("voteType", VoteItemTypeEnum.class));

		//终端类型（nodeType）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("nodeType", NodeTypeEnum.class));

		//呼叫状态（shoutStatus）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("shoutStatus", ShoutStatus.class));

		//呼叫类型（shoutType）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("shoutType", ShoutType.class));

		//文件格式类型（fileModel）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("fileModel", FileFormatModel.class));

		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("userSex", UserSex.class));

		//切图状态
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("cropStatus", FileProcessStatusEnum.class));

		//终端信号控制类型（signalType）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("signalType", SignalType.class));
		//注册类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("clientType", ClientType.class));

		//文件访问限制
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("datumAccessLimit", DatumAccessLimitEnum.class));

		//资料允许操作权限
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("datumAllowOpt", DatumAllowOpt.class));


		//文件格式操作限制
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("fileFormatLimitOpt", FileFormatLimitOpt.class));

		//批注文件保存方式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("datumSaveWay", DatumSaveWay.class));

		//用户关联类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("userRelationType", UserRelationType.class));

		//会预约数据类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("meetingAppointDataType", MeetingAppointDataType.class));

		//会议预约状态
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("meetingAppointStatus", MeetingAppointStatus.class));

		//会议审核状态状态
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("meetingAuditStatus", MeetingAuditStatus.class));

		//通知类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("noticeType", NoticeType.class));

		//发送邮箱类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("sendEmailType", SendEmailType.class));

		//发送短信类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("sendSmsType", SendSmsType.class));

		//会议提醒类型
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("remindType", NotificationMethod.class));

		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("doorLockStatus",DoorLockStatus.class));

		// 项目版本类型枚举类
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("versionType",VersionTypeEnum.class));

		// 会议密级类型枚举类
//		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("encryptLevel",EncryptLevelEnum.class));

		// 平板系统枚举类
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("runningSystemVersion",RunningSystemVersion.class));
		// 平板系统枚举类Code值（实体枚举ConstKit）
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("runningSystemVersionCode",RunningSystemVersion.class));
		// 平板系统枚举类Name值
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("runningSystemVersionName",RunningSystemVersion.class));
		// 主题配置枚举
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("themeType",ThemeType.class));
		// 文件处理方式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("fileProcessMethod", FileProcessMethodEnum.class));
		// 演示模式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("demonstrateMethodEnum", DemonstrateModeEnum.class));
		// 翻页方式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("pageTurnMethodEnum", PageTurnMethodEnum.class));
		// 源文件查看方式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("sourceViewMethodEnum", SourceViewMethodEnum.class));
		// 源文件查看方式
		enumsResponses.add(SystemEnumsResponse.baseEnumEntityTo("sourceViewMethodEnum", SourceViewMethodEnum.class));
		// 全文检索数据类型
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("esDataTypeEnum", EsDataTypeEnum.class));
		// 终端操作系统类型
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("nodeSystemEnum", NodeSystemEnum.class));
		// 远程信号类型
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("remoteSignalEnum", RemoteSignalEnum.class));
		// mdm控制项值类型
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("mdmItemValueTypeEnum", MdmControlItemValueTypeEnum.class));
		// 终端同屏协议
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("nodeSameScreenProtocolEnum", NodeSameScreenProtocolEnum.class));
		// 会议密级等级枚举
//		enumsResponses.add(SystemEnumsResponse.enumEntityTo("encryptLevelEnum", EncryptLevelEnum.class));
		// 全文检索批注对象类型枚举
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("esCommentObjectType", EsCommentObjectType.class));
		// 全文检索批注对象类型枚举
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("esCommentObjectType", VoteAMethod.class));
		// 用户语言类型枚举
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("userLanguageEnum", UserLanguageEnum.class));

		//日志事件
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("logEventType", LogEvent.class));
		//日志等级
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("logLevelType", LogLevel.class));
		//系统目录
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("menuEnumType", MenuEnum.class));
		enumsResponses.add(SystemEnumsResponse.enumEntityTo("userStatusEnum", UserStatus.class));

		return ok(enumsResponses);
	}

	/**
	 * 获取系统配置信息
	 *
	 * @Author chenjiacheng
	 * @Date 2019/9/4 14:47
	 */
	@PostMapping("configuration")
	public ResultBean configuration(@RequestBody SystemConfigurationRequest request) {

		List<SystemConfigurationResponse> responses = new ArrayList<>();
		Set<String> configNos = request.getConfigNos();

		//获取websocket配置
		WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfig(null);
		responses.add(SystemConfigurationResponse.entity(webSocketConfig));

		//手机端配置
		{
			responses.add(new SystemConfigurationResponse("mobileMeetingSignUrl", ConstKit.MEETING_SIGN_URL));
			responses.add(new SystemConfigurationResponse("mobileMeetingReservationUrl", ConstKit.MEETING_RESERVATION_URL));
			responses.add(new SystemConfigurationResponse("mobileUserScanLoginUrl", ConstKit.USER_SCAN_LOGIN_URL));
		}

		if(CollUtil.isEmpty(configNos)){
			return ok(responses);
		}

		//根据编号获取配置项
		List<ParamConfigSystem> paramConfigItemList = paramConfigSystemService.findList(configNos);
		for (ParamConfigSystem paramConfigItem : paramConfigItemList) {
			responses.add(SystemConfigurationResponse.entity(paramConfigItem));
		}

		return ok(responses);
	}

    /**
     * 获取系统公共设备列表
     *
     * @Author chenjiacheng
     * @Date 2019/9/4 14:47
     */
    @PostMapping("publicNodeList")
    public ResultBean publicNodeList(@RequestBody SystemPublicNodeListRequest request) {

        String name = request.getName();

        LambdaQueryChainWrapper<PublicNode> query = publicNodeService.lambdaQuery();
        if(StrUtil.isNotBlank(name)){
            query.like(PublicNode::getNodeName, "%" + name + "%");
        }

        List<PublicNode> publicNodeList = query.orderByAsc(PublicNode::getSort).list();
        List<SystemPublicNodeListResponse> responses = publicNodeList.stream().map(publicNode -> SystemPublicNodeListResponse.entityTo(publicNode)).collect(Collectors.toList());
        return ok(responses);
    }

	/**
	 * 获取会议室下的远程信号配置
	 * @param roomNo
	 * @return com.deskmedia.base.ResultBean
	 * @author yangaodi
	 * @date 2021/1/22
	 */
	@PostMapping("remoteSignal")
	public ResultBean remoteSignal(String roomNo) {
		if (roomNo == null) {
			throw new OtherException("请填写会议室编号");
		}
		Boardroom initBoardroom = boardroomService.getWhetherConferenceRoom(roomNo, new Integer[]{BoardRoomStatus.enabled.getValue(), BoardRoomStatus.useing.getValue()});
		if (initBoardroom == null) {
			throw new OtherException("请确认会议室是否存在或会议室是否启用");
		}
		return new ResultBean(initBoardroom);
	}

	/**
	 * 获取后台定义的全部文件格式列表
	 *
	 * @param
	 * @return com.deskmedia.base.ResultBean<java.lang.String>
	 * @Author chenjiacheng
	 * @Date 2019/7/11 20:02
	 */
	@PostMapping("fileFormat")
	public ResultBean fileFormat() {

		//获取系统中全部一起用的文件格式
		List<FileFormat> fileFormatList = fileFormatService.list(new LambdaQueryWrapperX<FileFormat>()
				.eq(FileFormat::getStatus, FileFormatStatus.normal.getValue()));
		//拼装文件格式信息
		List<SystemFileFormatResponse> fileFormatResponseList = Optional.ofNullable(fileFormatList).orElseGet(ArrayList::new).parallelStream().map(SystemFileFormatResponse::entityTo).collect(Collectors.toList());
		return new ResultBean(fileFormatResponseList);
	}


	/**
	 * 获取当前会议室所关联的websocket信息
	 *
	 * @param roomNo 会议室编号，获取指定会议室下该参数没有指定会议室则获取默认websocket配置，系统中必须存在默认websocket配置
	 * @Author chenjiacheng
	 * @Date 2019/7/11 20:02
	 */
	@PostMapping("websocket")
	public ResultBean websocket(String roomNo) {

		String roomId = null;

		//获取会议室信息
		Boardroom boardroom = StrUtil.isEmpty(roomNo) ? null : boardroomService.getOne(new LambdaQueryWrapperX<Boardroom>()
				.eq(Boardroom::getRoomNo, roomNo));

		if(boardroom != null){
			roomId = boardroom.getPkid();
		}

		//获取websocket配置
		WebSocketConfig webSocketConfig = webSocketConfigService.findRoomWebSocketConfig(roomId);

		if (webSocketConfig == null) {
			return fail("未获取到websocket配置");
		}

		//拼装为socket信息后返回
		return new ResultBean(SystemWebsocketResponse.generteWebsocketInfo(webSocketConfig));
	}

	/**
	 * 发送短信验证码
	 * 按照指定的类型发送相应的短信
	 * @author chenjiacheng
	 * @since 2020/7/10 14:18
	 * @param phone
	 * @param type 短信信息类型 {@link com.deskmedia.enumer.SendSmsType}
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("sendSmsCode")
	public ResultBean sendSms(String phone, Integer type) {

		if (StrUtil.isBlank(phone)) {
			return fail("请输入手机号");
		}

		if(type == null){
			return fail("发送短信信息类型不能为空");
		}


		//生成验证码
		String verifyCode = RandomUtil.randomNumbers(ConstKit.VERIFY_CODE_SIZE);

		SendSmsType sendSmsType = EnumInfoUtils.getEnumByValue(type, SendSmsType.class);

		switch (sendSmsType){

			case userLogin:{
				aliyunSmsService.sendUserLoginMsg(phone, verifyCode);
				break;
			}

			case bindPhone:{
				aliyunSmsService.sendBindPhoneMsg(phone, verifyCode);
				break;
			}

			default:{
				return fail("发送失败，未知的短信信息类型");
			}
		}

		//缓存验证码，后续验证使用
		CacheUtils.putVerifyCode(cacheManager, phone, verifyCode);

		return ok();
	}

	/**
	 * 发送邮箱验证码
	 * 按照指定的类型发送相应的邮件
	 * @author chenjiacheng
	 * @since 2020/7/10 14:18
	 * @param email
	 * @param type 邮箱信息类型 {@link com.deskmedia.enumer.SendEmailType}
	 * @return com.deskmedia.base.ResultBean
	 */
	@PostMapping("sendEmailCode")
	public ResultBean sendEmailCode(String email, Integer type) {

		if (StrUtil.isBlank(email)) {
			return fail("请输入邮箱");
		}

		if(type == null){
			return fail("发送邮箱信息类型不能为空");
		}


		//生成验证码
		String verifyCode = RandomUtil.randomNumbers(ConstKit.VERIFY_CODE_SIZE);

		SendEmailType sendEmailType = EnumInfoUtils.getEnumByValue(type, SendEmailType.class);

		switch (sendEmailType){

			case bindEmail:{
				emailService.sendBindEmailCode(email, verifyCode);
				break;
			}

			default:{
				return fail("发送失败，未知的邮箱信息类型");
			}
		}

		//缓存验证码，后续验证使用
		CacheUtils.putVerifyCode(cacheManager, email, verifyCode);

		return ok();
	}


	@PostMapping("rolePermiss")
	public ResultBean rolePermiss(@RequestBody SystemRolePermissRequest request){

		List<SystemRolePermissResponse> responses = new ArrayList<>();

		if(StrUtil.isBlank(request.getRoleId())){
			return fail("请输入角色id");
		}

		User currSysUser = SystemContextHelper.getContextUser();

		Role role = roleService.getById(request.getRoleId());
		Set<String> roleCodes = Collections.singleton(role.getCode());
		if(role == null){
			return fail("未获取到角色信息");
		}
		// 1.3 获得菜单列表
		Set<String> menuIds = roleMenuService.getRoleMenuListByRoleId(Collections.singleton(request.getRoleId()));
		if (CollectionUtil.isEmpty(menuIds)) {
			return fail("未获取到角色cia");
		}
		MenuDTO menuDTO = new MenuDTO();
		menuDTO.setMenuIds(menuIds);
		menuDTO.setStatus(MenuStatusEnum.available.getValue());
		List<Menu> menuList = menuService.getMenuList(menuDTO);
		Set<String> permissionList = menuList.stream().map(Menu::getPermission).filter(permission -> !permission.isEmpty()).collect(Collectors.toSet());
		return new ResultBean(AuthConvert.INSTANCE.convert(currSysUser, roleCodes, permissionList, menuList));
	}

	@GetMapping("test")
	public String test() {

		return "false";
	}

	@RequestMapping("/time")
	public ResultBean systemTime(){
		long l = System.currentTimeMillis();
		return ok(l);
	}

	@PostMapping("findUploadUrl")
	public ResultBean findUploadUrl() {
		return new ResultBean(uploadUrl);
	}




	/**
	 * 获取业务参数配置
	 * @param request
	 * @return com.deskmedia.base.ResultBean
	 * @author chenjc
	 * @date 2024/3/28 14:20
	 */
	@PostMapping("businessParamConfigs")
	public ResultBean businessParamConfigs(@RequestBody SystemBusinessParamConfigsRequest request) {
		String businessId = request.getBusinessId();
		List<String> configNos = request.getConfigNos();

		if(BaseEntity.invalidPrimaryKey(businessId)){
			return fail("请输入业务id");
		}

		if(CollUtil.isEmpty(configNos)){
			return fail("请输入要查询的配置项编号");
		}

		List<ParamConfigBusiness> roomConfigList = paramConfigBusinessService.findList(businessId, configNos);
		//转为响应结构
		List<SystemBusinessParamConfigsResponse> responses = roomConfigList.parallelStream().map(SystemBusinessParamConfigsResponse::entity).collect(Collectors.toList());
		return ok(responses);
	}


	/**
	 * 获取语音识别ws地址
	 */
	@PostMapping("voiceWs")
	public ResultBean voiceWs(@RequestBody SystemBusinessParamConfigsRequest request) {
		String businessId = request.getBusinessId();
		if(BaseEntity.invalidPrimaryKey(businessId)){
			return fail("请输入业务id");
		}

		//根据编号获取配置项
		return ok().setData(paramConfigBusinessService.findValueOrEnumDefault(businessId,TenantParamConfig.SPEECH_RECOGNITION_WSURL));
	}

	@PostMapping("getConfig")
	public ResultBean getConfig(@RequestBody JSONObject params) {

		String configNo = params.getString("configNo");

		if(StrUtil.isBlank(configNo)){
			return fail("请输入要查询的配置项编号");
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

	@PostMapping("getConfigList")
	public ResultBean getConfigList(@RequestBody JSONObject params) {

		JSONArray jsonArray = params.getJSONArray("configNoList");
		List<String> configNoList = jsonArray.toJavaList(String.class);

		if(CollUtil.isEmpty(configNoList)){
			return fail("请输入要查询的配置项编号");
		}
		Set<String> hashSet = new HashSet<>(configNoList);
		//获取业务id获取指定的配置
		List<ParamConfigSystem> paramConfigBusinessList = paramConfigSystemService.findList(hashSet);
		JSONObject configJson = new JSONObject();
		if(CollUtil.isNotEmpty(paramConfigBusinessList) && paramConfigBusinessList.get(0) != null){
			ParamConfigSystem paramConfigBusiness = paramConfigBusinessList.get(0);
			configJson = ParamConfigSystem.entityBackendJson(paramConfigBusiness, uploadUrl);
		}

		//返回数据
		return new ResultBean(configJson);
	}
}
