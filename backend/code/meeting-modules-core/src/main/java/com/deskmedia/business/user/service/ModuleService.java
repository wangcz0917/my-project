package com.deskmedia.business.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Module;


import java.util.List;
import java.util.Map;

public interface ModuleService extends BaseService<Module> {


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除模块
     *
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void delAll(List<String> moduleIds);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有模块
     *
     * @param
     * @return java.util.List<com.deskmedia.core.user.entity.Module>
     * @Author:chenjiacheng
     * @Date:2018/9/12 17:57
     */
    List<Module> findEnableModuleList(Integer moduleType);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取模块分页列表
     *
     * @return com.deskmedia.core.user.entity.Module
     * @Author:guoxiongxiong
     * @Date:2018/7/17 16:01
     */
    IPage<Module> findModulePage(int pageNo, int pageSize, Map<String, Object> params);

    /**
     * @Author Lidx -> 2018/12/3 13:06
     * @Return roleId
     */
    List<Module> findModuleListByUserId(String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取模块管理最大排序号
     * @Author:chenjiacheng
     * @Date:2019/4/3 14:38
     */
    Integer findModuleMaxSort();

    /**
     * 初始化默认功能模块
     * 按照功能模块枚举中定义的模块，将其初始化到数据库中
     * @see com.deskmedia.enumer.module.ModuleEnum
     * @author chenjc
     * @date 2024-09-13 15:57
     */
    void saveInitializeDatabase();

}

