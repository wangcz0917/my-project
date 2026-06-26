package com.deskmedia.api.response;

import com.deskmedia.business.shout.entity.ShoutDefine;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

@Data
public class ShoutDefindListResponse extends BaseResponse{


    /***
     * 主键（PKID）
     */
    private String id;

    /***
     * 名称(DName)
     */
    private String name;

    /***
     * 分类(DType)，枚举值【呼叫类型】
     */
    private Integer type;

    /***
     * 内容(DContent)
     */
    private String content;

    /***
     * 图片(DImg)
     */
    private String img;

    /***
     * 图标(ImgUrl)
     */
    private String ico;

    /***
     * 提示音(BroadcastName)
     */
    private String broadcastName;

    public static ShoutDefindListResponse entityTo(ShoutDefine shoutDefine){

        ShoutDefindListResponse response = new ShoutDefindListResponse();
        response.setId(shoutDefine.getPkid());
        response.setName(shoutDefine.getName());
        response.setType(shoutDefine.getType());
        response.setContent(shoutDefine.getContent());
        response.setImg(shoutDefine.getImg());
        response.setIco(shoutDefine.getImgUrl());
        response.setBroadcastName(shoutDefine.getBroadcastName());
        return response;

    }
}
