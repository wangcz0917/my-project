package com.deskmedia.dto;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 中控人员导入对象
 */
@Data
@Accessors(chain = true)
public class LayoutImportUserData {

    private String meetingId;
    private String topicId;
    private List<ImportData> importData;



    @Data
    public static class ImportData {

        private String roomNodeRelId;
        private String nodeNo;
        private String roleId;
        private String name;
        private String roleName;
        private String userRank;
        private String encryptLevel;
        private String nodeId;
        private Boolean isSucceed;
        private String errorMsg;

        @JSONField(name = "_checked")
        private Boolean checked;

    }
}
