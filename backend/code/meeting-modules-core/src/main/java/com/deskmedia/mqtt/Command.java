package com.deskmedia.mqtt;

import java.lang.reflect.Method;
import java.util.*;

/**
 * 指令 参数未使用的class枚举，是后台直接调用的，不能删除
 *
 * @author yuanlingxiang
 * @date 2023/3/23
 */
public class Command {
    /**
     * 空指代所有
     */
    public static final String COMMON_All = "";
    /**
     * 默认参数名
     */
    public static final String DEFAULT_KYE_RECORD = "param";
    /**
     * 默认参数值
     */
    public static final String DEFAULT_KYE_KEY = "key";
    /**
     * 默认参数值
     */
    public static final String DEFAULT_KYE_VALUE = "value";
    /**
     * 字符串true
     */
    public static final String TRUE = "true";
    /**
     * 字符串false
     */
    public static final String FALSE = "false";

    /**
     * --------------枚举消息指令名称开始--------------------
     * 在线状态
     */
    public static final String SYSTEM_STATUS = "status";
    /**
     * 设备控制
     */
    public static final String SYSTEM_MDM_CONTROL = "hemSetting";
    /**
     * 设备关机
     */
    public static final String MDM_ACTION_HEM_SHUT_DOWN_DEVICE = "hemShutdownDevice";
    /**
     * 设备重启
     */
    public static final String MDM_ACTION_HEM_REBOOT_DEVICE = "hemRebootDevice";

    /***
     * 设备系统时间
     */
    public enum SystemMDMSetTime {
        COMMAND("命令名称", "hemSetSysTime"),
        //long时间戳
        PARAM("参数名称", "time");
        public String name, key;

        SystemMDMSetTime(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 设备壁纸
     */
    public enum SystemSetWallpaper {
        COMMAND("命令名称", "setSysWallpaper"),
        //相对路径
        PARAM("参数名称", "path");
        public String name, key;

        SystemSetWallpaper(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 设备锁屏壁纸
     */
    public enum SystemSetLockWallpaper {
        COMMAND("命令名称", "setLockWallpaper"),
        //相对路径
        PARAM("参数名称", "path");
        public String name, key;

        SystemSetLockWallpaper(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 设备熄屏/亮屏
     */
    public enum SystemManageScreen {
        COMMAND("命令名称", "screenControl"),
        //1:熄屏；0:亮屏
        PARAM("参数名称", "flag");
        public String name, key;

        SystemManageScreen(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 快速打开第三方应用
     */
    public enum SystemLaunchApp {
        COMMAND("命令名称", "quickLaunchApp"),
        //包名（指令）
        PARAM("参数名称", "packageName");
        public String name, key;

        SystemLaunchApp(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 设置独占应用列表
     */
    public enum SystemTaskLockAppList {
        COMMAND("命令名称", "setTaskLockAppList"),
        //包名（指令）
        PARAM("参数名称", "appList");
        public String name, key;

        SystemTaskLockAppList(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 设置常驻应用列表
     */
    public enum SystemPersistentAppList {
        COMMAND("命令名称", "setPersistentAppList"),
        //包名（指令）
        PARAM("参数名称", "appList");
        public String name, key;

        SystemPersistentAppList(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 通知客户端授权/取消授权：0.授权，1.取消授权
     */
    public enum SystemNodeApplySend {
        COMMAND("命令名称", "nodeApply"),
        //包名（指令）
        PARAM("参数名称", "status"),
        PARAM2("参数名称", "mac");
        public String name, key;

        SystemNodeApplySend(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 通知客户端重新应用场景
     */
    public enum SystemSituationReload {
        COMMAND("命令名称", "situationReload"),
        //包名（指令）
        PARAM("参数名称", "load");
        public String name, key;

        SystemSituationReload(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 通知客户端重新修改场景
     */
    public enum SystemSituationUpdate {
        COMMAND("命令名称", "situationUpdate"),
        //包名（指令）
        PARAM("参数名称", "situationId");
        public String name, key;

        SystemSituationUpdate(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 通知客户端别名白名单
     */
    public enum SystemWhiteNotes {
        COMMAND("命令名称", "whiteBorrowNodes"),
        //包名（指令）
        PARAM("参数名称", "nodeIds");
        public String name, key;

        SystemWhiteNotes(String name, String key) {
            this.name = name;
            this.key = key;
        }

        public String getKey() {
            return key;
        }
    }

    /**
     * 通知刷新app应用列表的指令
     */
    public static final String MQTT_APP_RELOAD = "mqtt_app_reload";
    /**
     * 通知刷新文件列表的指令
     */
    public static final String MQTT_FILE_RELOAD = "mqtt_file_reload";
    /**
     * 通知刷新消息列表的指令
     */
    public static final String MQTT_MESSAGE_RELOAD = "mqtt_message_reload";
    /**
     * 通知客户端上报监控状态
     */
    public static final String MQTT_REFRESH_STATUS = "mqtt_refreshStatus";
    /**
     * --------------枚举消息指令名称结束--------------------
     * ----------------系统参数名开始-----------------------
     * 开启MQTT
     */
    //MQTT后端是否开启
    public static final String MQTT_OPEN = "mqtt_server_open";
    //MQTT服务器地址（协议+地址+端口号）
    public static final String MQTT_URL = "mqtt_server_url";
    //MQTT账号名称
    public static final String MQTT_USERNAME = "mqtt_server_userName";
    //MQTT密码
    public static final String MQTT_PASSWORD = "mqtt_server_password";
    //MQTT订阅主题，英文逗号分割(每个主题最后一位为?代表订阅当前主题下所有子主题，/后面代表子主题)
    public static final String MQTT_TOPICS = "mqtt_server_topics";
    //MQTT发送的PAD主题，不能使用通配符，需要明确发送对象
    public static final String MQTT_PAD_TOPICS = "mqtt_server_padTopic";
    //MQTT前端是否开启
    public static final String MQTT_OPEN2 = "mqtt_client_open";
    //集合
    public static final Set<String> PARA_NOS = new HashSet<>(Arrays.asList(MQTT_OPEN, MQTT_URL, MQTT_USERNAME, MQTT_PASSWORD, MQTT_TOPICS, MQTT_PAD_TOPICS, MQTT_OPEN2));

    //MQTT广播命令
    public static final String MQTT_SEND_CONFIG = "mqtt_send_config";
    //后端连接名称
    public static final String MQTT_SYSTEM_NAME = "SYSTEM";
    //前端连接名称
    public static final String MQTT_CLIENT_NAME = "CLIENT";

    /**
     * ----------------系统参数名结束-----------------------
     */
    //获取内部枚举类单个数据
    public static String findEnumValue(String enumObject, String enumKey) {
        Map<String, String> map = findEnumValueMap(enumObject);
        return map.get(enumKey);
    }

    //反射获取内部枚举类数据
    public static Map<String, String> findEnumValueMap(String enumObject) {
        Map<String, String> map = new HashMap<>();
        try {
            Class<?> nc = Class.forName(Command.class.getCanonicalName() + "$" + enumObject);
            if (nc == null) {
                return map;
            }
            Method getKey = nc.getMethod("getKey");
            Enum[] ens = (Enum[]) nc.getEnumConstants();
            for (Enum object : ens) {
                Object key = getKey.invoke(object);
                map.put(object.name(), key == null ? null : key.toString());
            }
            return map;
        } catch (Exception e) {
            return map;
        }
    }
}
