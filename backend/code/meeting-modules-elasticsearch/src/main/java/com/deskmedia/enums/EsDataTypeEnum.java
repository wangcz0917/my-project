package com.deskmedia.enums;

import com.deskmedia.pojo.*;

public enum EsDataTypeEnum {

    MEETING(1, "会议", EsMeetingPojo.class),
    MEETING_DATUM(2, "会议资料", EsMeetingDatumPojo.class),
    VOTE(3, "投票", EsVotePojo.class),
    USER(4, "用户", EsTopicUserPojo.class),
    ASSIGNMENT(5, "任务", EsAssignmentPojo.class),
    COMMENT_HISTORY(6, "批注历史", EsCommentHistoryPojo.class),

    ;

    Integer value;
    String name;
    Class<? extends EsBasePojo> pojoClasses;

    EsDataTypeEnum(Integer value, String name, Class<? extends EsBasePojo> pojoClasses) {
        this.value = value;
        this.name = name;
        this.pojoClasses = pojoClasses;
    }


    public Integer getValue() {
        return value;
    }

    public String getName() {
        return name;
    }

    public Class<? extends EsBasePojo> getPojoClasses() {
        return pojoClasses;
    }

    public static EsDataTypeEnum getByValue(Integer value){

        EsDataTypeEnum typeEnum = null;
        for (EsDataTypeEnum esDataTypeEnum : EsDataTypeEnum.values()) {
            if(esDataTypeEnum.value.equals(value)){
                typeEnum = esDataTypeEnum;
            }
        }

        return typeEnum;
    }

}
