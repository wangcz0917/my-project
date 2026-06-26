package com.deskmedia.business.navigation.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.navigation.entity.Navigation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface NavigationMapper extends BaseMapper<Navigation> {


    List<Navigation> findListByParams(@Param("params") Map<String, Object> params);


    void updateNavigationNotDefaultAll();

    List<Navigation> findNavigationList();


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取SORT最大值 （status=1）
     * @return
     * @author yhb
     * @date 2019/3/22
     */
    Integer selectMaxSortWhereStatusRealExist();
}
