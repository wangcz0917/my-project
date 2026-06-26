package com.deskmedia.business.meeting.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.CommentImage;

import java.util.List;
import java.util.Map;

/**
 * Created on 2020/7/6.
 *
 * @author 叶振东
 */
public interface CommentImageService extends BaseService<CommentImage> {

    List<CommentImage> findListByParams(IPage<CommentImage> page, Map<String, Object> params);


}
