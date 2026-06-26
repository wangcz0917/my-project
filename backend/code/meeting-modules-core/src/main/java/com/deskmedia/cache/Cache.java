package com.deskmedia.cache;

import com.deskmedia.dto.TablePlateInfoDTO;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * Created on 2021/12/14.
 *
 * @author 杨敖迪
 */
public class Cache {

    /**
     * 缓存ID
     */
    private String key;
    /**
     * 缓存数据
     */
    private Object value;
    /**
     * 自定义缓存数据
     */
    private Map<String, LinkedList<TablePlateInfoDTO>> tablePlateInfoMap = new HashMap<>(16);
    /**
     * 更新时间
     */
    private long timeOut;
    /**
     * 是否终止
     */
    private boolean expired;
    /**
     * 执行次数
     */
    private Integer executionCount;
    public Cache() {
        super();
        setTimeOut(System.currentTimeMillis() + 1000 * 60 * 60 * 24);
        setExpired(false);
    }

    public Cache(String key, Object value, long timeOut, boolean expired) {
        this.key = key;
        this.value = value;
        this.timeOut = timeOut;
        this.expired = expired;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }

    public Map<String, LinkedList<TablePlateInfoDTO>> getTablePlateInfoMap() {
        return tablePlateInfoMap;
    }

    public void setTablePlateInfoMap(Map<String, LinkedList<TablePlateInfoDTO>> tablePlateInfoMap) {
        this.tablePlateInfoMap = tablePlateInfoMap;
    }

    public long getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(long timeOut) {
        this.timeOut = timeOut;
    }

    public boolean isExpired() {
        return expired;
    }

    public void setExpired(boolean expired) {
        this.expired = expired;
    }

    public Integer getExecutionCount() {
        return executionCount;
    }

    public void setExecutionCount(Integer executionCount) {
        this.executionCount = executionCount;
    }
}
