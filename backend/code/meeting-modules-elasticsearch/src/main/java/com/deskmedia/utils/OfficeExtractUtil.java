package com.deskmedia.utils;

import com.deskmedia.enums.EsExtractSuffixEnum;
import org.apache.poi.hslf.usermodel.HSLFSlideShow;
import org.apache.poi.hslf.usermodel.HSLFSlideShowImpl;
import org.apache.poi.hssf.extractor.ExcelExtractor;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.sl.extractor.SlideShowExtractor;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.apache.poi.xssf.extractor.XSSFExcelExtractor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * office文件内容提取工具类
 * @author chenjc
 * @date 18/6/2024 14:39
 */
public class OfficeExtractUtil {

    public static String readOffice(String officeFilePath) throws IOException {

        String suffix = officeFilePath.substring(officeFilePath.lastIndexOf(".") + 1);
        String text = "";
        if(EsExtractSuffixEnum.doc.name().equals(suffix) || EsExtractSuffixEnum.docx.name().equals(suffix)){
            text = readWord(officeFilePath);
        }else if(EsExtractSuffixEnum.xls.name().equals(suffix) || EsExtractSuffixEnum.xlsx.name().equals(suffix)){
            text = readExcel(officeFilePath);
        }else if(EsExtractSuffixEnum.ppt.name().equals(suffix) || EsExtractSuffixEnum.pptx.name().equals(suffix)){
            text = readPowerPoint(officeFilePath);
        }
        return text;
    }


    public static String readWord(String wordFilePath) throws IOException {
        String text = null;

        try{
            text = readDoc(wordFilePath);
        }catch (Exception e){
            text = readDocx(wordFilePath);
        }
        return text;

    }

    public static String readDoc(String docFilePath) throws IOException {

        try(FileInputStream fileInputStream =  new FileInputStream(docFilePath);
            XWPFDocument doc = new XWPFDocument(fileInputStream);
            XWPFWordExtractor xwpfWordExtractor = new XWPFWordExtractor(doc)){
            return xwpfWordExtractor.getText();
        }

    }

    public static String readDocx(String docxFilePath) throws IOException {

        try(FileInputStream fileInputStream =  new FileInputStream(docxFilePath);
            HWPFDocument doc = new HWPFDocument(fileInputStream);
            WordExtractor wordExtractor = new WordExtractor(doc)){
            return wordExtractor.getText();
        }
    }



    public static String readExcel(String excelFilePath) throws IOException {

        String text = null;

        try{
            text = readXls(excelFilePath);
        }catch (Exception e){
            text = readXlsx(excelFilePath);
        }
        return text;
    }



    public static String readXls(String xlsFilePath) throws IOException {

        try (InputStream inp = new FileInputStream(xlsFilePath);
             HSSFWorkbook wb = new HSSFWorkbook(new POIFSFileSystem(inp))) {
            ExcelExtractor extractor = new ExcelExtractor(wb);
            extractor.setFormulasNotResults(true);
            extractor.setIncludeSheetNames(false);
            String text = extractor.getText();
            return text;
        }

    }

    public static String readXlsx(String xlsxFilePath) throws IOException {

        try (InputStream inp = new FileInputStream(xlsxFilePath);
             XSSFWorkbook wb = new XSSFWorkbook(inp)) {
            XSSFExcelExtractor extractor = new XSSFExcelExtractor(wb);
            extractor.setFormulasNotResults(true);
            extractor.setIncludeSheetNames(false);
            String text = extractor.getText();
            return text;
        }
    }



    public static String readPowerPoint(String powerpointFilePath) throws IOException {
        String text = null;

        try{
            text = readPPT(powerpointFilePath);
        }catch (Exception e){
            text = readPPTX(powerpointFilePath);
        }
        return text;

    }


    public static String readPPT(String pptFilePath) throws IOException {

        try(HSLFSlideShow hslfSlideShow = new HSLFSlideShow(new HSLFSlideShowImpl(pptFilePath));
            SlideShowExtractor slideShowExtractor = new SlideShowExtractor(hslfSlideShow)){
            return slideShowExtractor.getText();
        }

    }

    public static String readPPTX(String pptxFilePath) throws IOException {

        try(FileInputStream fileInputStream =  new FileInputStream(pptxFilePath);
            XMLSlideShow ppt = new XMLSlideShow(fileInputStream, true);
            SlideShowExtractor slideShowExtractor = new SlideShowExtractor(ppt)){
            return slideShowExtractor.getText();
        }

    }
}
