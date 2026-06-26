package com.deskmedia.business.meeting.service;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.meeting.entity.*;
import com.deskmedia.dto.*;
import com.deskmedia.dto.http.request.SlicingRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface MeetingDatumService extends BaseService<MeetingDatum> {

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据参数获取下议题全部资料
     *
     * @return com.deskmedia.core.meeting.entity.MeetingDatum
     * @Author:guoxiognxiong
     * @Date:2018/7/17 16:04
     */
    IPage<MeetingDatum> findMeetingDatumPage(JSONObject params, int pageNo, Integer pageSize);

    /**
     * Created with IntelliJ IDEA.
     * Description: 删除资料
     *
     * @param meetingDatumIds
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/8/28 18:51
     */
    void deleteByIds(Set<String> meetingDatumIds);

    List<MeetingDatum> findMeetingDatumListByParams(Map<String, Object> params);

    /**
     * 获取会议资料信息
     *
     * @param meetingDatumDTO
     * @return
     */
    List<MeetingDatum> findMeetingDatumListByMeetingDatumDTO(MeetingDatumDTO meetingDatumDTO);

    /**
     * Created with IntelliJ IDEA.
     * Description: 将议题下的资料复制到新议题下
     *
     * @param newMeetingId
     * @return void
     * @Author:chenjiacheng
     * @Date:2018/9/5 10:54
     */
    void copyMeetingDatumInfo(String tempMeetingId, String newMeetingId, String tempMeetingTopicId, String newMeetingTopicId);


    Integer findMeetingDatumMaxSort(String topicId);

    /**
     * 查询一个原始文件一个人创建几个自己创建的文件
     *
     * @param updateSource
     * @param userID
     * @return
     */
    Integer findUserMeetingDatumCount(String updateSource, String userID);

    /**
     * Description: 拖动后修改sort
     *
     * @param params
     * @Author Lidx -> 2018/12/5 11:38
     */
    void updateSortList(JSONObject params);


    /**
     * Created with IntelliJ IDEA.
     * Description: 更新切图信息
     *
     * @Author:chenjiacheng
     * @Date:2019/3/11 15:49
     */
    void updateSlicingCallback(Boolean isSuccessCompression, MeetingDatum meetingDatum, Integer code, String msg, List<MeetingDatumPage> meetingDatumPages);





    /**
     * Created with IntelliJ IDEA.
     * Description: 根据资料ID更新资料切图状态
     *
     * @Author:chenjiacheng
     * @Date:2019/4/9 17:50
     */
    void updateMeetingDatum(Integer cropStatus, String meetingDatumIds);


    /**
     * 根据文件上传信息，生成并保存会议资料
     *
     * @param datumSaveControlInfo
     * @param uploadFileInfoList
     * @param currUserId
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatum>
     * @author chenjc
     * @date 2024/4/19 16:26
     */
    List<MeetingDatum> saveMeetingDatumList(DatumSaveControlInfoDTO datumSaveControlInfo, List<DatumUploadFileDTO> uploadFileInfoList, String currUserId);

    /**
     * 修改源文件
     *
     * @param sourceMeetingDatum
     * @param userId
     * @param file
     * @return com.deskmedia.business.meeting.entity.MeetingDatum
     * @author chenjc
     * @date 2024/4/19 17:43
     */
    MeetingDatum updateSourceFile(MeetingDatum sourceMeetingDatum, String userId, MultipartFile file);

    /**
     * 保存会议资料
     *
     * @param datumSaveControlInfo 资料控制信息
     * @param nowUserId            当前用户id
     * @param files
     * @return java.util.List<com.deskmedia.business.meeting.entity.MeetingDatum>
     * @author chenjc
     * @date 2024/4/19 17:44
     */
    List<MeetingDatum> saveMeetingDatumFiles(DatumSaveControlInfoDTO datumSaveControlInfo, String nowUserId, MultipartFile[] files);

    /**
     * 根据会议资料构造切图所需信息
     *
     * @param meetingDatumList
     * @return java.util.List<com.deskmedia.dto.SlicingFileInfoDTO>
     * @author chenjc
     * @date 2024/4/19 14:01
     */
    List<SlicingRequest.SlicingFile> getToSlicingFileInfo(List<MeetingDatum> meetingDatumList);

    /**
     * 保存大图批注图片
     *
     * @param meetingId
     * @param topicId
     * @param userId
     * @param meetingDatumId
     * @param uploadRoot
     * @param base64
     * @return
     * @author yezhendong
     * @date 2020/7/6
     */
    CommentImage saveImage(String meetingId, String topicId, String userId, String meetingDatumId, String uploadRoot, String base64);


    /**
     * Created with IntelliJ IDEA.
     * Description: 获取个人新文件
     *
     * @Author:zhouxiong
     * @Date:2022年3月2日09:36:27
     */
    List<MeetingDatum> findMeetingNewDatumListByDatumId(List<String> datumIds);

    /**
     * Created with IntelliJ IDEA.
     * Description: 根据任务议题文件id获取关联的文件
     *
     * @Author:zhouxiong
     * @Date:2022年3月2日09:36:27
     */
    List<MeetingDatum> findMeetingDatumListByTaskTopicDatumId(String meetingId, List<String> taskTopicDatumIds);


    /**
     * 保存资料并返回所有数据，用于获取所有新增文件id
     * 对接接口
     *
     * @param params
     * @param uploadFileInfoList
     * @param currUserId
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @author yezhendong
     * @date 2020/6/2
     */
    List<Map<String, Object>> saveExternalMeetingDatumAll(JSONObject params, List<Map<String, Object>> uploadFileInfoList, String currUserId);

    /**
     * 根据条件获取文件信息
     *
     * @return
     * @author zhouxiong
     * @date 2022/6/20
     */
    List<MeetingDatum> findExternalMeetingDatum(String meetingId, String topicId, String fileGuid, String fileName);

    List<MeetingDatum> findByTopicIds(List<String> topicIds);


    /**
     * 发送文件修改websocket
     * 当会议资料id不变，但文件本身发生变化，发送该消息
     *
     * @param meetingDatum 修改后的文件信息
     * @author chenjc
     * @date 2024-10-21 16:06
     */
    void sendDatumModifyWebSocket(MeetingDatum meetingDatum);


    /**
     * 发送文件修改websocket
     * 当会议资料id不变，但文件本身发生变化，发送该消息
     *
     * @param meetingDatum 修改后的文件信息
     * @author chenjc
     * @date 2024-10-21 16:06
     */
    void sendDatumAddWebSocket(MeetingDatum meetingDatum);

    /**
     * 查询议题下的的资料信息
     *
     * @param queryParam
     * @return java.util.List<com.alibaba.fastjson.JSONObject>
     * @author zhuzhengshuai
     * @date 2024/11/20
     */
    List<JSONObject> findDatumJsonListByByParams(Map<String, Object> queryParam);


    /**
     * 校验用户是否有权限操作资料
     *
     * @param meetingDatumIds
     * @return
     */
    Boolean validateUserMeetingDatumPermission(Set<String> meetingDatumIds);

    /**
     * 获取每个议题下的资料数量
     * @param topicIds
     * @return java.util.Map<java.lang.String, java.lang.Integer>
     * @author chenjc
     * @date 2025-01-09 16:38
     */
    Map<String, Integer> findDatumCountInTopic(List<String> topicIds);

    /**
     * 会议资料处理
     * @param meetingDatumList
     * @return void
     * @author chenjc
     * @date 2025-03-24 10:35
     */
    void meetingDatumSlicing(List<MeetingDatum> meetingDatumList);

    public List<String> delDatumLog(JSONObject params);
}
