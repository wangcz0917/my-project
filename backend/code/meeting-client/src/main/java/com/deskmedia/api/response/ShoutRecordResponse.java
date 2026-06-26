package com.deskmedia.api.response;

import com.deskmedia.business.shout.entity.ShoutSever;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.Optional;

@Data
public class ShoutRecordResponse extends BaseResponse{

    /***
     * 主键（PKID）
     */
    private String id;

    /***
     * 关联定义(DefineID)
     */
    private String defineId;

    /***
     * 呼叫时间(CellTime)
     */
    private Long cellTime;

    /***
     * 状态(Status),枚举值【呼叫状态】
     */
    private Integer status;

    /***
     * 内容(Memo)
     */
    private String memo;

    /***
     * 创建时间(Memo)
     */
    private Long createTime;

    public static ShoutRecordResponse entityTo(ShoutSever shoutSever){

        ShoutRecordResponse response = new ShoutRecordResponse();
        response.setId(shoutSever.getPkid());
        response.setDefineId(shoutSever.getDefineId());
        response.setMemo(shoutSever.getMemo());
        response.setStatus(shoutSever.getStatus());
        response.setCellTime(Optional.ofNullable(shoutSever.getCellTime()).map(Date::getTime).orElse(0L));
        response.setCreateTime(Optional.ofNullable(shoutSever.getCreateTime()).map(Date::getTime).orElse(0L));
        return response;
    }
}
