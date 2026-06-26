package com.slicing.utils;


/**
 * Created with IntelliJ IDEA.
 * Description: 切图应用常量工具
 * @Author:chenjiacheng
 * @Date:2019/3/2 14:02
 */
public class SlicingConstKit {

    /***
     * license-cells 注册文件
     */
    public static final String LICENSE_CELLS = "license/license-cells.xml";

    /***
     * license-slides 注册文件
     */
    public static final String LICENSE_SLIDES = "license/license-slides.xml";

    /***
     * license-word 注册文件
     */
    public static final String LICENSE_WORD = "license/license-word.xml";

    public static final String LICENSE_ALL = "license/Aspose.Total.Java.lic";

    /***
     * 切图图片后缀
     */
    public static final String SLICING_IMG_SUFFIX = "jpg";


    /***
     * 是否用旧版本的代码切图的格式后缀
     */
    public static final String[] SLICING_OLD_SUFFIX = {"ofd"};

    /***
     * PDF后缀
     */
    public static final String PDF_SUFFIX = "pdf";

    /***
     * ofd后缀
     */
    public static final String OFD_SUFFIX = "ofd";


    /***
     * DOC后缀
     */
    public static final String DOC_SUFFIX = "doc";

    /***
     * DOCX后缀
     */
    public static final String DOCX_SUFFIX = "docx";

    /***
     * HTML后缀
     */
    public static final String HTML_SUFFIX = "html";

    /***
     * 切图文件夹名称
     */
    public static final String SLICING_IMA_FOLDER = "OriginalFigure";

    /***
     * 缩略图文件夹名称
     */
    public static final String THUMBNAIL_IMA_FOLDER = "Thumbnail";

    /***
     * 默认切图总线程数
     */
    @Deprecated
    public static final int DEFAULT_CUT_GRAPH_TOTAL_THREAD_NUMBER = 5;

    /***
     * 切图核心线程数（一次能同时切图多少个文件）
     */
    @Deprecated
    public static final int SLICING_CORE_POOL_SIZE = 3;

    /**
     * 切图图片类型
     */
    public static final String[] IMG_SUFFIX = {"bmp", "jpg", "jpeg", "png", "tif", "dwg"};

    /***
     * Excel格式数组
     */
    public static final String[] EXCEL_SUFFIX = {"xlsx", "xls", "et"};

    /**
     * word格式数组
     */
    public static final String[] WORD_SUFFIX = {"doc", "docx","wps"};

    /***
     * 需要转为PDF才能切图的文件后缀,增加dps格式转PDF
     */
    public static final String[] NEED_CONVER_PDF_SUFFIX = {"xlsx", "xls", "et", "ppt", "pptx", "ofd", "dwg", "dps", "ppt", "pptx"};
    //public static final String[] NEED_CONVER_PDF_SUFFIX = {"xlsx", "xls", "et", "doc", "docx", "wps", "ppt", "pptx", "ofd", "dwg", "dps", "ppt", "pptx"};

    /***
     * 能被切图的文件后缀    "xls","xlsx",@yhb4-15注释，excel不切图
     */
    public static final String[] ALLOW_SLICING_IMG_SUFFIX = {"doc", "ppt", "docx", "pptx", "wps", "et", "dps", "pdf", "xls","xlsx", "bmp", "jpg", "jpeg", "png", "tif", "ofd", "dwg"};

    /***
     * ppt格式转html
     */
    public static final String[] PPT_TO_HTML_SUFFIX = {"ppt","pptx"};

    /***
     * ppt格式转pdf,增加dps格式转PDF
     */
    public static final String[] PPT_SUFFIX = {"ppt","pptx","dps"};

    /***
     * dwg格式转pdf
     */
    public static final String[] DWG_TO_PDF_SUFFIX = {"dwg"};

    /***
     * 单个文件切图超时时间 单位分钟
     */
    public static int SLICING_TIMEOUT = 30;

    /***
     * 默认时间格式
     */
    public static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd HH:mm";

    /***
     * 回调超时时间（1分钟，单位毫秒）
     */
    public static int CALLBACK_TIMEOUT = 60000;


    /***
     * 获取切图中的资料信息
     */
    public static final String FIND_ALL_SLICING_PROCESSED = "/meetingDatum/findAllSlicingProcessed";
    /***
     * 获取无纸化字体库
     */
    public static final String systemFontList = "/slicing/systemFont/list";
    /***
     * 切图回调地址
     */
    public static final String SLICING_PROCESS_CALLBACK_URL = "/slicing/slicingCallback";


    /***
     * 获取切图中的资料信息延迟时间（单位：毫秒）
     */
    public static final int FIND_ALL_SLICING_PROCESSED_DELAY = 3000;

    /***
     * 获取切图中的资料信息超时时间（1分钟）
     */
    public static final int FIND_ALL_SLICING_PROCESSED_TIMEOUT = 60000;
}
