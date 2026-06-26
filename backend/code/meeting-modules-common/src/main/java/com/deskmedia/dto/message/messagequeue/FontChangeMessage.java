package com.deskmedia.dto.message.messagequeue;

import lombok.Data;

import java.util.Set;

/**
 * 字体变更消息
 * @author chenjc
 * @date 29/8/2024 16:39
 */
@Data
public class FontChangeMessage {


    /**
     * 文件上传根路径
     */
    private String uploadRootPath;



    /**
     * 字体文件路径（新增字体时不为空）
     */
    private Set<String> fontFilePaths;


    /**
     * 字体变更事件
     * @author chenjc
     * @date 29/8/2024 16:37
     */
    public enum Action{
        add,delete
    }

}
