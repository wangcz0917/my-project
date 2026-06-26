package com.deskmedia.utils;

import cn.hutool.core.util.ZipUtil;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * Created on 2019/11/15.
 *
 * @author 叶振东
 */
public class ZipUtils {

    /**
     * 压缩方法
     *
     * @param srcFilePath
     * @param destFilePath
     * @throws Exception
     */
    public static void zip(String srcFilePath, String destFilePath) {
        File src = new File(srcFilePath);
        if (!src.exists()) {
            throw new RuntimeException(srcFilePath + "不存在");
        }
        ZipUtil.zip(srcFilePath, destFilePath);
    }

    /**
     * 按照原路径的类型就行压缩。文件路径直接把文件压缩，
     *
     * @param src
     * @param zos
     * @param baseDir
     */
    private static void compressbyType(File src, ZipOutputStream zos, String baseDir) {

        if (!src.exists()) {
            return;
        }
        //判断文件是否是文件，如果是文件调用compressFile方法,如果是路径，则调用compressDir方法；
        if (src.isFile()) {
            //src是文件，调用此方法
            compressFile(src, zos, baseDir);

        } else if (src.isDirectory()) {
            //src是文件夹，调用此方法
            compressDir(src, zos, baseDir);

        }

    }

    /**
     * 压缩文件
     */
    private static void compressFile(File file, ZipOutputStream zos, String baseDir) {
        if (!file.exists())
            return;
        try {
            BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file));
            ZipEntry entry = new ZipEntry(baseDir + file.getName());
            zos.putNextEntry(entry);
            int count;
            byte[] buf = new byte[1024];
            while ((count = bis.read(buf)) != -1) {
                zos.write(buf, 0, count);
            }
            bis.close();

        } catch (Exception e) {

        }
    }

    /**
     * 压缩文件夹
     */
    private static void compressDir(File dir, ZipOutputStream zos, String baseDir) {
        if (!dir.exists()) {
            return;
        }
        File[] files = dir.listFiles();
        if (files.length == 0) {
            try {
                zos.putNextEntry(new ZipEntry(baseDir + dir.getName() + File.separator));
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        for (File file : files) {
            compressbyType(file, zos, baseDir + dir.getName() + File.separator);
        }
    }

    /**
     * 验证文件流目录是否符合要求
     * @param file
     * @return
     * @throws IOException
     */
    public static Boolean readZipFileFloder(MultipartFile file) throws IOException {
        ZipInputStream zipInputStream = null;
        String fileder = null;
        String fileder2 = null;
        try {
            ZipEntry zipEntry = null;
            zipInputStream = new ZipInputStream(file.getInputStream());
            while ((zipEntry = zipInputStream.getNextEntry()) != null) {
                //fileder只记录第一个目录
                if (fileder == null){
                    fileder = zipEntry.getName();
                }else {
                    //判断后续文件所在目录，若有文件不在第一个文件下
                    if(zipEntry.getName().indexOf(fileder) != 0){
                        fileder2 = zipEntry.getName();
                        break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }finally {
            if(zipInputStream != null){
                zipInputStream.close();
            }
        }
        //获取到不在同一个文件夹下的文件，即：第一级不是主文件夹
        return fileder2 != null;
    }
}
