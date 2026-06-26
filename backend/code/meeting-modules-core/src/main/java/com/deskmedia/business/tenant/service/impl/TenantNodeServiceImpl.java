package com.deskmedia.business.tenant.service.impl;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.symmetric.SymmetricAlgorithm;
import cn.hutool.crypto.symmetric.SymmetricCrypto;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.ConstKit;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.node.entity.Node;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.param.service.ParamConfigSystemService;
import com.deskmedia.business.room.entity.RoomNodeRel;
import com.deskmedia.business.room.service.BoardroomService;
import com.deskmedia.business.room.service.RoomNodeRelService;
import com.deskmedia.business.tenant.entity.TenantNode;
import com.deskmedia.business.tenant.mapper.TenantNodeMapper;
import com.deskmedia.business.tenant.service.TenantNodeService;
import com.deskmedia.enumer.PermitStatus;
import com.deskmedia.enumer.config.SystemParamConfig;
import com.deskmedia.enumer.config.TenantParamConfig;
import com.deskmedia.exception.OtherException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TenantNodeServiceImpl extends BaseServiceImpl<TenantNodeMapper, TenantNode> implements TenantNodeService {

    @Autowired
    private TenantNodeMapper tenantNodeMapper;
    @Autowired
    private BoardroomService boardroomService;
    @Autowired
    private RoomNodeRelService roomNodeRelService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private ParamConfigSystemService paramConfigSystemService;
    @Override
    public List<TenantNode> findListByNodeIds(List<String> nodeIds) {
        return tenantNodeMapper.findListByNodeIds(nodeIds);
    }


    @Override
    public TenantNode findTenantNode(String tenantId, String nodeId, Boolean permitStatus) {
//        TenantNode tenantNode = new TenantNode();
//        tenantNode.setTenantId(tenantId);
//        tenantNode.setNodeId(nodeId);
//        tenantNode.setPermitStatus(permitStatus);
        return super.getOne(new LambdaQueryWrapperX<TenantNode>()
                .eq(TenantNode::getTenantId, tenantId)
                .eq(TenantNode::getNodeId, nodeId)
                .eq(TenantNode::getPermitStatus, permitStatus));
    }

    @Override
    public void updateNodePermitStatus(String tenantId, String nodeId, Boolean permitStatus) {

        //如果修改为授权状态，先将终端在其他租户下的授权取消
        if (permitStatus) {
            tenantNodeMapper.updateNodePermitStatus(nodeId, PermitStatus.unauthorized);
        }

        //如果取消授权状态，则物理删除所有租户下所有会议室的终端关联
        if (!permitStatus) {
//            RoomNodeRel roomNodeRelParam = new RoomNodeRel();
//            roomNodeRelParam.setNodeId(nodeId);
            List<RoomNodeRel> roomNodeRelList = roomNodeRelService.list(new LambdaQueryWrapperX<RoomNodeRel>()
                    .eq(RoomNodeRel::getNodeId, nodeId));
            Set<String> roomNodeRelIds = roomNodeRelList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet());
            roomNodeRelService.deleteByIds(roomNodeRelIds);

            //解除参会人员终端绑定
            Map<String, Object> params = new HashMap<>();
            params.put("nodeIds", Collections.singletonList(nodeId));
            topicUserService.updateNodeIdToNullByParam(params);
        }

        //更新或新增
        TenantNode tenantNode = Optional.ofNullable(this.getOne(new LambdaQueryWrapperX<TenantNode>()
                .eq(TenantNode::getNodeId, nodeId)
                .eq(TenantNode::getTenantId, tenantId))).orElseGet(TenantNode::new);
        tenantNode.setNodeId(nodeId);
        tenantNode.setTenantId(tenantId);
        //更新终端在指定租户终端下的授权状态
        tenantNode.setPermitStatus(permitStatus);
        if (BaseEntity.validPrimaryKey(tenantNode.getPkid())) {
            this.updateById(tenantNode);
        } else {
            this.save(tenantNode);
        }

    }


    @Override
    public Boolean checkSystemNodePermitOverMax() {
        String nodeNumberString = paramConfigSystemService.findValueOrEnumDefault(SystemParamConfig.NODE_NUMBER);

        Integer nodePermitTotal = tenantNodeMapper.checkSystemNodePermitOverMax(Node.TENANT_NODE_PERMIT_MAX_TYPE);

        //解密最大终端数量
        String decryptStr = null;

        try {

            //密匙
            byte[] key = SecureUtil.generateKey(SymmetricAlgorithm.DES.getValue(), ConstKit.NODE_NUMBER_ENCRYPT_KEY.getBytes()).getEncoded();
            SymmetricCrypto des = new SymmetricCrypto(SymmetricAlgorithm.DES, key);
            decryptStr = des.decryptStr(nodeNumberString, CharsetUtil.CHARSET_UTF_8);
        } catch (RuntimeException e) {
            throw new OtherException("解析终端数量失败，请检查参数配置");
        }

        return nodePermitTotal >= NumberUtil.parseInt(decryptStr);
    }
}