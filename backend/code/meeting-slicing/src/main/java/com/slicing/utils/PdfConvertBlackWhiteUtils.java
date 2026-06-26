package com.slicing.utils;

import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.pdf.PdfReader;
import com.itextpdf.text.pdf.PdfWriter;
import com.slicing.core.SlicingInfo;
import com.slicing.exception.OtherException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import com.itextpdf.text.Rectangle;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorConvertOp;
import java.io.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.List;

/**
 * Created on 2021/10/12.
 * pdf文件转成黑白文件
 *
 * @author 杨敖迪
 */
public class PdfConvertBlackWhiteUtils {
    private static Logger logger = LoggerFactory.getLogger(PdfConvertBlackWhiteUtils.class);


    /**
     * 红头文件转黑白文件
     *
     * @return
     * @author yangaodi
     * @date 2021/10/13 16:32:00
     */
    public static String redFilesConvertedBlackWhiteFiles(SlicingInfo slicingInfo) {
        // 返回转换之后的pdf路径
        String pdfPath = "";
        try {
            // 转换后的PDF地址
            String converPdfPath = slicingInfo.getUploadRootPath() + slicingInfo.getConverPdfPath();
            // 是红头文件把PDF转成黑白颜色的
            // 获取pdf文件数据
            PDDocument pdfDocument = FileUtils.getPDFDecryptDcumentUtil(slicingInfo);
            // 读取pdf文件数据
            PdfReader pdfReader = new PdfReader(converPdfPath);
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
     * PDF文件转PNG图片，全部页数
     *
     * @param pdDocument 获取PDF文档
     * @param PdfName    pdf名称
     * @param imgDirUrl  图片存放的文件夹
     * @param dpiList    dpi越大转换后越清晰，相对转换速度越慢
     * @return java.util.List<java.lang.String>
     * @author yangaodi
     * @date 2021/10/12 18:00:28
     */
    public static List<HashMap<String, Object>> pdfToImage(PDDocument pdDocument, PdfReader reader, String PdfName, String imgDirUrl, List<Integer> dpiList) {
        // pdf渲染器
        PDFRenderer renderer;
        try {
            // 判断图片存放的文件夹是否存在
            if (createDirectory(imgDirUrl)) {
                // 读取pdf文件到渲染器中
                renderer = new PDFRenderer(pdDocument);
                // 获取文件页数
                int pages = pdDocument.getNumberOfPages();
                // 创建一个StringBuffer对象存放字符串
                StringBuffer imgFilePath = null;
                // 创建返回图片地址map集合图片地址与当前pdf页的宽度
                List<HashMap<String, Object>> imgUrlListMap = new LinkedList<>();
                // 循环转换
                for (int i = 0; i < pages; i++) {
                    // 创建存放数据的map集合对象
                    LinkedHashMap<String, Object> hashMap = new LinkedHashMap<>();
                    // 图片路径加名称地址
                    String imgFilePathPrefix = imgDirUrl + "/" + PdfName;
                    // 重新创建赋值
                    imgFilePath = new StringBuffer();
                    // 组装增加图片文件路径地址
                    imgFilePath.append(imgFilePathPrefix);
                    // 组装增加分割符
                    imgFilePath.append("_");
                    // 组装增加第几页图片
                    imgFilePath.append(String.valueOf(i + 1));
                    // 组装增加后缀
                    imgFilePath.append(".png");
                    // 读取图片文件路径
                    File dstFile = new File(imgFilePath.toString());
                    // pdf渲染图像与DPI
                    BufferedImage image = renderer.renderImageWithDPI(i, dpiList == null ? 130 : dpiList.get(i), ImageType.RGB);
                    // 写入数据中
                    ImageIO.write(image, "png", dstFile);
                    // 获取当前页面矩形数据
                    Rectangle rectangle = reader.getPageSize(i + 1);
                    // 获取pdf当前页的宽度
                    float width = rectangle.getWidth();
                    // 放入图片路径
                    hashMap.put("imgFilePath", imgFilePath.toString());
                    // 放入当前页的宽度
                    hashMap.put("width", width);
                    // 放入当前页面矩形数据
                    hashMap.put("rectangle", rectangle);
                    // 放入返回的集合中
                    imgUrlListMap.add(hashMap);
                }
                // 返回数据
                return imgUrlListMap;
            } else {
                // 抛出异常信息
                throw new OtherException("PDF文档转PNG图片失败：" + "创建" + imgDirUrl + "失败");
            }
        } catch (IOException e) {
            // 抛出异常信息
            throw new OtherException("PDF文档转PNG图片失败", e);
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (pdDocument != null) {
                    try {
                        pdDocument.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    /**
     * 创建文件夹
     *
     * @param folder
     * @return boolean
     * @author yangaodi
     * @date 2021/10/12 17:27:50
     */
    private static boolean createDirectory(String folder) {
        // 读取文件夹
        File dir = new File(folder);
        // 判断文件是否存在
        if (dir.exists()) {
            // 返回存在数据
            return true;
        } else {
            // 不存在则创建路径返回数据
            return dir.mkdirs();
        }
    }

    /**
     * 集合图片设置成黑白色
     *
     * @param imgUrlListMap
     * @return void
     * @author yangaodi
     * @date 2021/10/12 18:00:11
     */
    public static void imgListSetBlackWhite(List<HashMap<String, Object>> imgUrlListMap) {
        try {
            // 判断图片地址集合不为空
            if (!CollectionUtils.isEmpty(imgUrlListMap)) {
                // 循环图片集合地址
                for (int i = 0; i < imgUrlListMap.size(); i++) {
                    // 获取每张图片的数据
                    HashMap<String, Object> stringObjectHashMap = imgUrlListMap.get(i);
                    // 获取图片的路径数据
                    String imgFilePath = String.valueOf(stringObjectHashMap.get("imgFilePath"));
                    // 读取图片文件
                    File img = new File(imgFilePath);
                    // 读取图片数据
                    Image image = ImageIO.read(img);
                    // 图片的高
                    int srcH = image.getHeight(null);
                    // 图片的宽
                    int srcW = image.getWidth(null);
                    // 创建图像缓冲区
                    BufferedImage bufferedImage = new BufferedImage(srcW, srcH, BufferedImage.TYPE_3BYTE_BGR);
                    // 绘制图像
                    bufferedImage.getGraphics().drawImage(image, 0, 0, srcW, srcH, null);
                    // 图片颜色转换运算
                    bufferedImage = new ColorConvertOp(ColorSpace.getInstance(ColorSpace.CS_GRAY), null).filter(bufferedImage, null);
                    // 图片文件输出流
                    FileOutputStream fos = new FileOutputStream(img);
                    // 重新写入图片
                    ImageIO.write(bufferedImage, "png", fos);
                    // 关闭文件输出流
                    fos.close();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new IllegalStateException("图片转换出错！", e);
        }
    }

    /**
     * 图片集合转成pdf文件
     *
     * @param imageUrlListMap 图片地址集合
     * @param pdfPath         pdf文件地址
     * @return java.lang.String
     * @author yangaodi
     * @date 2021/10/12 18:26:55
     */
    public static String imgToPdf(List<HashMap<String, Object>> imageUrlListMap, String pdfPath) {
        // 捕获异常
        try {
            // 创建一个新的pdf文档
            Document doc = new Document(PageSize.A4, 20, 20, 0, 20);
            // 捕获异常
            try {
                // pdf写入
                PdfWriter.getInstance(doc, new FileOutputStream(pdfPath));
            } catch (DocumentException e) {
                // 抛出异常信息
                throw new OtherException("pdf写入失败", e);
            }
            // 打开文档
            doc.open();

            // 循环图片List，将图片加入到pdf中
            for (int i = 0; i < imageUrlListMap.size(); i++) {
                // 获取每张图片的数据
                HashMap<String, Object> stringObjectHashMap = imageUrlListMap.get(i);
                // 获取图片的路径数据
                String imgFilePath = String.valueOf(stringObjectHashMap.get("imgFilePath"));
                // pdf文件的宽度
                float pdfWidth = (float) stringObjectHashMap.get("width");
                // 在pdf创建一页
                doc.newPage();
                // 获取当前页面矩形数据
                Rectangle rectangle = (Rectangle) stringObjectHashMap.get("rectangle");
                // 设置当前页面矩形数据数据
                doc.setPageSize(rectangle);
                // 通过文件路径获取image
                com.itextpdf.text.Image png1 = com.itextpdf.text.Image.getInstance(imgFilePath);
                // 图片的宽度
                float width = png1.getWidth();
                // 计算比列
                float p = pdfWidth / width * 100;
                // 设置细节点校准
                png1.setAlignment(com.itextpdf.text.Image.MIDDLE);
                // 表示是原来图像的比例;
                png1.scalePercent(p);
                // 添加图片到pdf文件中
                doc.add(png1);
            }
            // 关闭文件
            doc.close();
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        // 返回文件地址
        return pdfPath;
    }
}
