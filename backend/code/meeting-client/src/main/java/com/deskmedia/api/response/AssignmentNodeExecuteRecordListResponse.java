package com.deskmedia.api.response;

import cn.hutool.core.collection.CollectionUtil;
import com.deskmedia.business.assignment.entity.TblAssignment;
import com.deskmedia.business.assignment.entity.TblAssignmentNodeExecuteRecord;
import com.google.common.collect.Lists;
import lombok.Builder;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Builder
@Data
public class AssignmentNodeExecuteRecordListResponse extends BaseResponse{
    //private String id;
    //private String nodeExecuteId;

    private Integer recordRate;

    private String remark;
    //private Date createTime;
    //private String creator;

    private Date updateTime;
   // private String updater;

    public static AssignmentNodeExecuteRecordListResponse entityTo(TblAssignmentNodeExecuteRecord tblAssignmentNodeExecuteRecord){
        AssignmentNodeExecuteRecordListResponse response = AssignmentNodeExecuteRecordListResponse.builder()
                //.id(tblAssignmentNodeExecuteRecord.getPkid())
                //.nodeExecuteId(tblAssignmentNodeExecuteRecord.getNodeExecuteId())
                .recordRate(tblAssignmentNodeExecuteRecord.getRecordRate())
                .remark(tblAssignmentNodeExecuteRecord.getRemark())
                //.createTime(tblAssignmentNodeExecuteRecord.getCreateTime())
                //.creator(tblAssignmentNodeExecuteRecord.getCreator())
                .updateTime(tblAssignmentNodeExecuteRecord.getUpdateTime())
                //.updater(tblAssignmentNodeExecuteRecord.getUpdater())
                .build();
        return response;
    }

    public static List<AssignmentNodeExecuteRecordListResponse> entityTo(List<TblAssignmentNodeExecuteRecord> recordList){
        List<AssignmentNodeExecuteRecordListResponse> listResponses = Lists.newArrayList();
        if (CollectionUtil.isNotEmpty(recordList)){
            for (TblAssignmentNodeExecuteRecord record : recordList){
                listResponses.add(entityTo(record));
            }
        }
        return listResponses;
    }
}
