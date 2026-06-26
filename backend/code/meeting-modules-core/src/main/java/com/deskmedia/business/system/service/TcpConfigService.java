package com.deskmedia.business.system.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.TcpConfig;


import java.util.ArrayList;
import java.util.List;

public interface TcpConfigService extends BaseService<TcpConfig> {

    /**
     * Description: 批量删除TCPConfig
     * @Author Lidx -> 2018/12/6 18:09
     * @Return tcpConfig
     */
    void delAll(ArrayList<TcpConfig> tcpConfig);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取会议室对应用途TCP配置 如果没有则获取默认的TCP配置
     * @Author:chenjiacheng
     * @Date:2018/12/4 11:06
     * @return
     */
    List<TcpConfig> findRoomTCPConfig(String roomId, Integer use);


    /**
     * Description: 模糊分页查询TCPConfig
     * @Author Lidx -> 2018/12/6 18:08
     * @Return params
     * @Return pageNo
     * @Return pageSize
     */
    IPage<TcpConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize);
    /**
     * Description: 修改Tcp默认值TCPConfig
     * @Author YangAoDi -> 2019/2/26 11:30
     * @return
     */
    Integer modifyTcpDefaultValue();

    /**
     * 基础数据，初始化TCP数据
     * @param
     * @return void
     * @author chenjc
     * @date 2024-10-14 17:18
     */
    void initDefaultTcpConfigData();

}
