package com.deskmedia.business.mdmcontrol.service.impl;

import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.business.mdmcontrol.entity.MdmControlCollectItemRel;
import com.deskmedia.business.mdmcontrol.mapper.MdmControlCollectItemRelMapper;
import com.deskmedia.business.mdmcontrol.service.MdmControlCollectItemRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MdmControlCollectItemRelServiceImpl extends BaseServiceImpl<MdmControlCollectItemRelMapper, MdmControlCollectItemRel> implements MdmControlCollectItemRelService {

    @Autowired
    private MdmControlCollectItemRelMapper mdmControlCollectItemRelMapper;

}