package com.deskmedia.utils;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.FileEncryptDecryptException;
import lombok.extern.slf4j.Slf4j;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.paddings.PKCS7Padding;
import org.bouncycastle.crypto.paddings.PaddedBufferedBlockCipher;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.jce.provider.BouncyCastleProvider;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.security.Security;
import java.util.Arrays;
import java.util.Optional;

@Slf4j
public class SM4Utils {

    /**
     * 若文件大小小于等于2m则全加密
     */
    private static long FULL_ENCRYPT_SIZE = 2097152;


    static {
        // 添加 BouncyCastle 提供者
        Security.addProvider(new BouncyCastleProvider());
    }

    /**
     * SM4 加密（64 字节输入，64 字节输出）
     *
     * @param key  密钥（16 字节）
     * @param data 待加密数据（64 字节）
     * @return 加密后的数据（64 字节）
     */
    private static byte[] sm4Encrypt(byte[] key, byte[] data) {
        if (data.length != 64) {
            throw new IllegalArgumentException("输入数据必须是 64 字节");
        }

        try {
            // 创建 SM4 引擎
            SM4Engine sm4Engine = new SM4Engine();

            // 初始化加密模式
            sm4Engine.init(true, new KeyParameter(key));

            // 加密 64 字节数据（分为 4 个 16 字节分组）
            byte[] output = new byte[64];
            for (int i = 0; i < 4; i++) {
                byte[] inputBlock = new byte[16];
                byte[] outputBlock = new byte[16];
                System.arraycopy(data, i * 16, inputBlock, 0, 16);
                sm4Engine.processBlock(inputBlock, 0, outputBlock, 0);
                System.arraycopy(outputBlock, 0, output, i * 16, 16);
            }

            return output;
        } catch (Exception e) {
            throw new RuntimeException("SM4 加密失败", e);
        }
    }

    /**
     * SM4 加密
     *
     * @param key  密钥（16 字节）
     * @param data 待加密数据
     * @return 加密后的数据
     */
    private static byte[] sm4FullEncrypt(byte[] key, byte[] data) {

        try {

            // Use PKCS7Padding for padding
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(new SM4Engine(), new PKCS7Padding());
            cipher.init(true, new KeyParameter(key));

            byte[] output = new byte[cipher.getOutputSize(data.length)];
            int outputLen = cipher.processBytes(data, 0, data.length, output, 0);
            outputLen += cipher.doFinal(output, outputLen);
            byte[] result = new byte[outputLen];
            System.arraycopy(output, 0, result, 0, outputLen);
            return result;
        } catch (Exception e) {
            throw new RuntimeException("SM4 加密失败", e);
        }
    }


    /**
     * SM4 解密（64 字节输入，64 字节输出）
     *
     * @param key  密钥（16 字节）
     * @param data 待解密数据（64 字节）
     * @return 解密后的数据（64 字节）
     */
    private static byte[] sm4Decrypt(byte[] key, byte[] data) {
        if (data.length != 64) {
            throw new IllegalArgumentException("输入数据必须是 64 字节");
        }

        try {
            // 创建 SM4 引擎
            SM4Engine sm4Engine = new SM4Engine();

            // 初始化解密模式
            sm4Engine.init(false, new KeyParameter(key));

            // 解密 64 字节数据（分为 4 个 16 字节分组）
            byte[] output = new byte[64];
            for (int i = 0; i < 4; i++) {
                byte[] inputBlock = new byte[16];
                byte[] outputBlock = new byte[16];
                System.arraycopy(data, i * 16, inputBlock, 0, 16);
                sm4Engine.processBlock(inputBlock, 0, outputBlock, 0);
                System.arraycopy(outputBlock, 0, output, i * 16, 16);
            }

            return output;
        } catch (Exception e) {
            throw new RuntimeException("SM4 解密失败", e);
        }
    }

    /**
     * SM4 解密（64 字节输入，64 字节输出）
     *
     * @param key  密钥（16 字节）
     * @param data 待解密数据（64 字节）
     * @return 解密后的数据（64 字节）
     */
    private static byte[] sm4FullDecrypt(byte[] key, byte[] data) {

        try {

            // Use PKCS7Padding for padding
            PaddedBufferedBlockCipher cipher = new PaddedBufferedBlockCipher(new SM4Engine(), new PKCS7Padding());
            cipher.init(false, new KeyParameter(key));

            byte[] output = new byte[cipher.getOutputSize(data.length)];
            int outputLen = cipher.processBytes(data, 0, data.length, output, 0);
            outputLen += cipher.doFinal(output, outputLen);
            byte[] result = new byte[outputLen];
            System.arraycopy(output, 0, result, 0, outputLen);
            return result;
        } catch (Exception e) {
            throw new FileEncryptDecryptException("文件SM4解密失败", e);
        }
    }

    /**
     * 使用sm4解密指定文件，并使用解密后的文件替换原文件
     * @param inputFile
     * @param key
     */
    public static void decryptFile(byte[] key, File inputFile, MeetingParamConfig.DatumEncryptConfig datumEncryptConfig){


        File outputFile = new File(inputFile.getAbsolutePath().concat(".decrypt"));
        if(inputFile.length() <= Optional.ofNullable(datumEncryptConfig).map(MeetingParamConfig.DatumEncryptConfig::getAllEncryptSize).orElse(FULL_ENCRYPT_SIZE)){
            processFullFile(false, key, inputFile, outputFile);
        }else {
            processPortionFile(false, key, inputFile, outputFile, datumEncryptConfig.getBodySize(), datumEncryptConfig.getHeadSize());
        }
        if(inputFile.delete()){
            outputFile.renameTo(inputFile);
        }
    }

    /**
     * 使用sm4解密指定文件，并输出到指定文件
     * @param inputFile
     * @param key
     */
    public static void decryptFile(byte[] key, File inputFile, File outputFile, MeetingParamConfig.DatumEncryptConfig datumEncryptConfig){

        if(inputFile.length() <= Optional.ofNullable(datumEncryptConfig).map(MeetingParamConfig.DatumEncryptConfig::getAllEncryptSize).orElse(FULL_ENCRYPT_SIZE)){
            processFullFile(false, key, inputFile, outputFile);
        }else{
            processPortionFile(false, key, inputFile, outputFile, datumEncryptConfig.getBodySize(), datumEncryptConfig.getHeadSize());
        }

    }



    /**
     * 使用sm4加密指定文件，并使用加密后的文件替换原文件
     * @param inputFile
     * @param key
     */
    public static void encryptFile(byte[] key, File inputFile, MeetingParamConfig.DatumEncryptConfig datumEncryptConfig){

        File outputFile = new File(inputFile.getAbsolutePath().concat(".encrypt"));
        if(inputFile.length() <= Optional.ofNullable(datumEncryptConfig).map(MeetingParamConfig.DatumEncryptConfig::getAllEncryptSize).orElse(FULL_ENCRYPT_SIZE)){
            processFullFile(true, key, inputFile, outputFile);
        }else{
            processPortionFile(true, key, inputFile, outputFile, datumEncryptConfig.getBodySize(), datumEncryptConfig.getHeadSize());
        }
        if(inputFile.delete()){
            outputFile.renameTo(inputFile);
        }
    }

    /**
     * 使用sm4加密指定文件，并输出到指定文件
     * @param inputFile
     * @param key
     */
    public static void encryptFile(byte[] key, File inputFile, File outputFile, MeetingParamConfig.DatumEncryptConfig datumEncryptConfig){
        if(inputFile.length() <= Optional.ofNullable(datumEncryptConfig).map(MeetingParamConfig.DatumEncryptConfig::getAllEncryptSize).orElse(FULL_ENCRYPT_SIZE)){
            processFullFile(true, key, inputFile, outputFile);
        }else{
            processPortionFile(true, key, inputFile, outputFile, datumEncryptConfig.getBodySize(), datumEncryptConfig.getHeadSize());
        }
    }

    /**
     * 使用sm4算法处理文件
     * @param encrypt
     * @param key
     * @param inputFile
     * @param outputFile
     * @param bodySize 每块大小
     * @param headSize 每块加/解密大小
     */
    private static void processPortionFile(boolean encrypt, byte[] key, File inputFile, File outputFile, int bodySize, int headSize) {
        long startTime = System.currentTimeMillis();

        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            byte[] header = new byte[headSize];
            byte[] body = new byte[bodySize - headSize];
            while (true) {

                // 读取头部
                int headerRead = fis.read(header);
                if (headerRead == -1) {
                    break; // 文件读取完毕
                }
                //本次读取的数据长度小于headSize，说明文件的剩余部分已不满足加密所需的长度headSize，那么不加密剩余部分，直接把读到的剩余部分写入到目标文件
                if (headerRead < headSize) {
                    fos.write(header, 0, headerRead);
                    break; // 文件读取完毕
                }

                // 加密头部
                byte[] encryptedHeader = encrypt ? sm4Encrypt(key, header) : sm4Decrypt(key, header);
                fos.write(encryptedHeader);

                // 读取 body
                int bodyRead = fis.read(body);
                if (bodyRead == -1) {
                    break; // 文件读取完毕
                }
                // 写入 body
                fos.write(body, 0, bodyRead);
            }
            System.out.println("文件头部加密完成！");
        } catch (Exception e) {
            FileUtil.del(outputFile);
            throw new FileEncryptDecryptException("文件SM4加密失败", e);
        }

        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime);  // 毫秒
        log.info("文件SM4处理成功: 处理方式：{}， 每块大小：{}，每块加密大小：{}，耗时：{}（毫秒），加密文件地址：{}", encrypt ? "加密" : "解密", bodySize, headSize, duration, outputFile.getAbsolutePath());
    }


    /**
     * 使用sm4算法处理文件
     * @param encrypt
     * @param key
     * @param inputFile
     * @param outputFile
     */
    private static void processFullFile(boolean encrypt, byte[] key, File inputFile, File outputFile) {
        long startTime = System.currentTimeMillis();

        try (FileInputStream fis = new FileInputStream(inputFile);
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            //全加密
            byte[] bytes = IoUtil.readBytes(fis);
            byte[] encryptBytes = encrypt ? sm4FullEncrypt(key, bytes) : sm4FullDecrypt(key, bytes);
            fos.write(encryptBytes);
            fos.flush();

        } catch (Exception e) {
            FileUtil.del(outputFile);
            throw new FileEncryptDecryptException("文件SM4加密失败", e);
        }

        long endTime = System.currentTimeMillis();
        long duration = (endTime - startTime);  // 毫秒
        log.info("文件SM4处理成功: 处理方式：{}， 每块大小：{}，每块加密大小：{}，耗时：{}（毫秒），加密文件地址：{}", encrypt ? "加密" : "解密", inputFile.length(), inputFile.length(), duration, outputFile.getAbsolutePath());
    }


    /**
     * 通过会议资料id生成会议资料加密的key
     * @param meetingDatumId 会议资料id
     * @return java.lang.String
     * @author chenjc
     * @date 2025-03-04 14:22
     */
    public static String encryptMeetingDatumKey(String meetingDatumId){
        if(StrUtil.isBlank(meetingDatumId) || meetingDatumId.length() != 32){
            throw new IllegalArgumentException("非法的会议资料id");
        }
        //将会议资料id的前8个字符和后8个字符合并成新字符串，作为对会议资料id加密的key
        String newString = meetingDatumId.substring(0, 8) + meetingDatumId.substring(meetingDatumId.length() - 8);
        //将id转为字节数组并直接取前64作为加密内容
        byte[] bytes = sm4Encrypt(newString.getBytes(), Arrays.copyOf(meetingDatumId.getBytes(), 64));
        //将加密后的字节数组按UTF编码
        String tempKey = new String(bytes, 0, bytes.length, StandardCharsets.UTF_8);
        //取前16位字符作为文件加密key
        String encryptKey = meetingDatumId.substring(0, 16);
        return encryptKey;
    }
}
