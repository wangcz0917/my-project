package cn.hzdeskmedia.util;

import cn.hzdeskmedia.config.websocket.WebSocketEndpoint;
import cn.hzdeskmedia.redis.RedisConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import javax.annotation.PreDestroy;
import javax.annotation.Resource;
import java.io.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * redis工具类
 *
 * @author hjh
 */
@Component
public class RedisUtils {
    @Resource
    private RedisTemplate redisTemplate;
    @Value("${spring.aggregate.redis.isOpen}")
    private boolean aggregateRedisIsOpen;

    /**
     * 服务停止时清除掉当前通道连接的数据
     */
    @PreDestroy
    public void destory() {
        // 判断是否开启集群Redis服务器，并且连接的状态为true
        if (aggregateRedisIsOpen) {
            // 是则把移除的信息数据在Redis服务器中移除
            // 判断连接数据与通道服务ip是否不为空
            String nowChannelName = WebSocketEndpoint.getCurrentNowChannelName();
            if (!StringUtils.isEmpty(nowChannelName)) {
                // 删除当前通道下的储存的连接数据
                this.del(nowChannelName);
            }
        }
    }

    /**
     * 指定缓存失效时间
     *
     * @param key  键
     * @param time 时间(秒)
     * @return
     */
    public boolean expire(String key, long time) {
        try {
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 根据key 获取过期时间
     *
     * @param key 键 不能为null
     * @return 时间(秒) 返回0代表为永久有效 失效时间为负数，说明该主键未设置失效时间（失效时间默认为-1）
     */
    public long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * 判断key是否存在
     *
     * @param key 键
     * @return true 存在 false 不存在
     */
    public boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 可以传一个值 或多个
     */
    @SuppressWarnings("unchecked")
    public void del(String... key) {
        if (key != null && key.length > 0) {
            if (key.length == 1) {
                redisTemplate.delete(key[0]);
            } else {
                redisTemplate.delete((Collection<String>) CollectionUtils.arrayToList(key));
            }
        }
    }

    // ============================String=============================
    //region String

    /**
     * 普通缓存获取
     *
     * @param key 键
     * @return 值
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        return key == null ? null : (T) redisTemplate.opsForValue().get(key);
    }

    /**
     * 普通缓存放入
     *
     * @param key   键
     * @param value 值
     * @return true成功 false失败
     */
    public boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }

    }

    /**
     * 普通缓存放入并设置时间
     *
     * @param key   键
     * @param value 值
     * @param time  时间(秒) time要大于0 如果time小于等于0 将设置无限期
     * @return true成功 false 失败
     */
    public boolean set(String key, Object value, long time) {
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 递增 此时value值必须为int类型 否则报错
     *
     * @param key   键
     * @param delta 要增加几(大于0)
     * @return
     */
    public long incr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递增因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减
     *
     * @param key   键
     * @param delta 要减少几(小于0)
     * @return
     */
    public long decr(String key, long delta) {
        if (delta < 0) {
            throw new RuntimeException("递减因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, -delta);
    }

    //endregion
    // ================================Map=================================
    //region Map

    /**
     * HashGet
     *
     * @param key  键 不能为null
     * @param item 项 不能为null
     */
    public Object hget(String key, String item) {
        return redisTemplate.opsForHash().get(key, item);
    }

    /**
     * 获取hashKey对应的所有键值。
     *
     * @param key 键
     * @return 对应的多个键值
     */
    public Map<Object, Object> hmget(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * HashSet
     *
     * @param key 键
     * @param map 对应多个键值
     */
    public boolean hmset(String key, HashMap<String, String> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 返回哈希表所有的值
     *
     * @param key 键
     */
    public List<String> hvals(String key) {
        try {
            return redisTemplate.opsForHash().values(key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 删除hash表中的值
     *
     * @param key  键 不能为null
     * @param item 项 可以使多个 不能为null
     */
    public void hdel(String key, Object... item) {
        try {
            redisTemplate.opsForHash().delete(key, item);
        }catch (Exception e){
            e.printStackTrace();
        }
    }

    //endregion
    // ================================set=================================
    //region set

    /**
     * 根据key获取Set中的所有值
     *
     * @param key 键
     */
    public Set<String> sGet(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * 将数据放入set缓存
     *
     * @param key    键
     * @param values 值 可以是多个
     * @return 成功个数
     */
    public long sSet(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    /**
     * 将set数据放入缓存
     *
     * @param key    键
     * @param time   时间(秒)
     * @param values 值 可以是多个
     * @return 成功个数
     */
    public long sSetAndTime(String key, long time, Object... values) {
        try {
            Long count = redisTemplate.opsForSet().add(key, values);
            if (time > 0) {
                expire(key, time);
            }
            return count;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
    //endregion

    /**
     * @param channel
     * @param message
     */
    public void publish(String channel, String message) {
        try {
            redisTemplate.convertAndSend(channel, message);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void clearBeforeRedisChannelData() {
        // 获取当前服务器启动之后之前存储的通道名称
        String currentBeforeChannelName = WebSocketEndpoint.getCurrentBeforeChannelName();
        // 开启则在启动时删除当前通道下的数据
        // 判断连接数据与之前的通道名称是否不为空
        if (!StringUtils.isEmpty(currentBeforeChannelName)) {
            // 不为空则获取当前服务器下存储redis中通道的数据
            Set<String> keys = redisTemplate.opsForSet().members(currentBeforeChannelName);
            // 判断数据不为空
            if (!CollectionUtils.isEmpty(keys)) {
                // 循环删除数据
                Iterator<String> iterator = keys.iterator();
                // 循环迭代删除
                while (iterator.hasNext()) {
                    // 获取key
                    String key = iterator.next();
                    // 从Redis删除数据
                    redisTemplate.opsForHash().delete(currentBeforeChannelName, key);
                }
            }
            // 删除之前记录的通道信息
            redisTemplate.opsForSet().remove(RedisConstant.CHANNEL, currentBeforeChannelName);
        }
    }

    /**
     * 获取当前服务器之前的通道名称
     *
     * @return java.lang.String
     * @author yangaodi
     * @date 2022/7/15 13:57
     */
    public String getBeforeChannelName() {
        // 当前服务器之前的通道名称
        String hostBeforeChannel = "";
        try {
            // 获取临时文件路径
            String property = System.getProperty("java.io.tmpdir");
            // 读取文件
            File file = new File(property + RedisConstant.CHANNEL_FILE_NAME);
            // 判断文件是文件，并且存在
            if (file.isFile() && file.exists()) {
                // 读取文件输入流到字符流
                InputStreamReader isr = new InputStreamReader(new FileInputStream(file), "utf-8");
                // 缓冲区读取
                BufferedReader br = new BufferedReader(isr);
                // 每次读取的内容
                String lineTxt = null;
                // 循环读取内容
                while ((lineTxt = br.readLine()) != null) {
                    // 累加读取的内容
                    hostBeforeChannel += lineTxt;
                }
                // 管理缓冲区流
                br.close();
            }
        } catch (Exception e) {
        }
        // 返回数据
        return hostBeforeChannel;
    }

    /**
     * 获取现在服务器要与redis建立通道的名称
     *
     * @return java.lang.String
     * @author yangaodi
     * @date 2022/7/15 14:00
     */
    public String getNowChannelName() {
        // 当前服务器现在的通道名称
        String hostNowChannel = UUID.randomUUID().toString();
        // 获取临时文件路径
        String property = System.getProperty("java.io.tmpdir");
        // 读取文件夹
        File dir = new File(property);
        // 一、检查放置文件的文件夹路径是否存在，不存在则创建
        if (!dir.exists()) {
            // mkdirs创建多级目录
            dir.mkdirs();
        }
        // 读取文件
        File checkFile = new File(property + RedisConstant.CHANNEL_FILE_NAME);
        // 文件写入对象
        FileWriter writer = null;
        try {
            // 二、检查目标文件是否存在，不存在则创建
            if (!checkFile.exists()) {
                // 创建目标文件
                checkFile.createNewFile();
            }
            // 三、向目标文件中写入内容
            // FileWriter(File file, boolean append)，append为true时为追加模式，false或缺省则为覆盖模式
            writer = new FileWriter(checkFile, false);
            // 写入随机数的UUID
            writer.append(hostNowChannel);
            // 刷入
            writer.flush();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (null != writer) {
                try {
                    writer.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        // 返回数据
        return hostNowChannel;
    }

    /**
     * 获取Redis中所有频道下当前链接的数据
     *
     * @return java.util.HashMap<java.lang.String, java.lang.String>
     * @author yangaodi
     * @date 2022/3/31 9:34:19
     */
    public HashMap<String, String> getRedisChannelConnectData() {
        // 创建返回的数据
        HashMap<String, String> hashMap = new HashMap<>(16);
        // 获取所有频道集合数据
        Set<String> channels = redisTemplate.opsForSet().members(RedisConstant.CHANNEL);
        // 循环频道数据取出链接信息的keys集合
        channels.forEach(channel -> {
            // 根据频道标识获取下面的链接keys集合数据
            Set<String> keys = redisTemplate.opsForHash().keys(channel);
            // 循环链接的keys集合组装链接信息的key与频道数据
            keys.forEach(key -> hashMap.put(key, channel));
        });
        // 返回数据
        return hashMap;
    }
}
