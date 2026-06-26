package com.deskmedia.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.util.StrUtil;
import com.aspose.cells.Workbook;
import com.aspose.slides.*;
import com.aspose.words.*;
import com.aspose.words.License;
import com.aspose.words.Paragraph;
import com.aspose.words.SaveFormat;
import com.aspose.words.Shape;
import com.aspose.words.ShapeType;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.Datum;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.util.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.List;
import java.util.zip.ZipOutputStream;

public interface FileUtils {

    Logger logger = LoggerFactory.getLogger(FileUtils.class);

    // 默认大小 50M
    long DEFAULT_MAX_SIZE = 2097152000;

    // 视频文件默认大小 200M
    long DEFAULT_MEDIA_MAX_SIZE = 209715200;

    String[] IMAGE_EXTENSION = {"bmp", "gif", "jpg", "jpeg", "png", "BMP", "GIF", "JPG", "JEPG", "PNG"};

    /**
     * 激活码文件
     *
     * @author yhb
     * @date 2019/4/8
     */
    String[] LICENSE_EXTENSION = {"lic", "keystore"};
    // 媒体文件
    String[] MEDIA_EXTENSION = {"swf", "flv", "mp3", "mp4", "amr", "wav", "wma", "wmv", "apk"};

    // Microsoft Office 2003及以前版本的Office默认的文件格式
    String[] OFFICE03_EXTENSION = {"doc", "xls", "ppt"};
    // Microsoft Office 2007及后续版本(2010)默认的文件格式
    String[] OFFICE07_EXTENSION = {"docx", "xlsx", "pptx"};
    //WPS
    String[] OFFICEWPS_EXTENSION = {"wps", "et", "dps"};

    String[] DOCUMENT_EXTENSION = {"pdf"};

    String[] OFD_EXTENSION = {"ofd"};

    /**
     * 支持图片切图的图片格式
     */
    String[] IMAGE_CUT_EXTENSION = {"bmp", "jpg", "jpeg", "png", "tif"};

    //能被切图的文件后缀   "xls","xlsx",@yhb 4-15

    String[] CUT_IMG_EXTENSION = {"doc", "ppt", "docx", "pptx", "pdf", "wps", "et", "dps", "ofd", "dwg"};

    /**
     * 检测密码的文档格式(移动到properties配置中)
     */
    @Deprecated
    String[] CHECK_PWD_EXTENSION = {"doc", "docx", "ppt", "pptx", "xls", "xlsx", "pdf"};

    /**
     * WORD格式
     */
    String[] WORD_EXTENSION = {"doc", "docx"};

    /**
     * PPT格式
     */
    String[] PPT_EXTENSION = {"ppt", "pptx"};

    /**
     * EXCEL格式
     */
    String[] EXCEL_EXTENSION = {"xls", "xlsx"};

    //读取字体配置路径
    String FontSettingPath = "/usr/share/fonts/zh_CN/micro";

    //人员导入支持的格式
    String[] USER_IMPORT_EXTENSION = {"xls", "xlsx"};

    //安卓文件格式后缀
    String ANDROID_FILE_EXTENSION = "apk";

    //安卓文件格式后缀
    String WINDOWS_FILE_EXTENSION = "zip";

    //离线页面文件后缀
    String OFFLINE_PAGE_FILE_EXTENSION = "zip";

    //内部验证文件大小
    boolean IS_VALIDA = false;


    /**
     * 获取文件类型
     *
     * @param fileName
     * @return
     */
    static String getFileType(String fileName){
        int i = fileName.lastIndexOf(".");
        return fileName.substring(i + 1);
    }

    boolean deleteFile(String sPath);
    void saveFile(InputStream stream, String path) throws IOException;
    void saveFile(String urlPath, String filePath) throws IOException;

    static byte[] readInputStream(InputStream inStream) throws IOException {


        if (inStream == null) {
            return new byte[0];
        }

        try (ByteArrayOutputStream outStream = new ByteArrayOutputStream()) {

            // 创建一个Buffer字符串
            byte[] buffer = new byte[1024];
            // 每次读取的字符串长度，如果为-1，代表全部读取完毕
            int len = 0;
            // 使用一个输入流从buffer里把数据读取出来
            while ((len = inStream.read(buffer)) != -1) {
                // 用输出流往buffer里写入数据，中间参数代表从哪个位置开始读，len代表读取的长度
                outStream.write(buffer, 0, len);
            }

            // 把outStream里的数据写入内存
            return outStream.toByteArray();

        } finally {
            inStream.close();
        }

    }


    boolean base64StrToImage(String imgStr, String path);

    default void pdfInsertImage(String outPutPath, String src, List<String> imgurls, List<Integer> pageIndexs){

        PdfReader reader = null;
        PdfStamper stamper = null;
        FileOutputStream outputStream = null;
        ;

        boolean insertType = false;
        try (InputStream is = new FileInputStream(src);){

//            reader = new PdfReader(new FileInputStream(src));
            reader = new PdfReader(is);
            outputStream = new FileOutputStream(outPutPath);
            //设置PDF访问权限
            Field field = PdfReader.class.getDeclaredField("ownerPasswordUsed");
            field.setAccessible(true);
            field.set(reader, Boolean.TRUE);

            stamper = new PdfStamper(reader, outputStream);
            for (int i = 0; i < imgurls.size(); i++) {
                Image image = Image.getInstance(imgurls.get(i));
                PdfContentByte over = stamper.getOverContent(pageIndexs.get(i) + 1);
                Rectangle pageSize = reader.getPageSize(pageIndexs.get(i) + 1);
                float width = pageSize.getWidth();
                float height = pageSize.getHeight();
                image.setAbsolutePosition(0, 0);
                image.scaleToFit(width, height);
                over.addImage(image);
                insertType = true;
            }
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        } finally {

            if (stamper != null) {

                try {
                    stamper.close();
                } catch (DocumentException e) {
                    e.printStackTrace();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (reader != null) {
                reader.close();
            }
            FileUtils.closeFileOutputStream(outputStream);
        }

    }

    default void asposepptxInsertImageStandard(String writeFilePath, String readFilePath, List<String> imgurls, List<Integer> pageIndexs){
        Presentation pres = null;
        InputStream connInputStream = null;
        try {
            pres = getPPTDocument(readFilePath);
            for (int i = 0; i < imgurls.size(); i++) {
                ISlide slide = pres.getSlides().get_Item(pageIndexs.get(i));

                connInputStream = new FileInputStream(imgurls.get(i));

                byte[] pictureData = IOUtils.toByteArray(connInputStream);

                // 循环节点集合
                for (int i1 = 0; i1 < slide.getShapes().size(); i1++) {
                    // 获取对应的节点
                    IShape item = slide.getShapes().get_Item(i1);
                    // 获取对应的节点名称
                    String name = item.getName();
                    // 判断节点的名称是否与标记的一致
                    if (name.equals(ConstKit.POSTIL_MARK + pageIndexs.get(i))) {
                        // 是则删除这个节点
                        slide.getShapes().remove(item);
                    }
                }

                IPPImage ppimage = pres.getImages().addImage(pictureData);

                slide.getShapes().addPictureFrame(com.aspose.slides.ShapeType.Rectangle, 0, 0, (float) pres.getSlideSize().getSize().getWidth(), (float) pres.getSlideSize().getSize().getHeight(), ppimage);
                // 插入之后的节点数量
                int size1 = slide.getShapes().size();
                // 判断节点数据大于零
                if (size1 > 0) {
                    // 节点标记名称
                    String mark = ConstKit.POSTIL_MARK + pageIndexs.get(i);
                    // 获取节点集合
                    IShapeCollection shapes = slide.getShapes();
                    // 获取最后一个节点
                    IShape item = shapes.get_Item(size1 - 1);
                    // 设置标记
                    item.setName(mark);
                }
                // 关闭读取的图片输入流
                connInputStream.close();
                // 关闭读取的图片字节数组
                pictureData = null;

            }
            pres.save(writeFilePath, com.aspose.slides.SaveFormat.Pptx);

            pres = null;

            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(connInputStream);
        } catch (IOException e) {

            logger.error("获取PPT文档失败", e);
        } finally {
            FileUtils.closeInputStream(connInputStream);
        }
    }
    default void asposepptInsertImage(String writeFilePath, String readFilePath, List<String> imgurls, List<Integer> pageIndexs){
        Presentation pres = null;

        InputStream connInputStream = null;

        try {

            pres = getPPTDocument(readFilePath);
            for (int i = 0; i < imgurls.size(); i++) {
                //获取PPT文档
                ISlide slide = pres.getSlides().get_Item(pageIndexs.get(i));

                // 获取当前页的节点元素
                IShapeCollection shapes1 = slide.getShapes();
                // 循环集合元素数据
                for (int j = 0; j < shapes1.size(); j++) {
                    // 获取每个节点的集合数据
                    IShape iShape = shapes1.get_Item(j);
                    // 获取节点的名称内容标识属性数据
                    String name = iShape.getName();
                    // 判断节点名称标识数据与当前页标识是否一致
                    if (name.equals(ConstKit.POSTIL_MARK + pageIndexs.get(i))) {
                        // 一致则说明增加了批注数据，先删除之前的节点
                        shapes1.remove(iShape);
                        // 在获取当前节点数据，每次添加批注数据节点后面有一个为空的数据删除掉
                        IShape item = shapes1.get_Item(j);
                        // 移除空的节点数据
                        shapes1.remove(item);
                        // 结束循环
                        break;
                    }
                }
                connInputStream = new FileInputStream(imgurls.get(i));

                byte[] pictureData = IOUtils.toByteArray(connInputStream);

                IPPImage ppimage = pres.getImages().addImage(pictureData);

                // 获取当前页面节点数据
                IShapeCollection shapes = slide.getShapes();
                // 增加批注数据图片
                shapes.addPictureFrame(com.aspose.slides.ShapeType.Rectangle, 0, 0, (float) pres.getSlideSize().getSize().getWidth(), (float) pres.getSlideSize().getSize().getHeight(), ppimage);
                // 设置增加的批注数据标识
                shapes.get_Item(shapes.size() - 1).setName(ConstKit.POSTIL_MARK + pageIndexs.get(i));
                // 关闭读取的图片输入流
                connInputStream.close();
                // 关闭读取的图片字节数组
                pictureData = null;
            }
            pres.save(writeFilePath, com.aspose.slides.SaveFormat.Ppt);

            pres = null;

            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(connInputStream);
        } catch (IOException e) {

            logger.error("获取PPT文档失败", e);
        } finally {
            FileUtils.closeInputStream(connInputStream);
        }
    }
    void wordInsertImage(String writeFilePath, String readFilePath, String imgUrl, int pageIndex);
    default void wordInsertImage(String writeFilePath, String readFilePath, List<String> imgurls, List<Integer> pageIndexs){

        InputStream docIO = null;
        InputStream imageIO = null;
        InputStream license = null;
        try {//图片流

            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {

                License aposeLic = new License();
                aposeLic.setLicense(license);
            }

            //获取文件Document对象时先进行解密
            docIO = new FileInputStream(readFilePath);

            Document doc = new Document(docIO);
            docIO.close();

            DocumentBuilder builder = new DocumentBuilder(doc);
            PageSetup ps = builder.getPageSetup();
            PageNumberFinder pageFinder = new PageNumberFinder(doc);
            for (int i = 0; i < imgurls.size(); i++) {

                Paragraph layerParagraph = null;

                imageIO = new FileInputStream(imgurls.get(i));

                List<Node> pages = pageFinder.RetrieveAllNodesOnPages(pageIndexs.get(i), pageIndexs.get(i), NodeType.PARAGRAPH);

                Shape shapeTemp = null;

                //是否找到了shape 如果为true则跳出循环
                boolean isFindShape = false;

                //循环删除jiu旧shape
                for (Node page : pages) {

                    //判断是否已经找到shape
                    if (isFindShape) {
                        break;
                    }

                    if (page instanceof Paragraph) {

                        Paragraph layerParagraphTemp = (Paragraph) page;

                        NodeCollection<Node> childNodes = layerParagraphTemp.getChildNodes();
                        String nodeName = ConstKit.POSTIL_MARK + pageIndexs.get(i);

                        for (Node childNode : childNodes) {

                            if (childNode instanceof Shape && nodeName.equals(((Shape) childNode).getName())) {

                                shapeTemp = (Shape) childNode;


                                int wrapType = shapeTemp.getWrapType();

                                System.out.println(MessageFormat.format("获取到了shape, wrapType：{0}, name：{1}", wrapType, shapeTemp.getName()));

                                shapeTemp.removeAllChildren();

                                layerParagraph = layerParagraphTemp;

                                //标记为已经找到shape
                                isFindShape = true;
                                break;
                            }
                        }

                    }
                }

                if (layerParagraph == null) {
                    for (Node page : pages) {
                        if (page.getNodeType() == NodeType.PARAGRAPH) {
                            layerParagraph = (Paragraph) page;
                            break;
                        }
                    }

                }

                if (layerParagraph != null) {


                    if (shapeTemp == null) {

                        shapeTemp = new Shape(doc, ShapeType.IMAGE);

                        layerParagraph.appendChild(shapeTemp);
                    }

                    //图片路径
                    shapeTemp.getImageData().setImage(imageIO);
                    shapeTemp.setWrapType(WrapType.NONE);
                    shapeTemp.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);
                    shapeTemp.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    shapeTemp.setRelativeVerticalPosition(RelativeVerticalPosition.PAGE);
                    shapeTemp.setVerticalAlignment(VerticalAlignment.CENTER);
                    shapeTemp.setLeft(10);
                    shapeTemp.setTop(10);
                    shapeTemp.setBehindText(false);
                    shapeTemp.setZOrder(10000);
                    shapeTemp.setWidth(ps.getPageWidth() - 10);
                    shapeTemp.setHeight(ps.getPageHeight() - 10);
                    shapeTemp.setName(ConstKit.POSTIL_MARK + pageIndexs.get(i));
                }
                // 关闭读取的图片输入流
                imageIO.close();
            }
            File file = new File(readFilePath);
            if (file.exists() && file.isFile())
                file.delete();
            file = null;
            doc.save(readFilePath, SaveFormat.DOC);

            //--
            doc = null;
            pageFinder = null;
            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(docIO);
            FileUtils.closeInputStream(imageIO);
            FileUtils.closeInputStream(license);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtils.closeInputStream(docIO);
            FileUtils.closeInputStream(imageIO);
            FileUtils.closeInputStream(license);
        }
    }
    default void wordInsertImageTodocx(String writeFilePath, String readFilePath, List<String> imgurls, List<Integer> pageIndexs){

        InputStream docIO = null;
        InputStream imageIO = null;
        InputStream license = null;
        try {//图片流
            //String bacreadFilePath = readFilePath.substring(0, readFilePath.lastIndexOf(".")) + "1.docx";
            //FileUtils.copyFile(new File(readFilePath), new File(bacreadFilePath));

            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {

                License aposeLic = new License();
                aposeLic.setLicense(license);
            }


            docIO = new FileInputStream(readFilePath);
            Document doc = new Document(docIO);
            docIO.close();

            DocumentBuilder builder = new DocumentBuilder(doc);

            PageSetup ps = builder.getPageSetup();

            PageNumberFinder pageFinder = new PageNumberFinder(doc);
            for (int i = 0; i < imgurls.size(); i++) {
                Paragraph layerParagraph = null;

                imageIO = new FileInputStream(imgurls.get(i));

                List<Node> pages = pageFinder.RetrieveAllNodesOnPages(pageIndexs.get(i), pageIndexs.get(i), NodeType.PARAGRAPH);

                Shape shapeTemp = null;

                //是否找到了shape 如果为true则跳出循环
                boolean isFindShape = false;

                //循环删除jiu旧shape
                for (Node page : pages) {

                    //判断是否已经找到shape
                    if (isFindShape) {
                        break;
                    }

                    if (page instanceof Paragraph) {

                        Paragraph layerParagraphTemp = (Paragraph) page;

                        NodeCollection<Node> childNodes = layerParagraphTemp.getChildNodes();
                        String nodeName = ConstKit.POSTIL_MARK + pageIndexs.get(i);

                        for (Node childNode : childNodes) {

                            if (childNode instanceof Shape && nodeName.equals(((Shape) childNode).getName())) {

                                shapeTemp = (Shape) childNode;


                                int wrapType = shapeTemp.getWrapType();

                                System.out.println(MessageFormat.format("获取到了shape, wrapType：{0}, name：{1}", wrapType, shapeTemp.getName()));

                                shapeTemp.removeAllChildren();

                                layerParagraph = layerParagraphTemp;

                                //标记为已经找到shape
                                isFindShape = true;
                                break;
                            }
                        }

                    }
                }

                if (layerParagraph == null) {
                    for (Node page : pages) {
                        if (page.getNodeType() == NodeType.PARAGRAPH) {
                            layerParagraph = (Paragraph) page;
                            break;
                        }
                    }

                }

                if (layerParagraph != null) {


                    if (shapeTemp == null) {

                        shapeTemp = new Shape(doc, ShapeType.IMAGE);

                        layerParagraph.appendChild(shapeTemp);
                    }

                    //图片路径
                    shapeTemp.getImageData().setImage(imageIO);
                    shapeTemp.setWrapType(WrapType.NONE);
                    shapeTemp.setRelativeHorizontalPosition(RelativeHorizontalPosition.PAGE);
                    shapeTemp.setHorizontalAlignment(HorizontalAlignment.CENTER);
                    shapeTemp.setRelativeVerticalPosition(RelativeVerticalPosition.PAGE);
                    shapeTemp.setVerticalAlignment(VerticalAlignment.CENTER);
                    shapeTemp.setLeft(0);
                    shapeTemp.setTop(0);
                    shapeTemp.setBehindText(false);
                    shapeTemp.setZOrder(10000);
                    shapeTemp.setWidth(ps.getPageWidth() - 10);
                    shapeTemp.setHeight(ps.getPageHeight() - 10);
                    shapeTemp.setName(ConstKit.POSTIL_MARK + pageIndexs.get(i));
                }
                // 关闭读取的图片输入流
                imageIO.close();
            }
            File file = new File(readFilePath);
            if (file.exists() && file.isFile())
                file.delete();
            file = null;
            doc.save(readFilePath, SaveFormat.DOCX);

            //--
            doc = null;
            pageFinder = null;
            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(docIO);
            FileUtils.closeInputStream(imageIO);
            FileUtils.closeInputStream(license);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtils.closeInputStream(docIO);
            FileUtils.closeInputStream(imageIO);
            FileUtils.closeInputStream(license);
        }

    }
    void wordInsertImageTodocx(String writeFilePath, String readFilePath, String imgUrl, int pageIndex);


    void copyFile(File source, File dest);


    /**
     * 关闭流 方法
     */
    static void closeFileOutputStream(FileOutputStream file) {
        if (file != null) {
            try {
                file.flush();
                file.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
    static void closeInputStream(InputStream file) {
        if (file != null) {
            try {
                file.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


    String generateThumbnails(InputStream inputStream, String originalFilename, String filePath);
    /**
     * Created with IntelliJ IDEA.
     * Description: 如果inputSize大于maxSize 返回false
     *
     * @return
     * @Author:chenjiacheng
     * @Date:2018/12/21 16:12
     */
    static boolean validaDatumSize(double inputSize, double maxSize) {

        //将文件大小转为M
        Double mega = FileSizeUtils.getByteConverMega(inputSize);

        return mega.compareTo(maxSize) <= 0;
    }
    /**
     * Created with IntelliJ IDEA.
     * Description: 计算每组线程需要切图的数量
     *
     * @Author:chenjiacheng
     * @Date:2019/2/21 17:50
     */
    static Set<List<Integer>> calculatEachGroupPageNumber(int totalThreadNumber, int pageCount) {

        //每个线程负责切图的页数 余数无限向上取整
        int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(totalThreadNumber)).setScale(0, RoundingMode.UP).intValue();

        //所有线程切割的页数
        Set<List<Integer>> totalThreadSplitPageNumberList = new HashSet<>();

        //每个线程切割的页数
        List<Integer> eachThreadSplitPageNumberList = null;

        for (int i = 1; i <= pageCount; i++) {

            if (eachThreadSplitPageNumberList == null) {

                eachThreadSplitPageNumberList = new ArrayList<>();
            }

            eachThreadSplitPageNumberList.add(i);

            if (i % threadSplitTotalPageNumber == 0 || i == pageCount) {

                //如果最后一组只有一页且上一组不为空 就添加到上一组
                if (eachThreadSplitPageNumberList.size() == 1 && CollectionUtil.isNotEmpty(CollectionUtil.getLast(totalThreadSplitPageNumberList))) {

                    CollectionUtil.getLast(totalThreadSplitPageNumberList).add(i);

                } else {

                    totalThreadSplitPageNumberList.add(eachThreadSplitPageNumberList);
                }

                eachThreadSplitPageNumberList = null;
            }
        }

        return totalThreadSplitPageNumberList;
    }
    static String getFileName(String type) {
        String sb = UUID.randomUUID().toString().replaceAll("-", "") +
                "." +
                type;
        return sb;
    }
    static String getFileName(String type, String meetingId) {
        StringBuffer sb = new StringBuffer();
        String codeSimple = UUID.randomUUID().toString().replaceAll("-", "");
        sb.append(meetingId);
        sb.append("/");
        sb.append(codeSimple);
        sb.append("/");
        sb.append(codeSimple);
        sb.append(".");
        sb.append(type);
        return sb.toString();
    }
    void copyLayoutTempFile(String dir, String oldMeetingId, String newMeetingId);
    void delete(String path) throws IORuntimeException;
    boolean deleteFoldersAndFiles(File dirFile);

    void cleanPassword(String path, String ext, String password) throws FileNotFoundException;
    void writeZip(File file, String parentPath, ZipOutputStream zos, String zipPath);
    void copyFile8(String sourcePath, String destPath);
    /**
     * xm-mimio下载文件
     * @param path
     */
    void downMinioFile(String path);
    /**
     * xm-mimio下载文件夹包括文件夹全部文件
     * @param folderPath
     */
    void downMinioFolder(String folderPath) throws Exception;
    /**
     * xm-minio上传文件夹
     * @param folderPath
     */
    void saveFolder(String folderPath);
    /**
     * 获取指定文件夹下所有文件，不含文件夹里的文件
     *
     * @param dirFilePath 文件夹路径
     * @return
     */
    static List<File> getAllFile(String dirFilePath) {
        if (StrUtil.isBlank(dirFilePath))
            return null;
        return getAllFile(new File(dirFilePath));
    }
    /**
     * 获取指定文件夹下所有文件，不含文件夹里的文件
     *
     * @param dirFile 文件夹
     * @return
     */
    static List<File> getAllFile(File dirFile) {
        // 如果文件夹不存在或着不是文件夹，则返回 null
        if (Objects.isNull(dirFile) || !dirFile.exists() || dirFile.isFile())
            return null;

        File[] childrenFiles = dirFile.listFiles();
        if (Objects.isNull(childrenFiles) || childrenFiles.length == 0)
            return null;

        List<File> files = new ArrayList<>();
        for (File childFile : childrenFiles) {
            // 如果是文件，直接添加到结果集合
            if (childFile.isFile()) {
                files.add(childFile);
            }
            //以下几行代码取消注释后可以将所有子文件夹里的文件也获取到列表里
            else {
                // 如果是文件夹，则将其内部文件添加进结果集合
                List<File> cFiles = getAllFile(childFile);
                if (Objects.isNull(cFiles) || cFiles.isEmpty()) continue;
                files.addAll(cFiles);
            }
        }
        return files;
    }
    static void deleteLocalFolder(String path){
        File file = new File(path);
        //如果路径不存在则终止删除
        if (!file.exists()) {
            return;
        }

        try {
            Files.walk(Paths.get(path)).sorted(Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
        } catch (IOException e) {
            throw new IORuntimeException(MessageFormat.format("删除指定路径：{0}失败", path), e);
        }
    }


    default Presentation getPPTDocument(String initFilePath) {
        InputStream fileInput = null;
        Presentation pres = null;
        InputStream license = null;
        // aspose-slides依赖版本22.5不需要增加设置授权
        com.aspose.slides.License aposeLic = new com.aspose.slides.License();
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            aposeLic.setLicense(license);
            fileInput = new FileInputStream(initFilePath);
            pres = new Presentation(fileInput);
            // 提前关闭一次文件流，解决文件被占用的问题；
            FileUtils.closeInputStream(fileInput);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtils.closeInputStream(fileInput);
        }
        return pres;
    }

    InputStream minioDownFileInputStream(String imgUrl);
}
