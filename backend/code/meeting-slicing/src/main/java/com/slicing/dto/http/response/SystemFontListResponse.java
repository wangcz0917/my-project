package com.slicing.dto.http.response;

import com.deskmedia.dto.message.messagequeue.FontChangeMessage;
import lombok.Data;

/**
 * 获取无纸化字体接口响应数据
 * @author chenjc
 * @date 2024-09-25 15:25
 */
@Data
public class SystemFontListResponse {


    /**
     * 文件上传根路径
     */
    private String uploadRootPath;

    /**
     * 文件下载根地址
     */
    private String uploadUrl;

    /**
     * 字体文件路径（相对路径）
     */
    private String fontFilePath;

}
