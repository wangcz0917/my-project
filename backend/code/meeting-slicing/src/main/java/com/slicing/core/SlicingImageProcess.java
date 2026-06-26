package com.slicing.core;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ZipUtil;
import com.slicing.thread.ApplicationContextProvider;
import com.slicing.utils.SlicingConstKit;
import com.slicing.utils.FileUtils;
import gov.nist.isg.archiver.DirectoryArchiver;
import gov.nist.isg.archiver.FilesArchiver;
import gov.nist.isg.pyramidio.BufferedImageReader;
import gov.nist.isg.pyramidio.PartialImageReader;
import gov.nist.isg.pyramidio.ScalablePyramidBuilder;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.io.RandomAccessReadBuffer;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.Optional;
import java.util.function.BiFunction;

/**
 * Created on 2020/7/3.
 * 大图转小图处理器
 * @author 叶振东
 */
public class SlicingImageProcess extends SlicingProcess {

    private static final Logger logger = LoggerFactory.getLogger(SlicingImageProcess.class);

    /***
     * 切图信息
     */
    private final SlicingInfo slicingInfo;

    private FileUtils fileUtils;

    public SlicingImageProcess(SlicingInfo slicingInfo) {
        this.slicingInfo = slicingInfo;
    }



    @Override
    public SlicingInfo get() {

        logger.info("大图转小图处理器：开始处理大图");

        //如果文件需要且能够转为小图
        //获取文档文件小写后缀
        String lowerCaseSuffix = slicingInfo.getSourceSuffix().toLowerCase();

        if(!slicingInfo.getNeedConvertSmallPicture()){
            logger.info("大图转小图处理器：该文件处理方式规定不需要转小图");
            return slicingInfo;
        }

        if(!ArrayUtil.contains(SlicingConstKit.IMG_SUFFIX, lowerCaseSuffix)){
            logger.info("大图转小图处理器：该文件不支持转为小图");
            return slicingInfo;
        }

        if(!ArrayUtil.contains(SlicingConstKit.IMG_SUFFIX, lowerCaseSuffix)){
            logger.info("大图转小图处理器：该文件不支持转为小图");
            return slicingInfo;
        }



        //解决多线程无法注入bean
        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        long old = System.currentTimeMillis();
        // 图片文件的地址 如：D:/aaa/bbb/ccc.jpg
        String filePath = slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath());

        File imageFile = new File(filePath);
        // 获取文件的大小字节
        Double dSize = Double.valueOf(Optional.of(imageFile.length()).orElse(0L));
        // 文件的大小字节转兆
        Double aDouble = getByteConverMega(dSize);
        // 认为大图片的大小值
        Double bDouble = 20d;
        // 判断文件的大小是否大于等于20M
        boolean isSize = new BigDecimal(aDouble).compareTo(new BigDecimal(bDouble)) >= 0;
        if(!"dwg".equals(lowerCaseSuffix) && !isSize){
            slicingInfo.setIsSucceedConvertSmallPicture(true);
            logger.info("大图转小图处理器：该文件的大小小于20M，不进行大图转小图");
            return slicingInfo;
        }

        // 图片去掉图片名的路径  如：D:/aaa/bbb/
        String dziPath = filePath.replace(slicingInfo.getSourceFileName().concat(".").concat(slicingInfo.getSourceSuffix()), "");
        // 判断是否是DWG格式的文件
        if (ArrayUtil.contains(SlicingConstKit.DWG_TO_PDF_SUFFIX, slicingInfo.getSourceSuffix())) {
            // 是则DWG文件的PDF文件转成图片之后在大图转换
            // DWG文件转换的PDF文档路径地址
            String filePdfPath = slicingInfo.getUploadRootPath().concat(slicingInfo.getConverPdfPath());
            // 图片文件输出流
            FileOutputStream imageOut = null;
            // 图片文件内存流
            ByteArrayOutputStream imageOutStteam =null;
            try (FileInputStream  fileInputStream = new FileInputStream(filePdfPath);
                 PDDocument  pdfDecryptDcument = Loader.loadPDF(RandomAccessReadBuffer.createBufferFromStream(fileInputStream))){
                // 读取PDF文档
                PDFRenderer pdfRenderer = new PDFRenderer(pdfDecryptDcument);
                // 设置PDF的第一页（DWG文件只有一页数据）的图片数据 若缺少字体则抛出警告EOFException (但不影响转图片的过程)
                BufferedImage image = pdfRenderer.renderImageWithDPI(0, 130, ImageType.RGB);
                // 根据路径读取文件输出流
                imageOut = new FileOutputStream(filePath.replace(slicingInfo.getSourceSuffix(), "").concat(SlicingConstKit.SLICING_IMG_SUFFIX));
                // 声明一个存放图片的内存流
                imageOutStteam = new ByteArrayOutputStream();
                // 图片写入对应的中与图片的格式
                ImageIO.write(image, SlicingConstKit.SLICING_IMG_SUFFIX, imageOutStteam);
                // 根据内存流图像输出图片
                imageOut.write(imageOutStteam.toByteArray());
                // 重新设置要转换大图的图片地址
                filePath = filePath.replace(slicingInfo.getSourceSuffix(), "").concat(SlicingConstKit.SLICING_IMG_SUFFIX);
                // 更改文件的后缀名
                slicingInfo.setSourceSuffix(SlicingConstKit.SLICING_IMG_SUFFIX);
                slicingInfo.setIsSucceedConvertSmallPicture(true);
            } catch (IOException e) {
                slicingInfo.setIsSucceedConvertSmallPicture(false);
                e.printStackTrace();
            } finally {

                if (imageOut != null) {
                    try {
                        imageOut.close();
                    } catch (IOException e) {
                        logger.warn("大图转小图处理器：CAD文件的PDF文件转换图时，关闭图片文件输出流失败", e);
                    }
                }
                if (imageOutStteam != null) {
                    try {
                        imageOutStteam.close();
                    } catch (IOException e) {
                        logger.warn("大图转小图处理器：CAD文件的PDF文件转换图时，关闭图片文件内存流失败", e);
                    }
                }

            }
        }
        try {
            // 创建转换图片的数据对象
            ScalablePyramidBuilder spb = new ScalablePyramidBuilder(254, 1, slicingInfo.getSourceSuffix(), "dzi");
            // 需要转换的图片文件
            PartialImageReader pir = new BufferedImageReader(new File(filePath));
            // 生成大图文件的路径地址
            FilesArchiver archiver = new DirectoryArchiver(new File(dziPath));
            // 进行转换，转换的名称
            spb.buildPyramid(pir, slicingInfo.getSourceFileName(), archiver);

            //将处理结果打包成ZIP文件
            {
                String outFolder = slicingInfo.getUploadRootPath() + slicingInfo.getSlicingFolderPath() + "/" + slicingInfo.getMeetingId() + "/" + slicingInfo.getSourceFileName();
                String dziZipPath = outFolder + "/" + slicingInfo.getSourceFileName() + "_dzi.zip";
                String dziResourceFolderPath = outFolder + "/" + slicingInfo.getSourceFileName() +"_files";
                String dziFilePath = outFolder + "/" + slicingInfo.getSourceFileName() + ".dzi";
                File zipFile = new File(dziZipPath);
                File dziFilePathFile = new File(dziFilePath);
                File dziResourceFolderPathFile = new File(dziResourceFolderPath);
                ZipUtil.zip(zipFile, true, dziFilePathFile, dziResourceFolderPathFile);
                slicingInfo.setDziZipPath(dziZipPath);
            }


            slicingInfo.setMessage("切图成功");
            slicingInfo.setIsSucceedConvertSmallPicture(true);
            logger.info(MessageFormat.format("大图转小图处理器：图片切图成功，共耗时：{0}", ((System.currentTimeMillis() - old) / 1000.0)));
        } catch (Exception e) {
            logger.error(slicingInfo.setMessage("切图失败"), e);
        }finally {
            File file = new File(slicingInfo.getUploadRootPath().concat(slicingInfo.getSourceFilePath()));
            fileUtils.saveFolder(file.getParent());
            fileUtils = null;
        }
        return slicingInfo;
    }


    /**
     * Created with IntelliJ IDEA.
     * Description: 字节转兆
     * @Author:chenjiacheng
     * @Date:2018/12/21 15:26
     */
    public static Double getByteConverMega(Double size) {

        if(size == null){
            return 0D;
        }

        return new BigDecimal(new Double(size / (double) (1024 * 1024)).toString()).setScale(2, BigDecimal.ROUND_HALF_UP).doubleValue();
    }

}
