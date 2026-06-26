package com.slicing.utils;


import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.io.IORuntimeException;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.aspose.cells.CellsException;
import com.aspose.cells.Workbook;
import com.aspose.slides.IPresentationInfo;
import com.aspose.slides.InvalidPasswordException;
import com.aspose.slides.Presentation;
import com.aspose.slides.PresentationFactory;
import com.aspose.words.*;
import com.deskmedia.exception.OtherException;
import com.slicing.core.SlicingInfo;
import com.deskmedia.dto.http.response.SlicingResponse;
import com.slicing.utils.SM4.SM4Utils;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.interactive.action.PDActionGoTo;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.destination.PDPageDestination;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineItem;
import org.apache.pdfbox.pdmodel.interactive.documentnavigation.outline.PDOutlineNode;
import org.ofdrw.converter.ConvertHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.MessageFormat;
import java.util.List;
import java.util.*;
import java.util.zip.ZipOutputStream;

/**
 * Created with IntelliJ IDEA.
 * Description: 切图工具类
 * @Author:chenjiacheng
 * @Date:2019/3/4 15:46
 */
public interface FileUtils {

    /**
     * WORD格式
     */
    public String[] WORD_EXTENSION = {"doc", "docx"};

    /**
     * PPT格式
     */
    public String[] PPT_EXTENSION = {"ppt", "pptx"};

    /**
     * EXCEL格式
     */
    public String[] EXCEL_EXTENSION = {"xls", "xlsx"};

    /**
     * 旋转
     */
    float rotation = 0f;

    /**
     * zoom相当于清晰度
     */
    float zoom = 2.5f;

    Logger logger = LoggerFactory.getLogger(FileUtils.class);

    Presentation getPPTDocument(SlicingInfo slicingInfo);

    String redFilesConvertedBlackWhiteFiles(SlicingInfo slicingInfo);

    /**
     * Created with IntelliJ IDEA.
     * Description: 计算每组线程需要切图的数量
     *
     * @Author:chenjiacheng
     * @Date:2019/2/21 17:50
     */
    static Set<List<Integer>> calculatEachGroupPageNumber(int totalThreadNumber, int pageCount) {

        //每个线程负责切图的页数 余数无限向上取整
        int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(totalThreadNumber), 0, RoundingMode.UP).intValue();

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

                //如果当前组只有一页且上一组不为空 就添加到上一组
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

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取切图文件名
     *
     * @param filePrefix  文件名
     * @param pageIndex   当前页
     * @param fileSuffix  文件后缀
     * @param imageSuffix 输出文件后缀
     * @return KbMlPhJUXY1_0_doc.jpg
     * @Author:chenjiacheng
     * @Date:2019/3/4 16:13
     */
    static String assembleImageName(String filePrefix, int pageIndex, String fileSuffix, String imageSuffix) {


        String strBuff = filePrefix +
                "_" +
                pageIndex +
                "_" +
                fileSuffix +
                "." +
                imageSuffix;

        return strBuff;
    }

    List<String> splitPdfDocument(int singlePdfPageNumber, PDDocument document, String initFilePath, String uploadRoot);

    String saveSplitPDDocument(String initFilePath, int sort, PDDocument outSplitDocument, String uploadRoot);

    /**
     * 把格式转为excel 列格式(26进制) Jun -> 2019-5-15
     *
     * @param n : 总列数
     * @return : 返回对应的26进制字符串
     * @since : 1.0.0
     */
    static String numberToLetter(int n) {
        if (n < 0) {
            return "";
        }
        int a = n / 26;
        int b = n % 26;
        return numberToLetter(a - 1) + (char) (b + 65);
    }

    void delete(String path) throws IORuntimeException ;

    PDDocument getPDFDecryptDcument(SlicingInfo slicingInfo) throws IORuntimeException, IOException;

    boolean deleteFoldersAndFiles(File dirFile);

    /**
     * 把 wss地址访问转换成 ws地址访访问 用于切图成功时链接内部websocket发送命令
     * 不影响其他的使用规则，如果不是wss的访问地址则返回原来的地址
     * 只用于切图成功之后的链接转换
     *
     * @param wssAddress 链接websocket的地址
     * @return java.lang.String
     * @author YangAoDi
     * @date 2019/9/6 14:36
     */
    static String wssConversionWs(String wssAddress) {
        String wss = "wss";
        // 判断是否是wss访问地址
        if (wssAddress.indexOf(wss) != -1) {
            // 是则截取掉第一个冒号的前缀
            String substring1 = wssAddress.substring(wssAddress.indexOf(":") + 1);
            // 再次检查是否存在冒号
            int i1 = substring1.lastIndexOf(":");
            // 判断是否有端口号
            if (i1 != -1) {
                // 有则直接加ws前缀
                wssAddress = "ws:" + substring1;
            } else {
                // 没有则增加端口号默认8070 并增加ws前缀
                String[] split = substring1.split("/");
                StringBuffer buffer = new StringBuffer();
                int t = 0;
                for (int j = 0; j < split.length; j++) {
                    if (!org.apache.commons.lang3.StringUtils.isEmpty(split[j])) {
                        buffer.append(split[j]);
                        if (t == 0) {
                            buffer.append(":8070");
                            t++;
                        }
                        if (split.length != j + 1) {
                            buffer.append("/");
                        }
                    }
                    System.out.println(j);
                }
                wssAddress = "ws://" + buffer;
            }
        }

        // 返回结果
        return wssAddress;
    }

    void addContainsToFile(String filePath, String findIndex, String contents) throws IOException;

    void createZip(String sourcePath, String zipPath);

    void writeZip(File file, String parentPath, ZipOutputStream zos, String zipPath);
    List<SlicingResponse.SlicingCatalogue> analysisFileCatalogue(String filePath);

    static void printBookmarks(PDOutlineNode bookmark, List<SlicingResponse.SlicingCatalogue> slicingCatalogues) throws IOException {
        PDOutlineItem current = bookmark.getFirstChild();
        while (current != null) {
            SlicingResponse.SlicingCatalogue slicingCatalogue = new SlicingResponse.SlicingCatalogue();
            int pages = 0;
            if (current.getDestination() instanceof PDPageDestination) {
                PDPageDestination pd = (PDPageDestination) current.getDestination();
                pages = pd.retrievePageNumber() + 1;
            }
            if (current.getAction() instanceof PDActionGoTo) {
                PDActionGoTo gta = (PDActionGoTo) current.getAction();
                if (gta.getDestination() instanceof PDPageDestination) {
                    PDPageDestination pd = (PDPageDestination) gta.getDestination();
                    pages = pd.retrievePageNumber() + 1;
                }
            }
            slicingCatalogue.setTitle(current.getTitle());
            slicingCatalogue.setPage(pages);
            slicingCatalogues.add(slicingCatalogue);
            printBookmarks(current, slicingCatalogue.getSlicingCatalogues());
            current = current.getNextSibling();
        }
    }

    List<SlicingResponse.SlicingCatalogue> analysisWordFileCatalogue(String filePath);

    static List<SlicingResponse.SlicingCatalogue> printWordBookmarks(Document document) throws Exception {

        List<SlicingResponse.SlicingCatalogue> data = new ArrayList<>();
        for (Field field : document.getRange().getFields()) {
            if (FieldType.FIELD_HYPERLINK == field.getType()) {
                FieldHyperlink hyperlink = (FieldHyperlink) field;
                if (hyperlink.getSubAddress() != null && hyperlink.getSubAddress().startsWith("_Toc")) {
                    Paragraph tocItem = (Paragraph) field.getStart().getAncestor(NodeType.PARAGRAPH);
                    String ItemStr = tocItem.toString(SaveFormat.TEXT).trim();
                    String[] str = tocItem.getParagraphFormat().getStyleName().split(" ");
                    int level = -1;
                    try {
                        level = Integer.valueOf(str[1]);
                    } catch (Exception e) {
                        continue;
                    }
                    if (level < 0) {
                        continue;
                    }
                    String cutCode = "\t";
                    String[] x = ItemStr.split(cutCode);
                    SlicingResponse.SlicingCatalogue slicingCatalogue = new SlicingResponse.SlicingCatalogue();
                    slicingCatalogue.setDepth(level);
                    if(ItemStr.lastIndexOf(cutCode)>-1){
                        slicingCatalogue.setTitle(ItemStr.substring(0,ItemStr.lastIndexOf(cutCode)).replaceAll(cutCode,""));
                    }else {
                        slicingCatalogue.setTitle(ItemStr.replaceAll(cutCode,""));
                    }

                    try {
                        slicingCatalogue.setPage(Integer.valueOf(x[x.length - 1]));
                    } catch (Exception e) {
                        System.out.println(x[0]);
                    }
                    if (level == 1) {
                        data.add(slicingCatalogue);
                    } else {
                        FileUtils.GetChildTitle(data.get(data.size() - 1), slicingCatalogue);
                    }

                }
            }

        }
        return data;
    }

    static void GetChildTitle(SlicingResponse.SlicingCatalogue parent, SlicingResponse.SlicingCatalogue child) {
        if (parent.getDepth() + 1 == child.getDepth()) {
            List<SlicingResponse.SlicingCatalogue> slicingCatalogues = parent.getSlicingCatalogues();
            slicingCatalogues.add(child);
            parent.setSlicingCatalogues(slicingCatalogues);
        } else {
            GetChildTitle(parent.getSlicingCatalogues().get(parent.getSlicingCatalogues().size() - 1), child);
        }
    }

    static PDDocument getPDFDecryptDcumentUtil(SlicingInfo slicingInfo) throws IORuntimeException, IOException {

        PDDocument document = null;

        FileInputStream stream = null;

        //解密转换
        InputStream is = null;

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

    static boolean deleteFoldersAndFilesUtil(File dirFile) {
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
                deleteFoldersAndFilesUtil(file);
            }
        }

        return dirFile.delete();
    }

    Presentation getPPTDocumentUtil(SlicingInfo slicingInfo);

    static Set<List<Integer>> calculatEachGroupPageNumberUtil(int totalThreadNumber, int pageCount) {

        //每个线程负责切图的页数 余数无限向上取整
        int threadSplitTotalPageNumber = new BigDecimal(pageCount).divide(new BigDecimal(totalThreadNumber), 0, RoundingMode.UP).intValue();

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

                //如果当前组只有一页且上一组不为空 就添加到上一组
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

    static String wssConversionWsUtil(String wssAddress) {
        String wss = "wss";
        // 判断是否是wss访问地址
        if (wssAddress.indexOf(wss) != -1) {
            // 是则截取掉第一个冒号的前缀
            String substring1 = wssAddress.substring(wssAddress.indexOf(":") + 1);
            // 再次检查是否存在冒号
            int i1 = substring1.lastIndexOf(":");
            // 判断是否有端口号
            if (i1 != -1) {
                // 有则直接加ws前缀
                wssAddress = "ws:" + substring1;
            } else {
                // 没有则增加端口号默认8070 并增加ws前缀
                String[] split = substring1.split("/");
                StringBuffer buffer = new StringBuffer();
                int t = 0;
                for (int j = 0; j < split.length; j++) {
                    if (!org.apache.commons.lang3.StringUtils.isEmpty(split[j])) {
                        buffer.append(split[j]);
                        if (t == 0) {
                            buffer.append(":8070");
                            t++;
                        }
                        if (split.length != j + 1) {
                            buffer.append("/");
                        }
                    }
                    System.out.println(j);
                }
                wssAddress = "ws://" + buffer;
            }
        }

        // 返回结果
        return wssAddress;
    }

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

    void saveFolder(String folderPath);

    /**
     * xm-mimio存储文件
     * @param stream
     * @param path
     */
    void saveMinioFile(InputStream stream, String path);

    /**
     * xm-mimio下载文件到本地
     * @param path
     */
    void downMinioFile(String path);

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

    void deleteLocalFile(String path);

    /**
     * 新增切图完毕的返回值，原方法不会有返回
     * @param fileUrl
     * @param newFileUrl
     * @return
     */
    static Boolean convertToPdf(String fileUrl, String newFileUrl) {
        InputStream inputStream = null;
        ByteArrayOutputStream baos = null;
        boolean data = false;
        String realfileUrl = fileUrl.replaceAll("\\\\", "/");
        String newRealFileUrl = newFileUrl.replaceAll("\\\\", "/");
        try {
            baos = new ByteArrayOutputStream();


            inputStream = new FileInputStream(realfileUrl);
            ConvertHelper.toPdf(inputStream, baos);
            baos.flush();
            byte[] imageByte = baos.toByteArray();
            data = save2File(newRealFileUrl, imageByte);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            IoUtil.close(inputStream);
            IoUtil.close(baos);
        }
        return data;
    }

    static Boolean convertToPdf(InputStream inputStream) {
        ByteArrayOutputStream baos = null;
        boolean data = false;
        try {
            baos = new ByteArrayOutputStream();
            ConvertHelper.toPdf(inputStream, baos);
            baos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            IoUtil.close(inputStream);
            IoUtil.close(baos);
        }
        return data;
    }

    static boolean save2File(String fname, byte[] msg){
        OutputStream fos = null;
        try{
            File file = new File(fname);
            File parent = file.getParentFile();
            boolean bool;
            if ((!parent.exists()) &&
                    (!parent.mkdirs())) {
                return false;
            }
            fos = new FileOutputStream(file);
            fos.write(msg);
            fos.flush();
            return true;
        }catch (FileNotFoundException e){
            return false;
        }catch (IOException e){
            File parent;
            return false;
        }
        finally{
            if (fos != null) {
                try{
                    fos.close();
                }catch (IOException e) {}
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


    /**
     * 检查是否是加密文件
     *
     * @param docIO
     * @return
     */
    public default boolean checkWordHasPassword(InputStream docIO) {
        InputStream license = null;
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {
                License aposeLic = new License();
                aposeLic.setLicense(license);
            }
            //判断是否是加密文件
            if (null != docIO) {
                try{
                    Document doc = new Document(docIO);
                    return doc.getWriteProtection().isWriteProtected();
                }catch (IncorrectPasswordException e){
                    return true;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtils.closeInputStream(license);
        }
        return false;
    }
    /**
     * 检查ppt是否加密
     *
     * @param inputStream
     * @return boolean
     * @author yezhendong
     * @date 2020/9/12
     */
    public default boolean checkPptHasPassword(InputStream inputStream) {
        InputStream license = null;
        try {
            // aspose-slides依赖版本22.5不需要增加设置授权
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
//            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {
                com.aspose.slides.License aposeLic = new com.aspose.slides.License();
                aposeLic.setLicense(license);
            }
            //判断是否是加密文件
            if (null != inputStream) {
                IPresentationInfo info = PresentationFactory.getInstance().getPresentationInfo(inputStream);
                return info.isEncrypted() || info.isWriteProtected() == 1;
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            closeInputStream(license);
        }
        return false;
    }
    /**
     * 检查excel是否加密
     *
     * @param inputStream
     * @return boolean
     * @author yezhendong
     * @date 2020/9/12
     */
    public default boolean checkExcelHasPassword(InputStream inputStream) {
        InputStream license = null;
        try {
            ClassLoader loader = Thread.currentThread().getContextClassLoader();
            // 凭证文件
            license = loader.getResourceAsStream("license/Aspose.Total.Java.lic");
            if (license != null) {
                com.aspose.cells.License aposeLic = new com.aspose.cells.License();
                aposeLic.setLicense(license);
            }
            //判断是否是加密文件
            if (null != inputStream) {
                try{
                    Workbook workbook = new Workbook(inputStream);
                    return workbook.getSettings().getWriteProtection().isWriteProtected();
                }catch (Exception e){
                    return true;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            FileUtils.closeInputStream(license);
        }
        return false;
    }
    /**
     * 检查pdf是否加密
     *
     * @param inputStream
     * @return boolean
     * @author yezhendong
     * @date 2020/9/12
     */
    public default boolean checkPdfHasPassword(InputStream inputStream) {
        PDDocument document = null;
        boolean hasPassword = false;
        try {
            document = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(inputStream));
        } catch (org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException e) {
            hasPassword = true;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (document != null) {
                    document.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return hasPassword;
    }

    public default void cleanPassword(String path, String ext, String password) throws FileNotFoundException {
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
                IoUtil.close(fos);
            } catch (IncorrectPasswordException | InvalidPasswordException | CellsException | org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException e) {
                throw new OtherException("密码错误");
            } catch (Exception e) {
                throw new OtherException("处理失败");
            } finally {
                FileUtils.closeInputStream(license);
                IoUtil.close(fos);
            }
        } else {
            throw new FileNotFoundException();
        }
    }
}
