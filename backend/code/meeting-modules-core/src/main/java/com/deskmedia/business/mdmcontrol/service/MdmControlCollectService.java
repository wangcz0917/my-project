package com.deskmedia.business.mdmcontrol.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollect;
import com.deskmedia.enumer.mdmcontrol.MdmControlCollectTypeEnum;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MdmControlCollectService extends BaseService<MdmControlCollect> {

    List<MdmControlCollect> findListByParams(Map<String, Object> params);

    List<MdmControlCollect> findOrderListByIds(Set<String> ids);

    void saveSelectedItemList(MdmControlCollect mdmControlCollect, List<MdmControlCollect.SelectedItem> selectedItemList);

    void deleteByCollectIds(List<String> collectIds);

    List<MdmControlCollect> saveCopyMdmControlCollect(Set<String> mdmCollectIds, MdmControlCollectTypeEnum typeEnum);

    /**
     * 初始化默认数据
     */
    void initDefaultData();
}