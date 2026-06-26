package com.slicing.core;


import com.deskmedia.dto.http.response.SlicingResponse;
import com.deskmedia.enumer.config.MeetingParamConfig;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 切图信息实体类
 * @Author:chenjiacheng
 * @Date:2019/3/2 13:37
 */
@Data
public class SlicingInfo {

    /***
     * 文件上传根路径
     */
    private String uploadRootPath;

    /***
     * 切图文件夹相对地址
     */
    private String slicingFolderPath;

    /***
     * 文件存放相对地址
     */
    private String sourceFilePath;

    /***
     * 文件名称
     */
    private String sourceFileName;

    /***
     * 文件后缀
     */
    private String sourceSuffix;

    /***
     * 切图图片相对地址
     */
    private String slicingImagePath;

    /***
     * 切图缩略图相对地址
     */
    private String thumbnailImagePath;

    /***
     * 转为PDF文件存放相对地址
     */
    private String converPdfPath;

    /***
     * 转为html文件存放相对地址
     */
    private String converHtmlPath;

    /***
     * 转为PDF文件名称
     */
    private String converPdfName;

    /***
     * 是否需要转为PDF
     */
    private Boolean needConvertPdf = false;

    /***
     * 转为PDF是否成功
     */
    private Boolean isSucceedConverPdf = false;


    /***
     * 切图是否成功
     */
    private Boolean isSucceedSlicing = false;

    /***
     * PPT源文件是否成功压缩
     */
    private Boolean isSuccessCompression = false;

    /***
     * 会议资料ID
     */
    private String meetingDatumId;

    /***
     * 切图过程中的错误信息/成功信息
     */
    private String message;

    /**
     * 文档密码
     */
    private String password;
    /**
     * 清除密码
     */
    private Boolean clearPassword;

    /***
     * 该文件的切图信息
     */
    private List<SlicingResponse.SlicingPage> slicingPages = Collections.synchronizedList(new ArrayList<>());


    /**
     * 该文件的目录信息
     */
    private List<SlicingResponse.SlicingCatalogue> slicingCatalogues = new ArrayList<>();


    /***
     * 该文件完成后的回调地址
     */
    private String callbackUrl;


    /***
     * 该文件使用多少线程切图
     */
    private Integer slicingSingleNumber;

    /**
     * 分辨率 -> 主要用于excel
     */
    private List<Integer> dpi;

    /***
     * 是否需要切图
     */
    private Boolean needSlicing = true;

    /**
     * 是否携带密码
     */
    private Boolean hasPassword;

    /**
     * 会议id
     */
    private String meetingId;

    /**
     * 进度地址
     */
    private String progressUrl;

    /**
     * 是否进行PPT源文件压缩
     */
    private Boolean isCompression = false;

    /**
     * 是否是红头文件
     */
    private Boolean hasRedHeaderFile;

    /**
     * 发送进度命令websocket地址
     */
    private String progressSocket;


    /**
     * pdf切图方式,
     */
    private Integer pdfSlicingType;

    /**
     * pdf转码方式,1默认aspose，2wps
     */
    private Integer pdfConvertType;


    /**
     * 是否需要转为小图
     */
    private Boolean needConvertSmallPicture;

    /**
     * 文件处理方式
     */
    private Integer processMethod;

    /**
     * 是否需要转为html
     */
    private Boolean needConvertHtml;

    /**
     * 是否成功转为html
     */
    private Boolean isSucceedConvertHtml = false;

    /**
     * 是否成功转为小图
     */
    private Boolean isSucceedConvertSmallPicture = false;

    /***
     * HTML文件夹相对地址
     */
    private String htmlFolderPath;

    /***
     * HTML高度
     */
    private Integer htmlHiget;

    /***
     * HTML宽度
     */
    private Integer htmlWidth;

    /**
     * html压缩包加密
     */
    private String htmlZipPath;

    /**
     * dzi压缩包加密
     */
    private String dziZipPath;


    /**
     * 文件加密配置
     */
    private MeetingParamConfig.DatumEncryptConfig datumEncryptConfig;



    /**
     * 文件加密配置
     * @author chenjc
     * @date 2025-03-05 14:55
     */
    @Data
    @AllArgsConstructor
    public static class EncryptConfig{
        /**
         * 文件加密-是否加密
         */
        private Boolean encryptEnable;
        /**
         * 文件加密-块大小
         */
        private Integer encryptBodySize;
        /**
         * 文件加密-加密大小
         */
        private Integer encryptHeadSize;

    }

    public String setMessage(String message) {
        this.message = message;
        return message;
    }


}
