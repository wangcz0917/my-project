package com.deskmedia.api.system.convert;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.api.system.vo.*;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.dto.MenuDTO;
import com.deskmedia.dto.RoleMenuDTO;
import com.deskmedia.log.Log;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.MappingInheritanceStrategy;
import org.mapstruct.factory.Mappers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Mapper(mappingInheritanceStrategy = MappingInheritanceStrategy.AUTO_INHERIT_FROM_CONFIG)
public interface SystemConvert {

    Logger log = LoggerFactory.getLogger(SystemConvert.class);

    SystemConvert INSTANCE = Mappers.getMapper(SystemConvert.class);

    MenuDTO convertMenuDTO(RoleMenuListReqVO menuListVO);

    RoleMenuListRespVO.MenuVO convertRoleMenuListRespVO(Menu menu);

    default RoleMenuListRespVO convertRoleMenuListRespVO(List<Menu> systemMenus, List<Menu> clientMenus) {
        return RoleMenuListRespVO.builder()
                .systemMenus(convertRoleMenuTreeRespVO(systemMenus))
                .clientMenus(convertRoleMenuTreeRespVO(clientMenus))
                .build();
    }

    default List<RoleMenuListRespVO.MenuVO> convertRoleMenuTreeRespVO(List<Menu> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        menuList.sort(Comparator.comparingInt(Menu::getSort));
        Map<String, RoleMenuListRespVO.MenuVO> menuMap = new LinkedHashMap<>();
        menuList.forEach(menu -> menuMap.put(menu.getPkid(), SystemConvert.INSTANCE.convertRoleMenuListRespVO(menu)));

        // 处理父子关系
        menuMap.values().stream().filter(node -> StringUtils.isNotBlank(node.getParentId())).forEach(childNode -> {
            // 获得父节点
            RoleMenuListRespVO.MenuVO parentNode = menuMap.get(childNode.getParentId());
            if (parentNode == null) {
                log.error("[buildRouterTree][resource({}) 找不到父资源({})]", childNode.getPkid(), childNode.getParentId());
                return;
            }
            // 将自己添加到父节点中
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        // 获得到所有的根节点
        return menuMap.values().stream().filter(node -> StringUtils.isBlank(node.getParentId())).collect(Collectors.toList());
    }

    RoleMenuPermissionRespVO.MenuVO convertRolePermissionRespVO(Menu menu);

    default RoleMenuPermissionRespVO convertRoleMenuPermissionRespVO(List<Menu> systemMenus, List<Menu> clientMenus, Set<String> menuIds) {
        return RoleMenuPermissionRespVO.builder()
                .systemMenus(convertRolePermissionTreeRespVO(systemMenus))
                .clientMenus(convertRolePermissionTreeRespVO(clientMenus))
                .menuIds(menuIds)
                .build();
    }

    default List<RoleMenuPermissionRespVO.MenuVO> convertRolePermissionTreeRespVO(List<Menu> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return new ArrayList<>();
        }
        menuList.sort(Comparator.comparingInt(Menu::getSort));
        Map<String, RoleMenuPermissionRespVO.MenuVO> menuMap = new LinkedHashMap<>();
        menuList.forEach(menu -> menuMap.put(menu.getPkid(), SystemConvert.INSTANCE.convertRolePermissionRespVO(menu)));

        // 处理父子关系
        menuMap.values().stream().filter(node -> StringUtils.isNotBlank(node.getParentId())).forEach(childNode -> {
            // 获得父节点
            RoleMenuPermissionRespVO.MenuVO parentNode = menuMap.get(childNode.getParentId());
            if (parentNode == null) {
                log.error("[buildRouterTree][resource({}) 找不到父资源({})]", childNode.getPkid(), childNode.getParentId());
                return;
            }
            // 将自己添加到父节点中
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }
            parentNode.getChildren().add(childNode);
        });
        // 获得到所有的根节点
        return menuMap.values().stream().filter(node -> StringUtils.isBlank(node.getParentId())).collect(Collectors.toList());
    }

    MenuDTO convertMenuDTO(RoleMenuSaveReqVO roleMenuSaveReqVO);

    RoleMenuRespVO convertRoleMenuRespVO(Menu menu);

    RoleMenuDTO convertRoleMenuDTO(RoleAssignRoleMenuReqVO roleAssignRoleMenuReqVO);
}
