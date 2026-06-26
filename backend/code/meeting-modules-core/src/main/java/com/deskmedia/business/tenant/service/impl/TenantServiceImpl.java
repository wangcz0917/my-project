package com.deskmedia.business.tenant.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.service.MeetingMinutesTemplateService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectService;
import com.deskmedia.business.meeting.service.MeetingTemplateService;
import com.deskmedia.business.navigation.service.NavigationService;
import com.deskmedia.business.navigation.service.NavigationSettingService;
import com.deskmedia.business.node.service.PublicNodeService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.room.entity.Boardroom;
import com.deskmedia.business.room.entity.RoomUserRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.room.service.impl.RoomUserRelService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateDetailService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateSchemeService;
import com.deskmedia.business.screenlayout.service.LayoutTemplateService;
import com.deskmedia.business.shout.service.ShoutDefineService;
import com.deskmedia.business.system.service.FileFormatService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.business.tenant.mapper.TenantMapper;
import com.deskmedia.business.tenant.service.TenantNodeService;
import com.deskmedia.business.tenant.service.TenantService;
import com.deskmedia.business.user.entity.Role;
import com.deskmedia.business.user.entity.RoleUser;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.RoleService;
import com.deskmedia.business.user.service.RoleUserService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.business.workflow.service.TblWorkflowManageService;
import com.deskmedia.enumer.*;
import com.deskmedia.enumer.module.DefaultRolePermissionEnum;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TenantServiceImpl extends BaseServiceImpl<TenantMapper, Tenant> implements TenantService {

    @Autowired
    private TenantMapper tenantMapper;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private LayoutTemplateService layoutTemplateService;
    @Autowired
    private LayoutTemplateSchemeService layoutTemplateSchemeService;
    @Autowired
    private LayoutTemplateDetailService layoutTemplateDetailService;
    @Autowired
    private FileFormatService fileFormatService;
    @Autowired
    private ShoutDefineService shoutDefineService;
    @Autowired
    private PublicNodeService publicNodeService;
    @Autowired
    private NavigationService navigationService;
    @Autowired
    private NavigationSettingService navigationSettingService;
    @Autowired
    private TblWorkflowManageService tblWorkflowManageService;
    @Autowired
    private MeetingTemplateService meetingTemplateService;
    @Autowired
    private RoleService roleService;
    @Autowired
    private UserService userService;
    @Autowired
    private RoleUserService roleUserService;
    @Autowired
    private MdmControlCollectService mdmControlCollectService;

    @Autowired
    private MeetingMinutesTemplateService meetingMinutesTemplateService;
    @Autowired
    private RoomUserRelService roomUserRelService;
    @Autowired
    private TenantNodeService tenantNodeService;

    @Override
    public IPage<Tenant> findPage(Integer pageNum, Integer pageSize, Map<String, Object> sqlCondition) {
        IPage<Tenant> page = new Page<>(pageNum, pageSize);
        return tenantMapper.findPage(page, sqlCondition);
    }

    @Override
    public List<Tenant> findList(Map<String, Object> sqlCondition) {
        return tenantMapper.findListByParams(sqlCondition);
    }

    @Override
    public void deleteByIds(Set<String> tenantIds) {

        if (CollUtil.isEmpty(tenantIds)) {
            return;
        }
        super.removeByIds(tenantIds);

        List<Boardroom> boardroomList = boardroomService.list(new LambdaQueryWrapperX<Boardroom>()
                .in(Boardroom::getTenantId, tenantIds));
        Set<String> boardroomIds = boardroomList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
        boardroomService.deleteByIds(boardroomIds);

        tenantNodeService.removePhysicalByFieldValues(TenantNode.Fields.tenantId, tenantIds);
    }

    @Override
    public void saveTenant(String uploadRoot, Tenant tenant) {

        //添加
        if (BaseEntity.invalidPrimaryKey(tenant.getPkid())) {
            super.save(tenant);
            this.initTenantOtherData(uploadRoot, tenant);
        }
        //修改
        else{
            super.updateById(tenant);
        }

    }


    @Override
    public Tenant initDefaultTenantData(String uploadRoot) {


        Tenant tenant = super.getById(Tenant.DEFAULT_TENANT_ID);
        if(tenant == null){
            tenant = new Tenant();
            tenant.setPkid(Tenant.DEFAULT_TENANT_ID);
            tenant.setName("杭州席媒科技有限公司");
            super.save(tenant);
            this.initTenantOtherData(uploadRoot, tenant);

            //初始化默认会务数据
            User user = userService.initDefaultMeetingServiceData();
            //作为默认会议室的管理员
            if(user != null && BaseEntity.validPrimaryKey(user.getPkid())){
                List<Boardroom> boardroomList = boardroomService.list();
                List<RoomUserRel> roomUserRelList = boardroomList.stream().map(e -> {
                    RoomUserRel roomUserRel = new RoomUserRel();
                    roomUserRel.setRoomNo(e.getRoomNo());
                    roomUserRel.setUserId(user.getPkid());
                    return roomUserRel;
                }).collect(Collectors.toList());
                roomUserRelService.saveBatch(roomUserRelList);
            }
        }


        return tenant;
    }

    /**
     * 初始化租户相关数据
     * @author chenjc
     * @date 2024-10-09 17:53
     */
    private void initTenantOtherData(String uploadRoot, Tenant tenant){

        SystemContextHelper.setContextTenant(tenant);

        //业务参数配置-租户参数配置
        try {
            //为新的租户添加默认配置
            List<ParamConfigBusiness> paramConfigBusinessList = ParamConfigBusiness.generateDefaultParamConfigBusinessList(tenant.getPkid(), ParamConfigBusinessType.tenant);
            paramConfigBusinessService.saveListBeforeDeduplication(paramConfigBusinessList);
        } catch (Exception e) {
            throw new OtherException("生成默认配置失败", e);
        }

        //初始化默认会议室数据
        boardroomService.initDefaultBoardroomData();
        //初始化文件格式基础数据
        fileFormatService.initDefaultFileFormatData(uploadRoot);
        //初始化基础数据，会议向导
        navigationService.initDefaultNavigationData(uploadRoot);

        //初始化基础数据，会议室基础设备
        publicNodeService.initDefaultPublicNodeData(uploadRoot);
        //初始化基础数据，布局模板
        layoutTemplateService.initDefaultLayoutTemplateData();
        //初始化审批流程基础数据
        tblWorkflowManageService.initDefaultTblWorkflowManageData();
        //初始化会议模板
        meetingTemplateService.initDefaultMeetingTemplateData(tenant);
        //初始化基础数据，呼叫定义数据
        shoutDefineService.initDefaultShoutDefineData(uploadRoot);
        //初始化MDM管控数据
        mdmControlCollectService.initDefaultData();
        //初始化会议纪要模板数据
        meetingMinutesTemplateService.initDefaultMeetingMinutesTemplateData();

    }


}