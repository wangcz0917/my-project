package com.deskmedia.business.meeting.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.business.meeting.mapper.CommentImageMapper;
import com.deskmedia.business.meeting.service.CommentImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created on 2020/7/6.
 *
 * @author 叶振东
 */
@Service
public class CommentImageServiceImpl extends BaseServiceImpl<CommentImageMapper, CommentImage> implements CommentImageService {
    @Autowired
    private CommentImageMapper commentImageMapper;


    @Override
    public List<CommentImage> findListByParams(IPage<CommentImage> page, Map<String, Object> params) {
        return commentImageMapper.findListByParams(page, params);
    }

}
