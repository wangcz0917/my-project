package com.deskmedia.business.mdmcontrol.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.notice.entity.Notice;

import java.util.List;
import java.util.Set;

public interface MdmControlItemService extends BaseService<MdmControlItem> {

    List<MdmControlItem> findSortAll();

    /**
     * 初始化mdm控制项
     */
    void initMdmControlItemToDatabase();

    void deleteByIds(Set<String> ids);

}