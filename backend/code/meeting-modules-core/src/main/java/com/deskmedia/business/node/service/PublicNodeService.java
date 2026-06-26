package com.deskmedia.business.node.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.node.entity.PublicNode;


import java.util.List;
import java.util.Map;

/**
  *@name:ICommonEquipment
  *@description:
  *@author:huangjh
  *@date:2019/4/13 16:33
*/
public interface PublicNodeService extends BaseService<PublicNode> {

    /**
     *查询普通终端列表
      *@name:selectList
      * @param search
    * @param sysPage
    * @param sysRows
      *@description:
      *@author:huangjh
      *@date:2019/4/15 16:50
      *@return:
    */
    IPage<PublicNode> selectList(String search, Integer sysPage, Integer sysRows);

    /**
     *添加普通终端
      *@name:addPublicNode
      * @param publicNode
      *@description:
      *@author:huangjh
      *@date:2019/4/15 16:50
      *@return:
    */
    ResultBean addPublicNode(PublicNode publicNode);

    /**
     *修改普通终端
     *@name:updatePublicNode
      * @param publicNode
      *@description:
      *@author:huangjh
      *@date:2019/4/15 16:50
      *@return:
    */
    ResultBean updatePublicNode(PublicNode publicNode);

    /**
     *批量删除普通终端
      *@name:dels
      * @param ids
      *@description:
      *@author:huangjh
      *@date:2019/4/15 16:50
      *@return:
    */
    ResultBean dels(String ids);
/**
     * 根据位运算值查询列表
     *
     * @param code
     * @return
     */
    List<PublicNode> selectListByCode(Integer code);


    /**
     * 获取所有
     * @return
     */
    List<PublicNode> getAll();

    List<PublicNode> queryNodeListByBoarmroomId(String pkid);

    List<PublicNode> findListByParam(Map<String, Object> param);

    /**
     * 初始化基础数据，会议室基础设备
     * @author chenjc
     * @date 2024-10-09 17:47
     */
    void initDefaultPublicNodeData(String uploadRoot);

}
