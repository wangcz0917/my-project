package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * Created with IntelliJ IDEA.
 * Description: 语音段落意见状态
 * @Author:chenjiacheng
 * @Date:2018/12/11 14:09
 * @return
 */
public enum VoiceParagraphOpinionStatus implements BaseEnum<String, Integer> {

	FIRST_DRAFT(1, "初稿"),
    REVISE_DRAFT(2, "修订稿"),
    FINAL_DRAFT(3, "终稿");

    Integer value;
    String name;

    VoiceParagraphOpinionStatus(Integer value, String name) {
        this.value = value;
        this.name = name;
    }

    @Override
    public Integer getValue() {
        return value;
    }

    @Override
    public VoiceParagraphOpinionStatus setValue(Integer value) {
        this.value = value;
        return this;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public VoiceParagraphOpinionStatus setName(String name) {
        this.name = name;
        return this;
    }

    public static List<Map<String, Object>> queryAll() {

        List<Map<String, Object>> list = new ArrayList<>();

        for (VoiceParagraphOpinionStatus t : VoiceParagraphOpinionStatus.values()) {
            Map<String, Object> tempMap = new HashMap<String, Object>();
            tempMap.put("name", t.getName());
            tempMap.put("value",t.getValue());
            list.add(tempMap);
        }
        return list;
    }


}
