package com.deskmedia.init;

import com.deskmedia.exception.OtherException;
import com.deskmedia.vo.HCNetSDK;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.IntByReference;
import static com.deskmedia.init.DoorInit.hCNetSDK;

public class DoorUtil {

    /**
     * 开门或关门
     * @author liaowt
     * @date 2021/6/21 15:44
     * @param lGatewayIndex  门禁序号，从1开始，-1表示对所有门进行操作
     * @param dwStaic  命令值：0-关闭，1-打开，2-常开，3-常关
     * @return java.lang.Boolean
     **/
    public static Boolean OpOrCl_Door(Integer lGatewayIndex, Integer dwStaic){
        DoorInit.init();
        return hCNetSDK.NET_DVR_ControlGateway(DoorInit.lUserID, lGatewayIndex, dwStaic);
    }

    /**
     * 门禁锁的状态
     * @author chenjh
     * @date 2021/7/14 15:44
     **/
    public static Integer getDoorStatus(){
        DoorInit.init();
        IntByReference ibrBytesReturned = new IntByReference(0);//获取IP接入配置参数
        HCNetSDK.NET_DVR_WORKSTATE_V30 m_strWorkState = new HCNetSDK.NET_DVR_WORKSTATE_V30();
        boolean getDVRConfigSuc = hCNetSDK.NET_DVR_GetDVRWorkState_V30(DoorInit.lUserID, m_strWorkState);
        getDVRConfigSuc = false;
        HCNetSDK.NET_DVR_ACS_WORK_STATUS_V50 m_strIpparaCfg = new HCNetSDK.NET_DVR_ACS_WORK_STATUS_V50();
        m_strIpparaCfg.write();
        Pointer lpIpParaConfig = m_strIpparaCfg.getPointer();
        getDVRConfigSuc = DoorInit.hCNetSDK.NET_DVR_GetDVRConfig(DoorInit.lUserID, HCNetSDK.NET_DVR_GET_ACS_WORK_STATUS_V50, 0,lpIpParaConfig, m_strIpparaCfg.size(),ibrBytesReturned);
        m_strIpparaCfg.read();
        if (getDVRConfigSuc != true)
        {
            throw new OtherException("获取门禁状态失败，错误码为" + hCNetSDK.NET_DVR_GetLastError());
        } else
        {
            return Integer.valueOf(m_strIpparaCfg.byDoorLockStatus[0]);
        }
    }

    /**
     * 门禁开锁后延迟关闭
     * @author chenjh
     *  @param time  1<time<255
     * @date 2021/7/14 15:44
     **/
    public static Boolean setDoorOpenDuration(byte time){
        DoorInit.init();
        IntByReference ibrBytesReturned = new IntByReference(0);//获取IP接入配置参数
        HCNetSDK.NET_DVR_WORKSTATE_V30 m_strWorkState = new HCNetSDK.NET_DVR_WORKSTATE_V30();
        boolean getDVRConfigSuc = hCNetSDK.NET_DVR_GetDVRWorkState_V30(DoorInit.lUserID, m_strWorkState);
        getDVRConfigSuc = false;
        HCNetSDK.NET_DVR_DOOR_CFG m_strIpparaCfg = new HCNetSDK.NET_DVR_DOOR_CFG();
        m_strIpparaCfg.write();
        Pointer lpIpParaConfig = m_strIpparaCfg.getPointer();
        getDVRConfigSuc = DoorInit.hCNetSDK.NET_DVR_GetDVRConfig(DoorInit.lUserID, HCNetSDK.NET_DVR_GET_DOOR_CFG, 1,lpIpParaConfig, m_strIpparaCfg.size(),ibrBytesReturned);
        m_strIpparaCfg.read();
        if (getDVRConfigSuc != true)
        {
            throw new OtherException("设置门禁失败，错误码为" + hCNetSDK.NET_DVR_GetLastError());
        }else{
            // 设置关门是否落锁 目前开起来不起作用
            m_strIpparaCfg.byEnableDoorLock  = 0;
            m_strIpparaCfg.byOpenDuration  = time;
            m_strIpparaCfg.write();
            lpIpParaConfig = m_strIpparaCfg.getPointer();
            getDVRConfigSuc = DoorInit.hCNetSDK.NET_DVR_SetDVRConfig(DoorInit.lUserID, HCNetSDK.NET_DVR_SET_DOOR_CFG, 1,lpIpParaConfig, m_strIpparaCfg.size());
            m_strIpparaCfg.read();
            if (getDVRConfigSuc != true)
            {
                throw new OtherException("设置门禁失败，错误码为" + hCNetSDK.NET_DVR_GetLastError());
            } else
            {
                return true;
            }
        }
    }

}
