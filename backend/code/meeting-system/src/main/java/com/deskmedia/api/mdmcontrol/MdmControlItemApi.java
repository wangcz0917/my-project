package com.deskmedia.api.mdmcontrol;

import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.mdmcontrol.entity.MdmControlItem;
import com.deskmedia.business.mdmcontrol.service.MdmControlItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * mdmk控制项相关接口
 * @author chenjc
 * @date 2024/4/30 17:00
 */
@RestController
@RequestMapping("mdmcontrol/item")
public class MdmControlItemApi extends BaseApi {


    @Autowired
    private MdmControlItemService mdmControlItemService;


    @PostMapping("list")
    public ResultBean list(){
        List<MdmControlItem> mdmControlItemList = mdmControlItemService.findSortAll();
        return new ResultBean(mdmControlItemList);
    }



}

