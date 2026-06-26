package com.deskmedia.business.meeting.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.ExtendFieldGroup;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface ExtendFieldGroupMapper extends BaseMapper<ExtendFieldGroup> {

    List<ExtendFieldGroup> findListByParams(@Param("params") Map<String, Object> params);

    List<ExtendFieldGroup> findExtendFieldGroupByGroupIds(@Param("groupIds") List<String> groupIds);


    /**
     * 将指定类型更新为非默认
     * @author chenjc
     * @date 2024/1/30 13:59
     */
    void updateNotDefault(@Param("useType") Integer useType);

    List<ExtendFieldGroup> findExtendFieldGroupByRelationIds(@Param("relationIds") List<String> relationId);
}
