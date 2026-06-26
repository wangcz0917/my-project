package com.deskmedia.business.node.mapper;


import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.PublicNode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface PublicNodeMapper extends BaseMapper<PublicNode> {

    List<PublicNode> queryNodeListByBoarmroomId(@Param("roomId") String roomId);

    List<PublicNode> findListByParam(@Param("param") Map<String, Object> param);
}