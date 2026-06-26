package com.deskmedia.business.screenlayout.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.screenlayout.entity.LayoutTemplateDetail;

import java.util.List;
import java.util.Set;

public interface LayoutTemplateDetailService extends BaseService<LayoutTemplateDetail> {

    void SaveTempDetail(String layoutId, List<LayoutTemplateDetail> layoutTemplateDetail);

    List<LayoutTemplateDetail> findLayoutTempDetailBySchemeIds(List<String> schemeIds);

    void updateFieldSystemFontIdToNull(Set<String> systemFontIds);

}
