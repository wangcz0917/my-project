package com.deskmedia.business.user.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.user.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface MenuMapper extends BaseMapper<Menu> {


    public List<Menu> findChildMenuList(String parentId);


    /**
     * Created with IntelliJ IDEA.
     * Description: 删除菜单(包含子级)
     * @Author:chenjiacheng
     * @Date:2018/11/27 15:17
     */
    void deleteMenu(String id);
}
