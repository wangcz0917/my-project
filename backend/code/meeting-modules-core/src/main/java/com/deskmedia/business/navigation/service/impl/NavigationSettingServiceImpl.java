package com.deskmedia.business.navigation.service.impl;

import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.navigation.entity.Navigation;
import com.deskmedia.business.navigation.entity.NavigationSetting;
import com.deskmedia.business.navigation.mapper.NavigationSettingMapper;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class NavigationSettingServiceImpl extends BaseServiceImpl<NavigationSettingMapper, NavigationSetting> implements NavigationSettingService {


    @Autowired
    private NavigationSettingMapper navigationSettingMapper;
    @Autowired
    private NavigationService navigationService;


    @Override
    public void deleteNavigationSetting(String navigationId, Integer itemId) {

        if(BaseEntity.validPrimaryKey(navigationId) && itemId != null){
//            NavigationSetting deleteParam = new NavigationSetting();
//            deleteParam.setNavigationId(navigationId);
//            deleteParam.setNavigationItemId(itemId);
//            super.delete(deleteParam);
            super.remove(new LambdaQueryWrapperX<NavigationSetting>()
                    .eq(NavigationSetting::getNavigationId, navigationId)
                    .eq(NavigationSetting::getNavigationItemId, itemId));
        }
    }

    @Override
    public void saveNavigationSetting(String navigationId, Integer itemId) {

        Navigation navigation = navigationService.getById(navigationId);
        if (navigation != null && itemId != null) {
            NavigationSetting navigationSetting = new NavigationSetting();
             navigationSetting.setNavigationId(navigation.getPkid());
            navigationSetting.setNavigationItemId(itemId);
            navigationSetting.setSort(super.selectNextMaxSort());
            super.save(navigationSetting);
        }


    }

    @Override
    public List<NavigationSetting> findJoinNavigationSettingListByNavigationId(String navigationId) {
        return navigationSettingMapper.findNavigationSettingByNavigationIdOrderByItemID(navigationId);
    }

}
