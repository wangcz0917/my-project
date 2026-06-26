
// 会议室配置
var RoomEnum = [
    /** 文件水印配置 */
    "FILE_WATERMARK",
    /** 桌牌线程数配置 */
    "TABLE_CARD_THREAD_NUMBER",
    /** 中控控制开关*/
    "CENTER_CONTROL_SWITCH",
    /** 推流配置*/
    "PUSH_STREAM",
    /** 远程信号*/
    "REMOTE_SIGNAL",
    /** 云盘wifi配置*/
    "CLOUD_DISK_WIFI",
    /** 升降命令类型配置*/
    "LIFTING_COMMAND_TYPE",
    /** 启用条形码配置*/
    "ENABLE_BAR_CODING",
    /** 启用文件发送邮件*/
    "ENABLE_FILE_SEND_EMAIL",
    // WiFi白名单
    "WIFI_WHITE_LIST",
    // 电子围栏配置
    "ELECTRONIC_FENCE_LIST",
    // 电子围栏版本配置
    "ELECTRONIC_FENCE_VERSION",
]

// 会议配置
var MeetingEnum = [
    /** 会议单位：会议模式、议题模式 */
    "MEETING_UNIT",
    /** 登入方式：指纹、人脸、账号密码、直接 */
    "LOGIN_METHOD",
    /** 计时器配置：同屏或者协同的时候是否显示汇报时间倒计时 */
    "SHOW_TIMER",
    /** 文件水印配置：开启 */
    "ENABLE_FILE_WATERMARK",
    /** 启用资料查看权限：启动，上传资料就可以选择对应人员查看对应资料 */
    "ENABLE_FILE_AUTHORITY",
    /** 启动会议自动开关：开启，会议到时间自动开启，到结束时间就自动结束 */
    "ENABLE_AUTO_OPEN_CLOSE",
    /** 电子围栏监控 0:开启，1：关闭，-1：功能关闭 */
    "ENABLE_ELECTRONIC_FENCE",
    /** 启动自动删除离线文件开关：开启删除离线文件开关，会议结束或者退出无纸化系统会自动删除会议文件，在进去系统的时候也要进行判断此会议是否结束，如果结束也要自动删除 */
    "ENABLE_CLEAR_OFFLINE_FILE",
    /** 禁止文件下载开关：如果启动，在上传文件的时候可以选择文件是否离线查看 */
    "DISABLE_FILE_DOWNLOAD",
    /** 启用二级密码验证 */
    "ENABLE_SECOND_LEVEL_PASS",
    /** 来宾名称配置：配置来宾显示名称，默认”来宾“ */
    "GUEST_NAME",
    /** pad主题 */
    "THEME_PAD",
    /** 大屏主题 */
    "THEME_BIGSCREEN",
    /** 升降器主题 */
    "THEME_ELEVATOR",
    /** 参会密码 */
    // "MEETING_PASSWORD",
    // 文件保存方式
    "DATUM_SAVE_METHOD",
    // 文件加密方式
    "DATUM_ENCRYPT_CONFIG"
]

// 企业租户配置
var CompanyEnum = [
    /** 终端数量配置（终端最大数量限制）*/
    "NODE_NUMBER",
    /** 微信公众号配置 */
    "WECHAT_PUBLIC_CONFIG",
    /** 微信小程序配置 */
    "WECHAT_MINIAPP_CONFIG",
    /** 企业微信应用配置 */
    "WECOM_APPLICATION_CONFIG",
    /** 钉钉应用配置 */
    "DINGDING_APPLICATION_CONFIG",
    /** 电子白板背景图 */
    "WHITE_BOARD_BACKGROUND",
    // 启用电子围栏
    "ENABLE_ELECTRONIC_FENCE",
    // 启用会议室WiFi管理
    "ENABLE_WIFI_WHITE_LIST",
    // 鸿蒙平板定时开机
    "DEVICE_HARMONY_PAD_TIMING_POWERON",
    // 荣耀平板定时开机
    "DEVICE_HONOR_PAD_TIMING_POWERON",
    // 联想平板定时开机
    "DEVICE_LENOVO_PAD_TIMING_POWERON",
    // 联想平板定时关机
    "DEVICE_LENOVO_PAD_TIMING_POWEROFF",
    // 平板壁纸
    "DEVICE_PAD_WALLPAPER_IMAGE",
    // 平板屏保
    "DEVICE_PAD_SCREENSAVERS_IMAGE",
    // 设备启动背景图
    "APP_LAUNCH_BACKGROUND_IMG",
    // logo
    "TENANT_LOGO_CONFIG",
    // 网站浏览配置
    "WEBSITE_BROWSER_CONFIG",
    // 门牌人脸相似度配置
    "USER_FACE_SIMILARITY",
    // 门牌登录配置
    "DOOR_PLATE_LOGIN_METHOD",
    // 语音识别
    "ENABLE_SPEECH_RECOGNITION",
]

// 系统配置
var SystemEnum = [
    /** 电子围栏提示框 */
    "BLUETOOTH_DIALOG",
    /** 手机端首页地址 */
    "MOBILE_APPLICATION_INDEX",
    /** 大屏换行符*/
    "BIGSCREEN_LINEBREAK",
    /** 用户等级配置*/
    "USER_LEVEL_CONFIG",
    /** 系统等级配置*/
    "SYSTEM_LEVEL_CONFIG",
    /** 启用系统等级开关*/
    "SYSTEM_LEVEL_SWITCH",
    /** 系统密级*/
    "SYSTEM_LEVEL",
    /** 会议等级配置*/
    "MEETING_LEVEL_CONFIG",
]

var ConfigEnum = {
    RoomEnum,
    MeetingEnum,
    CompanyEnum,
    SystemEnum
}

export default ConfigEnum;