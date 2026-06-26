package com.deskmedia.business.navigation.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface NavigationSettingMapper extends BaseMapper<NavigationSetting> {



    /**
     * Created with IntelliJ IDEA.
     * Description: 根据向导ID获取向导项列表
     * @Author:chenjiacheng
     * @Date:2018/11/5 14:37
     */
    public List<NavigationSetting> findJoinNavigationSettingListByNavigationId(String navigationId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取向导下的配置项并排序
     * @Author:chenjiacheng
     * @Date:2018/11/10 15:13
     * @return
     */
    public List<NavigationSetting> findNavigationSettingByNavigationIdOrderByItemID(String navigationId);

}
