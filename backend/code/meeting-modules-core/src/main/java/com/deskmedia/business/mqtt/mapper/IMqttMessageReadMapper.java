package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttMessageRead;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/3/23.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttMessageReadMapper extends BaseMapper<IMqttMessageRead> {

    public IPage<IMqttMessageRead> findIMqttMessageReadParams(IPage<IMqttMessageRead> page, JSONObject params);

    List<IMqttMessageRead> findIdsByMessageIds(@Param("ids") List<String> ids);

    /**
     * 将node接收到的指定消息改为已读
     */
    void updateMessageRead(@Param("mqttMessageID") String mqttMessageID, @Param("receiverMac") String receiverMac);

    /**
     * 批量删除终端时，删除阅读记录
     * @param nodeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月21日13:46:41
     */
    void deleteMessageReadList(@Param("nodeIds") List<String> nodeIds);
}
