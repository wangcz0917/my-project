package com.slicing.utils;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;

import java.io.File;

@Slf4j
public class FontUtils {

    private static final String windowsFontsPath = "C:\\Windows\\Fonts";
    private static final String linuxFontsUploadDir = "/usr/local/share/fonts";

    public static void windowsRegisterFont(String fontPath, String fontName) throws Exception{

        fontPath = fontPath.replaceAll("/", "\\\\");
        log.info("正在复制字体文件到: " + windowsFontsPath);
        //如果字体文件已经存在则跳过
        File sourceFile = new File(fontPath);
        if(!sourceFile.exists()){
            log.error("复制字体文件失败，源字体文件不存在, 文件：" + fontPath);
        }
        if(new File(windowsFontsPath + "\\" + sourceFile.getName()).exists()){
            log.info("复制字体文件中止，字体文件已存在，跳过复制，文件：" + windowsFontsPath + "\\" + sourceFile.getName());
            return;
        }
        FileUtil.copy(fontPath, windowsFontsPath, true);
        log.info("复制字体文件到成功: " + windowsFontsPath);
    }

    public static void linuxRegisterFont(String fontPath, String fontName) throws Exception{

        fontPath = fontPath.replaceAll("\\\\", "/");
        log.info("正在复制字体文件到: " + linuxFontsUploadDir);
        File file = new File(linuxFontsUploadDir);
        if (!file.exists()) {
            System.out.println("创建系统字体目录: " + linuxFontsUploadDir);
            file.mkdirs();
        }
        FileUtil.copy(fontPath, linuxFontsUploadDir, true);
        log.info("正在刷新字体缓存刷新...");
        String[] command = {"fc-cache", "-f", "-v"};
        ProcessBuilder processBuilder = new ProcessBuilder(command);
        Process process = processBuilder.start();
        String line;
        int exitCode = process.waitFor();
        if (exitCode == 0) {
            log.info("字体缓存刷新成功！");
            log.info("字体 '" + fontName + "' 已为系统所有用户安装。");
        } else {
            log.info("刷新字体缓存失败，退出代码: " + exitCode);
        }

    }


}
