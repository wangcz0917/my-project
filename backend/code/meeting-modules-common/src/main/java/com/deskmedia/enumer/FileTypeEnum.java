package com.deskmedia.enumer;

/**
 * 上传文件的contentType，为了解决文件直接无法在页面显示的问题
 */
public enum FileTypeEnum {

    HTML("html", "text/html"),
    HTM("htm", "text/html"),
    CSS("css", "text/css"),
    XML("xml", "text/xml");

    String name;
    String contentType;

    FileTypeEnum(String name, String contentType) {
        this.name = name;
        this.contentType = contentType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public static String fromName(String name){
        for(FileTypeEnum type: FileTypeEnum.values()){
            if(type.getName().equals(name)){
                return type.getContentType();
            }
        }
        return null;
    }


}
