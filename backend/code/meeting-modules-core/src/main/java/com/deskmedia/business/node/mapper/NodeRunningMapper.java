package com.deskmedia.business.node.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.NodeRunning;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface NodeRunningMapper extends BaseMapper<NodeRunning> {


    List<NodeRunning> queryRunningNode();
}
