package com.deskmedia.mqtt;

import lombok.extern.slf4j.Slf4j;
import net.dongliu.apk.parser.ApkFile;
import net.dongliu.apk.parser.bean.ApkMeta;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;

/**
 * apk工具
 * @author yuanlingxiang
 * @date 2023/3/23
 */
@Slf4j
@Component
public class APKUtils {

    private static Logger logger = LoggerFactory.getLogger(APKUtils.class);

    //获取安卓apk相关信息,path都是绝对路径
    public static Map<String,String> findApkDetails(String apkPath,String saveIconPath){
        Map<String,String> map = new HashMap<>();
        try {
            File file = new File(apkPath);
            if (file.exists() && file.isFile()) {
                ApkFile apkFile = new ApkFile(file);
                ApkMeta apkMeta = apkFile.getApkMeta();
                map.put("name",apkMeta.getLabel());
                map.put("packageName",apkMeta.getPackageName());
                map.put("versionCode",String.valueOf(apkMeta.getVersionCode() == null ? null : apkMeta.getVersionCode()));
                map.put("versionName",apkMeta.getVersionName());
                map.put("iconAbsolutePath",saveIconPath);
                map.put("fileSize",String.valueOf(file.length()));
                if(StringUtils.isNotEmpty(saveIconPath) && StringUtils.isNotEmpty(apkMeta.getIcon())){
                    //  拷贝图标
                    saveBit(apkPath,saveIconPath,apkMeta.getIcon());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return map;
    }
    //拷贝图标
    public static void saveBit(String apkPath,String savePath,String apkIconRelPath) throws IOException {
        InputStream inStream = null;
        ByteArrayOutputStream outStream = null;
        FileOutputStream fileOutStream = null;
        try {
            ZipFile zf = new ZipFile(apkPath);
            String myFile = apkIconRelPath;
            ZipEntry ze = zf.getEntry(myFile);
            if (ze != null) {
                logger.info("开始拷贝应用图标：{} -> {}",myFile,savePath);
                //  拷贝出图标
                inStream = zf.getInputStream(ze);
                outStream = new ByteArrayOutputStream();
                //创建一个Buffer字符串
                byte[] buffer = new byte[1024];
                //每次读取的字符串长度，如果为-1，代表全部读取完毕
                int len;
                //使用一个输入流从buffer里把数据读取出来
                while ((len = inStream.read(buffer)) != -1) {
                    //用输出流往buffer里写入数据，中间参数代表从哪个位置开始读，len代表读取的长度
                    outStream.write(buffer, 0, len);
                }
                //把outStream里的数据写入内存
                //得到图片的二进制数据，以二进制封装得到数据，具有通用性
                byte[] data = outStream.toByteArray();
                //new一个文件对象用来保存图片，默认保存当前工程根目录
                File imageFile = new File(savePath);
                //创建输出流
                fileOutStream = new FileOutputStream(imageFile);
                //写入数据
                fileOutStream.write(data);
                logger.info("拷贝应用图标结束");
            }else {
                logger.error("未找到拷贝的应用图标：{}",myFile);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            //关闭流
            if(inStream!=null) inStream.close();
            if(outStream!=null) outStream.close();
            if(fileOutStream!=null) fileOutStream.close();
        }
    }
    //遍历文件（备用方法）
    public static void findFiles(String apkPath) throws IOException {
        ZipInputStream zin = null;
        try {
            //访问apk 里面的文件
            ZipFile zf = new ZipFile(apkPath);
            InputStream in = new BufferedInputStream(new FileInputStream(apkPath));
            zin = new ZipInputStream(in);
            ZipEntry ze;
            while ((ze = zin.getNextEntry()) != null) {
                //out
                System.out.println("开始:"+ze.getName());
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            zin.closeEntry();
        }
    }
}
