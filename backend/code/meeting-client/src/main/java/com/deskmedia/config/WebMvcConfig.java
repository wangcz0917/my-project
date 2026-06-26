package com.deskmedia.config;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.serializer.ValueFilter;
import com.alibaba.fastjson.support.config.FastJsonConfig;
import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;
import com.deskmedia.auth.interceptor.*;
import com.deskmedia.base.ConstKit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: MVC配置
 *
 * @Author:chenjiacheng
 * @Date: 9:27
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${upload.root}")
    private String uploadRoot;


    /**
     * Created with IntelliJ IDEA.
     * Description: 注册拦截器
     *
     * @Author:chenjiacheng
     * @Date: 9:25
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new UserInterceptor()).addPathPatterns("/**")
                //忽略会控静态文件
                .excludePathPatterns("/meetingcontrol/**")
                //忽略门牌
                .excludePathPatterns("/doorplatetouch/**")
                // 忽略预约门牌
                .excludePathPatterns("/appointDoorplate/**")
                // 忽略国产无纸化门牌
                .excludePathPatterns("/appointDoorplateDomestic/**")
                .excludePathPatterns("/budgetDoorplate/**")
                //排除设备接口
                .excludePathPatterns("/device/**")
                .excludePathPatterns("/device/user/getDeviceLoginQrCode")
                .excludePathPatterns("/admin/**")
                //排除微信接口
                .excludePathPatterns("/wx/**")
                //忽略国产客户端版本信息接口
                .excludePathPatterns("/elevator/client/blientVersion")
                .excludePathPatterns("/elevator/bigScreenApi/blientVersion")
                .excludePathPatterns("/offline/test")
                //忽略静态文件
                .excludePathPatterns("/pad/**")
                .excludePathPatterns("/static_new/**")
                //忽略申请授权接口
                .excludePathPatterns("/node/auth")
                //忽略pad借阅接口的登录接口
                .excludePathPatterns("/user/manageLogin")
                // 忽略获取身份信息接口
                .excludePathPatterns("/borrowReturn/beforeborrow/userInfo")
                .excludePathPatterns("/notice/door")
                //忽略授权接口
                .excludePathPatterns("/static/**","/images/**","/UploadFile/**")
                .excludePathPatterns("/static_new/**","/js/**","/az_plugins/**")
                .excludePathPatterns("/node/apply")
                //忽略系统相关接口
                .excludePathPatterns("/error/**")
                //忽略大屏相关接口
                .excludePathPatterns("/bigScreenApi/**")
                //忽略预约门牌获取会议中数据参数配置接口
                .excludePathPatterns("/appointDoorplateApi/getConfiguration")
                //忽略预约门牌获取会议信息与议题信息接口
                .excludePathPatterns("/appointDoorplateApi/getMeetingAndTopicInfo")
                //忽略门牌相关请求
                .excludePathPatterns("/roomplate/**")
                //忽略标准版相关接口
                .excludePathPatterns("/standard/**")
                .excludePathPatterns("/standard_mulit/**")
                .excludePathPatterns("/standard_screen/**")
                //忽略门牌相关静态资源
                .excludePathPatterns("/touch/**")
                //忽略微信及小程序相关接口
                .excludePathPatterns("/wecaht/server/**")
                .excludePathPatterns("/wechat/miniapp/user/login")
                .excludePathPatterns("/wechat/miniapp/user/qyLogin")
                .excludePathPatterns("/wechat/miniapp/user/info")
                .excludePathPatterns("/wechat/miniapp/user/qyUserInfo")
                .excludePathPatterns("/wechat/miniapp/user/account/bind")
                .excludePathPatterns("/wechat/miniapp/user/phone/bind")
                //忽略钉钉接口相关验证
                .excludePathPatterns("/dingApi/callback/*")
                .excludePathPatterns("/wechat/miniapp/doorplateQrLogin")

                //忽略导览屏相关资源文件
                .excludePathPatterns("/guide/**")

                //开放swagger文档
                .excludePathPatterns("/swagger-ui.html","/webjars/**","/swagger-resources/**","/v2/**")
                .excludePathPatterns("/system/**")
                // 升降机接口忽略配置
                //忽略授权接口
                .excludePathPatterns("/elevator/auth/**")
                .excludePathPatterns("/elevator/auth")
                .excludePathPatterns("/page")
                .excludePathPatterns("/error")
                // 忽略服务器时间请求
                .excludePathPatterns("/elevator/client/systemTime")
                // 忽略获取所有终端类型的请求
                .excludePathPatterns("/elevator/node/getClientTypes")
                //忽略资源文件
                .excludePathPatterns("/UploadFile/**")
                //忽略资源文件
                .excludePathPatterns("/elevator/UploadFile/**")
                //忽略大屏客户端授权接口
                .excludePathPatterns("/elevator/bigScreenApi/auth")
                //忽略大屏客户端申请接入接口
                .excludePathPatterns("/elevator/bigScreenApi/apply")
                // 忽略大屏LOGO
                .excludePathPatterns("/elevator/bigScreenApi/logo")
                // 忽略大屏模板
                .excludePathPatterns("/elevator/bigScreenApi/screen")
                // 忽略人脸接口请求
                .excludePathPatterns("/face/**")
                // 忽略大屏背景
                .excludePathPatterns("/elevator/bigScreenApi/downloadBigScreen")
                // 忽略大屏背景
                .excludePathPatterns("/elevator/bigScreenApi/imagePath")
                //忽略茶水间相关请求
                .excludePathPatterns("/elevator/tearoom/**")
                // 忽略门牌相关请求
                .excludePathPatterns("/elevator/roomplate/**")
                // 忽略导览屏相关请求
                .excludePathPatterns("/elevator/navigation/**")
                //忽略中船相关请求
                .excludePathPatterns("/elevator/chinaShipApi/**")
                //忽略候会室相关请求
                .excludePathPatterns("/elevator/waittingroom/**")
                //忽略JS
                .excludePathPatterns("/js/**")
                //忽略PAD中控静态请求
                .excludePathPatterns("/pad/**")
                // 忽略新增加的PAD中控静态请求
                .excludePathPatterns("/controlPad/**")
                //忽略简易版客户端静态请求
                .excludePathPatterns("/EasyWeb_V2/**")
                //忽略静态图片
                .excludePathPatterns("/Fifteen/**")
                //忽略升降机访问的静态图片地址
                .excludePathPatterns("/elevator/Fifteen/**")
                //忽略大屏静态文件
                .excludePathPatterns("/bigscreen/**")
                //忽略茶水间静态文件
                .excludePathPatterns("/tearoom/**")
                //忽略门牌访问的静态图片
                .excludePathPatterns("/images/blank.gif")
                //忽略候会室静态文件
                .excludePathPatterns("/await/**")
                //忽略获取webSocket接口
                .excludePathPatterns("/elevator/webSocketConfig/socketInfo")
                //忽略得到可以上传的文件格式接口
                .excludePathPatterns("/elevator/fileFormat/getUploadFormat")
                //忽略根据资料ID下载文件的接口
                .excludePathPatterns("/elevator/file/downloadTopicDatum")
                //忽略切图回调
                .excludePathPatterns("/elevator/slicing/slicingCallback")
                //忽略设备控制接口
                .excludePathPatterns("/elevator/deviceController/**")
                // 获取参数接口
                .excludePathPatterns("/elevator/paraConfig/getSourceAndValue")
                // 忽略获取主题的请求
                .excludePathPatterns("/elevator/client/theme")
                // 忽略客户端第一屏请求
                .excludePathPatterns("/elevator/client/image")
                // 忽略缓存配置
                .excludePathPatterns("/elevator/client/cache")
                // 忽略文件配置
                .excludePathPatterns("/elevator/client/deleteFile")
//                导出文件
                .excludePathPatterns("/elevator/client/CreateMeetingComment")
                .excludePathPatterns("/elevator/client/CreateMeetingVoice")
                .excludePathPatterns("/elevator/client/CreateMeetingBulletin")
                // 忽略授权信息请求
                .excludePathPatterns("/elevator/client/authInfo")
                // 忽略获取前屏的请求
                .excludePathPatterns("/elevator/client/downloadBeforeScreen")
                // 忽略配置请求
                .excludePathPatterns("/elevator/paraConfig/getValueList")

                .excludePathPatterns("/elevator/topicUser/attendUsers")
//                 忽略简报组静态文件
                .excludePathPatterns("/bulletin/**")
                // 忽略席小媒的请求
                .excludePathPatterns("/elevator/xxmAi/**")
                // 忽略会议室请求
                .excludePathPatterns("/elevator/boardroom/info")
                //忽略切图回调请求
                .excludePathPatterns("/slicing/slicingCallback")
                //忽略安卓接口
                .excludePathPatterns("/android/**")
                // 忽略保存设备状态数据
                .excludePathPatterns("/node/saveEquMonitoring")
                // 忽略保存设备状态中的网络状态
                .excludePathPatterns("/node/updateEquMonitoringNetwork")
                // 获取mqtt服务器配置
                .excludePathPatterns("/mqtt/findMqttConfig")

                // 用户登录
                .excludePathPatterns("/user/login")
                //钉钉免登
                .excludePathPatterns("/user/dingFreeLogin")
                // 用户人脸识别
                .excludePathPatterns("/user/face/discern")
                // 用户人脸识别照列表
                .excludePathPatterns("/user/face/list")
                // 更新用户人脸库状态
                .excludePathPatterns("/user/updateFaceStatus")
                .excludePathPatterns("/log/uploadLog")
                //排除客户端接口
                .excludePathPatterns("/client/**")


        ;


    }


    @Bean
    @Primary
    public HttpMessageConverters fastJsonHttpMessageConverters() {
        //1、定义一个convert转换消息的对象
        FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
        //2、添加fastjson的配置信息
        FastJsonConfig fastJsonConfig = new FastJsonConfig();

        fastJsonConfig.setSerializeFilters((ValueFilter) (o, s, source) -> {

            if (source == null) {
                return "";
            }
            if (source instanceof Date) {

                return DateUtil.format(((Date) source), ConstKit.DEFAULT_DATE_SECOND_FORMAT);
            }
            return source;
        });
        //2.1 处理中文乱码问题
        List<MediaType> fastMediaTypes = new ArrayList<>();
        fastMediaTypes.add(MediaType.APPLICATION_JSON_UTF8);
        fastConverter.setSupportedMediaTypes(fastMediaTypes);
        //3、在convert中添加配置信息
        fastConverter.setFastJsonConfig(fastJsonConfig);
        //4、将convert添加到converters中
        HttpMessageConverter<?> converter = fastConverter;
        return new HttpMessageConverters(converter);
    }


}
