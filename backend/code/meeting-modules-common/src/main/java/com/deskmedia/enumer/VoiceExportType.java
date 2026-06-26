package com.deskmedia.enumer;

/**
 * 功能描述:
 * <导出文件类型>
 *
 * @Author: xupeng
 * @Date: 2020/10/31
 */
public enum VoiceExportType {
    voice("voicePath", "语音文件",".wav"),
    Comment("commentPath", "批注文件",".jpg"),
    ;

    String value;
    String name;
    String suffix;

    VoiceExportType(String value, String name,String suffix) {
        this.value = value;
        this.name = name;
        this.suffix = suffix;
    }

    public String getValue() {
        return value;
    }

    public VoiceExportType setValue(String value) {
        this.value = value;
        return this;
    }

    public String getName() {
        return name;
    }

    public VoiceExportType setName(String name) {
        this.name = name;
        return this;
    }

    public String getSuffix() {
        return suffix;
    }

    public VoiceExportType setSuffix(String suffix) {
        this.suffix = suffix;
        return this;
    }
}
