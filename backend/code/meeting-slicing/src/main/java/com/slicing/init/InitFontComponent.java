package com.slicing.init;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.ContentType;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONException;
import com.alibaba.fastjson.JSONObject;
import com.aspose.words.FontSettings;
import com.deskmedia.exception.OtherException;
import com.slicing.dto.http.response.SystemFontListResponse;
import com.slicing.utils.FontUtils;
import com.slicing.utils.SlicingConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.MessageFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.FutureTask;

@Slf4j
@Component
public class InitFontComponent {

    private static String OS = System.getProperty("os.name").toLowerCase();

    @Value("${system.url}")
    private String systemUrl;
    @Value("${upload.root}")
    private String uploadRoot;

    public FutureTask<Void> init(){

        FutureTask<Void> voidFutureTask = new FutureTask<>(() -> {


            try {

                //验证管理服务器URL是否为空
                if (StrUtil.isEmpty(systemUrl)) {
                    log.error("获取无纸化字体库时, 未获取到管理服务器URL 请检查配置", new NullPointerException());
                    return null;
                }

                //延迟一段时间再去请求
                Thread.sleep(SlicingConstKit.FIND_ALL_SLICING_PROCESSED_DELAY);

                //获取切图中的无纸化字体库
                String responseInfo= HttpUtil.createPost(systemUrl + SlicingConstKit.systemFontList).contentType(ContentType.JSON.getValue()).execute().body();

                if (StrUtil.isEmpty(responseInfo)) {
                    log.error("获取无纸化字体库接口返回空数据");
                    return null;
                }

                JSONObject responseInfoJson = JSONObject.parseObject(responseInfo);
                JSONArray dataJson = responseInfoJson.getJSONArray("data");

                //判断接口失败返回错误信息
                if (responseInfoJson.getInteger("code") != 0) {
                    log.error(MessageFormat.format("获取无纸化字体库时出现错误：{0}", responseInfoJson.getString("msg")));
                    return null;
                }

                if (dataJson.isEmpty()) {
                    log.warn("调用获取切图中的无纸化字体库成功，但没有字体数据为空");
                    return null;
                }



                //获取系统字体临时目录
                String fontTempFolder = System.getProperty("java.io.tmpdir").concat(UUID.randomUUID().toString());


                Set<String> fontFolder = new HashSet<>();
                fontFolder.add(fontTempFolder);

                List<SystemFontListResponse> systemFontListResponseList = dataJson.toJavaList(SystemFontListResponse.class);
                systemFontListResponseList.parallelStream().forEach(systemFontListResponse -> {
                    File fontFile = new File(uploadRoot + systemFontListResponse.getFontFilePath());
                    fontFolder.add(fontFile.getParentFile().getAbsolutePath());
                });

                //获取当前的全局FontSettings实例
                FontSettings fontSettings = FontSettings.getDefaultInstance();
                fontSettings.setFontsFolders(fontFolder.toArray(fontFolder.toArray(new String[fontFolder.size()])), false);
                log.info("字体变更，已刷新Aspose字体缓存");


                systemFontListResponseList.parallelStream().forEach(systemFontListResponse -> {
                    File fontFile = new File(uploadRoot + systemFontListResponse.getFontFilePath());
                    if(fontFile.exists()){
                        try{
                            String fontName = fontFile.getName().substring(0, fontFile.getName().lastIndexOf("."));
                            if(OS.contains("win")){
                                FontUtils.windowsRegisterFont(fontFile.getAbsolutePath(), fontName);
                            }else{
                                FontUtils.linuxRegisterFont(fontFile.getAbsolutePath(), fontName);
                            }
                            log.info("向操作系统注册字体成功, 字体名称：" + fontName);
                        }catch (Exception e){
                            log.error("向操作系统注册字体失败", e);
                        }
                    }
                });

            } catch (JSONException e){
                log.error("获取无纸化字体库接口调用成功，但解析失败", e);
            } catch (Exception e){
                log.error("获取无纸化字体库失败", e);
            }

            return null;
        });

        return voidFutureTask;
    }
}
