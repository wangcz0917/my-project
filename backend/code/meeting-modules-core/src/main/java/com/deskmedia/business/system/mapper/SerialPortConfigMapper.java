package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.SerialPortConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface SerialPortConfigMapper extends BaseMapper<SerialPortConfig> {

    /**
     * Description : 批量删除串口
     *
     * @Author Lidx -> 2018/12/6 18:12
     * @Return serialPortConfig
     */
    void delAll(Map<String, Object> param);

    /**
     * Description : 分页模糊查询串口
     *
     * @Author Lidx -> 2018/12/6 18:12
     * @Return boardroom
     */
    IPage<SerialPortConfig> selectFuzzyName(IPage<SerialPortConfig> page, @Param("boardroom") JSONObject boardroom);

    /**
     * Description: 修改SerialPort默认值serialPortConfig
     *
     * @return
     * @Author YangAoDi -> 2019/2/26 11:50
     */
    Integer modifySerialPortDefaultValue();
}
