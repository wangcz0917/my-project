package com.deskmedia.enumer;

import com.deskmedia.base.BaseEnum;

public enum OfflinePageType {

    node("node", "终端离线页面", "nodePageVersion"),
    doorplate("doorplate", "门牌离线页面", "doorplatePageVersion"),
    bigscreen("bigscreen", "大屏离线页面", "bigscreenPageVersion");


    private String value;
    private String description;
    private String versionKey;


    OfflinePageType(String value, String description, String versionKey) {
        this.value = value;
        this.description = description;
        this.versionKey = versionKey;
    }

    public String getValue() {
        return value;
    }

    public OfflinePageType setValue(String value) {
        this.value = value;
        return this;
    }

    public String getdescription() {
        return description;
    }

    public void setdescription(String description) {
        this.description = description;
    }

    public String getVersionKey() {
        return versionKey;
    }

    public void setVersionKey(String versionKey) {
        this.versionKey = versionKey;
    }

    public static OfflinePageType getByValue(String value){

        for (OfflinePageType offlinePageType : OfflinePageType.values()) {
            if(offlinePageType.value.equals(value)){
                return offlinePageType;
            }
        }
        return null;
    }
}
