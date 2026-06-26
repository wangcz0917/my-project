package com.deskmedia.utils;

import com.deskmedia.enumer.FilePathEnum;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;

/**
 * pdf文件内容提取工具类
 * @author chenjc
 * @date 18/6/2024 14:39
 */
@Slf4j
public class PdfExtractUtil {

    private static String OS = System.getProperty("os.name").toLowerCase();


    /**
     * 识别引擎，注意当环境变量中不包含数据文件路径时，对象为空
     */
    private static ITesseract tesseract = null;


    public static synchronized String readPDF(String uploadRoot, String pdfFilePath, String filePassword) throws IOException, TesseractException {
        String result = null;
        File pdfFile = new File(pdfFilePath);
        //windows环境，采用test4j读取PDF内容
        //强制使用POI读取PDF内容，减少服务器压力
        if(OS.contains("windows") && false){

            //识别引擎不能为空
            if(tesseract == null){

                String tessDataPath = uploadRoot + FilePathEnum.test4j_path.getValue();
                File test4jFile = new File(tessDataPath + "/chi_sim.traineddata");
                if(test4jFile.exists() && test4jFile.isFile()){
                    tesseract = new Tesseract();
                    tesseract.setDatapath(tessDataPath);
                    tesseract.setLanguage("chi_sim");
                }
            }

            if(tesseract != null){
                result = tesseract.doOCR(new File(pdfFilePath));
            }

        }
        //非windows环境，采用POI读取PDF内容
        else{

            try(PDDocument pdDocument = Loader.loadPDF(pdfFile, filePassword)){
                PDFTextStripper pdfTextStripper = new PDFTextStripper();
                result = pdfTextStripper.getText(pdDocument);
            }
        }
        return result;
    }



}
