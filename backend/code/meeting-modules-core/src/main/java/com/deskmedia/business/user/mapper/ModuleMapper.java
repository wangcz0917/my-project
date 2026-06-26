package com.deskmedia.business.user.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Module;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Mapper
public interface ModuleMapper extends BaseMapper<Module> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有启用模块
     * @param moduleType 模块分类 1后台系统，2升降机前端
     * @return java.util.List<com.deskmedia.core.user.entity.Module>
     * @Author:chenjiacheng
     * @Date:2018/9/12 17:57
     */
    public List<Module> findEnableModuleList(@Param("moduleType") Integer moduleType);

    public IPage<Module> findModulePage(IPage<Module> page, Map<String, Object> params);

    public Module findJoinModuleInfoById(Integer moduleId);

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
}
