package com.deskmedia.utils;

import cn.hutool.core.codec.Base64Decoder;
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
import com.deskmedia.exception.OtherException;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfContentByte;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfStamper;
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
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
public class FileStandaloneUtils implements FileUtils {


    /**
     * 删除单个文件
     *
     * @param sPath 被删除文件的文件名
     * @return 单个文件删除成功返回true，否则返回false
     */
    @Override
    public boolean deleteFile(String sPath) {
        boolean flag = false;
        File file = new File(sPath);
        // 路径为文件且不为空则进行删除
        if (file.isFile() && file.exists()) {
            this.delete(sPath);
            flag = true;
        }
        return flag;
    }


    @Override
    public void saveFile(InputStream stream, String path) throws IOException {


        // 创建输出流
        FileOutputStream outStream = null;

        try {

            File file = new File(path);
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }

            outStream = new FileOutputStream(file);

            byte[] bytes = new byte[1024];

            int len = -1;


            while ((len = stream.read(bytes)) != -1) {

                // 写入数据
                outStream.write(bytes, 0, len);
            }

            outStream.flush();

        } finally {

            if (stream != null) {
                stream.close();
            }

            if (outStream != null) {
                outStream.close();
            }

        }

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
        //得到图片的二进制数据，以二进制封装得到数据，具有通用性
        byte[] data = FileUtils.readInputStream(inStream);
        //new一个文件对象用来保存图片，默认保存当前工程根目录
        File imageFile = new File(filePath);
        //创建输出流
        FileOutputStream outStream = new FileOutputStream(imageFile);
        //写入数据
        outStream.write(data);
        //关闭输出流
        outStream.close();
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
        try {//图片流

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

            Paragraph layerParagraph = null;

            imageIO = new FileInputStream(imgUrl);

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

            Paragraph layerParagraph = null;

            imageIO = new FileInputStream(imgUrl);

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



    @Override
    public void copyFile(File source, File dest){
        try {
            //文件存在
            if (dest.exists()) {
                return;
            }
            Files.copy(source.toPath(), dest.toPath());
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
        } catch (Exception e) {
            e.printStackTrace();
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


    /**
     * 删除文件夹与文件夹中的文件  先根遍历序递归删除文件夹
     *
     * @param dirFile 要被删除的文件或者目录
     * @return boolean 删除成功返回true, 否则返回false
     * @author YangAoDi
     * @date 2019/9/27/0027 11:41
     */
    @Override
    public boolean deleteFoldersAndFiles(File dirFile) {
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

        return dirFile.delete();
    }

    @Override
    public void cleanPassword(String path, String ext, String password) throws FileNotFoundException {
        File file = new File(path);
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

    @Override
    public void downMinioFile(String path) {

    }

    @Override
    public void downMinioFolder(String folderPath) {

    }

    @Override
    public void saveFolder(String folderPath) {

    }

    public InputStream minioDownFileInputStream(String path){
        return null;
    }

}
