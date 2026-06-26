package com.deskmedia.api;

import com.alibaba.fastjson.JSONObject;
import com.deskmedia.auth.AuthInfo;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.enumer.FilePathEnum;
import com.deskmedia.enumer.UserSignTypeEnum;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.other.service.impl.AttachmentService;
import com.deskmedia.exception.OtherException;
import com.deskmedia.utils.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.util.Date;

@RestController
@RequestMapping("/signserver")
public class SignServerApi extends BaseApi {

    @Autowired
    private AttachmentService attachmentService;
    @Autowired
    private TopicUserService topicUserService;

    @Value("${upload.root}")
    private String uploadRoot;

    @Value("${upload.url}")
    private String uploadUrl;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;

    /**
     * Created with IntelliJ IDEA.
     * Description: 人员签到手写类型提交
     *
     * @Author:yangaodi
     * @Date:2019/2/15 16:50
     */
    @PostMapping("/HandwritingSignSever")
    public ResultBean HandwritingSignSever(String canvasData) {
        AuthInfo authInfo = getAuthInfo();
        //签到定义ID不能为空
        if (StringUtils.isEmpty(canvasData)) {
            throw new OtherException("签到内容不能为空");
        }
        //人员id转换成字符串，用于作为图片名称
        String UserIdPicName = authInfo.getUserId() != null ? authInfo.getUserId() : "";
        try {
            //保存图片
            attachmentService.uploadBase64(canvasData, "png", uploadRoot + FilePathEnum.user_sign_path.getValue() + authInfo.getMeetingId() + "/",UserIdPicName);
            //更新签到数据
            Date nowDate = new Date();
            //获取入坐的人员
            TopicUser topicUser = topicUserService.findApiNodeJoinUserInfo(authInfo.getMeetingId(), authInfo.getTopicId(), authInfo.getNodeId());
            if (topicUser == null) {
                throw new OtherException("未获取到参会人员信息");
            }
            topicUser.setUserSignStatus(UserSignTypeEnum.SignIn.getValue());
            topicUser.setUserSignTime(nowDate);
            topicUserService.updateById(topicUser);
        } catch (Exception e) {
            throw new OtherException("签到失败", e);
        }
        ResultBean resultBean = new ResultBean();
        resultBean.setMsg("签到成功");
        //封装为JSON数据
        JSONObject topicUserJson = new JSONObject();
        topicUserJson.put("path",uploadUrl + FilePathEnum.user_sign_path.getValue() + authInfo.getMeetingId() + "/"+UserIdPicName+".png");
        resultBean.setData(topicUserJson);
        return resultBean;
    }
    /**
     * Created with IntelliJ IDEA.
     * Description: 得到人员签到图片地址
     *
     * @Author:yangaodi
     * @Date:2019/2/16 15:10
     */
    @PostMapping("/personnelSignSever")
    public ResultBean personnelSignSever() {
        AuthInfo authInfo = getAuthInfo();
        //人员id转换成字符串，用于作为图片名称
        String UserIdPicName = authInfo.getUserId() != null ? authInfo.getUserId() : "";
        //封装为JSON数据
        JSONObject topicUserJson = new JSONObject();
        File file = new File(uploadRoot+ FilePathEnum.user_sign_path.getValue() + authInfo.getMeetingId() + "/"+UserIdPicName+".png");
        if (minioEnabled){
            fileUtils.downMinioFile(uploadRoot+ FilePathEnum.user_sign_path.getValue() + authInfo.getMeetingId() + "/"+UserIdPicName+".png");
        }
        if(file.exists()){
            topicUserJson.put("path",uploadUrl + FilePathEnum.user_sign_path.getValue() + authInfo.getMeetingId() + "/"+UserIdPicName+".png");
        }else{
            topicUserJson.put("path","");
        }
        ResultBean resultBean = new ResultBean();
        resultBean.setData(topicUserJson);
        if (minioEnabled) {
            try {
                if (file.isFile() && file.exists()) {
                    file.delete();
                }
            }catch (Exception e){
                e.printStackTrace();
            }
        }
        return resultBean;
    }
}
