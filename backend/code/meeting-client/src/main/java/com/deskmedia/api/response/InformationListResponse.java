package com.deskmedia.api.response;


import com.deskmedia.business.information.entity.Information;
import com.deskmedia.business.information.entity.InformationDatum;
import com.deskmedia.base.BaseResponse;
import lombok.Data;

import java.util.*;
import java.util.stream.Collectors;

@Data
public class InformationListResponse extends BaseResponse{


    private String id;
    private String title;
    private String content;
    private Long sort;
    private Integer type;
    private Integer state;
    private List<String> datumUrls;


    public static InformationListResponse entityTo(Information information){

        InformationListResponse response = new InformationListResponse();
        response.setId(information.getPkid());
        response.setTitle(information.getTitle());
        response.setContent(information.getContent());
        response.setSort(information.getSort());
        response.setType(information.getType());
        response.setState(information.getState());
        List<InformationDatum> informationDatumList = Optional.ofNullable(information.getInfoDatumList()).orElseGet(ArrayList::new);
        List<String> datumUrls = informationDatumList.stream().filter(Objects::nonNull).map(InformationDatum::getUrl).collect(Collectors.toList());
        response.setDatumUrls(datumUrls);
        return response;
    }

}
