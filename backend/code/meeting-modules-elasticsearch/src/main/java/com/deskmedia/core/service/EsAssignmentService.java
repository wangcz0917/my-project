package com.deskmedia.core.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import com.deskmedia.core.EsClient;
import com.deskmedia.exception.EsOperateException;
import com.deskmedia.exception.EsParamValidateException;
import com.deskmedia.helper.EsIndexHelper;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.pojo.EsAssignmentPojo;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsAssignmentService {

    public void saveAssignment(String tenantId, EsAssignmentPojo esAssignmentPojo){


        try {

            if(StrUtil.isBlank(esAssignmentPojo.getAssignmentId())){
                throw new EsParamValidateException("保存任务信息失败，参数`assignmentId`不存在");
            }

            if(StrUtil.isBlank(esAssignmentPojo.getAssignmentTitle())){
                throw new EsParamValidateException("保存任务信息失败，参数`assignmentTitle`为空");
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsAssignmentPojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.ASSIGNMENT_INDEX_JSON);
            }

            //设置创建时间
            esAssignmentPojo.setCreateTime(System.currentTimeMillis());

            UpdateRequest.Builder<EsAssignmentPojo, EsAssignmentPojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esAssignmentPojo.getAssignmentId());
            builder.doc(esAssignmentPojo);
            builder.upsert(esAssignmentPojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsAssignmentPojo> response = client.update(builder.build(), EsAssignmentPojo.class);
            log.info("保存任务到ES成功，response={}", response);
        } catch (Exception e) {
            throw new EsOperateException("保存任务到ES失败", e);
        }


    }

    public void deleteAssignment(String tenantId, Collection<String> assignmentIds){

        if(CollUtil.isEmpty(assignmentIds)){
            throw new NullPointerException("任务id不能为空");
        }

        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsAssignmentPojo.class);
        List<BulkOperation> bulkOperationList = assignmentIds.stream().map(id -> new BulkOperation.Builder().delete(d -> d.index(indexName).id(id)).build()).collect(Collectors.toList());
        ElasticsearchClient client = EsClient.client();
        try {
            BulkResponse bulkResponse = client.bulk(e -> e.index(indexName).operations(bulkOperationList));
            log.info("删除任务成功，response={}", bulkResponse);
        } catch (IOException e) {
            throw new EsOperateException("删除任务失败", e);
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
