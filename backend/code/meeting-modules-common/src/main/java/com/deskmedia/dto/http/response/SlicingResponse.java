package com.deskmedia.dto.http.response;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Created with IntelliJ IDEA.
 * Description: 切图结果信息
 * @Author:chenjiacheng
 * @Date:2019/3/11 14:00
 */
public class SlicingResponse {

    private final static Logger logger = LoggerFactory.getLogger(SlicingResponse.class);

    /***
     * 结果状态码（两个状态码：0：成功，1：失败，2：文件可能破损，3：密码错误）
     */
    private Integer code;

    /***
     * 结果信息
     */
    private String msg;

    /***
     * 会议资料ID
     */
    private String meetingDatumId;

    /***
     * 切图页信息
     */
    private List<SlicingPage> slicingPages = new ArrayList<>();

    /**
     * 文件目录信息
     */
    private List<SlicingCatalogue> slicingCatalogues = new ArrayList<>();

    /***
     * PPT源文件是否成功压缩
     */
    private Boolean isSuccessCompression;

    /***
     * 文件处理结果
     */
    private Integer processResult = 0;

    /**
     * 清除密码
     */
    private Boolean clearPassword;

    public Integer getCode() {
        return code;
    }

    public SlicingResponse setCode(Integer code) {
        this.code = code;
        return this;
    }

    public String getMsg() {
        return msg;
    }

    public SlicingResponse setMsg(String msg) {
        this.msg = msg;
        return this;
    }

    public String getMeetingDatumId() {
        return meetingDatumId;
    }

    public SlicingResponse setMeetingDatumId(String meetingDatumId) {
        this.meetingDatumId = meetingDatumId;
        return this;
    }

    public List<SlicingPage> getSlicingPages() {
        return slicingPages;
    }

    public SlicingResponse setSlicingPages(List<SlicingPage> slicingPages) {
        this.slicingPages = slicingPages;
        return this;
    }

    public Boolean getIsSuccessCompression() {
        return isSuccessCompression;
    }

    public SlicingResponse setIsSuccessCompression(Boolean isSuccessCompression) {
        this.isSuccessCompression = isSuccessCompression;
        return this;
    }

    public List<SlicingCatalogue> getSlicingCatalogues() {
        return slicingCatalogues;
    }

    public void setSlicingCatalogues(List<SlicingCatalogue> slicingCatalogues) {
        this.slicingCatalogues = slicingCatalogues;
    }

    public Boolean getClearPassword() {
        return clearPassword;
    }

    public void setClearPassword(Boolean clearPassword) {
        this.clearPassword = clearPassword;
    }

    public SlicingResponse() {

    }


    private SlicingResponse(Integer code, String msg, String meetingDatumId, List<SlicingPage> slicingPages, Boolean isSuccessCompression, List<SlicingCatalogue> slicingCatalogues) {

        this.code = code;
        this.msg = msg;
        this.meetingDatumId = meetingDatumId;
        if(slicingPages != null){
            this.slicingPages.addAll(slicingPages);
        }
        if(slicingCatalogues != null){
            this.slicingCatalogues.addAll(slicingCatalogues);
        }
        this.isSuccessCompression = isSuccessCompression;

    }

    public static SlicingResponse success(Boolean isSuccessCompression, String meetingDatumId, List<SlicingPage> slicingPages, List<SlicingCatalogue> slicingCatalogues){
        SlicingResponse slicingResponse = new SlicingResponse(0, "切图成功", meetingDatumId, slicingPages, isSuccessCompression,slicingCatalogues);
        /*logger.error("《记录文件切图少一页的问题》循环回调切图封装数据：");
        for (int i = 0; i < slicingResponse.getSlicingPages().size(); i++) {
            String data = slicingResponse.getSlicingPages().get(i) == null ? "null" : slicingResponse.getSlicingPages().get(i).toString();
            logger.error("切图封装数据:" + data);
        }*/
        return slicingResponse;
    }

    public static SlicingResponse error(Boolean isSuccessCompression, String meetingDatumId, String msg){
        if("获取不到文件类型，文件可能破损".equals(msg)){
            return new SlicingResponse(2, msg, meetingDatumId, new ArrayList<>(),isSuccessCompression, null);
        } else if ("文档转PDF时失败，文档密码错误".equals(msg)) {
            return new SlicingResponse(3, msg, meetingDatumId, new ArrayList<>(),isSuccessCompression, null);
        } else if ("文档携带密码".equals(msg)) {
            return new SlicingResponse(4, msg, meetingDatumId, new ArrayList<>(),isSuccessCompression, null);
        } else {
            return new SlicingResponse(1, msg, meetingDatumId, new ArrayList<>(),isSuccessCompression, null);
        }
    }

    public Integer getProcessResult() {
        return processResult;
    }

    public void setProcessResult(Integer processResult) {
        this.processResult = processResult;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 切图页信息 定义每一页的切图信息，用于返回给服务端
     * @Author:chenjiacheng
     * @Date:2019/3/4 15:43
     */
    public static class SlicingPage {


        /***
         * 会议资料ID
         */
        private String meetingDatumId;

        /***
         * 文件页数
         */
        private Integer pageNum;

        /***
         * 切图（相对路径）
         */
        private String initImgPath;

        /***
         * 切图（相对路径）
         */
        private String imgPath;

        /***
         * 缩略图（相对地址）
         */
        private String thumbnail;

        /***
         * 图片大小
         */
        private Long imgSize;

        /***
         * 图片高度
         */
        private Double imgHeight;

        /***
         * 图片宽度
         */
        private Double imgWidth;

        /***
         * 操作时间
         */
        private Date fillTime;


        public SlicingPage() {
        }

        public SlicingPage(String meetingDatumId, Integer pageNum, String initImgPath, String imgPath, String thumbnail, Long imgSize, Double imgHeight, Double imgWidth, Date fillTime) {
            this.meetingDatumId = meetingDatumId;
            this.pageNum = pageNum;
            this.initImgPath = initImgPath;
            this.imgPath = imgPath;
            this.thumbnail = thumbnail;
            this.imgSize = imgSize;
            this.imgHeight = imgHeight;
            this.imgWidth = imgWidth;
            this.fillTime = fillTime;
        }

        public String getMeetingDatumId() {
            return meetingDatumId;
        }

        public SlicingPage setMeetingDatumId(String meetingDatumId) {
            this.meetingDatumId = meetingDatumId;
            return this;
        }

        public Integer getPageNum() {
            return pageNum;
        }

        public SlicingPage setPageNum(Integer pageNum) {
            this.pageNum = pageNum;
            return this;
        }

        public String getInitImgPath() {
            return initImgPath;
        }

        public SlicingPage setInitImgPath(String initImgPath) {
            this.initImgPath = initImgPath;
            return this;
        }

        public String getImgPath() {
            return imgPath;
        }

        public SlicingPage setImgPath(String imgPath) {
            this.imgPath = imgPath;
            return this;
        }

        public String getThumbnail() {
            return thumbnail;
        }

        public SlicingPage setThumbnail(String thumbnail) {
            this.thumbnail = thumbnail;
            return this;
        }

        public Long getImgSize() {
            return imgSize;
        }

        public SlicingPage setImgSize(Long imgSize) {
            this.imgSize = imgSize;
            return this;
        }

        public Double getImgHeight() {
            return imgHeight;
        }

        public SlicingPage setImgHeight(Double imgHeight) {
            this.imgHeight = new BigDecimal(imgHeight).setScale(0, RoundingMode.DOWN).doubleValue();
            return this;
        }

        public Double getImgWidth() {
            return imgWidth;
        }

        public SlicingPage setImgWidth(Double imgWidth) {
            this.imgWidth = new BigDecimal(imgWidth).setScale(0, RoundingMode.DOWN).doubleValue();
            return this;
        }

        public Date getFillTime() {
            return fillTime;
        }

        public SlicingPage setFillTime(Date fillTime) {
            this.fillTime = fillTime;
            return this;
        }

        @Override
        protected Object clone() throws CloneNotSupportedException {
            return super.clone();
        }

        @Override
        public String toString() {
            return "SlicingPage{" +
                    "meetingDatumId=" + meetingDatumId +
                    ", pageNum=" + pageNum +
                    ", initImgPath='" + initImgPath + '\'' +
                    ", imgPath='" + imgPath + '\'' +
                    ", thumbnail='" + thumbnail + '\'' +
                    ", imgSize=" + imgSize +
                    ", imgHeight=" + imgHeight +
                    ", imgWidth=" + imgWidth +
                    ", fillTime=" + fillTime +
                    '}';
        }
    }

    /**
     * 目录信息
     *
     * @author hjh
     */
    public static class SlicingCatalogue {

        /**
         * 目录标题
         */
        private String title;

        /**
         * 标题页码
         */
        private Integer page;

        /**
         * 深度
         */
        private Integer depth;

        private List<SlicingCatalogue> slicingCatalogues = new ArrayList<>();

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public Integer getPage() {
            return page;
        }

        public void setPage(Integer page) {
            this.page = page;
        }

        public List<SlicingCatalogue> getSlicingCatalogues() {
            return slicingCatalogues;
        }

        public void setSlicingCatalogues(List<SlicingCatalogue> slicingCatalogues) {
            this.slicingCatalogues = slicingCatalogues;
        }

        public Integer getDepth() {
            return depth;
        }

        public void setDepth(Integer depth) {
            this.depth = depth;
        }
    }
}
