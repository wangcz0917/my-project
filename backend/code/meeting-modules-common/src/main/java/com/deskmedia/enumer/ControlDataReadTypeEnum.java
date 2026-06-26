package com.deskmedia.enumer;

/**
 * @Author shenyj
 * @Date 14:58 2019/4/17
 */
public enum ControlDataReadTypeEnum {
    /** 读取温湿度 */
    temperatureAndHumidity(1,"temperatureAndHumidity","010304"),
    /** 读取矩阵状态值 */
    matrixStatus(2,"matrixStatus","20417564696F2039362D2D3E30342C20"),
    /** 人感数据返回值*/
    HUMAN_FEELING(3,"人感","A5444D0004003402"),
    /** 窗帘*/
    WINDOW_STATUS(4,"windowStatus","55AAAA55"),;

    ControlDataReadTypeEnum(Integer code, String message,String feature) {
        this.code = code;
        this.message = message;
        this.feature = feature;
    }

    private Integer code;
    private String message;
    private String feature;

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getFeature() {
        return feature;
    }

    public void setFeature(String feature) {
        this.feature = feature;
    }
}
