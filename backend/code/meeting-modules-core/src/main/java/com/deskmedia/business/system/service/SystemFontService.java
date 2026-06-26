package com.deskmedia.business.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.system.entity.SystemFont;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SystemFontService extends BaseService<SystemFont> {

    List<SystemFont> findListByParams(Map<String, Object> params);

    IPage<SystemFont> findListByParams(IPage<SystemFont> page, Map<String, Object> params);

    List<SystemFont> deleteByIds(Set<String> ids, String uploadRoot);


    /**
     * 初始化默认字体
     * @author chenjc
     * @date 2024-10-10 10:42
     */
    void initDefaultSystemFontData(String uploadRoot);
}
