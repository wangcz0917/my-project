package com.deskmedia.business.system.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.SerialPortConfig;


import java.util.ArrayList;

public interface SerialPortConfigService extends BaseService<SerialPortConfig> {

    /**
     * Description : 批量删除串口
     * @Author Lidx -> 2018/12/6 18:10
     * @Return serialPortConfig
     */
    void delAll(ArrayList<SerialPortConfig> serialPortConfig);

    /**
     * Description : 分页模糊查询串口
     * @Author Lidx -> 2018/12/6 18:11
     * @Return params
     * @Return pageNo
     * @Return pageSize
     */
    IPage<SerialPortConfig> queryFuzzyPageListByWhere(JSONObject params, int pageNo, int pageSize);
    /**
     * Description: 修改SerialPort默认值serialPortConfig
     * @Author YangAoDi -> 2019/2/26 11:50
     * @return
     */
    Integer modifySerialPortDefaultValue();


    /**
     * 基础数据，初始化串口数据
     * @param
     * @return void
     * @author chenjc
     * @date 2024-10-14 17:18
     */
    void initDefaultSerialPortConfigData();
}
