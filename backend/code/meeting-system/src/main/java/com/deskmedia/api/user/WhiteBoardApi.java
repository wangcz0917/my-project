package com.deskmedia.api.user;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.base.SystemContextHelper;
import com.deskmedia.business.meeting.entity.CommentImage;
import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.business.meeting.service.WhiteboardRecordService;
import com.deskmedia.business.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("whiteboard")
public class WhiteBoardApi extends BaseApi {

    @Autowired
    private WhiteboardRecordService whiteboardRecordService;

    @Value("${upload.url}")
    private String uploadUrl;

    /**
     * 用户电子白板批注记录
     *
     * @param params
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024-10-12 14:47
     */
    @PostMapping("userHistory/page")
    public ResultBean userHistoryPage(@RequestBody JSONObject params) {

        int pageNo = params.getIntValue("pageNo");
        int pageSize = params.getIntValue("pageSize");
        String search = params.getString("search");

        User contextUser = SystemContextHelper.getContextUser();

        Map<String, Object> queryParam = new HashMap<>();
        queryParam.put("search", search);
        queryParam.put("userId", contextUser.getPkid());

        IPage<JSONObject> pageInfo = whiteboardRecordService.findPage(pageNo, pageSize, queryParam).convert(e -> {
            JSONObject commentImageJson = new JSONObject();
            commentImageJson.put("id", e.getPkid());
            commentImageJson.put("name", e.getName());
            commentImageJson.put("filePath", e.getFilePath());
            commentImageJson.put("createTime", e.getCreateTime());
            commentImageJson.put("uploadUrl", uploadUrl);
            return commentImageJson;
        });

        return new ResultBean(pageInfo);
    }

}