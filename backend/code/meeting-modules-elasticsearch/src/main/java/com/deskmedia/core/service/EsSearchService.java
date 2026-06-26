package com.deskmedia.core.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import co.elastic.clients.elasticsearch._types.FieldSort;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch._types.SortOptions;
import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.Query;
import co.elastic.clients.elasticsearch._types.query_dsl.TermQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.TermsQueryField;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.FieldCollapse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.core.search.SourceConfig;
import co.elastic.clients.elasticsearch.core.search.SourceFilter;
import com.deskmedia.annotation.*;
import com.deskmedia.core.EsClient;
import com.deskmedia.dto.EsSearchCondition;
import com.deskmedia.exception.EsSearchException;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.dto.EsPageIndex;
import com.deskmedia.pojo.EsMeetingDatumPojo;
import com.deskmedia.vo.EsSearchResultVo;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsSearchService {



    /**
     * 根据指定的索引类型进行综合查询
     * @param tenantId
     * @param esSearchCondition
     * @param classes
     * @return java.util.List<com.deskmedia.vo.EsSearchResultVo>
     * @author chenjc
     * @date 2024/2/21 17:49
     */
    public List<EsSearchResultVo> search(String tenantId, EsSearchCondition esSearchCondition, int pageSize, EsPageIndex esPageIndex, List<Class<? extends EsBasePojo>> classes){

        List<EsSearchResultVo> esSearchResultVoList = new ArrayList<>();

        ElasticsearchClient client = EsClient.client();

        for (Class<? extends EsBasePojo> esBasePojoClass : classes) {

            String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, esBasePojoClass);
            SearchRequest.Builder searchBuilder = new SearchRequest.Builder();
            searchBuilder.index(tenantIndexName);

            Query.Builder queryBuilder = getBuilder(esSearchCondition, esBasePojoClass);

            SourceFilter.Builder sourceFilter = new SourceFilter.Builder();
            if(esBasePojoClass.isAssignableFrom(EsMeetingDatumPojo.class)){
                sourceFilter.excludes("file_content");
            }

            //设置查询条件
            searchBuilder.query(queryBuilder.build());
            searchBuilder.source(new SourceConfig.Builder().filter(sourceFilter.build()).build());



            Set<Field> sortFieldSet = Arrays.stream(esBasePojoClass.getDeclaredFields()).filter(field -> field.isAnnotationPresent(EsSortField.class)).collect(Collectors.toSet());

            List<SortOptions> sortOptionsList = new LinkedList<>();
            for (Field field : sortFieldSet) {
                JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
                EsSortField sortField = field.getAnnotation(EsSortField.class);
                sortOptionsList.add(new SortOptions.Builder().field(new FieldSort.Builder().field(jsonProperty.value()).order(sortField.order()).build()).build());
            }

            Field distinctField = Arrays.stream(esBasePojoClass.getDeclaredFields()).filter(field -> field.isAnnotationPresent(EsDistinctField.class)).findFirst().orElse(null);
            if(distinctField != null){
                JsonProperty jsonProperty = distinctField.getAnnotation(JsonProperty.class);
                if(jsonProperty != null){
                    searchBuilder.collapse(e -> e.field(jsonProperty.value()));
                }
            }

            searchBuilder.sort(sortOptionsList);
            //查询条数限制
            searchBuilder.size(pageSize);

            //分页
            if(esPageIndex != null && esPageIndex.getCreateTime() != null && StrUtil.isNotBlank(esPageIndex.getId())){
                List<FieldValue> fieldValueList = new ArrayList<>();
                fieldValueList.add(new FieldValue.Builder().longValue(esPageIndex.getCreateTime()).build());
                fieldValueList.add(new FieldValue.Builder().stringValue(esPageIndex.getId()).build());
                searchBuilder.searchAfter(fieldValueList);
            }



            SearchRequest searchRequest = searchBuilder.build();

            try {

                boolean indexExists = client.indices().exists(e -> e.index(tenantIndexName)).value();
                //索引不存在，创建索引
                if(!indexExists){
                    continue;
                }

                log.info("ES搜索：" + searchRequest.toString());

                SearchResponse<? extends Object> search = client.search(searchRequest, esBasePojoClass);
                for (Hit<? extends Object> hit : search.hits().hits()) {
                    EsBasePojo source = (EsBasePojo) hit.source();
                    if(source == null){
                        continue;
                    }
                    EsSearchResultVo esSearchResultVo = source.pojoToSearchResultVo();
                    esSearchResultVoList.add(esSearchResultVo);
                }
            } catch (Exception e) {
                if(e instanceof ElasticsearchException){
                    ElasticsearchException elasticsearchException = (ElasticsearchException)e;
                    log.error("ES搜索失败，响应={}", elasticsearchException.response());
                }
                throw new EsSearchException("ES搜索失败");
            }
        }

        return esSearchResultVoList;
    }

    private static Query.Builder getBuilder(EsSearchCondition esSearchCondition, Class<? extends EsBasePojo> esBasePojoClass) {
        Query.Builder queryBuilder = new Query.Builder();

        BoolQuery.Builder boolQueryBuilder = new BoolQuery.Builder();
        List<Query> shouldQueryList = new ArrayList<>();
        List<Field> fieldList = Arrays.stream(esBasePojoClass.getDeclaredFields()).collect(Collectors.toList());

        for (Field field : fieldList) {

            JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
            EsSearchMatchField esSearchMatchField = field.getAnnotation(EsSearchMatchField.class);
            EsFilterMeeting esFilterMeeting = field.getAnnotation(EsFilterMeeting.class);
            EsFilterUser esFilterUser = field.getAnnotation(EsFilterUser.class);
            EsFilterTopicUser esFilterTopicUser = field.getAnnotation(EsFilterTopicUser.class);

            //搜索内容为空表示不进行关键字匹配
            if(esSearchMatchField != null && esSearchCondition.getSearchContent() != null){
                shouldQueryList.add(new Query.Builder().matchPhrase(m -> m.field(jsonProperty.value()).query(esSearchCondition.getSearchContent())).build());
            }

            if(esFilterMeeting != null && StrUtil.isNotBlank(esSearchCondition.getFilerMeetingId())){
                boolQueryBuilder.filter(new Query.Builder().match(m -> m.field(jsonProperty.value()).query(esSearchCondition.getFilerMeetingId())).build());
            }

            if(esFilterTopicUser != null && CollUtil.isNotEmpty(esSearchCondition.getFilerTopicUserIds())){
                TermsQueryField.Builder tsqf = new TermsQueryField.Builder();
                tsqf.value(esSearchCondition.getFilerTopicUserIds().stream().map(e -> new FieldValue.Builder().stringValue(e).build()).collect(Collectors.toList()));
                boolQueryBuilder.filter(new Query.Builder().terms(ts -> ts.field(jsonProperty.value()).terms(tsqf.build())).build());
            }

            if(esFilterUser != null && CollUtil.isNotEmpty(esSearchCondition.getFilerUserIds())){
                TermsQueryField.Builder tsqf = new TermsQueryField.Builder();
                tsqf.value(esSearchCondition.getFilerUserIds().stream().map(e -> new FieldValue.Builder().stringValue(e).build()).collect(Collectors.toList()));
                boolQueryBuilder.filter(new Query.Builder().terms(ts -> ts.field(jsonProperty.value()).terms(tsqf.build())).build());
            }

        }

        if(CollUtil.isNotEmpty(shouldQueryList)){
            //关键字条件必须要有一个满足
            boolQueryBuilder.minimumShouldMatch("1");
            //关键字条件
            boolQueryBuilder.should(shouldQueryList);
        }



        queryBuilder.bool(boolQueryBuilder.build());
        return queryBuilder;
    }

}
