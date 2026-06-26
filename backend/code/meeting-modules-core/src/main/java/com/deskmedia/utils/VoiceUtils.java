package com.deskmedia.utils;

import lombok.extern.slf4j.Slf4j;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.*;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Optional;


@Slf4j
public class VoiceUtils {

	private static final int WAV_HEAD_LENGTH = 44;

	/***
	 * 截断文件产生的临时文件后缀
	 */
	private static final String FILE_TRUNCATE_SUFIX = "temp";

	/***
	 * 毫秒
	 */
	private static final BigDecimal msec = new BigDecimal(1000);


	/**
	 * 将流数据存储到wav文件中
	 * 如果文件不存在则自动创建
	 * @author chenjiacheng
	 * @since 2020/8/11 11:23
	 * @param bytes
	 * @param wavFilePath
	 * @return java.io.File
	 */
	public static  void transferBytesToWavFile(byte[] bytes, String wavFilePath) throws IOException {

		boolean newFile = false;
		File file = new File(wavFilePath);

		if (!file.exists()){

			//创建文件
			file.getParentFile().mkdirs();
			file.createNewFile();

			newFile = true;
		}

		try (ByteArrayInputStream byteIs = new ByteArrayInputStream(bytes);
			RandomAccessFile wavRaf = new RandomAccessFile(wavFilePath, "rw")){

			if(newFile){

				wavRaf.seek(WAV_HEAD_LENGTH);
			}else{
				wavRaf.seek(wavRaf.length());
			}

			//当前音频文件大小（需要减去其中的44字节的头部信息）
			long pcmSize = wavRaf.length() == 0 ? 0 : wavRaf.length() - WAV_HEAD_LENGTH;
			byte[] buf = new byte[1024];
			int size;
			while ((size = byteIs.read(buf)) != -1) {
				wavRaf.write(buf, 0, size);
				pcmSize += size;
			}

			//获取默认的头信息
			byte[] header = WaveHeader.defaultWaveHeader(pcmSize);

			//写入头信息
			wavRaf.seek(0);
			wavRaf.write(header);
		}
	}


	/**
	 * 将流数据存储到wav文件中
	 * 如果文件不存在则自动创建
	 * @author chenjiacheng
	 * @since 2020/8/11 11:23
	 * @param bytes
	 * @param wavFilePath
	 * @return java.io.File
	 */
	public static  void transferBytesToWavFile2(byte[] bytes, String wavFilePath) throws IOException {

		boolean newFile = false;

		wavFilePath = wavFilePath.replaceAll("wav", "pcm");

		File file = new File(wavFilePath);

		if (!file.exists()){

			//创建文件
			file.getParentFile().mkdirs();
			file.createNewFile();

			newFile = true;
		}

		try (ByteArrayInputStream byteIs = new ByteArrayInputStream(bytes);
		     RandomAccessFile wavRaf = new RandomAccessFile(wavFilePath, "rw")){

			wavRaf.seek(wavRaf.length());


			//当前音频文件大小（需要减去其中的44字节的头部信息）
			long pcmSize = wavRaf.length();
			byte[] buf = new byte[1024];
			int size;
			while ((size = byteIs.read(buf)) != -1) {
				wavRaf.write(buf, 0, size);
				pcmSize += size;
			}
		}
	}



	/**
	 * 计算wav音频时长
	 * 计算公式 （音频文件大小 - wav头部大小）/ （采样率 * 比特率 * 声道数量 / 8）
	 * @author chenjiacheng
	 * @since 2020/8/14 11:51
	 * @param file
	 * @return int
	 */
	public static int getWavLength(File file, AudioFormat format) throws IOException, UnsupportedAudioFileException {

		long length = file.length();

		//每秒字节数
		BigDecimal secondByteSize = VoiceUtils.secondByteSize(format);

		//音频数据大小
		//减去44表示去除wav文件头部固定大小得出音频数据大小
		BigDecimal voiceSize = new BigDecimal(length - 44);

		//返回音频总长度 单位秒
		return voiceSize.divide(secondByteSize, 0, BigDecimal.ROUND_HALF_UP).intValue();
	}



	/**
	 * 根据音频格式计算每秒字节数
	 * @author chenjiacheng
	 * @since 2020/8/17 9:22
	 * @param format
	 * @return java.math.BigDecimal
	 */
	public static BigDecimal secondByteSize(AudioFormat format){

		//比特率
		int sampleSizeInBits = format.getSampleSizeInBits();
		//声道数量
		int channels = format.getChannels();
		//采样率
		float sampleRate = format.getSampleRate();

		//每秒字节
		//除以8表示将单位由bit换算为字节
		return  new BigDecimal(sampleRate * sampleSizeInBits * channels).divide(new BigDecimal(8), 0, BigDecimal.ROUND_HALF_UP);
	}



	/**
	 * 指定位置复制语音音频文件
	 * @author chenjiacheng
	 * @since 2020/8/17 10:06
	 * @param targetPath 目标音频路径
	 * @param sourcePath 源音频路径
	 * @param begin	源音频开始截取位置 时间戳 -1表示音频最初位置
	 * @param end	源音频结束截取位置 时间戳 -1表示音频最大位置
	 * @return void
	 */
	public static void copyVoiceSpecifiedPosition(String targetPath, String sourcePath, int begin, int end) throws IOException, UnsupportedAudioFileException {

		File sourceFile = new File(sourcePath);

		File targetFile = new File(targetPath);


		try(FileOutputStream targetFos = new FileOutputStream(targetFile);
		    FileChannel targetChannel = targetFos.getChannel();
		    FileInputStream sourceFis = new FileInputStream(sourceFile);
			FileChannel sourceChannel = sourceFis.getChannel();
		    AudioInputStream sourceAis = AudioSystem.getAudioInputStream(new BufferedInputStream(sourceFis))){

			//计算每秒字节数量
			BigDecimal secondByteSize = Optional.ofNullable(VoiceUtils.secondByteSize(sourceAis.getFormat())).orElse(BigDecimal.ZERO);

			//计算开始字节位置
			//-1表示音频最初位置
 			long beginByteIndex = begin == -1 ? 0L : new BigDecimal(begin).divide(msec, 0, BigDecimal.ROUND_HALF_UP).multiply(secondByteSize).longValue();

			//计算结束字节位置
			//-1表示音频最大位置
			long endByteIndex = end == -1 ? sourceChannel.size() : new BigDecimal(end).divide(msec, 0, BigDecimal.ROUND_HALF_UP).multiply(secondByteSize).longValue();


			//计算总文件大小
			long totalByteSize = endByteIndex - beginByteIndex;

			//获取默认的头信息
			byte[] header = WaveHeader.defaultWaveHeader(totalByteSize);

			//写入头信息
			targetFos.write(header);

			//开始截取
			int loopSize = 1024;

			ByteBuffer byteBuffer = ByteBuffer.allocate(loopSize);

			//定位到开始字节位置
			sourceChannel.position(beginByteIndex);

			//读取的字节数
			int readLen = 0;

			//已到达文件结束位置
			//已到达结束字节位置
			//未读到数据或缓冲区大小为零
			while ((readLen = sourceChannel.read(byteBuffer)) != -1 && sourceChannel.position() <= endByteIndex && readLen != 0){

				byteBuffer.flip();
				targetChannel.write(byteBuffer);
				byteBuffer.clear();

				//防止超过目标字节位置
				if(endByteIndex - sourceChannel.position() <= loopSize){

					//距离目标字节位置不足1024时就只读取当前位置距离目标字节的大小
					byteBuffer = ByteBuffer.allocate(Long.valueOf(endByteIndex - sourceChannel.position()).intValue());
				}
			}

			targetChannel.force(true);
		}
	}


	/**
	 * 删除音频文件的指定位置
	 * @author chenjiacheng
	 * @since 2020/8/17 10:06
	 * @param sourcePath 源音频路径
	 * @param targetPath 新音频路径
	 * @param begin	源音频开始截取位置 时间戳 -1表示音频最初位置
	 * @param end	源音频结束截取位置 时间戳 -1表示音频最大位置
	 * @return void
	 */
	public static void deleteVoiceSpecifiedPosition(String sourcePath, String targetPath, int begin, int end) throws IOException, UnsupportedAudioFileException {

		boolean successful = true;

		//源文件
		File sourceFile = new File(sourcePath);

		//临时文件
		File tempTargetFile = new File(targetPath);

		//先将源文件中的符合条件的部分写入临时文件，然后删除源文件，最后再将临时文件改为与源文件
		try(FileInputStream sourceFos = new FileInputStream(sourceFile);
		    FileChannel sourceChannel = sourceFos.getChannel();
		    FileOutputStream targetFos = new FileOutputStream(tempTargetFile);
		    FileChannel targetChannel = targetFos.getChannel();
		    AudioInputStream sourceAis = AudioSystem.getAudioInputStream(new BufferedInputStream(sourceFos))){

			//计算每秒字节数量
			BigDecimal secondByteSize = Optional.ofNullable(VoiceUtils.secondByteSize(sourceAis.getFormat())).orElse(BigDecimal.ZERO);

			//计算开始字节位置
			//-1表示音频数据最初位置
			long beginByteIndex = begin == -1 ? 0L : new BigDecimal(begin).divide(msec, 2, BigDecimal.ROUND_HALF_UP).multiply(secondByteSize).longValue();

			//计算结束字节位置
			//-1表示音频最大位置
 			long endByteIndex = end == -1 ? -1 : new BigDecimal(end).divide(msec, 2, BigDecimal.ROUND_HALF_UP).multiply(secondByteSize).longValue();


			//开始截取，思路如下
			//先将源文件从头到开始字节，然后再从结束字节复制到文件结束
			{
				int loopSize = 1024;

				ByteBuffer byteBuffer = ByteBuffer.allocate(loopSize);

				//读取的字节数
				int readLen = 0;
				int readCountLen = 0;

				//空出头信息
				targetChannel.write(ByteBuffer.wrap(new byte[WAV_HEAD_LENGTH]));

				if(beginByteIndex != -1){

					//到达开始字节位置
					//未读到数据或缓冲区大小为零
					while ((readLen = sourceChannel.read(byteBuffer)) != -1 && sourceChannel.position() <= beginByteIndex && readLen != 0){

						readCountLen += readLen;

						byteBuffer.flip();
						targetChannel.write(byteBuffer);
						byteBuffer.clear();

						//防止超过目标字节位置
						if(beginByteIndex - sourceChannel.position() <= loopSize){
							//距离目标字节位置不足1024时就只读取当前位置距离目标字节的大小
							byteBuffer = ByteBuffer.allocate(Long.valueOf(beginByteIndex - sourceChannel.position()).intValue());
						}
					}
				}


				if(endByteIndex != -1){

					sourceChannel.position(endByteIndex);

					//定位到结束位置，读取剩余的字节
					byteBuffer = ByteBuffer.allocate(loopSize);
					while ((readLen = sourceChannel.read(byteBuffer)) != -1){

						readCountLen += readLen;

						byteBuffer.flip();
						targetChannel.write(byteBuffer);
						byteBuffer.clear();
					}
				}

				//复制全部文件
				if(beginByteIndex == -1 && endByteIndex == -1){

					byteBuffer = ByteBuffer.allocate(loopSize);
					while ((readLen = sourceChannel.read(byteBuffer)) != -1){

						readCountLen += readLen;

						byteBuffer.flip();
						targetChannel.write(byteBuffer);
						byteBuffer.clear();
					}
				}


				//获取默认的头信息，并重写文件头
				byte[] header = WaveHeader.defaultWaveHeader(readCountLen);
				targetChannel.position(0);
				//写入头信息
				targetChannel.write(ByteBuffer.wrap(header));
			}

		}
		//操作失败
		catch (Exception e){

			//操作失败
			successful = false;

			//删除临时文件
			tempTargetFile.delete();

			log.error("删除音频文件的指定位置失败", e);
		}


		if(successful){

			boolean deleteSourceFile = sourceFile.delete();
			if(!deleteSourceFile){
				throw new IOException("删除源文件失败");
			}
		}
	}


	static class WaveHeader{

		static int channelCount = 1;
		static int sampleRate = 16000;
		static int bitsPerSample = 16;

		public static byte[] defaultWaveHeader(long inputSize) throws IOException {


			ByteArrayOutputStream encoded = new ByteArrayOutputStream();

			// WAVE RIFF header
			writeToOutput(encoded, "RIFF"); // chunk id
			writeToOutput(encoded, 36 + inputSize); // chunk size
			writeToOutput(encoded, "WAVE"); // format

			// SUB CHUNK 1 (FORMAT)
			writeToOutput(encoded, "fmt "); // subchunk 1 id
			writeToOutput(encoded, 16); // subchunk 1 size
			writeToOutput(encoded, (short) 1); // audio format (1 = PCM)
			writeToOutput(encoded, (short) channelCount); // number of channelCount
			writeToOutput(encoded, sampleRate); // sample rate
			writeToOutput(encoded, sampleRate * channelCount * bitsPerSample / 8); // byte rate
			writeToOutput(encoded, (short) (channelCount * bitsPerSample / 8)); // block align
			writeToOutput(encoded, (short) bitsPerSample); // bits per sample

			// SUB CHUNK 2 (AUDIO DATA)
			writeToOutput(encoded, "data"); // subchunk 2 id
			writeToOutput(encoded, inputSize); // subchunk 2 size
			return encoded.toByteArray();
		}


		public static void writeToOutput(OutputStream output, String data) throws IOException {
			for (int i = 0; i < data.length(); i++)
				output.write(data.charAt(i));
		}

		public static void writeToOutput(OutputStream output, int data) throws IOException {
			output.write(data >> 0);
			output.write(data >> 8);
			output.write(data >> 16);
			output.write(data >> 24);
		}

		public static void writeToOutput(OutputStream output, short data) throws IOException {
			output.write(data >> 0);
			output.write(data >> 8);
		}

		public static void writeToOutput(OutputStream output, long data) throws IOException {
			writeToOutput(output, (int)data);
		}

	}





}
