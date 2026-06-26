package com.deskmedia.business.meeting.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.deskmedia.base.BaseServiceImpl;
import com.deskmedia.base.LambdaQueryWrapperX;
import com.deskmedia.business.meeting.entity.Datum;
import com.deskmedia.business.meeting.entity.Meeting;
import com.deskmedia.business.meeting.entity.MeetingDatum;
import com.deskmedia.business.meeting.mapper.DatumMapper;
import com.deskmedia.business.meeting.mapper.MeetingDatumMapper;
import com.deskmedia.business.meeting.service.DatumService;
import com.deskmedia.business.meeting.service.MeetingDatumService;
import com.deskmedia.business.meeting.service.MeetingService;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.other.service.impl.EmailService;
import com.deskmedia.business.other.service.impl.WebService;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.business.user.mapper.UserMapper;
import com.deskmedia.utils.FileUtils;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
//import tk.mybatis.mapper.entity.Example;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@Service
public class DatumServiceImpl extends BaseServiceImpl<DatumMapper, Datum> implements DatumService {

    /**
     * 日志记录器的工厂
     */
    private final static Logger logger = LoggerFactory.getLogger(DatumServiceImpl.class);

    @Autowired
    private DatumMapper datumMapper;
    @Autowired
    private WebService webService;
    @Autowired
    private MeetingDatumMapper meetingDatumMapper;
    @Autowired
    private EmailService emailService;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FileUtils fileUtils;
    @Value("${server.clustered.minio.enabled}")
    private Boolean minioEnabled;
    @Autowired
    private MeetingService meetingService;
    @Autowired
    private MeetingTopicService meetingTopicService;


    @Override
    public void addMeetingDatum(Meeting meeting, String topicId, List<Datum> datumList) {
        if (CollectionUtils.isNotEmpty(datumList))
        {
            User user = webService.currentAdminUser();

            datumList = datumList.stream().map(item ->
            {
                item.setExternalKey(UUID.randomUUID().toString());
                return item;
            }).collect(Collectors.toList());
            baseMapper.insert(datumList);
            for (Datum datum : datumList)
            {
                MeetingDatum meetingDatum = new MeetingDatum();
                meetingDatum.setTopicId(topicId);
                meetingDatum.setDatumId(datum.getPkid());
                meetingDatum.setMeetingId(meeting.getPkid());
                meetingDatumMapper.insert(meetingDatum);
            }
        }
    }

    @Override
    public boolean fileSendMailGiveUser(String uploadRoot, List<String> datumIdList, List<String> userIdList) {
        // 发送的状态
        boolean isSend = Boolean.FALSE;
        // 发送的邮件信息 Map集合 key:文件的名称 value：文件的File 如：key="四期后台功能说明.docx" value = new File("D:\\+2019年4月13日\\四期后台功能说明.docx");
        HashMap<String, File> stringFileHashMap = new HashMap<>(16);
        // 创建查询条件实例对象
//        Example example = new Example(Datum.class);
        // 条件设置集合id
//        example.and().andIn("pkid", datumIdList);
        // 查询资料集合
//        List<Datum> datumList = datumMapper.selectByExample(example);
        List<Datum> datumList = datumMapper.selectList(new LambdaQueryWrapperX<Datum>()
                .in(Datum::getPkid, datumIdList));
        // 循环把文件的信息放入map集合中
        for (Datum datum : datumList) {
            // 获取文件标题
            String title = datum.getTitle();
            // 获取文件真正的路径
            String realPath = datum.getRealPath();
            // 组装文件绝对路径的地址
            String absolutePath = uploadRoot.concat(realPath);
            // 读取文件
            if (minioEnabled) {
                fileUtils.downMinioFile(absolutePath);
            }
            File file = new File(absolutePath);
            // 判断文件是否存在
            if (file.exists()) {
                // 存在则存放map集合中
                stringFileHashMap.put(title, file);
            } else {
                // 不存在则打印日志
                logger.error("文件：{}，不存在地址中：{}", file, absolutePath);
            }
        }
        // 创建查询条件实例对象
//        Example example1 = new Example(User.class);
//        // 条件设置集合id
//        example1.and().andIn("pkid", userIdList);
        // 查询人员集合
//        List<User> userList = userMapper.selectByExample(example1);
        List<User> userList = userMapper.selectBatchIds(userIdList);

        // 组装人员的邮箱数组
        String[] emailList = userList.stream().filter(item -> StringUtils.isNotEmpty(item.getEmail())).map(User::getEmail).toArray(String[]::new);
        // 邮件标题
        String subject = CollectionUtils.isNotEmpty(datumList) ? datumList.get(0).getTitle() : "邮件标题";
        // 邮件内容
        String contentTestHtml = CollectionUtils.isNotEmpty(datumList) ? datumList.get(0).getTitle() : "邮件内容";
        // 判断发送的文件数据不为空，并且发送人员数组不为空
        if (!stringFileHashMap.isEmpty() && emailList.length > 0) {
            // 发送文件到人员邮箱中
            isSend = emailService.sendFileToUserMail(subject, contentTestHtml, emailList, stringFileHashMap);
        }
        // 返回数据
        return isSend;
    }

    @Override
    public List<Datum> findDatumByIds(List<String> datumIds) {
        if(CollUtil.isEmpty(datumIds)){
            return new ArrayList<>();
        }

        return datumMapper.findDatumByIds(datumIds);
    }
}
