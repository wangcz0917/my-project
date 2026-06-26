package com.deskmedia.business.system.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.system.entity.TcpConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface TcpConfigMapper extends BaseMapper<TcpConfig> {

    /**
     * Description: 批量删除TCPConfig
     * @Author Lidx -> 2018/12/6 18:10
     * @Return tcpConfig
     */
    void delAll(Map<String,Object> param);

    List<TcpConfig> findRoomTCPConfig(@Param("roomId") String roomId, @Param("use") Integer use);

    /**
     * 获取该会议室下配置的tcp配置
     * @param roomId
     * @param use
     * @return java.util.List<com.deskmedia.core.entity.TCPConfig>
     * @author yezhendong
     * @date 2019-05-31
     */
    List<TcpConfig> findTCPConfigsByRoom(@Param("roomId") String roomId, @Param("use") Integer use);

    /**
     * 获取默认tcp配置
     * @param use
     * @return java.util.List<com.deskmedia.core.entity.TCPConfig>
     * @author yezhendong
     * @date 2019-05-31
     */
    List<TcpConfig> findDefaultTCPConfig(@Param("use") Integer use);

    /**
     * 查找会议室下的一个TCP服务配置
     * @param roomId
     * @param use
     * @return com.deskmedia.core.entity.TCPConfig
     * @author yezhendong
     * @date 2019-04-29
     */
    TcpConfig findTcpByRoomId(@Param("roomId") String roomId, @Param("use") Integer use);

    /**
     * Description: 模糊分页查询TCPConfig
     * @Author Lidx -> 2018/12/6 18:10
     * @Return boardroom
     */
    IPage<TcpConfig> selectFuzzyName(IPage<TcpConfig> page,JSONObject boardroom);
    /**
     * Description: 修改Tcp默认值TCPConfig
     * @Author YangAoDi -> 2019/2/26 11:30
     * @return
     */
    Integer modifyTcpDefaultValue();

    /**
     * 根据会议室新增或则修改的配置TCPId查询关联的iot按键板的集合数据
     *
     * @param tcpIdList
     * @param tUse
     * @return java.util.List<com.deskmedia.core.entity.TCPConfig>
     * @author yangaodi
     * @date 2022/5/17 9:55:15
     */
    List<TcpConfig> findRelationRoomTcpConfigByTcpIdList(@Param("tcpIdList") List<String> tcpIdList, @Param("tUse") Integer tUse);
}
