package com.deskmedia.business.node.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.node.entity.NodeDetail;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import javax.annotation.PostConstruct;

@Mapper
public interface NodeDetailMapper extends BaseMapper<NodeDetail> {

    @PostConstruct
    default void postDelete() {
        System.out.println("111111111111111111111111111111111111111111");
    }

}
