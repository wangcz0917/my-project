package com.deskmedia.api;


import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.deskmedia.api.request.WhiteBoardCommentListRequest;
import com.deskmedia.api.request.WhiteBoardCommentSaveRequest;
import com.deskmedia.api.response.WhiteBoardCommentListResponse;
import com.deskmedia.api.response.WhiteBoardCommentSaveResponse;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.WhiteboardRecord;
import com.deskmedia.business.meeting.service.WhiteboardRecordService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.service.UserService;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.exception.OtherException;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.utils.FileUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 电子白板模块
 *
 * @author chenjc
 * @date 26/7/2024 11:41
 */
@RestController
@RequestMapping("whiteBoard")
public class WhiteBoardApi extends BaseApi {

    @Autowired
    private UserService userService;
    @Autowired
    private WhiteboardRecordService whiteboardRecordService;
    @Autowired
    private FileUtils fileUtils;


    /**
     * 保存电子白板批注
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/4/29 16:32
     */
    @Log(title = "保存电子白板批注", event = LogEvent.save, module = MenuEnum.CLIENT)
    @PostMapping("comment/save")
    public ResultBean commentSave(@RequestBody WhiteBoardCommentSaveRequest request) {

        String userId = request.getUserId();
        String meetingId = request.getMeetingId();
        String topicId = request.getTopicId();
        String imageBase64 = request.getImageBase64();

        //判断批注数据
        if (BaseEntity.invalidPrimaryKey(userId)) {
            return fail("用户id不能为空");
        }
        //判断批注数据
        if (BaseEntity.invalidPrimaryKey(meetingId)) {
            return fail("会议id不能为空");
        }
        //判断批注数据
        if (BaseEntity.invalidPrimaryKey(topicId)) {
            return fail("议题id不能为空");
        }
        //判断批注数据
        if (StrUtil.isBlank(imageBase64)) {
            return fail("电子白板批注信息为空");
        }

        User user = userService.getById(userId);

        if (user == null) {
            return fail("未获取到用户信息");
        }

        //批注图片保存路径
        String imageRelativePath = FilePathEnum.white_board_background.getValue() + "/" + meetingId + "/" + user.getNickname() + "/" + FileUtils.getFileName(WhiteboardRecord.COMMENT_IMAGE_SUFFIX);

        try {

            //保存批注图片（一张含低图的图片）
            fileUtils.base64StrToImage(imageBase64, uploadRoot + imageRelativePath);
            WhiteboardRecord whiteboardRecord = new WhiteboardRecord();
            whiteboardRecord.setName("电子白板-" + DateUtil.format(new Date(), ConstKit.DEFAULT_DATE_FORMAT_CHINESE));
            whiteboardRecord.setDrawData(null);
            whiteboardRecord.setUserId(userId);
            whiteboardRecord.setMeetingId(meetingId);
            whiteboardRecord.setTopicId(topicId);
            whiteboardRecord.setFilePath(imageRelativePath);

            // 保存电子白板
            whiteboardRecordService.save(whiteboardRecord);
            WhiteBoardCommentSaveResponse response = WhiteBoardCommentSaveResponse.entityTo(whiteboardRecord);
            return ok(response);
        } catch (Exception e) {

            //保存失败，如果图片存在则删除
            File imageFile = new File(uploadRoot + imageRelativePath);
            if (imageFile.exists()) {
                imageFile.delete();
            }
            throw new OtherException("电子白板批注保存失败", e);
        }

    }


    /**
     * 获取电子白板批注信息
     *
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 26/6/2024 17:43
     */
    @Log(title = "获取电子白板批注信息", event = LogEvent.save, module = MenuEnum.CLIENT)
    @PostMapping("comment/list")
    public ResultBean commentList(@RequestBody WhiteBoardCommentListRequest request) {

        String meetingId = request.getMeetingId();
        String userId = request.getUserId();
        String whiteBoardRecordId = request.getWhiteBoardRecordId();

        LambdaQueryWrapperX<WhiteboardRecord> lambdaQueryWrapperX = new LambdaQueryWrapperX<>();

        if (BaseEntity.validPrimaryKey(meetingId)) {
            lambdaQueryWrapperX.eq(WhiteboardRecord::getMeetingId, meetingId);
        }
        if (BaseEntity.validPrimaryKey(userId)) {
            lambdaQueryWrapperX.eq(WhiteboardRecord::getUserId, userId);
        }
        if (BaseEntity.validPrimaryKey(whiteBoardRecordId)) {
            lambdaQueryWrapperX.eq(BaseEntity::getPkid, whiteBoardRecordId);
        }


        List<WhiteboardRecord> whiteboardRecordList = whiteboardRecordService.list(lambdaQueryWrapperX);
        List<WhiteBoardCommentListResponse> responses = whiteboardRecordList.stream().map(WhiteBoardCommentListResponse::entityTo).collect(Collectors.toList());
        return new ResultBean(responses);

    }


}
