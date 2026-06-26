package com.deskmedia.business.screenlayout.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.screenlayout.entity.LayoutTemplate;
import com.deskmedia.business.screenlayout.mapper.LayoutTemplateMapper;
import com.deskmedia.business.screenlayout.mapper.LayoutTemplateSchemeMapper;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateScheme;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Service
public class LayoutTemplateSchemeServiceImpl extends BaseServiceImpl<LayoutTemplateSchemeMapper, LayoutTemplateScheme> implements LayoutTemplateSchemeService {


    @Autowired
    private LayoutTemplateSchemeMapper layoutTemplateSchemeMapper;
    @Autowired
    private LayoutTemplateMapper layoutTemplateMapper;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;

    @Override
    public List<LayoutTemplateScheme> findTempSchemeByTempID(String tempId) {
        return layoutTemplateSchemeMapper.findTempSchemeByTempID(tempId);
    }

}
