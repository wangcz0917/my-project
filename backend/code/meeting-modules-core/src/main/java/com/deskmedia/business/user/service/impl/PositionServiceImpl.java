package com.deskmedia.business.user.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.deskmedia.base.*;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.system.service.LogCenterService;
import com.deskmedia.business.user.entity.*;
import com.deskmedia.business.user.mapper.PositionMapper;
import com.deskmedia.business.user.service.PositionService;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.DepartmentStatus;
import com.deskmedia.enumer.PositionStatus;
import com.deskmedia.enumer.UserStatus;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.LogEvent;
import com.deskmedia.log.LogLevel;
import com.deskmedia.utils.ObjectUtil;
import com.deskmedia.business.user.service.UserPositionRelService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.text.MessageFormat;
import java.util.*;
import java.util.stream.Collectors;


@Service
public class PositionServiceImpl extends BaseServiceImpl<PositionMapper, Position> implements PositionService {


    @Autowired
    private PositionMapper positionMapper;
    @Autowired
    private UserPositionRelService positionRelService;
    @Autowired
    private LogCenterService logCenterService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserPositionRelService userPositionRelService;

    @Override
    public List<Position> findDptson(Position position) {

        return positionMapper.findDptson(position);
    }

    @Override
    public String getRKbyUserid(String userId) {
        String positionNames = "";
        Set<String> positionIds = positionRelService.lambdaQuery().eq(UserPositionRel::getUserId, userId).list().stream().map(UserPositionRel::getPositionId).collect(Collectors.toSet());
        if(CollUtil.isNotEmpty(positionIds)){
            List<Position> positionList = super.lambdaQuery().in(BaseEntity::getPkid, positionIds).list();
            if(CollUtil.isNotEmpty(positionList)){
                positionNames = CollUtil.join(positionList.stream().map(Position::getName).collect(Collectors.toList()), ",");
            }
        }

        return positionNames;
    }


    @Override
    public void deletePosition(Position position) {
        if (position == null) {
            throw new OtherException("未获取到职位信息");
        }
        List<Position> positionList = super.lambdaQuery().like(Position::getPath, "/" + position.getPkid()).list();
        positionList.add(position);

        List<String> positionIds = positionList.stream().map(BaseEntity::getPkid).collect(Collectors.toList());

        List<UserPositionRel> userPositionRelList = userPositionRelService.lambdaQuery().in(UserPositionRel::getPositionId, positionIds).list();
        super.removeByIds(positionList);
        userPositionRelService.removePhysicalByIds(userPositionRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toList()));
        userService.resetUserPositionSort(userPositionRelList.stream().map(UserPositionRel::getUserId).collect(Collectors.toList()));
    }

    @Override
    public String getPostsByDeptName(String postName) {
        List<String> posts = new ArrayList<>();
        Position position;
        // 修改查询职位的时候有多个重复的职位则默认第一个职位
        List<Position> select = positionMapper.selectList(new LambdaQueryWrapperX<Position>()
                .eq(Position::getName, postName));
        // 判断数据不为空
        if (select != null && select.size() > 0) {
            // 不为空获取第一个数据
            position = select.get(0);
        } else {
            // 为空设置空对象数据
            position = null;
        }
        if (position != null) {
            // 遍历父id直到为0
            while (position != null) {
                posts.add(position.getPkid());
                position = positionMapper.selectById(position.getParentId());
            }
            return StringUtils.join(posts.toArray(), ",");
        } else {
            return "";
        }
    }

    @Override
    public void editPosition(Position position) {

        User contextUser = SystemContextHelper.getContextUser();
        //职位状态置为授权中
        boolean systemLevelSwitch = paramConfigSystemService.findSystemLevelSwitch();

        Position oldPosition = super.getById(position.getPkid());

        StringBuffer authorizedContentMsg = new StringBuffer();
        Position.AuthorizedContent authorizedContent = new Position.AuthorizedContent();

        if(!oldPosition.getName().equals(position.getName())){
            authorizedContent.setName(position.getName());
            authorizedContentMsg.append("职位名称由：“"+oldPosition.getName()+"”修改为：“"+position.getName()+"”；\n");
        }

        if(!oldPosition.getSort().equals(position.getSort())){
            authorizedContent.setSort(position.getSort());
            authorizedContentMsg.append("职位序号由：“"+oldPosition.getSort()+"”修改为：“"+position.getSort()+"”；\n");
        }
        if(systemLevelSwitch){
            super.lambdaUpdate().set(Position::getStatus, PositionStatus.authorizing.getValue()).set(Position::getAuthorizedContent, JSONObject.toJSONString(authorizedContent)).eq(BaseEntity::getPkid, position.getPkid()).update();
        }else{
            super.updateById(position);
            //修改人员表中的职位排序
            List<UserPositionRel> userPositionRelList = userPositionRelService.lambdaQuery().eq(UserPositionRel::getPositionId, position.getPkid()).list();
            userService.resetUserPositionSort(userPositionRelList.stream().map(UserPositionRel::getUserId).collect(Collectors.toList()));
        }



        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.RANK_MANAGE.getPermission(), "修改职位信息", authorizedContentMsg.toString());
    }

    @Override
    public boolean getPostsIsExistByDeptName(String postName) {
        return positionMapper.getPostsIsExistByDeptName(postName);
    }

    @Override
    public List<Position> getPosiByUserId(String userId) {
        return positionMapper.getPosiByUserId(userId);
    }

    public List<String> delPositionLog(JSONObject params){
        String pkid = params.getString("pkid");
        StringBuffer detailedLog = new StringBuffer("删除职位");
        try {
            Position position2 = this.getById(pkid);
            if (position2 == null) {
                throw new OtherException("没有此ID！");
            }
            Position position1 = new Position();
            position1.setPath("/" + pkid);
            List<Position> positionList = this.findDptson(position1);
            if (positionList.size() > 0) {
                positionList.add(position2);
                String names = positionList.stream()
                        .map(Position::getName)
                        .collect(Collectors.joining(","));
                detailedLog.append(names);
                //positionService.DetlDptson(positionList);
            } else {
                detailedLog.append(position2.getName());
                //positionService.removeById(position2.getPkid());
            }
        } catch (Exception e) {
            throw new OtherException("删除职位日志", e);
        }
        List<String> list = new ArrayList<>();
        String title = "删除职位";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }

    public List<String> addPositionLog(JSONObject params){
        Position position = JSONObject.parseObject(params.toString(), Position.class);
        StringBuffer detailedLog = new StringBuffer("新增职位");
        if (org.springframework.util.StringUtils.isEmpty(position.getParentId())) {
            position.setParentId(Position.POSITION_TOP_ID);
            position.setPath("/");
            position.setDepth(1);
        } else {
            Position position1 = this.getById(position.getParentId());
            if (position1 != null) {
                position.setPath(position1.getPath() + position.getParentId() + "/");
                position.setDepth(position1.getDepth() + 1);
            } else {
                throw new OtherException("无此id数据！");
            }
        }
        detailedLog.append(position.getName());
        List<String> list = new ArrayList<>();
        String title = "新增职位";
        String data = detailedLog.toString();
        list.add(title);
        list.add(data);
        return list;
    }



    @Override
    public void updateAuthorize(Integer status, String authorizedRemark, List<String> ids) {

        User contextUser = SystemContextHelper.getContextUser();
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();

        List<Position> positionList;
        if(CollUtil.isEmpty(ids)){
            positionList = super.lambdaQuery().eq(Position::getStatus, PositionStatus.authorizing.getValue()).list();
        }else{
            positionList = super.listByIds(ids);
        }

        if(CollUtil.isEmpty(positionList)){
            return;
        }

        List<String> positionNames = positionList.stream().map(Position::getName).collect(Collectors.toList());
        String logInfo = MessageFormat.format("授权职位：{0}，授权状态：{1}，授权备注：{2}", CollUtil.join(positionNames, "、"), PositionStatus.getNameByValue(status), authorizedRemark);
        logCenterService.insertLog(request, null, contextUser.getPkid(), LogEvent.edit, LogLevel.info.getValue(), MenuEnum.RANK_MANAGE.getPermission(), "批量授权职位", logInfo);

        Set<String> positionIds = positionList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());


        for (Position position : positionList) {
            position.setAuthorizedRemark(authorizedRemark);
            position.setStatus(status);
            if(PositionStatus.normal.getValue().equals(status)){
                Position.AuthorizedContent authorizedContent = JSONObject.parseObject(position.getAuthorizedContent(), Position.AuthorizedContent.class);
                if(!Optional.ofNullable(authorizedContent.getIsCreate()).orElse(Boolean.FALSE)){
                    position.setName(authorizedContent.getName());
                    position.setSort(authorizedContent.getSort());
                }//第一次授权后置为空
                else{
                    position.setAuthorizedContent(null);
                }

            }
        }
        super.updateBatchById(positionList);

        if(PositionStatus.normal.getValue().equals(status)){
            //修改人员表中的部门排序
            List<UserPositionRel> userDepartmentRelList = userPositionRelService.lambdaQuery().in(UserPositionRel::getPositionId, positionIds).list();
            userService.resetUserPositionSort(userDepartmentRelList.stream().map(UserPositionRel::getUserId).collect(Collectors.toList()));
        }
    }


}
