package com.deskmedia.api.response;

import com.deskmedia.base.ConstKit;
import com.deskmedia.business.system.entity.WebSocketConfig;
import com.deskmedia.base.BaseResponse;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * websocket信息
 * @Author chenjiacheng
 * @Date 2019/7/1 10:12
 */
@Data
@Accessors(chain = true)
public class SystemWebsocketResponse extends BaseResponse{

    /***
     * 主键(PKID)
     */
    private String id;

    /***
     * 名称(WName)
     */
    private String name;

    /***
     * 编号(WNo)
     */
    private String no;

    /***
     * 用途(WUse)
     */
    private Integer use;

    /***
     * 服务端地址(WAddress)
     */
    private String address;

    /***
     * 编码格式(WEncoding)
     */
    private Integer encoding;

    /***
     * 是否默认(IsDefault)
     */
    private Boolean isDefault;



    public static SystemWebsocketResponse generteWebsocketInfo(WebSocketConfig webSocketConfig) {
        return new SystemWebsocketResponse()
                .setId(webSocketConfig.getPkid())
                .setName(webSocketConfig.getWebsocketName())
                .setNo(webSocketConfig.getWebsocketNo())
                .setUse(webSocketConfig.getWebsocketUse())
                .setAddress(webSocketConfig.getAddress())
                .setEncoding(webSocketConfig.getEncoding())
                .setIsDefault(webSocketConfig.getIsDefault() != null && !webSocketConfig.getIsDefault().equals(ConstKit.DEFAULT_TYPE_ZERO));
    }
}
