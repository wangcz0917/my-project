package com.slicing.utils;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.util.StrUtil;
import com.aspose.slides.License;
import com.aspose.slides.Presentation;
import com.aspose.words.Document;
import com.itextpdf.text.pdf.PdfReader;
import com.slicing.core.SlicingInfo;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.enums.FileTypeEnum;
import com.slicing.utils.SM4.SM4Utils;
import io.minio.*;
import io.minio.messages.Item;
import lombok.SneakyThrows;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.multipdf.Splitter;
import org.apache.pdfbox.pdfparser.PDFParser;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDDocumentOutline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class FileSlicingMinioUtils implements FileUtils ,InitializingBean {


    private static final Logger logger = LoggerFactory.getLogger(FileSlicingMinioUtils.class);


    private final String bucketName;

    private final String url;

    private final String accesskey;

    private final String secretKey;

    private MinioClient minioClient;

    public FileSlicingMinioUtils(String bucketName, String url, String accesskey, String secretKey) {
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
                        .credentials(accesskey, secretKey)
                        .build();

        logger.info("minio客户端已启动");
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取PPT文档
     *
     * @Author:chenjiacheng
     * @Date:2019/3/4 15:51
     */
    @Override
    public Presentation getPPTDocument(SlicingInfo slicingInfo) {
        String initFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();

        Presentation pres = null;

        //minio地址
        String minioPath = getMinioPath(initFilePath);
        downMinioFile(initFilePath);
        // aspose-slides依赖版本22.5不需要增加设置授权
        String licenseXml = SlicingConstKit.LICENSE_ALL;
        License aposeLic = new License();
        aposeLic.setLicense(licenseXml);

        InputStream fileInput;
        fileInput = minioGetObject(bucketName, minioPath);


        pres = new Presentation(fileInput);

        //        try (InputStream fileInput = new FileInputStream(initFilePath);InputStream license = loader.getResourceAsStream(ConstKit.LICENSE_SLIDES)){
//
//            aposeLic.setLicense(license);
//
//            pres = new Presentation(fileInput);
//
//        } catch (IOException e) {
//
//            logger.error("获取PPT文档失败", e);
//        }

        return pres;
    }

    @Override
    public String redFilesConvertedBlackWhiteFiles(SlicingInfo slicingInfo) {
        // 返回转换之后的pdf路径
        String pdfPath = "";
        try {
            // 转换后的PDF地址
            String converPdfPath = slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath();
            // 是红头文件把PDF转成黑白颜色的
            // 获取pdf文件数据
            downMinioFile(converPdfPath);
            PDDocument pdfDocument = getPDFDecryptDcumentMinioUtil(slicingInfo);
            // 读取pdf文件数据
            PdfReader pdfReader =null;
            pdfReader = new PdfReader(converPdfPath);

            //设置PDF访问权限
            Field field = PdfReader.class.getDeclaredField("ownerPasswordUsed");
            field.setAccessible(true);
            field.set(pdfReader, Boolean.TRUE);
            // 转换的临时图片地址
            String imgDirUrl = converPdfPath.substring(0, converPdfPath.lastIndexOf("/")) + "/img";
            // PDF文件转PNG图片，全部页数
            List<HashMap<String, Object>> hashMaps = PdfConvertBlackWhiteUtils.pdfToImage(pdfDocument, pdfReader, slicingInfo.getConverPdfName(), imgDirUrl, slicingInfo.getDpi());
            pdfReader.close();
            // 集合图片设置成黑白色
            PdfConvertBlackWhiteUtils.imgListSetBlackWhite(hashMaps);
            // 图片集合转成pdf文件
            pdfPath = PdfConvertBlackWhiteUtils.imgToPdf(hashMaps, converPdfPath);
            // 删除临时图片文件路径
            FileUtils.deleteFoldersAndFilesUtil(new File(imgDirUrl));

            saveMinioFile(new FileInputStream(pdfPath), pdfPath);
        } catch (IOException e) {
            logger.error(slicingInfo.setMessage("红头文件转换黑白文件读取时失败"), e);
        } catch (NoSuchFieldException e) {
            logger.error(slicingInfo.setMessage("获取访问权限领域时失败"), e);
        } catch (IllegalAccessException e) {
            logger.error(slicingInfo.setMessage("设置读取的PDF访问权限时失败"), e);
        }
        // 返回数据
        return pdfPath;
    }

    /**
     * Created with IntelliJ IDEA.
     * Description: 将PDF文件分割为若干小份
     *
     * @Author:chenjiacheng
     * @Date:2019/2/21 17:50
     */
    @Override
    public synchronized List<String> splitPdfDocument(int singlePdfPageNumber, PDDocument document, String initFilePath, String uploadRoot) {


        List<String> PDFNamelst = new ArrayList<>();

        List<PDDocument> pageList = null;

        try {

            Splitter splitPdf = new Splitter();

            pageList = splitPdf.split(document);

            PDDocument outSplitDocument = new PDDocument();

            int currentIndexPage = 1;

            for (int i = 1, pageSize = pageList.size(); i <= pageSize; i++) {

                int currentPageNumber = i - 1;

                PDDocument pdDocument = pageList.get(currentPageNumber);

                PDPage currentPage = pdDocument.getPage(0);

                if (outSplitDocument == null) {

                    outSplitDocument = new PDDocument();
                }


                outSplitDocument.addPage(currentPage);

                //判断当前页是否达到了每个线程负责的页数 或 当前页是最后一页
                if (i % singlePdfPageNumber == 0 || i == pageSize) {

                    PDFNamelst.add(saveSplitPDDocument(initFilePath, currentIndexPage++, outSplitDocument, uploadRoot));
                    outSplitDocument.close();
                    outSplitDocument = null;
                }

            }


        } catch (Exception e) {

            logger.error("将PDF文件切割为小份文件失败", e);
        } finally {

            if (pageList != null) {

                pageList.forEach(miniDocument -> {

                    if (miniDocument != null) {
                        try {
                            miniDocument.close();
                        } catch (IOException e) {
                            logger.error("关闭PDF页失败", e);
                        }
                    }

                });

            }

        }


        return PDFNamelst;
    }

    @Override
    public String saveSplitPDDocument(String initFilePath, int sort, PDDocument outSplitDocument, String uploadRoot) {

        String fileName = StrUtil.concat(true, uploadRoot, initFilePath.substring(0, initFilePath.lastIndexOf(".")), "_", Integer.toString(sort), ".", SlicingConstKit.PDF_SUFFIX);

        try {

            this.delete(fileName);

            outSplitDocument.save(fileName);

            //每一部分都上传到minio
            saveFile(new FileInputStream(fileName), fileName);

        } catch (IORuntimeException e) {

            logger.warn("删除原小份PDF文件失败", e);

        } catch (IOException e) {

            fileName = null;

            logger.error("保存小份PDF文件失败", e);

        } catch (Exception e) {


        } finally {

            try {
                outSplitDocument.close();
            } catch (IOException e) {
                //关闭小份PDF对象失败
                e.printStackTrace();
            }
        }

        return fileName;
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

    /**
     * 获取PDF解密文档
     * 对象使用后需要关闭
     *
     * @param slicingInfo
     * @return org.apache.pdfbox.pdmodel.PDDocument
     * @author chenjiacheng
     * @since 2020/6/2 9:09
     */
    @Override
    public PDDocument getPDFDecryptDcument(SlicingInfo slicingInfo) throws IORuntimeException, IOException {

        PDDocument document = null;

        //解密转换
        InputStream is = null;

        String path = slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath();
        downMinioFile(path);
        String minioPath = getMinioPath(path);
        try {

            //分开判断，如果上传的是PDF格式的文件进行切图，文件是加密状态，如果是非PDF的文档，生成的PDF文件则是非加密状态
            if (slicingInfo.getSourceSuffix().equals("pdf")) {
                is = minioGetObject(bucketName, minioPath);
                // 判断是否有密码
                document = StringUtils.isEmpty(slicingInfo.getPassword()) ? Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(is)) : Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(is), slicingInfo.getPassword());
            } else {

                document = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(minioGetObject(bucketName, minioPath)));
            }

        } finally {
            if (is != null) {
                is.close();
            }
        }

        return document;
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
        String path = dirFile.getPath();
        String minioPath = getMinioPath(path);
        try {
            deleteObject(bucketName, minioPath);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }finally {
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
     * 获取文件内容查找指定的内容行在下面增加内容
     *
     * @param filePath
     * @param findIndex
     * @param contents
     * @return void
     * @author yangaodi
     * @date 2021/12/24 16:59:17
     */
    @Override
    public void addContainsToFile(String filePath, String findIndex, String contents) throws IOException {
        //创建临时文件
        File file = new File(filePath);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        BufferedReader bufferedReader;
        String minioPath = getMinioPath(filePath);
        if (minioGetObject(bucketName, minioPath)!=null){
            bufferedReader = new BufferedReader(new InputStreamReader(minioGetObject(bucketName, minioPath), StandardCharsets.UTF_8));
        }else {
            bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
        }
        // 读取文件
//        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(minioGetObject(bucketName, minioPath), "UTF-8"));
        // 增加之后新的写入数据
        StringBuffer stringBuffer = new StringBuffer();
        // 临时的每行数据
        String temporary = null;
        // 循环读取
        while ((temporary = bufferedReader.readLine()) != null) {
            // 判断查找的内容是否为空
            if (findIndex.isEmpty()) {
                // 为空则默认第一行增加内容
                // 判断写入的数据是否为空
                if (stringBuffer.toString().isEmpty()) {
                    // 为空则是第一行数据，增加内容
                    stringBuffer.append(contents.concat("\r\n"));
                }
                // 增加当前的行
                stringBuffer.append(temporary.concat("\r\n"));
            } else {
                // 判断这行数据是否输入查找的当前行
                if (temporary.indexOf(findIndex) == 0) {
                    // 增加当前的行
                    stringBuffer.append(temporary.concat("\r\n"));
                    // 增加新增加的内容
                    stringBuffer.append(contents.concat("\r\n"));
                } else {
                    // 不属于查找当前行的，增加当前的行内容保持不变
                    stringBuffer.append(temporary.concat("\r\n"));
                }
            }
        }
        // 关闭读取的文件
        bufferedReader.close();
        // 写入文件

        BufferedWriter out = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8));
        // 把bf写入文件
        out.write(stringBuffer.toString());
        // 一定要flush才能写入完成
        out.flush();
        // 关闭
        out.close();

        //file.delete();
    }

    /**
     * 创建ZIP文件
     *
     * @param sourcePath 文件或文件夹路径
     * @param zipPath    生成的zip文件存在路径（包括文件名）
     */
    @Override
    public void createZip(String sourcePath, String zipPath) {
        FileOutputStream fos = null;
        ZipOutputStream zos = null;
        try {
            fos = new FileOutputStream(zipPath);
            zos = new ZipOutputStream(fos);
            //createXmlFile(sourcePath,"293.xml");
            writeZip(new File(sourcePath), "", zos, zipPath);
            //上传到minio
            //saveFile(new FileInputStream(zipPath), zipPath);
        } catch (FileNotFoundException e) {
            logger.error("创建ZIP文件失败", e);
        } finally {
            try {
                if (zos != null) {
                    zos.close();
                }
                if (fos !=null){
                    fos.close();
                }
            } catch (IOException e) {
                logger.error("创建ZIP文件失败", e);
            }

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
//                        if (zos !=null){
//                            zos.close();
//                        }
                    } catch (IOException e) {
                        logger.error("创建ZIP文件失败", e);
                    }
                }
            }
        }
    }

    @Override
    public List<SlicingResponse.SlicingCatalogue> analysisFileCatalogue(String filePath) {
        String minioPath = getMinioPath(filePath);
        //获取文件路径
        File file = new File(filePath);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try {
            org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, minioPath), file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        PDDocument doc = null;
        List<SlicingResponse.SlicingCatalogue> slicingCatalogues = new ArrayList<>();
        try (FileInputStream fis = new FileInputStream(file)){
            PDFParser parser = new PDFParser(RandomAccessReadBuffer.createBufferFromStream(fis));
            doc = parser.parse();
            PDDocumentOutline outline = doc.getDocumentCatalog().getDocumentOutline();
            if (outline != null) {
                FileUtils.printBookmarks(outline, slicingCatalogues);
            }
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }finally {
            //file.delete();
            try {
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return slicingCatalogues;
    }

    @Override
    public List<SlicingResponse.SlicingCatalogue> analysisWordFileCatalogue(String filePath) {
        String minioPath = getMinioPath(filePath);
        //获取文件路径
        File file = new File(filePath);
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try {
            org.apache.commons.io.FileUtils.copyInputStreamToFile(minioGetObject(bucketName, minioPath), file);
        } catch (IOException e) {
            e.printStackTrace();
        }
        InputStream sourceInputStream = null;
        List<SlicingResponse.SlicingCatalogue> slicingCatalogues = new ArrayList<>();
        try {
            sourceInputStream = new FileInputStream(file);
            Document document = new Document(sourceInputStream);
            slicingCatalogues = FileUtils.printWordBookmarks(document);

        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        }finally {
            //file.delete();
            try {
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return slicingCatalogues;
    }

    @Override
    public Presentation getPPTDocumentUtil(SlicingInfo slicingInfo) {
        String initFilePath = slicingInfo.getUploadRootPath() + slicingInfo.getSourceFilePath();

        Presentation pres = null;

        //minio地址
        String minioPath = getMinioPath(initFilePath);
        downMinioFile(initFilePath);

        // aspose-slides依赖版本22.5不需要增加设置授权
        String licenseXml = SlicingConstKit.LICENSE_ALL;
        License aposeLic = new License();
        aposeLic.setLicense(licenseXml);

        InputStream fileInput;
        fileInput = minioGetObject(bucketName, minioPath);


        pres = new Presentation(fileInput);

        //        try (InputStream fileInput = new FileInputStream(initFilePath);InputStream license = loader.getResourceAsStream(ConstKit.LICENSE_SLIDES)){
//
//            aposeLic.setLicense(license);
//
//            pres = new Presentation(fileInput);
//
//        } catch (IOException e) {
//
//            logger.error("获取PPT文档失败", e);
//        }

        return pres;
    }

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
     *
     * @param bucketName 存储桶名称。
     * @param objectName 存储桶里的对象名称
     * @return
     * @throws Exception
     */
    public StatObjectResponse statObject(String bucketName, String objectName) throws Exception {
        StatObjectResponse statObjectResponse = minioClient.statObject(StatObjectArgs.builder().bucket(bucketName).object(objectName).build());
        return statObjectResponse;
    }

    public void minioDelete(String bucketName, String path) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder().bucket(bucketName).object(path).build());
        } catch (Exception e) {
            logger.error(e.getMessage());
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
            logger.error(e.getMessage());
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
        try {
            String contentType = "application/octet-stream";
            String suffix=path.substring(path.lastIndexOf(".")+1);
            if (org.apache.commons.lang3.StringUtils.isNotEmpty(FileTypeEnum.fromName(suffix))){
                contentType = FileTypeEnum.fromName(suffix);
            }

            minioClient.putObject(
                    PutObjectArgs.builder().bucket(bucketName).object(path).stream(
                            stream, stream.available(), -1)
                            .contentType(contentType)
                            .build());
            stream.close();
        } catch (Exception e) {
            logger.error(e.getMessage());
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

    public void saveFile(InputStream stream, String path) {
        //path参考C:/DeskMedia/meeting/UploadFile/IconImg/xx.img
        String minioPath = getMinioPath(path);
        try {
            this.minioPutObject(stream, minioPath, bucketName);
        } catch (Exception e) {
            logger.error(e.getMessage());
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

    //上传本地文件夹内全部文件到minio
    @Override
    public void saveFolder(String folderPath){
        List<File> list = FileUtils.getAllFile(folderPath);
        if (CollectionUtil.isNotEmpty(list)){
            list.stream().forEach(f->{
                String minioPath = getMinioPath(f.getPath());
                try {
                    this.minioPutObject(new FileInputStream(f), minioPath, bucketName);
                } catch (Exception e) {
                    logger.error(e.getMessage());
                }
            });
        }
    }

    @Override
    public void saveMinioFile(InputStream stream, String path) {
        //path参考C:/DeskMedia/meeting/UploadFile/IconImg/xx.img
        String minioPath = getMinioPath(path);
        try {
            this.minioPutObject(stream, minioPath, bucketName);
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    @Override
    public void downMinioFile(String path) {
        String newPath = path.replaceAll("\\\\","/");
        try {
            //判断minio中是否存在文件
            StatObjectResponse statObjectResponse = minioFileStat(bucketName, newPath);
            File file = new File(path);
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
    public void deleteLocalFile(String path) {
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

    public StatObjectResponse minioFileStat(String bucketName, String filePath) throws Exception {
        String minioPath = getMinioPath(filePath);
        return statObject(bucketName, minioPath);
    }

    public PDDocument getPDFDecryptDcumentMinioUtil(SlicingInfo slicingInfo) throws IORuntimeException, IOException {

        PDDocument document = null;

        FileInputStream stream = null;

        //解密转换
        InputStream is = null;
        downMinioFile(slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath());
        try {

            //分开判断，如果上传的是PDF格式的文件进行切图，文件是加密状态，如果是非PDF的文档，生成的PDF文件则是非加密状态
            if (slicingInfo.getSourceSuffix().equals("pdf")) {
                is = new FileInputStream(slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath());
                // 判断是否有密码
                document = StringUtils.isEmpty(slicingInfo.getPassword()) ? Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(is)) : Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(is), slicingInfo.getPassword());
            } else {
                stream = new FileInputStream(slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath());
                document = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(stream));
            }

        } finally {

            if (stream != null) {
                stream.close();
            }

            if (is != null) {
                is.close();
            }
        }

        return document;
    }

}


