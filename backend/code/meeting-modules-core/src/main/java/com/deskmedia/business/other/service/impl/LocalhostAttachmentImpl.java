package com.deskmedia.business.other.service.impl;

import com.deskmedia.utils.FileUtils;
import org.apache.http.client.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.UUID;

@Service
public class LocalhostAttachmentImpl implements AttachmentService {

    @Autowired
    private FileUtils fileUtils;


    @Override
    public String upload(String uploadRoot, File file, String type) throws Exception {

        //不同类型的文件调用不同的方法处理
        InputStream in = new FileInputStream(file);
        return this.upload(uploadRoot, in, type);
    }

    @Override
    public String upload(String uploadRoot, InputStream inputStream, String type) throws IOException {
        String fileName = FileUtils.getFileName(type);
        // 保存
        fileUtils.saveFile(inputStream, uploadRoot + "/" + fileName);
        return fileName;
    }

    @Override
    public String upload(InputStream inputStream, String suffix, String filePath) throws IOException {
        String fileName = FileUtils.getFileName(suffix);
        // 保存
        fileUtils.saveFile(inputStream, filePath + "/" + fileName);
        return fileName;
    }

    @Override
    public String upload(InputStream inputStream, String type, String fileName,String filePath) throws IOException {

        fileName = fileName + "." + type;

        // 保存
        fileUtils.saveFile(inputStream, filePath + "/" + fileName);
        return fileName;
    }

    @Override
    public void upload(InputStream inputStream, String filePath) throws IOException {
        // 保存
        fileUtils.saveFile(inputStream, filePath);
    }

    @Override
    public String logoUpload(InputStream inputStream, String suffix, String filePath, String fileName) throws Exception {
        fileName = fileName + "." + suffix;
        // 保存;
        fileUtils.saveFile(inputStream, filePath + "/" + fileName);
        return fileName;
    }


    @Override
    public String uploadBase64(String base64, String type, String filePath){
        String fileName = FileUtils.getFileName(type);
        //保存
        fileUtils.base64StrToImage(base64, filePath + "/" + fileName);
        return fileName;
    }


    @Override
    public String uploadBase64(String base64, String type, String filePath,String picName){
        StringBuffer sb = new StringBuffer();
        //判断图片名称是否为空字符串
        if ("".equals(picName)){
            //是空字符串则随机数当作图片名称
            sb.append(UUID.randomUUID());
        }else {
            //不是空字符串则直接用作图片名称
            sb.append(picName);
        }
        sb.append(".");
        sb.append(type);
        String fileName = sb.toString();
        //保存
        fileUtils.base64StrToImage(base64, filePath + "/" + fileName);
        return fileName;
    }


    @Override
    public String uploadWithMeetingId(InputStream inputStream, String originalFilename, String meetingId, String path) throws IOException {

        String type = FileUtils.getFileType(originalFilename).toLowerCase();

        String filePath = FileUtils.getFileName(type, meetingId);

        //保存
        fileUtils.saveFile(inputStream, path + "/" + filePath);

        return filePath;
    }

    @Override
    public String upload(File file, String type, String meetingId, String path) throws Exception {

        //不同类型的文件调用不同的方法处理
        try(InputStream inputStream = new FileInputStream(file)){
            return this.uploadWithMeetingId(inputStream, type, meetingId, path);
        }
    }


    @Override
    public int delete(String uploadRoot, String id) {
        String filePath = uploadRoot + "/" + id;
        if (fileUtils.deleteFile(filePath)) {
            return 1;
        } else {
            return -1;
        }
    }



    public String generatePath(String dirName) {
        String path = dirName + DateUtils.formatDate(new Date(), "yyyy/MM/dd/");
        File file = new File(path);
        if (!file.exists()) {
            file.mkdirs();
        }
        return path;
    }

}
