package com.deskmedia.business.meeting.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.meeting.entity.CommentImage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

/**
 * Created on 2020/7/6.
 *
 * @author 叶振东
 */
@Mapper
public interface CommentImageMapper extends BaseMapper<CommentImage> {

    List<CommentImage> findListByParams(IPage<CommentImage> page, @Param("params") Map<String, Object> params);


}
