//package cn.hzdeskmedia.service;
//
//import cn.hzdeskmedia.vo.websocket.SessionKey;
//
//import java.util.Map;
//import java.util.Set;
//
///**
// * @author Jun
// * @version 1.0.1
// */
//public interface UserService {
//
//    /**
//     * 获取指定key的缓存
//     *
//     * @param key : key
//     * @return : value
//     * @since : 1.0
//     */
//    Object get(SessionKey key);
//
//    /**
//     * 获取指定key的缓存
//     *
//     * @param key : key
//     * @param clz : class
//     * @return : value
//     * @since : 1.0
//     */
//    <T> T get(SessionKey key, Class<T> clz);
//
//    /**
//     * 添加缓存
//     *
//     * @param key   : key
//     * @param value : v
//     * @since : 1.0
//     */
//    void set(SessionKey key, Object value);
//
//    /**
//     * 添加缓存
//     *
//     * @param key   : key
//     * @param value : v
//     * @since : 1.0
//     */
//    void put(SessionKey key, Object value);
//
//    /**
//     * 添加缓存
//     *
//     * @param key     : key
//     * @param value   : v
//     * @param seconds : 缓存多少秒
//     * @since : 1.0
//     */
//    void set(SessionKey key, Object value, long seconds);
//
//    /**
//     * 删除缓存
//     *
//     * @param key : key
//     * @return : true 成功
//     * @since : 1.0
//     */
//    Object del(SessionKey key);
//
//    /**
//     * 删除缓存
//     *
//     * @param key : key
//     * @return : true 成功
//     * @since : 1.0
//     */
//    Object remove(SessionKey key);
//
//    /**
//     * 删除缓存
//     *
//     * @param keys : key
//     * @since : 1.0
//     */
//    void del(SessionKey... keys);
//
//    /**
//     * 获取size, 只对jdk有用
//     *
//     * @return : 具体值
//     * @since : 1.0
//     */
//    default int size() {
//        return 0;
//    }
//
//    /**
//     * 判断key是否存在
//     *
//     * @param key 键
//     * @return true 存在 false不存在
//     */
//    boolean hasKey(SessionKey key);
//
//    /**
//     * 获取用户key集合
//     *
//     * @return : 用户key
//     */
//    Set<SessionKey> keySet();
//
//    /**
//     * 获取用户集合
//     *
//     * @return : 用户集合
//     */
//    Map getUsers();
//}
