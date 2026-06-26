package com.deskmedia.api.login.convert;

import cn.hutool.core.collection.CollUtil;
import com.deskmedia.api.login.vo.AuthParamConfigRespVO;
import com.deskmedia.api.login.vo.AuthPermissionInfoRespVO;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.entity.ParamConfigSystem;
import com.deskmedia.business.user.entity.Menu;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.dto.EnumInfoDTO;
import org.apache.commons.lang3.StringUtils;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

@Mapper
public interface AuthConvert {
    AuthConvert INSTANCE = Mappers.getMapper(AuthConvert.class);

    AuthPermissionInfoRespVO.UserVO convertUser(User bean);

    AuthPermissionInfoRespVO.MenuVO convertTreeNode(Menu bean);

    AuthParamConfigRespVO.BusinessConfigVO convertBusinessConfig(ParamConfigBusiness bean);

    AuthParamConfigRespVO.SystemConfigVO convertSystemConfig(ParamConfigSystem bean);

    AuthParamConfigRespVO.EnumVO convertEnum(EnumInfoDTO bean);

    default AuthPermissionInfoRespVO convert(User user, Set<String> roleList, Set<String> permissionList, List<Menu> menuList) {
        return AuthPermissionInfoRespVO.builder()
                .user(convertUser(user))
                .roles(roleList)
                // 权限标识信息
                .permissions(permissionList)
                // 菜单树
                .menus(buildMenuTree(menuList))
                .build();
    }

    /**
     * 将菜单列表，构建成菜单树
     *
     * @param menuList 菜单列表
     * @return 菜单树
     */
    default List<AuthPermissionInfoRespVO.MenuVO> buildMenuTree(List<Menu> menuList) {
        if (CollUtil.isEmpty(menuList)) {
            return Collections.emptyList();
        }
        menuList.sort(Comparator.comparingInt(Menu::getSort));
        Map<String, AuthPermissionInfoRespVO.MenuVO> menuMap = new LinkedHashMap<>();
        menuList.forEach(menu -> menuMap.put(menu.getPkid(), AuthConvert.INSTANCE.convertTreeNode(menu)));

        // 处理父子关系
        menuMap.values().stream().filter(node -> StringUtils.isNotBlank(node.getParentId())).forEach(childNode -> {
            // 获得父节点
            AuthPermissionInfoRespVO.MenuVO parentNode = menuMap.get(childNode.getParentId());
            if (parentNode == null) {
                LoggerFactory.getLogger(getClass()).error("[buildRouterTree][resource({}) 找不到父资源({})]",
                        childNode.getPkid(), childNode.getParentId());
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

    default AuthParamConfigRespVO convert(List<ParamConfigSystem> systemConfigList, List<ParamConfigBusiness> configList, String uploadUrl, List<EnumInfoDTO> enumList) {
        List<AuthParamConfigRespVO.SystemConfigVO> systemConfigVO = systemConfigList.stream().map(AuthConvert.INSTANCE::convertSystemConfig).collect(Collectors.toList());
        List<AuthParamConfigRespVO.BusinessConfigVO> businessConfigVO = configList.stream().map(AuthConvert.INSTANCE::convertBusinessConfig).collect(Collectors.toList());
        List<AuthParamConfigRespVO.EnumVO> enumVO = enumList.stream().map(AuthConvert.INSTANCE::convertEnum).collect(Collectors.toList());
        return AuthParamConfigRespVO.builder().systemConfigList(systemConfigVO)
                .businessConfigList(businessConfigVO)
                .uploadUrl(uploadUrl)
                .enums(enumVO)
                .build();
    }
}
