package com.deskmedia.core.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.FieldValue;
import co.elastic.clients.elasticsearch.core.*;
import com.deskmedia.core.EsClient;
import com.deskmedia.exception.EsOperateException;
import com.deskmedia.exception.EsParamValidateException;
import com.deskmedia.helper.EsIndexHelper;
import com.deskmedia.pojo.EsAssignmentPojo;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.pojo.EsCommentHistoryPojo;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsCommentHistoryService {

    public void saveCommentHistory(String tenantId, EsCommentHistoryPojo esCommentHistoryPojo){

        try {

            if(StrUtil.isBlank(esCommentHistoryPojo.getCommentObjectId())){
                throw new EsParamValidateException("保存批注历史信息失败，参数`commentObjectId`不存在");
            }

            if(StrUtil.isBlank(esCommentHistoryPojo.getCommentObjectType())){
                throw new EsParamValidateException("保存批注历史信息失败，参数`commentObjectType`不存在");
            }

            if(StrUtil.isBlank(esCommentHistoryPojo.getMeetingId())){
                throw new EsParamValidateException("保存批注历史失败，参数`meetingId`不存在");
            }

            if(StrUtil.isBlank(esCommentHistoryPojo.getTitle())){
                throw new EsParamValidateException("保存批注历史失败，参数`title`为空");
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsCommentHistoryPojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.COMMENT_HISTORY_INDEX_JSON);
            }


            //设置创建时间
            if(esCommentHistoryPojo.getCreateTime() == null){
                esCommentHistoryPojo.setCreateTime(System.currentTimeMillis());
            }


            UpdateRequest.Builder<EsCommentHistoryPojo, EsCommentHistoryPojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esCommentHistoryPojo.getCommentObjectId());
            builder.doc(esCommentHistoryPojo);
            builder.upsert(esCommentHistoryPojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsCommentHistoryPojo> response = client.update(builder.build(), EsCommentHistoryPojo.class);

            log.info("保存用户批注记录到ES成功，response={}", response);
        } catch (Exception e) {
            throw new EsOperateException("保存用户批注记录到ES失败", e);
        }


    }

    public void deleteCommentHistoryByIds(String tenantId, String fieldName, Collection<String> ids){

        if(CollUtil.isEmpty(ids)){
            throw new NullPointerException("批注id不能为空");
        }


        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsCommentHistoryPojo.class);

        DeleteByQueryRequest.Builder builder = new DeleteByQueryRequest.Builder();
        String fieldColumn = EsBasePojo.getJsonPropertyValue(EsCommentHistoryPojo.class, fieldName);
        builder.index(indexName);
        builder.query(q -> q.terms(t -> t.field(fieldColumn).terms(ts -> ts.value(ids.stream().map(id -> new FieldValue.Builder().stringValue(id).build()).collect(Collectors.toList())))));

        DeleteByQueryRequest deleteByQueryRequest = builder.build();

        ElasticsearchClient client = EsClient.client();
        try {
            DeleteByQueryResponse deleteByQueryResponse = client.deleteByQuery(deleteByQueryRequest);
            log.info("删除用户批注历史成功");
        } catch (IOException e) {
            throw new EsOperateException("删除用户批注历史失败", e);
        }
    }

    public void deleteByTenantId(String tenantId){

        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsAssignmentPojo.class);

        DeleteRequest.Builder builder = new DeleteRequest.Builder();
        builder.index(tenantIndexName);
        DeleteRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            client.delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定租户的任务index失败，id={0}", tenantId), e);
        }

    }

    public void deleteAll(){

    }
}
