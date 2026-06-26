package com.deskmedia.utils;

import cn.hutool.core.codec.Base64Decoder;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ZipUtil;
import com.aspose.cells.CellsException;
import com.aspose.cells.Workbook;
import com.aspose.slides.*;
import com.aspose.words.License;
import com.aspose.words.Paragraph;
import com.aspose.words.SaveFormat;
import com.aspose.words.Shape;
import com.aspose.words.ShapeType;
import com.aspose.words.*;
import com.deskmedia.base.ConstKit;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.enumer.FileTypeEnum;
import com.deskmedia.exception.OtherException;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
import io.minio.Result;
import io.minio.*;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.poi.hslf.usermodel.HSLFPictureData;
import org.apache.poi.hslf.usermodel.HSLFPictureShape;
import org.apache.poi.hslf.usermodel.HSLFSlide;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.openxml4j.opc.PackagePart;
import org.apache.poi.openxml4j.opc.PackageRelationship;
import org.apache.poi.openxml4j.opc.PackageRelationshipCollection;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xslf.usermodel.XSLFPictureData;
import org.apache.poi.xslf.usermodel.XSLFPictureShape;
import org.apache.poi.xslf.usermodel.XSLFSlide;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.*;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;


@Slf4j
public class FileMinioUtils implements FileUtils, InitializingBean {

    private final String bucketName;

    private final String url;

    private final String accesskey;

    private final String secretKey;

    private MinioClient minioClient;

    public FileMinioUtils(String bucketName, String url, String accesskey, String secretKey) {
        this.bucketName = bucketName;
        this.url = url;
        this.accesskey = accesskey;
        this.secretKey = secretKey;
    }

    /**
     * 建立oss连接
     */
    public void createConnect() {
        Assert.notNull(url, "url不能为空");
        Assert.notNull(accesskey, "accesskey不能为空");
        Assert.notNull(secretKey, "secretKey不能为空");
        this.minioClient =
                MinioClient.builder()
                        .endpoint(url)
                        .credentials(accesskey,
                                secretKey)
                        .build();
        log.info("minio客户端已启动");
    }

    /**
     * minio删除单个文件
     *
     * @param sPath 被删除文件的文件名
     * @return 单个文件删除成功返回true，否则返回false
     */
    @Override
    public boolean deleteFile(String sPath) {
        //该版本，桶默认全部为uploadfile,sPath全部默认为uploadfile/**格式
        //默认地址参考，String sPath = "C:/DeskMedia/meeting/UploadFile/aa.txt";可获取地址为UploadFile后面的全部，此处为aa.txt
        String path = getMinioPath(sPath);
        try {
            this.minioDelete(bucketName, path);
        } catch (Exception e) {
            log.info("deletePath:" + sPath, "handledPath:" + path);
            log.error(e.getMessage());
            return false;
        }
        File file = new File(sPath);
        // 路径为文件且不为空则进行删除
        if (file.isFile() && file.exists()) {
            this.delete(sPath);
        }
        return true;
    }

    //线上本地都存储
    @Override
    public void saveFile(InputStream stream, String path) {
        //path参考C:/DeskMedia/meeting/UploadFile/IconImg/xx.img
        String minioPath = getMinioPath(path);
        try {
            this.minioPutObject(stream, minioPath, bucketName);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
//        File file = new File(path);
//        if (!file.getParentFile().exists()) {
//            file.getParentFile().mkdirs();
//            try {
//                org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, minioPath), file);
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
    }

    @Override
    public void saveFile(String urlPath, String filePath) throws IOException {
        //new一个URL对象
        URL url = new URL(urlPath);
        //打开链接
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        //设置请求方式为"GET"
        conn.setRequestMethod("GET");
        //超时响应时间为5秒
        conn.setConnectTimeout(5 * 1000);
        //通过输入流获取图片数据
        InputStream inStream = conn.getInputStream();
        String minioPath = getMinioPath(filePath);
        try {
            this.minioPutObject(inStream, minioPath, bucketName);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
//        File file = new File(filePath);
//        if (!file.getParentFile().exists()) {
//            file.getParentFile().mkdirs();
//        }
//        try {
//            org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, minioPath), file);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
    }




    /**
     * base64字符串转图片
     *
     * @param imgStr 图片64位字符串
     * @param path   图片输出路径
     * @return
     */
    @Override
    public boolean base64StrToImage(String imgStr, String path) {
        if (imgStr == null) {

            return false;
        }

        //暂存图片地址，无需从minio中引
        File tempFile = new File(path);
        if (!tempFile.getParentFile().exists()) {
            tempFile.getParentFile().mkdirs();
        }

        try (OutputStream out = new FileOutputStream(tempFile)) {
            String[] arrs = imgStr.split(",");
            if (arrs.length == 2) {
                imgStr = imgStr.split(",")[1];
            }
            byte[] b = Base64Decoder.decode(imgStr);
            for (int i = 0; i < b.length; ++i) {
                if (b[i] < 0) {
                    b[i] += 256;
                }
            }

            out.write(b);
            out.flush();
            out.close();
            //上传到minio服务器
            saveFile(new FileInputStream(path), path);
            return true;
        } catch (Exception e) {

            return false;
        }
    }












    /**
     * todo word插入图片
     *
     * @param writeFilePath F:/UploadFile/DaumFile/2552/tZl5NvLh7RF/tZl5NvLh7RF.docx
     * @param readFilePath  F:/UploadFile/DaumFile/2552/tZl5NvLh7RF/tZl5NvLh7RF.docx
     * @param imgUrl        F:/UploadFile/DaumFile/2552/tZl5NvLh7RF/OriginalFigure/tZl5NvLh7RF_0_docx.png
     * @param pageIndex     0
     */
    @Override
    public void wordInsertImage(String writeFilePath, String readFilePath, String imgUrl, int pageIndex) {

        InputStream docIO = null;
        InputStream imageIO = null;
        InputStream license = null;
        String minioPath = getMinioPath(readFilePath);
        String imgPath = getMinioPath(imgUrl);
        try {//图片流

            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {

                License aposeLic = new License();
                aposeLic.setLicense(license);
            }

            //获取文件Document对象时先进行解密
            docIO = minioGetObject(bucketName, minioPath);

            Document doc = new Document(docIO);
            docIO.close();

            DocumentBuilder builder = new DocumentBuilder(doc);

            PageSetup ps = builder.getPageSetup();

            PageNumberFinder pageFinder = new PageNumberFinder(doc);

            Paragraph layerParagraph = null;

            imageIO = minioGetObject(bucketName, imgPath);

            List<Node> pages = pageFinder.RetrieveAllNodesOnPages(pageIndex, pageIndex, NodeType.PARAGRAPH);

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
                    String nodeName = ConstKit.POSTIL_MARK + pageIndex;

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
                shapeTemp.setName(ConstKit.POSTIL_MARK + pageIndex);
            }

            File file = new File(readFilePath);
            if (file.exists() && file.isFile())
                file.delete();
            file = null;
            doc.save(readFilePath, SaveFormat.DOC);
            saveFile(new FileInputStream(readFilePath), readFilePath);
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
            //new File(readFilePath).delete();
            try {
                File newFile = FileUtil.newFile(readFilePath);
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    /**
     * todo docx插入图片
     *
     * @param writeFilePath ppt 保存地址
     * @param readFilePath  PPT 原PPT地址
     * @param imgUrl        插入图片地址
     * @param pageIndex     插入到第几页
     */
    @Override
    public void wordInsertImageTodocx(String writeFilePath, String readFilePath, String imgUrl, int pageIndex) {

        InputStream docIO = null;
        InputStream imageIO = null;
        InputStream license = null;
        String minioPath = getMinioPath(readFilePath);
        String imgPath = getMinioPath(imgUrl);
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


            docIO = minioGetObject(bucketName, minioPath);
            Document doc = new Document(docIO);
            docIO.close();

            DocumentBuilder builder = new DocumentBuilder(doc);

            PageSetup ps = builder.getPageSetup();

            PageNumberFinder pageFinder = new PageNumberFinder(doc);

            Paragraph layerParagraph = null;

            imageIO = minioGetObject(bucketName, imgPath);

            List<Node> pages = pageFinder.RetrieveAllNodesOnPages(pageIndex, pageIndex, NodeType.PARAGRAPH);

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
                    String nodeName = ConstKit.POSTIL_MARK + pageIndex;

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
                shapeTemp.setName(ConstKit.POSTIL_MARK + pageIndex);
            }

            File file = new File(readFilePath);
            if (file.exists() && file.isFile())
                file.delete();
            file = null;
            doc.save(readFilePath, SaveFormat.DOCX);
            saveFile(new FileInputStream(readFilePath), readFilePath);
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
            //new File(readFilePath).delete();
            try {
                File newFile = FileUtil.newFile(readFilePath);
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }





    @Override
    public void copyFile(File source, File dest) {
        try {
            //文件存在
            if (dest.exists()) {
                return;
            }
            Files.copy(source.toPath(), dest.toPath());
            saveFile(new FileInputStream(source), dest.getPath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    /**
     * 功能描述: 生成缩略图
     *
     * @param: file 文件流
     * @param: filePath 文件存放路径
     * @return:返回文件名
     * @auther:
     * @date:
     */
    @Override
    public String generateThumbnails(InputStream inputStream, String originalFilename, String filePath) {
        //获取文件名后缀
        String fileExtension = FilenameUtils.getExtension(originalFilename);
        //文件存放路径
        String fileName = UUID.randomUUID().toString().concat(".").concat(fileExtension);
        try (FileOutputStream imageThumbnailOut = new FileOutputStream(filePath.concat("/").concat(fileName))) {

            BufferedImage image = ImageIO.read(inputStream);
            BufferedImage imageThumbnail = new BufferedImage(image.getWidth() / 2, image.getHeight() / 2, BufferedImage.TYPE_INT_ARGB);
            imageThumbnail.getGraphics().drawImage(image.getScaledInstance(image.getWidth() / 2, image.getHeight() / 2, BufferedImage.TYPE_INT_ARGB), 0, 0, null);
            ImageIO.write(imageThumbnail, fileExtension, imageThumbnailOut);
            imageThumbnail.flush();
            image.flush();
            saveFile(new FileInputStream(filePath.concat("/").concat(fileName)), filePath.concat("/").concat(fileName));
        } catch (Exception e) {
            e.printStackTrace();
        } finally {

            //new File(filePath.concat("/").concat(fileName)).delete();
            try {
                File newFile = FileUtil.newFile(filePath.concat("/").concat(fileName));
                if (newFile.isFile() && newFile.exists()) {
                    newFile.delete();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return fileName;
    }

    @Override
    public void copyLayoutTempFile(String dir, String oldMeetingId, String newMeetingId) {
        String srcDir = dir + oldMeetingId;
        String targetDir = dir + newMeetingId;
        File srcFile = new File(srcDir);

        if (srcFile.exists()) {
            File targetFile = new File(targetDir);
            targetFile.mkdirs();
            String[] fileList = srcFile.list();
            if (fileList != null) {
                for (String file : fileList) {
                    if (new File(srcDir + File.separator + file).isDirectory()) {
                        copyLayoutTempFile(srcDir + File.separator + file, oldMeetingId, newMeetingId);
                    } else {
                        this.copyFile(new File(srcDir + File.separator + file), new File(targetDir + File.separator + file.replace(String.valueOf(oldMeetingId), String.valueOf(newMeetingId))));
                    }
                }
            }

        }
    }


    /**
     * 删除文件/目录
     *
     * @param path
     * @return void
     * @Author chenjiacheng
     * @Date 2019/8/21 16:32
     */
    @Override
    public void delete(String path) throws IORuntimeException {

        String minioPath = getMinioPath(path);
        try {
            deleteObject(bucketName, minioPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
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


    @Override
    public boolean deleteFoldersAndFiles(File dirFile) {
        String path = dirFile.getPath();
        String minioPath = getMinioPath(path);
        try {
            deleteObject(bucketName, minioPath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            //删除本地文件
            if (dirFile.exists()) {
                dirFile.delete();
            }
        }
        // 如果dir对应的文件不存在，则退出
        if (!dirFile.exists()) {
            return false;
        }

        if (dirFile.isFile()) {
            boolean result = dirFile.delete();
            int tryCount = 0;
            while (!result && tryCount++ < 10) {
                System.gc(); // 回收资源
                result = dirFile.delete();
            }
            return result;
        } else {
            for (File file : dirFile.listFiles()) {
                deleteFoldersAndFiles(file);
            }
        }

        return true;
    }

    /**
     * @param path
     * @param ext
     * @param password
     * @throws FileNotFoundException
     */
    @Override
    public void cleanPassword(String path, String ext, String password) throws FileNotFoundException {
        String minioPath = getMinioPath(path);
        try {
            StatObjectResponse statObjectResponse = statObject(bucketName, minioPath);
        } catch (Exception e) {
            throw new FileNotFoundException();
        }
        File file = new File(path);
        try {
            //判断minio中是否存在文件
            StatObjectResponse statObjectResponse = minioFileStat(bucketName, path);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                try {
                    org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, getMinioPath(path)), file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (file.exists()) {
            FileOutputStream fos = null;
            InputStream license = null;
            try (FileInputStream fis = new FileInputStream(file)) {
                if (ArrayUtil.contains(EXCEL_EXTENSION, ext)) {
                    // 处理excel
                    ClassLoader loader = Thread.currentThread().getContextClassLoader();
                    license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
                    com.aspose.cells.License cellLicense = new com.aspose.cells.License();
                    cellLicense.setLicense(license);
                    com.aspose.cells.LoadOptions options = new com.aspose.cells.LoadOptions();
                    options.setPassword(password);
                    Workbook workbook = new Workbook(fis, options);
                    workbook.getSettings().setPassword("");
                    fos = new FileOutputStream(file);
                    // 5:xls,6:xlsx
                    workbook.save(fos, 5 + ArrayUtil.indexOf(EXCEL_EXTENSION, ext));
                    workbook.dispose();
                } else if (ArrayUtil.contains(WORD_EXTENSION, ext)) {
                    // 处理word
                    ClassLoader loader = Thread.currentThread().getContextClassLoader();
                    license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
                    License wordLicense = new License();
                    wordLicense.setLicense(license);
                    com.aspose.words.LoadOptions options = new com.aspose.words.LoadOptions(password);
                    Document document = new Document(fis, options);
                    fos = new FileOutputStream(file);
                    // 10:doc, 20:docx
                    document.save(fos, (ArrayUtil.indexOf(WORD_EXTENSION, ext) + 1) * 10);
                } else if (ArrayUtil.contains(PPT_EXTENSION, ext)) {
                    // 处理ppt
                    // aspose-slides依赖版本22.5不需要增加设置授权
                    ClassLoader loader = Thread.currentThread().getContextClassLoader();
                    license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
                    com.aspose.slides.License slidesLicense = new com.aspose.slides.License();
                    slidesLicense.setLicense(license);
                    com.aspose.slides.LoadOptions options = new com.aspose.slides.LoadOptions();
                    options.setPassword(password);
                    Presentation pres = new Presentation(fis, options);
                    pres.getProtectionManager().removeEncryption();
                    fos = new FileOutputStream(file);
                    // 0:ppt,3:pptx
                    pres.save(fos, ArrayUtil.indexOf(PPT_EXTENSION, ext) * 3);
                } else if ("pdf".equalsIgnoreCase(ext)) {
                    PDDocument document = Loader.loadPDF(file, password);
                    document.setAllSecurityToBeRemoved(true);
                    document.save(file);
                    document.close();
                }
                //上传到minio
                saveFile(new FileInputStream(path), path);
                // 提前关闭一次文件流，解决文件被占用的问题；
                FileUtils.closeInputStream(license);
                FileUtils.closeFileOutputStream(fos);
            } catch (IncorrectPasswordException | InvalidPasswordException | CellsException | org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException e) {
                throw new OtherException("密码错误");
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                FileUtils.closeInputStream(license);
                FileUtils.closeFileOutputStream(fos);
                //file.delete();
            }
        } else {
            throw new FileNotFoundException();
        }
    }





    /**
     * 写入压缩文件
     *
     * @param file
     * @param parentPath
     * @param zos
     * @return void
     * @author zhouxiong
     * @date 2022/3/4 10:17:18
     */
    @Override
    public void writeZip(File file, String parentPath, ZipOutputStream zos, String zipPath) {
        if (file.exists()) {
            // 处理文件夹
            if (file.isDirectory()) {
                parentPath += file.getName() + File.separator;
                parentPath = parentPath.replaceAll("\\\\", "/");
                File[] files = file.listFiles();
                if (files.length != 0) {
                    for (File f : files) {
                        writeZip(f, parentPath, zos, zipPath);
                    }
                } else {
                    // 空目录则创建当前目录
                    try {
                        zos.putNextEntry(new ZipEntry(parentPath));
                    } catch (IOException e) {
                        // TODO Auto-generated catch block
                        e.printStackTrace();
                    }
                }
            } else {
                FileInputStream fis = null;
                try {
                    fis = new FileInputStream(file);

                    //压缩文件路径最后一层
                    String zipOutPutPath = "";
                    if (zipPath != null) {
                        zipPath = zipPath.substring(0, zipPath.length() - 4);
                        String[] zipPaths = zipPath.split("/");
                        zipPath = zipPaths[zipPaths.length - 1] + "\\";
                        zipPath = zipPath.replaceAll("\\\\", "/");

                        String[] parentPaths = parentPath.split("/");
                        String firstPath = parentPaths[0] + "/";

                        //如果压缩文名称前路径和最后一层路径名称相同，则取消压缩文名称前路径
                        if (zipPath.equals(parentPath)) {
                            zipOutPutPath = file.getName();
                        } else if (zipPath.equals(firstPath)) {
                            zipOutPutPath = parentPath.replace(parentPaths[0] + "/", "") + file.getName();
                        } else {
                            zipOutPutPath = parentPath + file.getName();
                        }
                    }
                    ZipEntry ze = new ZipEntry(zipOutPutPath);
                    zos.putNextEntry(ze);
                    byte[] content = new byte[1024];
                    int len;
                    while ((len = fis.read(content)) != -1) {
                        zos.write(content, 0, len);
                        zos.flush();
                    }

                } catch (FileNotFoundException e) {
                    logger.error("创建ZIP文件失败", e);
                } catch (IOException e) {
                    logger.error("创建ZIP文件失败", e);
                } finally {
                    try {
                        if (fis != null) {
                            fis.close();
                        }
                    } catch (IOException e) {
                        logger.error("创建ZIP文件失败", e);
                    }
                }
            }
        }
    }

    /**
     * 功能描述:
     * <复制文件 JDK1.8>
     *
     * @Param: [sourcePath, destPath]
     * @Return: void
     * @Author: xupeng
     * @Date: 2020/10/31
     */
    @Override
    public void copyFile8(String sourcePath, String destPath) {
        downMinioFile(sourcePath);
        FileInputStream in = null;
        FileOutputStream out = null;
        try {
            in = new FileInputStream(new File(sourcePath));
            out = new FileOutputStream(new File(destPath));
            byte[] buff = new byte[1024]; //限制大小
            int n = 0;
            while ((n = in.read(buff)) != -1) {
                out.write(buff, 0, n);
            }
            saveFile(in, destPath);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (out != null) {
                try {
                    out.flush();
                    out.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }


    /**
     * 初始化后建立连接
     *
     * @throws Exception
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        createConnect();
    }


    public boolean bucketExists(String bucketName) {
        try {
            return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * @param bucketName 存储桶名称。
     * @param objectName 存储桶里的对象名称
     * @return
     * @throws Exception
     */
    public StatObjectResponse statObject(String bucketName, String objectName) throws Exception {
        StatObjectResponse statObjectResponse = minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        return statObjectResponse;
    }

    public StatObjectResponse minioFileStat(String bucketName, String filePath) throws Exception {
        String minioPath = getMinioPath(filePath);
        return statObject(bucketName, minioPath);
    }


    public void minioDelete(String bucketName, String path) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucketName).object(path).build());
        } catch (Exception e) {
            log.error(e.getMessage());
        }
    }

    public InputStream minioGetObject(String bucketName, String path) {
        InputStream in = null;
        try {
            //文件下载
            in = minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(path)
                            .build());
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return in;
    }

    /**
     * 删除一个对象
     *
     * @param bucketName 存储桶名称
     * @param objectName 存储桶里的对象名称
     */
    @SneakyThrows
    public boolean removeObject(String bucketName, String objectName) {
        minioClient.removeObject(RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
        return true;
    }

    /**
     * 删除文件目录下的所有文件
     *
     * @param
     * @return 删除结果
     * @throws Exception
     */
    public boolean deleteObject(String bucketName, String objectName) throws Exception {
        if (bucketName == null) {
            bucketName = this.bucketName;
        }
        List<Boolean> booleanList = new ArrayList<>();
        List<String> files = getFiles(bucketName, objectName);
        for (String file : files) {
            boolean b = removeObject(bucketName, file);
            booleanList.add(b);
        }
        return !booleanList.contains(false);
    }

    /**
     * 递归获取某路径下的所有文件，文件夹，并输出
     */
    public List<String> getFiles(String bucketName, String objectName) throws Exception {
        List<String> list = new ArrayList<>(12);
        Iterable<Result<Item>> results = listObjects(bucketName, objectName);
        for (Result<Item> result : results) {
            Item item = result.get();
            if (item.isDir()) {
                List<String> files = getFiles(bucketName, item.objectName());
                list.addAll(files);
            } else {
                list.add(item.objectName());
            }
        }
        return list;
    }

    private Iterable<Result<Item>> listObjects(String bucketName, String objectName) {
        ListObjectsArgs listObjectsArgs;
        if (null == objectName) {
            listObjectsArgs = ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .recursive(true)
                    .build();
        } else {
            listObjectsArgs = ListObjectsArgs.builder()
                    .bucket(bucketName)
                    .prefix(objectName)
                    .recursive(true)
                    .build();
        }

        return minioClient.listObjects(listObjectsArgs);
    }

    public void minioPutObject(InputStream stream, String path, String bucketName) {
        String contentType = "application/octet-stream";
        String suffix=path.substring(path.lastIndexOf(".")+1);
        if (org.apache.commons.lang3.StringUtils.isNotEmpty(FileTypeEnum.fromName(suffix))){
            contentType = FileTypeEnum.fromName(suffix);
        }
        try {
            minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(path).stream(
                            stream, stream.available(), -1)
                            .contentType(contentType)
                            .build());
            stream.close();
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    //获取UploadFile出现的地址
    private static int getCharacterPosition(String string, int number) {
        //这里是获取"/"符号的位置
        Matcher slashMatcher = Pattern.compile("UploadFile").matcher(string);
        int mIdx = 0;
        while (slashMatcher.find()) {
            mIdx++;
            //当"/"符号第n次出现的位置
            if (mIdx == number) {
                break;
            }
        }
        //如果没找到则返回初始位置
        try {
            return slashMatcher.start();
        } catch (Exception e) {
            return 0;
        }
    }

    private static String getMinioPath(String path) {
        String newPath = path.replaceAll("\\\\","/");
        int start = getCharacterPosition(newPath, 1);
        if (start > 0) {
            return newPath.substring(getCharacterPosition(newPath, 1) + 11);
        } else {
            return newPath;
        }
    }


    @Override
    public void downMinioFile(String path) {
        File file1 = new File(path);
        //文件已经存在
        if(file1.exists()){
            return;
        }
        String newPath = path.replaceAll("\\\\","/");
        try {
            //判断minio中是否存在文件
            StatObjectResponse statObjectResponse = minioFileStat(bucketName, newPath);
            File file = new File(newPath);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                try {
                    org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, getMinioPath(newPath)), file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            } else {
                try {
                    org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, getMinioPath(newPath)), file);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            logger.error(MessageFormat.format("下载minio中文件失败, 文件地址={0}", path), e);
        }
    }

    @Override
    public void downMinioFolder(String folderPath) throws Exception {
        List<String> files = getFiles(bucketName, getMinioPath(folderPath.replaceAll("\\\\", "/")));
        String folderBasePath = folderPath.substring(0, getCharacterPosition(folderPath, 1) + 11);
        for (String file : files) {
            String filePath = file.substring(getCharacterPosition(file, 1)).replaceAll("/", "\\\\");
            downMinioFile((folderBasePath + filePath).replaceAll("\\\\", "/"));
        }
    }

    //上传本地文件夹内全部文件到minio
    @Override
    public void saveFolder(String folderPath) {
        List<File> list = FileUtils.getAllFile(folderPath);
        if (CollectionUtil.isNotEmpty(list)) {
            list.stream().forEach(f -> {
                String minioPath = getMinioPath(f.getPath());
                try {
                    this.minioPutObject(new FileInputStream(f), minioPath, bucketName);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
            });
        }
    }

    public InputStream minioDownFileInputStream( String path){
        String minioPath = getMinioPath(path);
        return minioGetObject(bucketName, minioPath);
    }

}
