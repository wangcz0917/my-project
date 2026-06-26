package com.slicing.api;


import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.aspose.words.FontSettings;
import com.deskmedia.dto.message.messagequeue.FontChangeMessage;
import com.deskmedia.exception.OtherException;
import com.slicing.utils.FontUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.awt.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("config")
public class ConfigApi {

    private static String OS = System.getProperty("os.name").toLowerCase();

    @Value("${upload.root}")
    private String uploadRoot;

    /**
     * 字体变更
     * @param fontChangeMessage
     * @return com.alibaba.fastjson.JSONObject
     * @author chenjc
     * @date 29/8/2024 16:07
     */
    @PostMapping("fontChange")
    public void fontChange(@RequestBody FontChangeMessage fontChangeMessage) {

        log.info("字体变更，收到字体变更消息");


        String uploadRootPath = fontChangeMessage.getUploadRootPath();
        if(StrUtil.isBlank(uploadRootPath)){
            log.error("字体变更，未获取到文件上传根路径");
            return;
        }

        List<File> fontFileList = fontChangeMessage.getFontFilePaths().stream().map((e) -> new File(uploadRoot + e)).collect(Collectors.toList());
        Set<String> fontFolders = fontFileList.stream().map(e -> e.getParentFile().getAbsolutePath()).collect(Collectors.toSet());


        //获取当前的全局FontSettings实例
        FontSettings fontSettings = FontSettings.getDefaultInstance();
        fontSettings.resetFontSources();
        fontSettings.setFontsFolders(fontFolders.toArray(new String[fontFolders.size()]), false);
        log.info("字体变更，已刷新Aspose字体缓存");

        for (File file : fontFileList) {
            try{
                String fontName = file.getName().substring(0, file.getName().lastIndexOf("."));
                if(OS.contains("win")){
                    FontUtils.windowsRegisterFont(file.getAbsolutePath(), fontName);
                }else{
                    FontUtils.linuxRegisterFont(file.getAbsolutePath(), fontName);
                }
                log.info("向操作系统注册字体成功, 字体名称：" + fontName);
            }catch (Exception e){
                log.error("向操作系统注册字体失败", e);
            }

        }
    }







}
