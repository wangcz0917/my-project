package com.deskmedia.dto;

import lombok.Data;

@Data
public class CommentCanvasDataDTO {

    /**
     * 资料页码
     */
    private Integer pageNum;

    /**
     * 当前页的批注数据
     */
    private String drawData;


    /**
     * 页宽
     */
    private Integer width;

    /**
     * 页高
     */
    private Integer height;


    /**
     * canvas图片
     */
    private String imageData;

    /**
     * 旋转角度
     */
    private Integer rotate;



}
