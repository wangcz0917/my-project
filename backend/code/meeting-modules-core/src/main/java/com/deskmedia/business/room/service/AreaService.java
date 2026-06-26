package com.deskmedia.business.room.service;


import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.room.entity.Area;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author: huangjh
 * @date: 2019/4/9 13:14
 */
public interface AreaService extends BaseService<Area> {

    List<Area> findListByParams(Map<String, Object> params);

    /**
     * 删除区域
     */
    void delete(Set<String> ids);


    void updateSort(List<String> sordedAreaIds);

}
