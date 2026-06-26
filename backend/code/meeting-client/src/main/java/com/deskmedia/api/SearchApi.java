package com.deskmedia.api;

import com.deskmedia.api.request.SearchClassPageRequest;
import com.deskmedia.api.request.SearchComprehensiveRequest;
import com.deskmedia.base.*;
import com.deskmedia.business.meeting.entity.MeetingTopic;
import com.deskmedia.business.meeting.entity.TopicUser;
import com.deskmedia.business.meeting.service.MeetingTopicService;
import com.deskmedia.business.meeting.service.TopicUserService;
import com.deskmedia.business.param.entity.ParamConfigBusiness;
import com.deskmedia.business.param.service.ParamConfigBusinessService;
import com.deskmedia.business.tenant.entity.Tenant;
import com.deskmedia.business.user.entity.User;
import com.deskmedia.core.service.EsSearchService;
import com.deskmedia.dto.EsPageIndex;
import com.deskmedia.dto.EsSearchCondition;
import com.deskmedia.enumer.MeetingUnitEnum;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.enums.EsDataTypeEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import com.deskmedia.pojo.*;
import com.deskmedia.vo.EsSearchResultVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("search")
public class SearchApi extends BaseApi{

    private static final int SEARCH_COMPREHENSIVE_DATA_SIZE = 5;

    @Autowired
    private EsSearchService esSearchService;
    @Autowired
    private TopicUserService topicUserService;
    @Autowired
    private ParamConfigBusinessService paramConfigBusinessService;
    @Autowired
    private MeetingTopicService meetingTopicService;



    @Log(title = "综合搜索", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("comprehensive")
    public ResultBean comprehensive(@RequestBody SearchComprehensiveRequest request){

        String search = request.getSearch();
        String meetingId = request.getMeetingId();

        List<EsSearchResultVo> esSearchResultVoList = new ArrayList<>();

        Tenant tenant = SystemContextHelper.getContextTenant();
        User user = SystemContextHelper.getContextUser();

        List<Class<? extends EsBasePojo>> searchClasses = new ArrayList<>();
        searchClasses.add(EsMeetingPojo.class);
        searchClasses.add(EsMeetingDatumPojo.class);
        searchClasses.add(EsVotePojo.class);
        searchClasses.add(EsTopicUserPojo.class);
        searchClasses.add(EsAssignmentPojo.class);
        searchClasses.add(EsCommentHistoryPojo.class);

        EsSearchCondition esSearchCondition = this.buildEsSearchCondition(search, meetingId);


        esSearchResultVoList.addAll(esSearchService.search(tenant.getPkid(), esSearchCondition, 5, null, searchClasses));
        return ok(esSearchResultVoList);
    }

    /**
     * 指定类型搜索
     * @param request
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/2/27 10:23
     */
    @Log(title = "指定类型搜索", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("type/page")
    public ResultBean typePage(@RequestBody SearchClassPageRequest request){

        Integer type = request.getType();
        String search = request.getSearch();
        Integer pageSize = request.getPageSize();
        EsPageIndex pageIndex = request.getPageIndex();
        String meetingId = request.getMeetingId();

        EsDataTypeEnum esDataTypeEnum = EsDataTypeEnum.getByValue(type);
        if(esDataTypeEnum == null){
            return fail("请输入正确的数据类型");
        }
        Tenant tenant = SystemContextHelper.getContextTenant();

        List<EsSearchResultVo> esSearchResultVoList = new ArrayList<>();
        EsSearchCondition esSearchCondition = this.buildEsSearchCondition(search, meetingId);

        esSearchResultVoList.addAll(esSearchService.search(tenant.getPkid(), esSearchCondition, pageSize, pageIndex, Collections.singletonList(esDataTypeEnum.getPojoClasses())));
        return ok(esSearchResultVoList);
    }

    /**
     * 综合搜索和指定类型搜索查询参数一致，提取公用
     * @param search
     * @param meetingId
     * @return com.deskmedia.dto.EsSearchCondition
     * @author chenjc
     * @date 24/7/2024 16:40
     */
    private EsSearchCondition buildEsSearchCondition(String search, String meetingId){


        User user = SystemContextHelper.getContextUser();


        //获取会议单位
        String meetingUnit = Optional.ofNullable(paramConfigBusinessService.findOne(meetingId, MeetingParamConfig.MEETING_UNIT.name())).map(ParamConfigBusiness::getConfigValue).orElse(MeetingUnitEnum.meeting.getValue());
//        Weekend<TopicUser> topicUserWeekend = Weekend.of(TopicUser.class);
//        WeekendCriteria<TopicUser, Object> weekendCriteria = topicUserWeekend.weekendCriteria();
//        weekendCriteria.andEqualTo(TopicUser::getMeetingId, meetingId);
//        weekendCriteria.andEqualTo(TopicUser::getUserId, user.getPkid());
        //只有议题下的参会人员能够访问
//        if(MeetingUnitEnum.topic.getValue().equals(meetingUnit)){
//            //获取当前进行的议题
//            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
//            weekendCriteria.andEqualTo(TopicUser::getTopicId, meetingTopic.getPkid());
//        }
        LambdaQueryWrapperX<TopicUser> topicUserWrapperX = new LambdaQueryWrapperX<>();
        topicUserWrapperX.eq(TopicUser::getMeetingId, meetingId).eq(TopicUser::getUserId, user.getPkid());
        //只有议题下的参会人员能够访问
        if(MeetingUnitEnum.topic.getValue().equals(meetingUnit)){
            //获取当前进行的议题
            MeetingTopic meetingTopic = meetingTopicService.findProceedTmeetingtopic(meetingId);
            topicUserWrapperX.eq(TopicUser::getTopicId, meetingTopic.getPkid());
        }

        List<TopicUser> topicUserList = topicUserService.list(topicUserWrapperX);
        EsSearchCondition esSearchCondition = new EsSearchCondition();
        esSearchCondition.setSearchContent(search);
        esSearchCondition.setFilerUserIds(Collections.singleton(user.getPkid()));
        esSearchCondition.setFilerMeetingId(meetingId);
        esSearchCondition.setFilerTopicUserIds(topicUserList.stream().map(BaseEntity::getPkid).collect(Collectors.toSet()));

        return esSearchCondition;
    }
}
