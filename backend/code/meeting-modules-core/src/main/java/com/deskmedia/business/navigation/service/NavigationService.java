package com.deskmedia.business.navigation.service;

import com.alibaba.fastjson.JSONArray;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.navigation.entity.Navigation;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface NavigationService extends BaseService<Navigation> {


    List<Navigation> findListByParams(Map<String, Object> params);

    /**
     * Created with IntelliJ IDEA.
     * Description: 保存向导
     *
     * @param navigations
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/7 11:03
     */
    void saveNavigation(JSONArray navigations);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除向导
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 9:40
     */
    void deleteNavigation(String id);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取向导列表 (包含向导项)
     *
     * @Author:chenjiacheng
     * @Date:2018/11/22 11:13
     */
    List<Navigation> findNavigationList();


    void delAll(String id);

    /**
     * 获取最大排序号逻辑查找
     *
     * @return java.lang.Integer
     * @author yhb
     * @date 2019/3/22
     */
    Integer selectMaxSortWhereStatusRealExist();

    /**
     * 初始化基础数据，会议向导
     * @author chenjc
     * @date 2024-10-09 17:44
     */
    void initDefaultNavigationData(String uploadRoot);
}
