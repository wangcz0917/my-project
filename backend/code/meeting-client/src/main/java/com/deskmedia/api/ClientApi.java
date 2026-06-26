package com.deskmedia.api;


import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.api.response.SystemVersionResponse;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * 客户端模块
 * @Author chenjiacheng
 * @Date 2019/7/1 10:27
 */
@RestController
@RequestMapping("client")
public class ClientApi extends BaseApi {

    @Autowired
    private ParamConfigSystemService paramConfigSystemService;

    /**
     * android平板客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "android平板客户端版本信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("pad/android")
    public ResultBean padAndroid() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.ANDROID_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * android手机客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "android手机客户端版本信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("mobile/android")
    public ResultBean mobileAndroid() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MOBILE_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * android门牌客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "android门牌客户端版本信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("doorplate/android")
    public ResultBean doorplateAndroid() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.DOORPLATE_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = Optional.ofNullable(fileVersionConfig.getPath()).filter(StrUtil::isNotBlank).map(e -> uploadUrl + e).orElse(null);

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * windows升降机客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "windows升降机客户端版本信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("elevator/windows")
    public ResultBean elevatorWindows() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.WINDOWS_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * windows升降机客户端版本信息（QT）
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "windows升降机客户端版本信息（QT）", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("elevator/windows/qt")
    public ResultBean elevatorWindowsQT() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.WINDOWS_QT_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * linux升降机客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @Log(title = "linux升降机客户端版本信息", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("elevator/linux")
    public ResultBean elevatorLinux() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.LINUX_APP_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }



    /**
     * PADV16苹果客户端版本信息
     * @Author chenjiacheng
     * @Date 2019/7/24 15:07
     * @param
     * @return com.deskmedia.base.ResultBean
     */
    @PostMapping("pad/ios")
    public ResultBean padIos() {

        return null;
    }

    /**
     * 终端离线资源
     * @param
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/11 11:26
     */
    @Log(title = "终端离线资源", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("node/page")
    public ResultBean nodePage() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.OFFLINE_NODE_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * 门牌离线资源
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/11 11:27
     */
    @Log(title = "门牌离线资源", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("doorplate/page")
    public ResultBean doorplatePage() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.OFFLINE_DOORPLATE_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * 大屏离线资源
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/11 11:27
     */
    @PostMapping("bigscreen/page")
    public ResultBean bigscreenPage() {
        //获取客户端版本信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.OFFLINE_BIGSCREEN_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * 侯会屏离线资源
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/11 11:27
     */
    @PostMapping("waitscreen/page")
    public ResultBean waitscreenPage() {
        //获取离线资源信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.WAITSCREEN_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }


    /**
     * 手机端离线资源
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/11 11:27
     */
    @PostMapping("mobile/page")
    public ResultBean mobilePage() {
        //获取离线资源信息
        SystemParamConfig.FileVersionConfig fileVersionConfig = JSONObject.parseObject(paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.MOBILE_PAGE_VERSION), SystemParamConfig.FileVersionConfig.class);
        //下载路径
        String url = uploadUrl + fileVersionConfig.getPath();

        return ok(new SystemVersionResponse(fileVersionConfig.getVersion().toString(), url));
    }

    /**
     * 测试网络正常接口 客户端每分钟请求一次接口，判断当前网络正常
     * @param
     * @return java.lang.String
     * @author yhb
     * @date 2019/11/4
     */
    @GetMapping("/testConnect")
    public ResultBean testConnect(){
        return ok();
    }

}
