package com.deskmedia.vo;

import lombok.Data;

import java.util.List;

@Data
public class XxmAiVo {

    /**
     * 意图
     */
    private String intent;

    /**
     * 文字
     */
    private String userWord;

    /**
     * 数据
     */
    private List<XxmDataVo> data;

    @Data
    public static class XxmDataVo {

        /**
         * 槽值
         */
        private String w;

        /**
         * 槽值对应的id
         */
        private String id;

        /**
         * 置信度
         */
        private Integer sc;

        /**
         * 槽名
         */
        private String slot;
    }
}
