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
import com.deskmedia.pojo.*;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsMeetingService extends EsBaseService{

    public EsMeetingPojo saveMeeting(String tenantId, EsMeetingPojo esMeetingPojo){


        try {

            if(StrUtil.isBlank(esMeetingPojo.getMeetingId())){
                throw new EsParamValidateException("保存会议信息失败，参数`meetingId`不存在");
            }

            if(StrUtil.isBlank(esMeetingPojo.getMeetingName())){
                throw new EsParamValidateException("保存会议信息失败，参数`meetingName`为空");
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper esIndexHelper = new EsIndexHelper();
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.MEETING_INDEX_JSON);
            }

            //设置创建时间
            esMeetingPojo.setCreateTime(System.currentTimeMillis());

            UpdateRequest.Builder<EsMeetingPojo, EsMeetingPojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esMeetingPojo.getMeetingId());
            builder.doc(esMeetingPojo);
            builder.upsert(esMeetingPojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsMeetingPojo> response = client.update(builder.build(), EsMeetingPojo.class);
            log.info("保存会议到ES成功，response={}", response);
            return esMeetingPojo;
        } catch (Exception e) {
            throw new EsOperateException("保存会议到ES失败", e);
        }

    }

    public synchronized EsMeetingPojo getMeeting(String tenantId, String meetingId){

        if(StrUtil.isBlank(meetingId)){
            return null;
        }

        ElasticsearchClient client = EsClient.client();
        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);



        try {
            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在
            if(!indexExists){
                return null;
            }

            GetResponse<EsMeetingPojo> objectGetResponse = client.get(g -> g.index(indexName).id(meetingId), EsMeetingPojo.class);
            return objectGetResponse.source();
        } catch (IOException e) {
            throw new EsOperateException("获取会议失败", e);
        }

    }

    public void deleteMeeting(String tenantId, Collection<String> meetingIds){

        if(CollUtil.isEmpty(meetingIds)){
            throw new NullPointerException("会议id不能为空");
        }

        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);
        List<BulkOperation> bulkOperationList = meetingIds.stream().map(id -> new BulkOperation.Builder().delete(d -> d.index(indexName).id(id)).build()).collect(Collectors.toList());
        ElasticsearchClient client = EsClient.client();
        try {
            BulkResponse bulkResponse = client.bulk(e -> e.index(indexName).operations(bulkOperationList));
            System.out.println();
        } catch (IOException e) {
            throw new EsOperateException("删除会议失败", e);
        }
    }

    public void updateAllowTopicUserId(String tenantId, String meetingId, String topicUserId, boolean deleteFlag){

        super.updateForSeqNoPrimaryTerm(() -> {
            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);

            try {

                boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
                //索引不存在，创建索引
                if(!indexExists){
                    return;
                }

                GetRequest.Builder builder1 = new GetRequest.Builder();
                builder1.index(indexName);
                builder1.id(meetingId);

                GetResponse<EsMeetingPojo> esMeetingPojoGetResponse = client.get(builder1.build(), EsMeetingPojo.class);
                EsMeetingPojo esMeetingPojo = esMeetingPojoGetResponse.source();
                if(esMeetingPojo != null){
                    Set<String> allowUserList = esMeetingPojo.getAllowTopicUserIds();
                    boolean containsTopicUserId = allowUserList.contains(topicUserId);
                    if(deleteFlag){
                        if(!containsTopicUserId){
                            return;
                        }
                        allowUserList.remove(topicUserId);
                    }else{
                        if(containsTopicUserId){
                            return;
                        }
                        allowUserList.add(topicUserId);
                    }

                    UpdateRequest.Builder<EsMeetingPojo, EsMeetingPojo> builder = new UpdateRequest.Builder<EsMeetingPojo, EsMeetingPojo>().index(indexName).id(esMeetingPojo.getMeetingId()).doc(esMeetingPojo);
                    builder.ifSeqNo(esMeetingPojoGetResponse.seqNo());
                    builder.ifPrimaryTerm(esMeetingPojoGetResponse.primaryTerm());
                    client.update(builder.build(), EsMeetingPojo.class);
                }

            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        });
    }

    public void deleteByTenantId(String tenantId){

        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);

        DeleteRequest.Builder builder = new DeleteRequest.Builder();
        builder.index(tenantIndexName);
        DeleteRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            client.delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定的会议index失败，id={0}", tenantId), e);
        }

    }

    public void deleteAll(){

    }
}
