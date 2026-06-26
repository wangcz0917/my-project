package com.deskmedia.business.mqtt.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mqtt.entity.IMqttUserGroupRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * Created on 2023/4/10.
 *
 * @author yuanlingxiang
 */
@Mapper
public interface IMqttUserGroupRelMapper extends BaseMapper<IMqttUserGroupRel> {

    public IPage<IMqttUserGroupRel> findIMqttUserGroupRelParams(IPage<IMqttUserGroupRel> page, JSONObject params);

    List<IMqttUserGroupRel> findRelByGroupAndNodes(@Param("groupIds") List<String> groupIds,@Param("nodeIds") List<String> nodeIds);

    /**
     * 批量删除终端时，删除分组记录
     * @param nodeIds
     * @return void
     * @author yuanlx
     * @date 2023年4月21日13:46:41
     */
    void deleteUserGroupRelList(@Param("nodeIds") List<String> nodeIds);
}
