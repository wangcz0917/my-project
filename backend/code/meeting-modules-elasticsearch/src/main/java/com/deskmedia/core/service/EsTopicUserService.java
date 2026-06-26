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
import com.deskmedia.pojo.EsTopicUserPojo;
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
public class EsTopicUserService {

    public  void  saveTopicUser(String tenantId, EsTopicUserPojo esTopicUserPojo){


        try {

            if(StrUtil.isBlank(esTopicUserPojo.getUserId())){
                throw new EsParamValidateException("保存用户信息失败，参数`userId`不存在");
            }

            if(StrUtil.isBlank(esTopicUserPojo.getUserName())){
                throw new EsParamValidateException("保存用户信息失败，参数`userName`为空");
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsTopicUserPojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.TOPIC_TOPIC_USER_INDEX_JSON);
            }

            //设置创建时间
            esTopicUserPojo.setCreateTime(System.currentTimeMillis());

            UpdateRequest.Builder<EsTopicUserPojo, EsTopicUserPojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esTopicUserPojo.getTopicUserId());
            builder.doc(esTopicUserPojo);
            builder.upsert(esTopicUserPojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsTopicUserPojo> response = client.update(builder.build(), EsTopicUserPojo.class);
            log.info("保存参会用户到ES成功，response={}", response);
        } catch (Exception e) {
            throw new EsOperateException("保存参会用户到ES失败", e);
        }


    }


    public void deleteTopicUser(String tenantId, Collection<String> topicUserIds){

        if(CollUtil.isEmpty(topicUserIds)){
            throw new NullPointerException("用户id不能为空");
        }

        //删除参会人员，需要删除会议索引、文件索引、投票索引中的人员访问权限字段


        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsTopicUserPojo.class);
        List<BulkOperation> bulkOperationList = topicUserIds.stream().map(id -> new BulkOperation.Builder().delete(d -> d.index(indexName).id(id)).build()).collect(Collectors.toList());
        ElasticsearchClient client = EsClient.client();
        try {
            BulkResponse bulkResponse = client.bulk(e -> e.index(indexName).operations(bulkOperationList));
            System.out.println();
        } catch (IOException e) {
            throw new EsOperateException("删除用户失败", e);
        }
    }

    public void deleteByTenantId(String tenantId){

        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsTopicUserPojo.class);

        DeleteRequest.Builder builder = new DeleteRequest.Builder();
        builder.index(tenantIndexName);
        DeleteRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            client.delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定租户的用户index失败，id={0}", tenantId), e);
        }

    }




    public void deleteAll(){

    }
}
