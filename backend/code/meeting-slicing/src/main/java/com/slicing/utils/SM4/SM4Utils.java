package com.slicing.utils.SM4;

import java.io.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SM4Utils
{
	private static String secretKey = "86C63180C2806ED1F47B859DE501215B";
	/**
	 * <p>
	 * 直接加密原文件
	 * </p>
	 *
	 * @param sourceFilePath
	 */
	public static void encryptFile(String sourceFilePath){
		File sourceFile = new File(sourceFilePath);
		if (sourceFile.exists() && sourceFile.isFile()) {
			FileInputStream in = null;
			BufferedInputStream bufferedIn=null;

			byte[] cache=null;

			FileOutputStream out=null;
			BufferedOutputStream bufferedOut=null;
			try {
				in = new FileInputStream(sourceFile);
				bufferedIn =new BufferedInputStream(in);
				cache = new byte[in.available()];
				bufferedIn.read(cache);

			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				try {
					bufferedIn.close();
					in.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

			try {
				byte[] fileByte= encrypt_Ecb_Padding(cache);
				out = new FileOutputStream(sourceFile);
				bufferedOut =new BufferedOutputStream(out);
				bufferedOut.write(fileByte);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					bufferedOut.close();
					out.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	public static String encryptEcb(String plainText){
		try
		{
			SM4_Context ctx = new SM4_Context();
			ctx.isPadding = true;
			ctx.mode = SM4.SM4_ENCRYPT;

			byte[] keyBytes= Util.hexToByte(secretKey);

			SM4 sm4 = new SM4();
			sm4.sm4_setkey_enc(ctx, keyBytes);
			byte[] encrypted = sm4.sm4_crypt_ecb(ctx, plainText.getBytes());
			String cipherText = Util.getHexString(encrypted);
			if (cipherText != null && cipherText.trim().length() > 0)
			{
				Pattern p = Pattern.compile("\\s*|\t|\r|\n");
				Matcher m = p.matcher(cipherText);
				cipherText = m.replaceAll("");
			}
			return cipherText;
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	public static byte[] encrypt_Ecb_Padding(byte[] data) throws Exception {
		try
		{
			SM4_Context ctx = new SM4_Context();
			ctx.isPadding = true;
			ctx.mode = SM4.SM4_ENCRYPT;

			byte[] keyBytes= Util.hexToByte(secretKey);

			SM4 sm4 = new SM4();
			sm4.sm4_setkey_enc(ctx, keyBytes);
			byte[] encrypted = sm4.sm4_crypt_ecb(ctx, data);
//			String cipherText = Util.getHexString(encrypted);
//			if (cipherText != null && cipherText.trim().length() > 0)
//			{
//				Pattern p = Pattern.compile("\\s*|\t|\r|\n");
//				Matcher m = p.matcher(cipherText);
//				cipherText = m.replaceAll("");
//			}
			return encrypted;
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	/**
	 * <p>
	 * 文件解密,直接解密原文件
	 * </p>
	 *
	 * @param sourceFilePath
	 */
	public static void decryptFile(String sourceFilePath){
		File sourceFile = new File(sourceFilePath);
		byte[] cache = null;

		if (sourceFile.exists() && sourceFile.isFile()) {
			FileInputStream in = null;
			BufferedInputStream bufferedIn=null;

			FileOutputStream out= null;
			BufferedOutputStream bufferedOut=null;
			try {
				in = new FileInputStream(sourceFile);
				bufferedIn = new BufferedInputStream(in);
				cache = new byte[bufferedIn.available()];
				bufferedIn.read(cache);
			} catch (FileNotFoundException e) {
				e.printStackTrace();
			} catch (IOException e) {
				e.printStackTrace();
			} finally {
				try {
					bufferedIn.close();
					in.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

			try {
				byte[] keyByte= Util.hexToByte(secretKey);
				byte[] fileByte=decrypt_Ecb_Padding(cache);

				out = new FileOutputStream(sourceFile);
				bufferedOut =new BufferedOutputStream(out);
				int len = 0;
				bufferedOut.write(fileByte);
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				try {
					bufferedOut.close();
					out.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}
	/**
	 * <p>
	 * 加密文件流
	 * </p>
	 *
	 * @param fileStreaam
	 */
	public static byte[] encryptFileReadOnly(InputStream fileStreaam){
		BufferedInputStream bufferedIn= null;
		byte[] fileArr = null;
		try {
			bufferedIn =new BufferedInputStream(fileStreaam);
			fileArr=new byte[fileStreaam.available()];
			bufferedIn.read(fileArr);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				bufferedIn.close();
				fileStreaam.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		try {
			fileArr=encrypt_Ecb_Padding(fileArr);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return fileArr;
	}
	/** 
	 *  sm4解密 
	 *  @explain 解密模式：采用ECB 
	 *     16进制密钥 
	 *  @param cipherText 
	 *     16进制的加密字符串（忽略大小写） 
	 * @return 解密后的字符串 
	 * @throws Exception 
	 */
	public static String decryptEcb(String cipherText) throws Exception {

		try
		{
			SM4_Context ctx = new SM4_Context();
			ctx.isPadding = true;
			ctx.mode = SM4.SM4_DECRYPT;

			byte[] keyBytes= Util.hexToByte(secretKey);

			SM4 sm4 = new SM4();
			sm4.sm4_setkey_dec(ctx, keyBytes);
			byte[] decrypted = sm4.sm4_crypt_ecb(ctx, Util.hexToByte(cipherText));
			return new String(decrypted);
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	/** 
	 * 解密 
	 * @explain 
	 * @param data 
	 * @return 
	 * @throws Exception 
	 */
	public static byte[] decrypt_Ecb_Padding(byte[] data) throws Exception {
		try
		{
			SM4_Context ctx = new SM4_Context();
			ctx.isPadding = true;
			ctx.mode = SM4.SM4_DECRYPT;

			byte[] keyBytes= Util.hexToByte(secretKey);

			SM4 sm4 = new SM4();
			sm4.sm4_setkey_dec(ctx, keyBytes);
			byte[] decrypted = sm4.sm4_crypt_ecb(ctx, data);
			return decrypted;
		}
		catch (Exception e)
		{
			e.printStackTrace();
			return null;
		}
	}
	/**
	 * <p>
	 * 文件解密 返回文件,不修改原文件
	 * </p>
	 *
	 * @param sourceFilePath
	 * @throws Exception
	 */
	public static byte[] decryptFileReadOnly(String sourceFilePath){
		File file=new File(sourceFilePath);
		InputStream inputStream= null;
		BufferedInputStream bufferedIn= null;
		byte[] keyData = null;
		byte[] fileArr = null;
		try {
			inputStream = new FileInputStream(file);
			bufferedIn =new BufferedInputStream(inputStream);
			fileArr=new byte[inputStream.available()];
			bufferedIn.read(fileArr);
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				bufferedIn.close();
				inputStream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		try {
			fileArr=decrypt_Ecb_Padding(fileArr);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return fileArr;
	}

	public static byte[] decryptFileReadOnly(InputStream inputStream){
		BufferedInputStream bufferedIn= null;
		byte[] fileArr = null;
		try {
			bufferedIn =new BufferedInputStream(inputStream);
			fileArr=new byte[inputStream.available()];
			bufferedIn.read(fileArr);
			// 提前关闭一次文件流，解决文件被占用的问题；
			bufferedIn.close();
			inputStream.close();
		} catch (FileNotFoundException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				bufferedIn.close();
				inputStream.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}

		try {
			fileArr=decrypt_Ecb_Padding(fileArr);
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return fileArr;
	}

	/**
	 * <p>
	 * 文件解密
	 * </p>
	 *
	 * @param sourceFilePath
	 * @param destFilePath
	 * @throws Exception
	 */
	public static void decryptFileCreateNewFile(String sourceFilePath, String destFilePath) throws Exception {
		File sourceFile = new File(sourceFilePath);
		File destFile = new File(destFilePath);
		if (sourceFile.exists() && sourceFile.isFile()) {
			if (!destFile.getParentFile().exists()) {
				destFile.getParentFile().mkdirs();
			}
			destFile.createNewFile();
			FileInputStream in = new FileInputStream(sourceFile);
			FileOutputStream out = new FileOutputStream(destFile);
//			Cipher cipher = generateEcbCipher(ALGORITHM_NAME_ECB_PADDING, Cipher.DECRYPT_MODE, keyByte);
//			CipherOutputStream cout = new CipherOutputStream(out, cipher);
			byte[] cache = new byte[in.available()];


			in.read(cache);
			out.write(decrypt_Ecb_Padding(cache));

//			int nRead = 0;
//			while ((nRead = in.read(cache)) != -1) {
//				out.write(decrypt_Ecb_Padding(cache), 0, nRead);
//				out.flush();
//			}
			out.close();
			in.close();
		}
	}

}
