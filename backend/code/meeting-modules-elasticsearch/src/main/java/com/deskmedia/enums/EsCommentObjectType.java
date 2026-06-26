package com.deskmedia.enums;


/**
 * 批注脆响类型
 * @author chenjc
 * @date 25/7/2024 16:04
 */
public enum EsCommentObjectType {

    meeting_datum("meeting_datum", "会议资料批注"),
    meeting_datum_image("meeting_datum_image", "图片资料批注"),
    whiteboard("whiteboard", "电子白板"),


    ;

    String value;
    String name;

    EsCommentObjectType(String value, String name) {
        this.value = value;
        this.name = name;
    }


    public String getValue() {
        return value;
    }

    public String getName() {
        return name;
    }


    public static EsCommentObjectType getByValue(String value){

        EsCommentObjectType typeEnum = null;
        for (EsCommentObjectType EsCommentObjectType : EsCommentObjectType.values()) {
            if(EsCommentObjectType.value.equals(value)){
                typeEnum = EsCommentObjectType;
            }
        }

        return typeEnum;
    }

}
