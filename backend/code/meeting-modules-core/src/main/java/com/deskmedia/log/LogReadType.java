package com.deskmedia.log;

/**
 * Description: 阅读资料类型，用于记录日志
 * @author YangAoDi
 * @date 2019/4/26 17:27
 */
public enum LogReadType {
    /**
     * 打开资料
     */
    OPEN(1,"参会人员打开资料"),
    /**
     * 查看资料
     */
    VIEW(2,"参会人员查看资料"),
    /**
     * 播放视频
     */
    PLAY(3,"参会人员播放视频"),
    /**
     * 浏览图片
     */
    BROWSE(4,"参会人员浏览图片");


    private Integer code;
    private String value;

    private  LogReadType(Integer code,String value) {
        this.code = code;
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    /**
     * 根据code获取去value
     * @param code
     * @return
     */
    public static String getValueByCode(Integer code){
        for(LogReadType platformFree:LogReadType.values()){
            if(code.equals(platformFree.getCode())){
                return platformFree.getValue();
            }
        }
        return  null;
    }
}


