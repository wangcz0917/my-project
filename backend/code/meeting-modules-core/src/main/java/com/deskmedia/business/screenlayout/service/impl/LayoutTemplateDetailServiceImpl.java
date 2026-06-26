package com.deskmedia.business.screenlayout.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.screenlayout.mapper.LayoutTempDetailMapper;
import com.deskmedia.business.screenlayout.mapper.LayoutTemplateMapper;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Service
public class LayoutTemplateDetailServiceImpl extends BaseServiceImpl<LayoutTempDetailMapper, LayoutTemplateDetail> implements LayoutTemplateDetailService {


    @Autowired
    private LayoutTempDetailMapper layoutTempDetailMapper;

    @Autowired
    private LayoutTemplateMapper layoutTemplateMapper;

    @Override
    public void SaveTempDetail(String layoutId, List<LayoutTemplateDetail> layoutTemplateDetail) {


        for (Integer i = 0; i < layoutTemplateDetail.size(); i++) {
            LayoutTemplateDetail temp = layoutTemplateDetail.get(i);
            temp.setTemplateId(layoutId);
            super.save(temp);
        }
    }

    @Override
    public List<LayoutTemplateDetail> findLayoutTempDetailBySchemeIds(List<String> schemeIds) {
        if(CollUtil.isEmpty(schemeIds)){
            return new ArrayList<>();
        }
        return layoutTempDetailMapper.findLayoutTempDetailBySchemeIds(schemeIds);
    }

    @Override
    public void updateFieldSystemFontIdToNull(Set<String> systemFontIds) {
        if(CollUtil.isEmpty(systemFontIds)){
            return;
        }
        layoutTempDetailMapper.updateFieldSystemFontIdToNull(systemFontIds);
    }
}
