package com.deskmedia.base;

import cn.hutool.core.util.StrUtil;
import com.alibaba.ttl.TransmittableThreadLocal;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.system.service.WebSocketConfigService;
import com.deskmedia.socket.SocketSend;
import com.deskmedia.utils.IPAdrressUtil;
import com.deskmedia.utils.JwtUtils;
import com.deskmedia.utils.StringUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Calendar;

/**
 * Created with IntelliJ IDEA.
 * Description: 接口控制层基础类
 *
 * @Author:chenjiacheng
 * @Date: 10:14
 */
public class BaseApi {

    private static final Logger logger = LoggerFactory.getLogger(BaseApi.class);

    @Value("${upload.url}")
    public String uploadUrl;
    @Value("${upload.root}")
    public String uploadRoot;


    //当前访问授权信息
    protected static final ThreadLocal<AuthInfo> authInfo = new TransmittableThreadLocal<>();
    //当前访问授权码
    protected static final ThreadLocal<String> authCode = new TransmittableThreadLocal<>();


    @Autowired
    private WebSocketConfigService webSocketConfigService;

    @Autowired
    private UserService userService;

    @ModelAttribute
    public void init(HttpServletRequest request) {
        logger.info("请求接口：{}，请求ip：{}，请求处理类：{}", request.getRequestURI(), IPAdrressUtil.getIpAdrress(request), this.getClass().getCanonicalName());
        authCode.set(request.getHeader(ConstKit.HEADER_AUTH_CODE));
        authInfo.set(getAuthInfo());
    }

    /**
     * 当前授权设备信息
     *
     * @return
     */
    public AuthInfo getAuthInfo() {

        RequestAttributes requestAttributes = RequestContextHolder.currentRequestAttributes();
        HttpServletRequest request = ((ServletRequestAttributes) requestAttributes).getRequest();

        if (StrUtil.isEmpty(authCode.get())) {
            return null;
        }

        return JwtUtils.decode(authCode.get(), AuthInfo.class);
    }

    public User getCurrentUser() {
        AuthInfo authInfo = BaseApi.authInfo.get();
        String userId = authInfo.getUserId();
        return userService.getById(userId);
    }


    /**
     * 更新当前授权设备信息
     *
     * @return
     */
    public synchronized String updateAuthInfo(Object authInfo) {

        authCode.set(JwtUtils.encode(authInfo));

        return authCode.get();
    }


    protected ResultBean ok() {
        return ok(ConstKit.SUCCESS_MSG);
    }

    protected ResultBean ok(String msg) {
        return ok(msg, null);
    }

    protected ResultBean ok(Object object) {
        return ok(ConstKit.SUCCESS_MSG, object);
    }

    protected ResultBean ok(String msg, Object object) {
        return new ResultBean(ConstKit.SUCCESS, msg, object, authCode.get());
    }

    protected ResultBean fail() {
        return fail(ConstKit.FAIL_MSG);
    }

    protected ResultBean fail(String msg) {
        return fail(msg, null);
    }

    protected ResultBean fail(Object object) {
        return fail(ConstKit.FAIL_MSG, object);
    }

    protected ResultBean fail(String msg, Object object) {
        return new ResultBean(ConstKit.FAIL, msg, object, authCode.get());
    }


    /**
     * 服务端发送简单的websocket命令
     * 封装一些通用操作
     *
     * @param webSocketConfig
     * @param socketCommand
     * @return void
     * @author chenjiacheng
     * @since 2020/7/11 11:08
     */
    protected void sendWebSocketSimpleCommand(WebSocketConfig webSocketConfig, String socketCommand) {

        if (webSocketConfig == null) {
            logger.warn("服务端发送websocket命令，发送失败，指定websocket配置为NULL");
            return;
        }
        // 请求的websocket地址
        String address = webSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == webSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = webSocketConfig.getInternalAddress();
        }
        String finalAddress = address;
        // 发送命令
        new Thread(() -> SocketSend.sendSimple(finalAddress, socketCommand)).start();
    }


    /**
     * 服务端发送简单的websocket命令
     * 封装一些通用操作
     *
     * @param meetingId
     * @param socketCommand
     * @return void
     * @author chenjiacheng
     * @since 2020/7/11 11:08
     */
    protected void sendWebSocketSimpleCommand(String meetingId, String socketCommand) {

        //获取websocket配置
        WebSocketConfig defaultWebSocketConfig = webSocketConfigService.findRoomWebSocketConfigByMeetingId(meetingId);

        if (defaultWebSocketConfig == null) {
            logger.warn("服务端发送websocket命令，发送失败，未获取到默认websocket配置");
            return;
        }

        // 请求的websocket地址
        String address = defaultWebSocketConfig.getAddress();
        // 判断是否开启了内部ip地址配置
        if (ConstKit.DEFAULT_TYPE_ONE == defaultWebSocketConfig.getIsOpenInternalAddress()) {
            // 是开启则获取内部的websocketIP地址
            address = defaultWebSocketConfig.getInternalAddress();
        }
        String finalAddress = address;
        // 发送命令
        new Thread(() -> SocketSend.sendSimple(finalAddress, socketCommand)).start();
    }

    /**
     * 验证客户端接口所传参数是否正确，前八位用于补充计算，当前年月转字符是否相同（内部使用，第三方接口请勿使用）
     * 加密方法不外传，外传影响安全性
     * @param pass
     * @return
     */
    public boolean validateEncryKey(String pass){
        //先判断文字规则
        if(StringUtil.isEmpty(pass) || pass.length()>40){
            return false;
        }
        try{
            //去除前八位(最小为8)
            int cut = 8;
            //取随机数
            String pass0 = pass.substring(0,cut+1);
            //去除位数
            pass = pass.substring(cut);
            //获取年月日
            String pass1 = getDateCode(0,pass0);
            String pass2 = getDateCode(1,pass0);
            String pass3 = getDateCode(-1,pass0);
            //跨一天为正常现象
            return pass1.equals(pass) || pass2.equals(pass) || pass3.equals(pass);
        }catch (Exception err){
            return false;
        }
    }
    //获取加密值
    public static String getDateCode(int day,String randomCode){
        //获取当前日期
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DATE,day);
        //获取年月日
        String charStr = "" + calendar.get(Calendar.YEAR) + (calendar.get(Calendar.MONTH)+1) + calendar.get(Calendar.DATE);
        //获取ascii
        StringBuilder result = new StringBuilder();
        byte[] bytes = charStr.getBytes();
        for (int i = 0; i < bytes.length; i++) {
            int fix;
            if(i%2 == 0){
                fix = 1;
            }else {
                fix = -1;
            }
            int s = randomCode.charAt(i);
            int c1 = (i==0)?s:i;
            int c2 = ((char)bytes[i]==0)?s:(char)bytes[i];
            result.append(bytes[i]+Math.abs(fix*c1*c2));
        }
        return result.toString();
    }

    public static void removeThreadLocal(){
        authInfo.remove();
        authCode.remove();
    }
}
