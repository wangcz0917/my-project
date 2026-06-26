package com.deskmedia.business.user.service;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.user.entity.Position;

import java.util.List;

public interface PositionService extends BaseService<Position> {
    /**
     * Created with IntelliJ IDEA.
     * Description: 获取所有子部门
     *
     * @param position
     * @return com.deskmedia.core.user.entity.Position
     * @Author:CHENJH
     * @Date:2018/10/19 16:01
     */
    List<Position> findDptson(Position position);

    public void deletePosition(Position position);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取用户部门名称
     *
     * @param id 用户ID
     * @return com.deskmedia.core.user.entity.Position
     * @Author:CHENJH
     * @Date:2018/10/19 16:01
     */
    String getRKbyUserid(String id);

    /**
     * 根据职位名获取子职位到父职位的数组
     * @param postName
     * @return java.lang.String
     * @author yezhendong
     * @date 2019-04-28
     */
    String getPostsByDeptName(String postName);

    /**
     * 更新排序
     * @param ranks
     * @return void
     * @author yezhendong
     * @date 2019-07-15
     */
    void editPosition(Position position);

    /**
     * 根据职位名称查询职位是否存在
     * @param postName
     * @return boolean
     * @author YangAoDi
     * @date 2019/8/8 11:45
     */
    boolean getPostsIsExistByDeptName(String postName);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取当前人员职位信息
     *
     * @param userId
     * @return com.deskmedia.core.user.entity.Position
     * @Author:zhouxiong
     * @Date:2022年6月2日11:09:15
     */
    List<Position> getPosiByUserId(String userId);

    public List<String> delPositionLog(JSONObject params);

    public List<String> addPositionLog(JSONObject params);



    void updateAuthorize(Integer status, String authorizedRemark, List<String> ids);
}
