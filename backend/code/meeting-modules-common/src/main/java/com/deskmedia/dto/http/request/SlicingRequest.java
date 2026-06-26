package com.deskmedia.dto.http.request;

import com.deskmedia.enumer.config.MeetingParamConfig;
import lombok.Data;

import java.util.List;

@Data
public class SlicingRequest {

    /**
     * 文件上传根路径
     */
    private String uploadRootPath;
    /**
     * 切图存放路径
     */
    private String slicingFolderPath;
    /**
     * 进度地址
     */
    private String progressUrl;
    /**
     * pdf切图类型
     */
    private Integer pdfSlicingType;
    /**
     * 发送进度命令websocket地址，兼容进度地址数据，当这个websocket地址为空时使用进度地址回调
     */
    private String progressSocket;
    /**
     * 文件上传根路径
     */
    private List<SlicingFile> slicingFileList;

    /**
     * 切图文件信息
     */
    @Data
    public static class SlicingFile {

        /**
         * 会议id
         */
        private String meetingId;
        /**
         * 会议资料id
         */
        private String meetingDatumId;
        /**
         * 文件存储名
         */
        private String fileName;
        /**
         * 是否切图
         */
        private Boolean isSlicing;
        /**
         * 是否包含密码
         */
        private Boolean hasPassword;
        /**
         * 密码
         */
        private String password;
        /**
         * 清除密码
         */
        private Boolean clearPassword;
        /**
         * 源文件名
         */
        private String title;
        /**
         * 源文件相对路径
         */
        private String initPath;
        /**
         * 是否红头文件
         */
        private Boolean hasRedHeaderFile;
        /**
         * 文件处理方式 指的是对应文件格式选择的期望处理方式
         */
        private Integer processMethod;
        /**
         * pdf转换方式，指的是如何把文件转换为pdf
         */
        private Integer pdfConvertType;

        /**
         * 会议资料加密配置
         */
        private MeetingParamConfig.DatumEncryptConfig datumEncryptConfig;

    }

}
