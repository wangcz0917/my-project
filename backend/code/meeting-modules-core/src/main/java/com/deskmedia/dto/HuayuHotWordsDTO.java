package com.deskmedia.dto;

import lombok.Data;

import java.util.List;

/**
 * @author chenjh
 * @date 2021/5/11
 */
@Data
public class HuayuHotWordsDTO {

    /***
     * 枚举名称
     */
    private String id;

    private String createTime;

    private String lastUpdateTime;
    /*备注*/
    private String remark;
    /*名称*/
    private String name;

    /***
     * 热词组
     */
    private List<String> words;
}
