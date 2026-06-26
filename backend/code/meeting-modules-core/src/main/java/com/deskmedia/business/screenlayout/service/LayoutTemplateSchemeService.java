package com.deskmedia.business.screenlayout.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;

import java.util.List;

public interface LayoutTemplateSchemeService extends BaseService<LayoutTemplateScheme> {

    List<LayoutTemplateScheme> findTempSchemeByTempID(String tempId);

}
