package com.deskmedia.dto;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.ConstKit;
import com.deskmedia.cache.Cache;
import com.deskmedia.cache.CacheManager;
import com.deskmedia.exception.OtherException;
import com.deskmedia.exception.SendImgException;
import com.deskmedia.thread.ApplicationContextProvider;
import com.deskmedia.utils.FileUtils;
import com.deskmedia.utils.LinuxTablePlateUtils;
import com.deskmedia.utils.TablePlateUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static com.deskmedia.utils.LinuxTablePlateUtils.sendGenerateData;
import static com.deskmedia.utils.LinuxTablePlateUtils.viewBackground;

/**
 * Created on 2021/12/17.
 * 桌牌队列任务执行类
 *
 * @author 杨敖迪
 */
@Slf4j
public class TablePlateQueueRunnable implements Runnable {

    private final static Logger logger = LoggerFactory.getLogger(TablePlateQueueRunnable.class);

    private LinkedBlockingDeque<Map<String, List<TablePlateInfoDTO>>> deque;

    private Integer threadNumber;

    private FileUtils fileUtils = null;

    public TablePlateQueueRunnable(LinkedBlockingDeque<Map<String, List<TablePlateInfoDTO>>> deque, Integer threadNumber) {
        this.deque = deque;
        this.threadNumber = threadNumber;
    }

    @Override
    public void run() {
        try {
            // 开始处理请求队列中的请求,按照队列的FIFO的规则,先处理先放入到队列中的请求
            while (deque != null && deque.size() > 0) {
                // 取出队列中的请求
                Map<String, List<TablePlateInfoDTO>> take = deque.take();
                // 处理请求
                executeTableCard(take);
                // 取出中间的请求，只保留最后一个数据
                while (deque != null && deque.size() != 0 && deque.size() != ConstKit.DEFAULT_TYPE_ONE) {
                    // 一直取出来不做处理，直到只有一个数据时
                    deque.take();
                }
            }
        } catch (Exception e) {

        }
    }

    /**
     * 执行桌牌队列任务处理
     *
     * @param listMap
     * @return void
     * @author yangaodi
     * @date 2021/12/17 9:58:37
     */
    public synchronized void executeTableCard(Map<String, List<TablePlateInfoDTO>> listMap) {
        String time1 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        logger.info("listMap的大小： " + listMap.size() + "----时间为： " + time1);
        // 获取普通桌牌缓存数据集合
        List<TablePlateInfoDTO> commonTableCard = listMap.get(ConstKit.NORMAL_TABLEPLATE_LIST_NAME);
        // 获取墨水屏桌牌缓存数据集合
        List<TablePlateInfoDTO> inkTableCard = listMap.get(ConstKit.INK_TABLEPLATE_LIST_NAME);
        // 获取linux桌牌缓存数据集合
        List<TablePlateInfoDTO> linuxTableCard = listMap.get(ConstKit.LINUX_TABLEPLATE_LIST_NAME);
        // 数据集合数量
        int number = commonTableCard.size() + inkTableCard.size() + linuxTableCard.size();
        // 判断需要执行的数据不为空
        if (number > 0) {
            // 线程执行计数器
            AtomicInteger atomicInteger = new AtomicInteger(0);
            // 根据配置创建线程
            ExecutorService service = Executors.newFixedThreadPool(threadNumber);
            // 集合数据线程执行
            commonTableCard.forEach(tablePlateInfo -> service.execute(() -> {
                // 获取桌牌信息缓存中上一次发送的数据
                Cache cacheInfo = CacheManager.getCacheInfo(tablePlateInfo.getIp());
                // 获取当前时间戳
                long currentTime = System.currentTimeMillis();
                // 数据不为空并且上次的数据没有超过误差时间则当前线程循环等待上一个桌牌刷完
                while (cacheInfo != null && ((currentTime - cacheInfo.getTimeOut()) / 1000) < ConstKit.TABLE_ERROR_TIME) {
                    logger.info("{}桌牌：等待上一次桌牌命令发送超过二十秒", tablePlateInfo.getIp());
                    try {
                        // 每次等待五秒钟
                        Thread.sleep(5000);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    // 等待五秒之后再次获取当前时间
                    currentTime = System.currentTimeMillis();
                }
                // 发送普通桌牌数据业务
                boolean isSend = false;
                try {
                    isSend = this.sendCommonTableDataService(tablePlateInfo);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                // 判断发送桌牌是否成功
                if (isSend) {
                    // 当前发送的时间
                    long sendTime = System.currentTimeMillis();
                    // 缓存对象
                    Cache cache = new Cache();
                    // 放入当前执行的桌牌IP
                    cache.setKey(tablePlateInfo.getIp());
                    // 记录当前发送的时间
                    cache.setTimeOut(sendTime);
                    // 放入缓存数据中
                    CacheManager.putCache(tablePlateInfo.getIp(), cache);
                }
                // 计数线程
                atomicInteger.getAndIncrement();
            }));
            // 墨水屏线程
            ExecutorService inkThreadPool = null;
            // 判断墨水屏数据是否不为空
            if (!inkTableCard.isEmpty()) {
                // 根据频道分组
                Map<Integer, List<TablePlateInfoDTO>> inkInfo = inkTableCard.stream().collect(Collectors.groupingBy(TablePlateInfoDTO::getChannel));
                // 判断数据不等于null
                if (inkTableCard != null) {
                    // 创建墨水屏线程
                    inkThreadPool = Executors.newFixedThreadPool(threadNumber);
                    // 根据频道循环发送
                    for (Integer keySet : inkInfo.keySet()) {
                        // 根据频道获取墨水屏数据
                        List<TablePlateInfoDTO> inks = inkInfo.get(keySet);
                        // 获取的频道数据不为空
                        if (!inks.isEmpty()) {
                            // 线程执行频道发送命令
                            inkThreadPool.execute(() -> inks.forEach(ink -> {
                                // 墨水屏频道
                                Integer channel = ink.getChannel();
                                // 墨水屏IP
                                String ip = ink.getIp();
                                // 墨水屏端口
                                Integer port = ink.getPort();
                                // 墨水屏图片url地址
                                String imgFilePath = ink.getImgUrl();
                                // 墨水屏编号
                                Integer inkId = Integer.parseInt(ink.getInkId());
                                // 打印发送的数据
                                logger.info(MessageFormat.format("发送墨水屏，频道：{0}，IP：{1}，端口：{2}，墨水屏ID：{3}， 图片地址：{4}", channel, ip, port, inkId, imgFilePath));
                                try {
                                    // 发送墨水屏数据
                                    TablePlateUtils.sendFile(ip, port, inkId, imgFilePath);
                                } catch (OtherException | SendImgException e) {
                                    // 异常错误打印
                                    logger.error(e.getMessage());
                                    // 停顿时间重试发送
                                    TablePlateUtils.retryInk(ip, port, inkId, imgFilePath);
                                } catch (IOException | InterruptedException e) {
                                    // 异常错误打印
                                    logger.error("发送墨水屏图片失败，尝试重试");
                                    /// 重新发送
                                    TablePlateUtils.retryInk(ip, port, inkId, imgFilePath);
                                }
                                // 计数线程
                                atomicInteger.getAndIncrement();
                            }));
                        }
                    }
                    // 执行之后关闭线程
                    inkThreadPool.shutdown();
                } else {
                    // 打印信息
                    logger.info("没有带水墨屏的升降机");
                }
            }
            // 判断linux桌牌信息不为空
            if (!linuxTableCard.isEmpty()) {
                // 线程执行发送命令
                linuxTableCard.forEach(tablePlateInfo -> service.execute(() -> {
                    // IP地址
                    String ip = tablePlateInfo.getIp();
                    // 端口号
                    Integer port = tablePlateInfo.getPort() == null || tablePlateInfo.getPort() == 0 ? ConstKit.LINUX_TABLE_PLATE_PORT : tablePlateInfo.getPort();
                    // 图片数据
                    JSONObject imageData = tablePlateInfo.getImageData();
                    // 是否能连通桌牌的发送状态，默认不通
                    boolean state = Boolean.FALSE;
                    // ping地址异常捕获
                    try {
                        // 获取ping桌牌的状态信息
                        state = LinuxTablePlateUtils.telnetPort(ip, port);
                    } catch (IOException e) {
                        // 异常打印
                        logger.error("{}:{}桌牌不在线，停止发送桌牌:", ip, port, e);
                        // 返回发送失败
                        state = Boolean.FALSE;
                    }
                    // 判断桌牌是否在线
                    if (state) {
                        try {
                            // 打印发送的数据
                            logger.info("发送数据，IP：{}，端口：{}", ip, port);
                            // 判断当前地址是否为空
                            if (StringUtils.isEmpty(tablePlateInfo.getImgUrl())) {
                                // 为空发送图片数据
                                sendGenerateData(ip, port, imageData);
                                // 判断文件地址是否是linux桌牌无人员终端标识
                            } else if (ConstKit.NO_IMG_URL.equals(tablePlateInfo.getImgUrl())) {
                                // 是则发送预览背景
                                viewBackground(ip, port, imageData);
                            }
                        } catch (IOException e) {
                            // 打印信息
                            logger.error(ip + "发送数据给linux桌牌失败，准备重试");
                            try {
                                // 再次判断当前地址是否为空
                                if (StringUtils.isEmpty(tablePlateInfo.getImgUrl())) {
                                    //  为空发送图片数据
                                    sendGenerateData(ip, port, imageData);
                                    // 再次判断文件地址是否是linux桌牌无人员终端标识
                                } else if (ConstKit.NO_IMG_URL.equals(tablePlateInfo.getImgUrl())) {
                                    // 是则发送预览背景
                                    viewBackground(ip, port, imageData);
                                }
                            } catch (Exception e2) {
                                // 打印信息
                                logger.error(ip + "发送数据给linux桌牌重试失败");
                            }
                        }
                    }
                    // 计数线程
                    atomicInteger.getAndIncrement();
                }));
            }


            // 判断线程是否执行完毕
            int tryTime = 0;
            while (number != atomicInteger.intValue() && tryTime <= 10) {
                logger.info("等待线程任务执行完毕，需要执行线程任务：{},当前过的执行线程任务：{}", number, atomicInteger.intValue());
                tryTime+=1;
                try {
                    // 每次等待五秒钟
                    Thread.sleep(5000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            // 执行之后关闭线程
            service.shutdown();
            try {
                // 线程设置超时时间
                service.awaitTermination(20, TimeUnit.MINUTES);
                // 打印数据
                logger.info("桌牌刷新完成");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 发送普通桌牌数据业务
     *
     * @param tablePlateInfoDTO
     * @return boolean
     * @author yangaodi
     * @date 2021/12/17 10:12:44
     */
    private boolean sendCommonTableDataService(TablePlateInfoDTO tablePlateInfoDTO) throws Exception {

        fileUtils = ApplicationContextProvider.getBean(FileUtils.class);
        // IP地址
        String ip = tablePlateInfoDTO.getIp();
        // 端口号
        Integer port = tablePlateInfoDTO.getPort() == null || tablePlateInfoDTO.getPort() == 0 ? ConstKit.TABLE_PLATE_PORT : tablePlateInfoDTO.getPort();
        // 图片地址
        String imgUrl = tablePlateInfoDTO.getImgUrl();

        fileUtils.downMinioFolder(imgUrl);

        // 是否能连通桌牌的发送状态，默认不通
        boolean state = Boolean.FALSE;
        // ping地址异常捕获
        try {
            // 获取ping桌牌的状态信息
            state = LinuxTablePlateUtils.telnetPort(ip, port);
        } catch (IOException e) {
            // 异常打印
            logger.error("{}:{}桌牌不在线，停止发送桌牌:", ip, port, e);
            // 返回发送失败
            return false;
        }
        // 判断桌牌是否在线
        if (state) {
            // 异常捕获
            try {
                // 打印发送的数据
                logger.info("发送桌牌，IP：{}，端口：{}，图片地址：{}", ip, port, imgUrl);
                // 向桌牌服务器发送图片
                TablePlateUtils.sendFile(ip, port, imgUrl);
                // 返回发送成功
                return true;

            } catch (Exception e) {
                // 异常打印
                logger.error(ip + "发送图片给桌牌失败，准备重试");
                try {
                    // 再次向桌牌服务器发送图片
                    TablePlateUtils.sendFile(ip, port, imgUrl);
                    // 返回发送成功
                    return true;

                } catch (Exception e2) {
                    // 异常打印
                    logger.error(ip + "发送图片给桌牌重试失败");
                    // 返回发送失败
                    return false;
                }
            }finally {
                fileUtils = null;
            }
        } else {
            // 异常打印
            logger.error("{}:{}桌牌不在线，停止发送桌牌", ip, port);
            // 返回发送失败
            return false;
        }
    }
}
