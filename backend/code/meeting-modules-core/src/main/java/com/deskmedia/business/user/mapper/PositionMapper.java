package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Position;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface PositionMapper extends BaseMapper<Position> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 获取部门子集
     *
     * @param position
     * @return com.deskmedia.core.user.entity.Position
     * @Author:chenjh
     * @Date:2018/10/19 16:01
     */
    public List<Position> findDptson(Position position);



    /**
     * 根据职位名称查询职位是否存在
     * @param postName
     * @return boolean
     * @author YangAoDi
     * @date 2019/8/8 11:47
     */
    boolean getPostsIsExistByDeptName(String postName);

    List<Position> getByUserId(@Param("userId") String userId);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据用户id获取当前人员职位信息
     *
     * @param userId
     * @return com.deskmedia.core.user.entity.Position
     * @Author:zhouxiong
     * @Date:2022年6月2日11:09:15
     */
    List<Position> getPosiByUserId(@Param("userId")String userId);
}
