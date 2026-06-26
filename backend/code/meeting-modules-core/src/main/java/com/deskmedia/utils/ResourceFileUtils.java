package com.deskmedia.utils;

import cn.hutool.core.io.IoUtil;
import com.deskmedia.config.file.property.FileMinioClientProperties;
import com.deskmedia.thread.ApplicationContextProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.util.ResourceUtils;

import java.io.*;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Resource目录文件操作工具类
 * @author chenjc
 * @date 2024-10-09 17:08
 */
@Slf4j
public class ResourceFileUtils {


    public static List<String> copyFilesFromDir(String classpathFolder, File targetFolder, boolean isOverride ){

        try {
            Resource[] resources = new PathMatchingResourcePatternResolver().getResources(ResourceUtils.CLASSPATH_URL_PREFIX + classpathFolder + "/*.*");

            Arrays.stream(resources).parallel().forEach(classpathResource -> {
                File targetFile = new File(targetFolder + "/" + classpathResource.getFilename());
                if(targetFile.exists() && !isOverride){
                    return;
                }
                if(!targetFile.exists()){
                    targetFile.getParentFile().mkdirs();
                }
                boolean copySuccess = false;
                try(InputStream fis = classpathResource.getInputStream();
                    FileOutputStream fot = new FileOutputStream(targetFile)){
                    IoUtil.copy(fis, fot);
                    copySuccess = true;
                } catch (Exception e){
                    log.warn("初始化基础数据，从classpath复制文件失败，源classpath文件夹=" + classpathFolder);
                }

                if(copySuccess){
                    boolean minioEnabled = Optional.ofNullable(ApplicationContextProvider.getApplicationContext().getEnvironment().getProperty("server.clustered.minio.enabled", Boolean.class)).orElse(Boolean.FALSE);
                    if(minioEnabled){
                        try(InputStream targetFileInputStream = Files.newInputStream(targetFile.toPath())){
                            //复制文件到minio中
                            FileUtils fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
                            fileUtils.saveFile(targetFileInputStream, targetFile.getAbsolutePath());
                        } catch (IOException e) {
                            log.warn("初始化基础数据，复制UploadFile文件到minio失败=" + targetFile.getAbsolutePath());
                        }
                    }
                }

            });

            return Arrays.stream(resources).map(e -> e.getFilename()).collect(Collectors.toList());
        } catch (IOException e) {
            log.warn("初始化基础数据，从classpath复制文件失败，源classpath文件夹=" + classpathFolder);
        }

        return new ArrayList<>();
    }

    public static void copyFileFromFile(String classpathFile, File targetFile, boolean isOverride ){

        Resource resources = new PathMatchingResourcePatternResolver().getResource(ResourceUtils.CLASSPATH_URL_PREFIX + classpathFile);

        if(targetFile.exists() && !isOverride){
            return;
        }
        if(!targetFile.exists()){
            targetFile.getParentFile().mkdirs();
        }
        boolean copySuccess = false;
        try(InputStream fis = resources.getInputStream();
            FileOutputStream fot = new FileOutputStream(targetFile)){
            IoUtil.copy(fis, fot);
            copySuccess = true;
        } catch (Exception e){
            log.warn("初始化基础数据，从classpath复制文件失败，源classpath文件夹=" + classpathFile);
        }

        if(copySuccess){
            boolean minioEnabled = Optional.ofNullable(ApplicationContextProvider.getApplicationContext().getEnvironment().getProperty("server.clustered.minio.enabled", Boolean.class)).orElse(Boolean.FALSE);
            if(minioEnabled){
                try(InputStream targetFileInputStream = Files.newInputStream(targetFile.toPath())){
                    //复制文件到minio中
                    FileUtils fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
                    fileUtils.saveFile(targetFileInputStream, targetFile.getAbsolutePath());
                } catch (IOException e) {
                    log.warn("初始化基础数据，复制UploadFile文件到minio失败=" + targetFile.getAbsolutePath());
                }
            }
        }

    }

}
