package com.deskmedia.dto;

import lombok.Data;

/**
 * Created on 2020/10/20.
 *
 * @author 叶振东
 */
@Data
public class XxmAiDTO {

    /**
     * 固定词汇不为空不看后面
     */
    private String words;

    private String wordsId;

    private String control;

    private String controlId;

    private String action;

    private String actionId;

    private String device;

    private String deviceId;

    private String user;

    private String userId;

    private String number;
}
