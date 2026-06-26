package com.deskmedia.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @author chen.x.m
 * @date 2019/10/27-16:13
 */
@Data
public class FacePhotoCheckDTO implements Serializable {

    /**
     * 昵称
     */
    private String name;

    /**
     * 人员Id
     */
    private String userId;


    /**
     * 文件夹下的图片张数
     */
    private Integer photoNum;


    /**
     * 文件路径
     */
    private String resToFolder;

    /**
     * 验证说明
     */
    private String errorMsg;

    /**
     * 验证
     */
    private boolean succeed;
}
