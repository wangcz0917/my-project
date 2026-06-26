package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.LogCenter;
import com.deskmedia.config.mybatis.IgnoreTenantIsolate;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface LogCenterMapper extends BaseMapper<LogCenter> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取日志列表
     *
     * @Author:chenjiacheng
     * @Date:2018/10/31 13:58
     */
    @IgnoreTenantIsolate
    public IPage<LogCenter> findLogCenterListByParams(IPage<LogCenter> page, JSONObject params);

    /**
     * 查询最近一次登录日志
     * @param
     * @return com.deskmedia.log.Log
     * @author yezhendong
     * @date 2019-04-23
     */
    public LogCenter getRecentLoginLog();

    /**
     * 安全审计员查询日志
     * @param params
     * @return java.util.List<com.deskmedia.core.system.entity.LogCenter>
     * @author yhb
     * @date 2019/4/25
     */
    IPage<LogCenter> findSjLogCenterListByParams(IPage<LogCenter> page, JSONObject params);
}
