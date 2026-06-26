package com.deskmedia.api.response;


import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.List;

@Data
public class NodeSameScreenResponse extends BaseResponse{


    /**
     * 终端系统类型
     * 开启同屏的设备，需要知道被同屏终端有哪些系统，以便调整同屏参数适配不同的系统
     */
    private List<Integer> systemTypeList;

    /**
     * 同屏协议
     */
    private String sameScreenProtocol;

}
