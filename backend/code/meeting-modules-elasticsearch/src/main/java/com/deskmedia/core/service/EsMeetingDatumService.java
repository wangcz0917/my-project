package com.deskmedia.core.service;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.InlineGet;
import co.elastic.clients.elasticsearch._types.Result;
import co.elastic.clients.elasticsearch.core.*;
import co.elastic.clients.elasticsearch.core.bulk.BulkOperation;
import com.deskmedia.core.EsClient;
import com.deskmedia.enumer.config.MeetingParamConfig;
import com.deskmedia.exception.EsOperateException;
import com.deskmedia.exception.EsParamValidateException;
import com.deskmedia.helper.EsIndexHelper;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.pojo.EsMeetingDatumPojo;
import com.deskmedia.thread.FileExtractThread;
import com.deskmedia.thread.EsThreadPoolConfig;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Slf4j
@Component
public class EsMeetingDatumService extends EsBaseService{


    public void saveDatum(String tenantId, EsMeetingDatumPojo esMeetingDatumPojo, File file, String uploadRoot){


        try {

            if(StrUtil.isBlank(tenantId)){
                throw new EsParamValidateException("保存会议资料失败，参数`tenantId`不存在");
            }

            if(StrUtil.isBlank(esMeetingDatumPojo.getMeetingId())){
                throw new EsParamValidateException("保存会议资料失败，参数`meetingId`不存在");
            }

            if(StrUtil.isBlank(esMeetingDatumPojo.getMeetingDatumId())){
                throw new EsParamValidateException("保存会议资料失败，参数`meetingDatumId`不存在");
            }

            if(StrUtil.isBlank(esMeetingDatumPojo.getFileName())){
                throw new EsParamValidateException("保存会议资料失败，参数`fileName`不存在");
            }

            if(StrUtil.isBlank(esMeetingDatumPojo.getFileSuffix())){
                throw new EsParamValidateException("保存会议资料失败，参数`fileSuffix`不存在");
            }


            if(!file.exists()){
                throw new EsParamValidateException(MessageFormat.format("保存会议资料失败，文件不存在。文件路径={0}", file.getAbsolutePath()));
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingDatumPojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();

            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.MEETING_DATUM_INDEX_JSON);
            }


            //先将基础信息存放之es
            UpdateRequest.Builder<EsMeetingDatumPojo, EsMeetingDatumPojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esMeetingDatumPojo.getMeetingDatumId());
            builder.doc(esMeetingDatumPojo);
            builder.upsert(esMeetingDatumPojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsMeetingDatumPojo> response = client.update(builder.build(), EsMeetingDatumPojo.class);




            log.info("保存会议资料到ES成功，response={}", response);
        } catch (Exception e) {
            throw new EsOperateException("保存会议资料到ES失败", e);
        }

    }

    public void deleteDatum(String tenantId, Collection<String> meetingDatumIds){

        if(CollUtil.isEmpty(meetingDatumIds)){
            throw new NullPointerException("会议资料id不能为空");
        }

        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingDatumPojo.class);
        List<BulkOperation> bulkOperationList = meetingDatumIds.stream().map(id -> new BulkOperation.Builder().delete(d -> d.index(indexName).id(id)).build()).collect(Collectors.toList());
        ElasticsearchClient client = EsClient.client();
        try {
            BulkResponse bulkResponse = client.bulk(e -> e.index(indexName).operations(bulkOperationList));
            System.out.println();
        } catch (IOException e) {
            throw new EsOperateException("删除会议资料失败", e);
        }
    }

    public void deleteDatumByMeetingId(String meetingId){

        if(StrUtil.isBlank(meetingId)){
            throw new NullPointerException("会议id不能为空");
        }

        DeleteByQueryRequest.Builder builder = new DeleteByQueryRequest.Builder();
        builder.query(query -> {
            query.multiMatch(m -> {
                m.query(meetingId);
                m.fields("meeting_id");
                return m;
            });
            return query;
        });

        DeleteByQueryRequest deleteByQueryRequest = builder.build();
        try {
            ElasticsearchClient client = EsClient.client();
            DeleteByQueryResponse delete = client.deleteByQuery(deleteByQueryRequest);
        } catch (IOException e) {
            throw new EsOperateException("删除会议资料失败", e);
        }
    }

    public void deleteByTenantId(String tenantId){
        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingDatumPojo.class);

        DeleteRequest.Builder builder = new DeleteRequest.Builder();
        builder.index(tenantIndexName);
        DeleteRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            client.delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定的会议资料index失败，id={0}", tenantId), e);
        }
    }

    public void updateAllowTopicUserId(String tenantId, String meetingDatumId, String topicUserId, boolean deleteFlag){

        super.updateForSeqNoPrimaryTerm(() -> {
            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingDatumPojo.class);

            try {

                boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
                //索引不存在，创建索引
                if(!indexExists){
                    return;
                }

                GetRequest.Builder builder1 = new GetRequest.Builder();
                builder1.index(indexName);
                builder1.id(meetingDatumId);

                GetResponse<EsMeetingDatumPojo> esVotePojoGetResponse = client.get(builder1.build(), EsMeetingDatumPojo.class);
                EsMeetingDatumPojo esMeetingDatumPojo = esVotePojoGetResponse.source();
                if(esMeetingDatumPojo != null){
                    Set<String> allowUserList = esMeetingDatumPojo.getAllowTopicUserIds();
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
                    UpdateRequest.Builder<EsMeetingDatumPojo, EsMeetingDatumPojo> builder = new UpdateRequest.Builder<EsMeetingDatumPojo, EsMeetingDatumPojo>().index(indexName).id(esMeetingDatumPojo.getMeetingDatumId()).doc(esMeetingDatumPojo);
                    builder.ifPrimaryTerm(esVotePojoGetResponse.primaryTerm());
                    builder.ifSeqNo(esVotePojoGetResponse.seqNo());
                    UpdateResponse<EsMeetingDatumPojo> response = client.update(builder.build(), EsMeetingDatumPojo.class);
                }

            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        });
    }

    public void updateDatumContent(String tenantId, EsMeetingDatumPojo esMeetingDatumPojo, File file, String uploadRoot){
        //在处理耗时的文件内容提取
        CompletableFuture.supplyAsync(new FileExtractThread(esMeetingDatumPojo, file, uploadRoot), EsThreadPoolConfig.analysisFileTextThreadPool).whenComplete(new FileExtractThread.CompleteFuture(tenantId));
    }



    public void deleteAll(){

    }

}
