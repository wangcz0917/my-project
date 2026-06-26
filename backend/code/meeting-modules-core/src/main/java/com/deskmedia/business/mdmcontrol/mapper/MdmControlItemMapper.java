package com.deskmedia.business.mdmcontrol.mapper;

import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface MdmControlItemMapper extends BaseMapper<MdmControlItem> {

    List<MdmControlItem> findSortAll();

}
