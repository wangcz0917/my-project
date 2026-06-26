package com.deskmedia.business.room.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.room.entity.ApConfig;


import java.util.ArrayList;
import java.util.List;

public interface ApConfigService extends BaseService<ApConfig> {

    /**
     * 获取基站分页信息
     *
     * @param pageNum
     * @param pageSize
     * @return
     */
    IPage<ApConfig> findApConfigIPage(Integer pageNum, Integer pageSize);

    /**
     * 搜索基站信息
     */
    void searchApConfigInfo();

    /**
     * 删除所选基站信息
     *
     * @param apConfigs
     */
    void delAll(ArrayList<ApConfig> apConfigs);

    /**
     * 获取会议室下的基站信息
     *
     * @param roomId
     * @return
     */
    List<ApConfig> findApConfigByRoomId(String roomId);
}
