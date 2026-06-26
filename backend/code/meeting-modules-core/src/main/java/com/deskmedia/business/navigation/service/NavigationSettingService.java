package com.deskmedia.business.navigation.service;

import com.deskmedia.base.BaseService;
import com.deskmedia.business.navigation.entity.NavigationSetting;

import java.util.List;

public interface NavigationSettingService extends BaseService<NavigationSetting> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 根据向导ID和选项ID删除配置项
     *
     * @param navigationId
     * @param itemId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/7 11:34
     */
    void deleteNavigationSetting(String navigationId, Integer itemId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据向导ID和选项ID添加配置项
     *
     * @param navigationId
     * @param itemId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/7 11:34
     */
    void saveNavigationSetting(String navigationId, Integer itemId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取向导下的配置项并排序
     * @Author:chenjiacheng
     * @Date:2018/11/10 15:13
     * @return
     */
    List<NavigationSetting> findJoinNavigationSettingListByNavigationId(String navigationId);



}
