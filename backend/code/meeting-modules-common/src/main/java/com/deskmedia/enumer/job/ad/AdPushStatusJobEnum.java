package com.deskmedia.enumer.job.ad;

public enum AdPushStatusJobEnum {
    /** 推送 */
    TS(0,"推送"),
    /** 撤回 */
    CH(1, "撤回");


    private final Integer code;
    private final String message;

    AdPushStatusJobEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
