package com.deskmedia.api;

import com.deskmedia.api.response.InformationListResponse;
import com.deskmedia.base.BaseApi;
import com.deskmedia.base.BaseEntity;
import com.deskmedia.base.ResultBean;
import com.deskmedia.business.information.entity.Information;
import com.deskmedia.business.information.entity.InformationDatum;
import com.deskmedia.business.information.service.InformationDatumService;
import com.deskmedia.business.information.service.InformationService;
import com.deskmedia.enumer.information.InformationState;
import com.deskmedia.enumer.module.MenuEnum;
import com.deskmedia.log.Log;
import com.deskmedia.log.LogEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 信息发布相关接口
 * @author chenjc
 * @date 2023/8/18 17:22
 */
@RestController
@RequestMapping("information")
public class InformationApi extends BaseApi {


    @Value("${upload.url}")
    private String uploadUrl;



    @Autowired
    private InformationService informationService;
    @Autowired
    private InformationDatumService informationDatumService;

    /**
     * 信息发布列表
     * @return com.deskmedia.base.ResultBean
     * @author chenjc
     * @date 2024/3/15 17:11
     */
    @Log(title = "信息发布列表", event = LogEvent.search, module = MenuEnum.CLIENT)
    @PostMapping("list")
    public ResultBean list() {

        HashMap<String, Object> condition = new HashMap<>();
        condition.put("inStates", Collections.singletonList(InformationState.publish.getValue()));
        List<Information> informationList = informationService.findInformationList(condition);

        //获取信息发布资料
        List<String> informationIds = informationList.parallelStream().map(BaseEntity::getPkid).collect(Collectors.toList());
        List<InformationDatum> informationDatumList = Optional.ofNullable(informationDatumService.findByInformationIds(informationIds)).orElseGet(ArrayList::new);
        //设置访问路径
        informationDatumList.forEach(datum->datum.setUrl(uploadUrl.concat(datum.getPath())));
        //将列表转为map以获取每个信息发布的资料列表
        Map<String, List<InformationDatum>> datumMap = informationDatumList.parallelStream().collect(Collectors.groupingBy(InformationDatum::getInformationId));
        informationList.forEach(info -> info.setInfoDatumList(datumMap.getOrDefault(info.getPkid(), new ArrayList<>())));
        List<InformationListResponse> responses = informationList.stream().map(InformationListResponse::entityTo).collect(Collectors.toList());
        return ok(responses);
    }

}
