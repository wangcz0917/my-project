package com.deskmedia.dto;


import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 终端保存对象
 * @author chenjc
 * @date 2023/11/16 11:29
 */
@Data
@Accessors(chain = true)
public class NodeSaveDTO {
    private String nodeId;
    private String nodeNo;

    private String eqNo;
    private String nodeIp;
    private String mac;
    private Integer nodeStatus;
    private Integer nodeType;
    private Integer systemType;
    private String mikeNo;
    private NodeDetailInfo nodeDetailInfo;

    /**
     * 是否更新终端标识，当终端id存在且标识为false时，不会更新终端信息
     */
    private Boolean isUpdateNodeFlag = true;

    @Data
    @Accessors(chain = true)
    public static class NodeDetailInfo {
        private List<Integer> signalTypes;
        private String live;
        private Integer vgaPort1;
        private Integer vgaPort2;
        private Integer nodePort;
    }





}
