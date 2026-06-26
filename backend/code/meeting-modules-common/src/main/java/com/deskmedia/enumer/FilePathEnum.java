package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum FilePathEnum implements BaseEnum<String, String> {

    tenant_logo_path("租户LOGO图片存放路径", "/UploadFile/Tenant/Logo"),
    cut_img_path("切图存放路径", "/UploadFile/DaumFile"),
    cut_hemController_path("可立控文件存放路径", "/UploadFile/ControllerFile"),
    meeting_template_ico_path("模板图标存放路径", "/UploadFile/MeetingImg"),
    file_format_ico_path("文件格式图标", "/UploadFile/IconImg"),
    layout_template_path("前后屏模板图标", "/UploadFile/LayoutTemplate"),
    pad_background_image_path("壁纸图片路径", "/UploadFile/PadBackgroundImg/"),
    app_launch_background_path("应用启动背景图", "/UploadFile/AppLaunchBackground"),
    device_ico_path("设备图标存放地址", "/UploadFile/deviceIco"),
    meeting_minutes_store_path("所有会议纪要存放路径", "/UploadFile/Template/"),
    layout_template_preview_path("前后屏模板预览图", "/UploadFile/LayoutTemplate/Preview/"),
    layout_template_background_path("前后屏模板背景图", "/UploadFile/LayoutTemplate/Background/"),
    user_sign_path("人员签到图片存放路径", "/UploadFile/UserImg/Sign/"),
    navigation_ico_path("会议向导图标路径", "/UploadFile/Navigation"),
    user_avatar_path("用户头像地址", "/UploadFile/Avatar/"),
    node_layout_background("终端布局背景", "/UploadFile/NodeLayout/Background"),
    shout_type_file("呼叫类型图标以及提示音", "/UploadFile/ShoutType/"),
    meeting_package("会议打包相关信息临时存放地址", "/UploadFile/MeetingPackage"),
    white_board_background("电子白板背景路径", "/UploadFile/WhiteBoard"),
    minutes_template_img("纪要模板缩略图路径", "/UploadFile/MinutesTemplate"),

    uploadFile_task_topic_datumFile("任务议题文件存放路径", "/UploadFile/DaumFile/TaskTopicDatumFile"),
    offline_file("离线文件存放路径（静态页面、安卓客户端）", "/UploadFile/Offline"),


    face_filePath("人脸识别的文件地址", "/UploadFile/FaceFile/"),
    information_file("信息发布文件存放路径", "/UploadFile/InfoFile"),
    basic_device_icon_path("设备设施图标", "/UploadFile/BasicDeviceIcon"),
    license_store_path("激活码密钥文件存放路径", "/UploadFile/License"),
    license_public_keys_file_path("授权公钥文件", license_store_path.value + "/publicCerts.keystore"),
    license_private_keys_file_path("授权私钥文件", license_store_path.value + "/license.lic"),
    system_fonts_path("字体库目录", "/UploadFile/Fonts"),
    meeting_import_temp_path("会议导入临时目录", "/UploadFile/MeetingImport"),
    test4j_path("test4j工具语言数据文件", "/UploadFile/Test4j"),

    offline_node_page_path("终端离线资源文件", offline_file.getValue() + "/node.zip"),
    offline_bigscreen_page_path("大屏离线资源文件", offline_file.getValue() + "/bigscreen.zip"),
    offline_doorplate_page_path("门牌离线资源文件", offline_file.getValue() + "/doorplate.zip"),
    waitscreen_page_path("侯会屏离线资源文件", offline_file.getValue() + "/waitscreen.zip"),
    mobile_page_path("侯会屏离线资源文件", offline_file.getValue() + "/mobile.zip"),
    android_app_path("安卓客户端安装包", offline_file.getValue() + "/android.apk"),
    mobile_app_path("安卓手机端安装包", offline_file.getValue() + "/mobile_android.apk"),
    windows_app_path("windows客户端安装包", offline_file.getValue() + "/windows_app.zip"),
    windows_qt_app_path("windows客户端安装包（QT）", offline_file.getValue() + "/windows_qt_app.zip"),
    linux_app_path("linux客户端安装包", offline_file.getValue() + "/linux_app.zip"),
    bigscreen_app_path("大屏客户端安装包", offline_file.getValue() + "/bigscreen_app.zip"),
    doorplate_app_path("门牌客户端安装包", offline_file.getValue() + "/doorplate_app.apk"),

    vote_file_path("投票文件存放路径", "/UploadFile/Vote"),
    minutes_file_path("纪要模板图片存放路径", "/UploadFile/MinutesTemplate"),

    vote_import_template_path("投票模板存放目录", vote_file_path.getValue() + "/Template"),
    ;

    String value;
    String name;

    FilePathEnum(String name, String value) {
        this.name = name;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public FilePathEnum setValue(String value) {
        this.value = value;
        return this;
    }

    public String getName() {
        return name;
    }

    public FilePathEnum setName(String name) {
        this.name = name;
        return this;
    }

}