package com.deskmedia.init;


import com.deskmedia.exception.OtherException;
import com.deskmedia.vo.HCNetSDK;
import com.sun.jna.Native;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class DoorInit {

    public static HCNetSDK hCNetSDK;
    /**
     * 用户句柄
     */
    public static int lUserID = -1;

    /**
     * 设备字符集
     */
    public static int iCharEncodeType = 0;

    public static String path;
    public static String ip ;
    public static short port ;
    public static String hkName;
    public static String hkPassword ;

    /**
     * @Description 初始化参数
     * @Param
     * @return
     * @Author chenxl
     * @Date 2021/6/23 18:32
     */
    public static void initParems(String path1, String ip1, short port1, String hkName1, String hkPassword1){
        path=path1;
        ip=ip1;
        port=port1;
        hkName=hkName1;
        hkPassword=hkPassword1;
    }
    /**
     * 海康SDK初始化
     *
     * @return void
     * @author liaowt
     * @date 2021/6/21 15:46
     **/
    public static void init() {
        //本地库文件地址
        if (lUserID != -1){
            return;
        }
    //        TODO SDK位置读取
        hCNetSDK = (HCNetSDK) Native.loadLibrary(path, HCNetSDK.class);
        hCNetSDK.NET_DVR_Init();
        try {
            // 登录
           while (true){
            login(ip, port, hkName, hkPassword);
            if (lUserID != -1){
                break;
               }
           }
        } catch (Exception e) {
            throw new OtherException("登录门禁系统出错");
        }

    }


    /**
     * 登录
     *
     * @param ip         192.168.19.161
     * @param port       8000
     * @param hkName     admin
     * @param hkPassword xm123456
     * @return void
     * @author liaowt
     * @date 2021/6/21 16:08
     **/
    public static void login(String ip, short port, String hkName, String hkPassword) throws Exception {
        //注册
        HCNetSDK.NET_DVR_USER_LOGIN_INFO mStrLoginInfo = new HCNetSDK.NET_DVR_USER_LOGIN_INFO();//设备登录信息

        mStrLoginInfo.sDeviceAddress = new byte[HCNetSDK.NET_DVR_DEV_ADDRESS_MAX_LEN];
        System.arraycopy(ip.getBytes(), 0, mStrLoginInfo.sDeviceAddress, 0, ip.length());

        mStrLoginInfo.sUserName = new byte[HCNetSDK.NET_DVR_LOGIN_USERNAME_MAX_LEN];
        System.arraycopy(hkName.getBytes(), 0, mStrLoginInfo.sUserName, 0, hkName.length());

        mStrLoginInfo.sPassword = new byte[HCNetSDK.NET_DVR_LOGIN_PASSWD_MAX_LEN];
        System.arraycopy(hkPassword.getBytes(), 0, mStrLoginInfo.sPassword, 0, hkPassword.length());

        mStrLoginInfo.wPort = port;
        mStrLoginInfo.bUseAsynLogin = false; //是否异步登录：0- 否，1- 是
        mStrLoginInfo.write();

        HCNetSDK.NET_DVR_DEVICEINFO_V40 mStrDeviceInfo = new HCNetSDK.NET_DVR_DEVICEINFO_V40();//设备信息
        lUserID = hCNetSDK.NET_DVR_Login_V40(mStrLoginInfo, mStrDeviceInfo);
        if (lUserID == -1) {
            throw new Exception("登录失败，错误码为" + hCNetSDK.NET_DVR_GetLastError());
        } else {
            log.info("海康门禁主机登录成功,ip端口号为: {}:{}",ip,port );
            iCharEncodeType = mStrDeviceInfo.byCharEncodeType;

        }
    }
}
