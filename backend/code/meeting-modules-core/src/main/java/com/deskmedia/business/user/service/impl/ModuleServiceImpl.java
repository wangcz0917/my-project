package com.deskmedia.business.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.user.entity.Module;
import com.deskmedia.business.user.mapper.ModuleMapper;
import com.deskmedia.business.user.service.ModuleService;
import com.deskmedia.business.user.service.PermissionService;
import com.deskmedia.enumer.module.ModuleEnum;


import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Slf4j
@Service
public class ModuleServiceImpl extends BaseServiceImpl<ModuleMapper, Module> implements ModuleService {

    @Autowired
    private ModuleMapper moduleMapper;

    @Autowired
    private PermissionService permissionService;


    @Override
    public List<Module> findEnableModuleList(Integer moduleType) {
        return moduleMapper.findEnableModuleList(moduleType);
    }

    @Override
    public IPage<Module> findModulePage(int pageNo, int pageSize, Map<String, Object> params) {
        IPage<Module> page = new Page<>(pageNo, pageSize);
        return moduleMapper.findModulePage(page, params);
    }

    @Override
    public void delAll(List<String> moduleIds) {

        if (moduleIds == null) {
            return;
        }
        for (String id : moduleIds) {
            List<String> permissionIds = new ArrayList<String>();
//            Module module = new Module();
//            module.setPkid(id);
            List<Module> moduleList = moduleMapper.selectList(new LambdaQueryWrapperX<Module>().eq(BaseEntity::getPkid, id));
            for (Module findModule : moduleList) {
                permissionIds.add(findModule.getPkid());
            }
            permissionService.delAll(permissionIds);
            moduleMapper.deleteById(Integer.parseInt(id.toString()));
        }
    }

    @Override
    public List<Module> findModuleListByUserId(String userId) {
        List<Module> findModuleList = moduleMapper.findModuleListByUserId(userId);
        return findModuleList;
    }

    @Override
    public Integer findModuleMaxSort() {
        return moduleMapper.findModuleMaxSort();
    }


    @Override
    public void saveInitializeDatabase() {
        log.info("初始化基础数据，默认功能模块，开始");

        List<Module> existModuleList = super.list();
        Map<String, Module> existModuleMap = existModuleList.parallelStream().collect(Collectors.toMap(Module::getNo, e -> e, (e1, e2) -> e1));

        List<Module> addModuleList = Stream.of(ModuleEnum.values()).parallel().filter(e -> !existModuleMap.containsKey(e.name())).map(moduleEnum -> {
            Module module = new Module();
            module.setNo(moduleEnum.name());
            module.setName(moduleEnum.getModuleName());
            module.setRemark(moduleEnum.getRemark());
            module.setStatus(moduleEnum.getStatus());
            module.setCategroy(moduleEnum.getCategory().value);
            module.setSort(moduleEnum.ordinal());
            return module;
        }).collect(Collectors.toList());

        super.saveBatch(addModuleList);

        log.info("初始化基础数据，默认功能模块，结束");
    }
}
