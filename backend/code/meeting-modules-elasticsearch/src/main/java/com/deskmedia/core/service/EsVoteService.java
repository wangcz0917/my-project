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
import com.deskmedia.pojo.EsVotePojo;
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
public class EsVoteService extends EsBaseService{

    public void saveVote(String tenantId, EsVotePojo esVotePojo){


        try {

            if(StrUtil.isBlank(esVotePojo.getVoteId())){
                throw new EsParamValidateException("保存投票信息失败，参数`voteId`不存在");
            }

            if(StrUtil.isBlank(esVotePojo.getVoteName())){
                throw new EsParamValidateException("保存投票信息失败，参数`voteName`为空");
            }

            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsVotePojo.class);

            boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
            //索引不存在，创建索引
            if(!indexExists){
                EsIndexHelper esIndexHelper = new EsIndexHelper();
                EsIndexHelper.createTenantIndex(indexName, ElasticSearchConstKit.VOTE_INDEX_JSON);
            }

            //设置创建时间
            esVotePojo.setCreateTime(System.currentTimeMillis());

            //先将基础信息存放之es
            UpdateRequest.Builder<EsVotePojo, EsVotePojo> builder = new UpdateRequest.Builder<>();
            builder.index(indexName);
            builder.id(esVotePojo.getVoteId());
            builder.doc(esVotePojo);
            builder.upsert(esVotePojo);
            builder.docAsUpsert(true);
            UpdateResponse<EsVotePojo> response = client.update(builder.build(), EsVotePojo.class);
            log.info("保存投票到ES成功，response={}", response);
        } catch (Exception e) {
            throw new EsOperateException("保存投票到ES失败", e);
        }


    }

    public void deleteVote(String tenantId, Collection<String> voteIds){

        if(CollUtil.isEmpty(voteIds)){
            throw new NullPointerException("投票id不能为空");
        }

        String indexName = EsBasePojo.getTenantIndexName(tenantId, EsVotePojo.class);
        List<BulkOperation> bulkOperationList = voteIds.stream().map(id -> new BulkOperation.Builder().delete(d -> d.index(indexName).id(id)).build()).collect(Collectors.toList());
        ElasticsearchClient client = EsClient.client();
        try {
            BulkResponse bulkResponse = client.bulk(e -> e.index(indexName).operations(bulkOperationList));
            System.out.println();
        } catch (IOException e) {
            throw new EsOperateException("删除投票资料失败", e);
        }
    }

    public void updateAllowTopicUserId(String tenantId, String voteId, String topicUserId, boolean deleteFlag){

        super.updateForSeqNoPrimaryTerm(() -> {
            ElasticsearchClient client = EsClient.client();
            String indexName = EsBasePojo.getTenantIndexName(tenantId, EsVotePojo.class);

            try {

                boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
                //索引不存在，创建索引
                if(!indexExists){
                    return;
                }

                GetRequest.Builder builder1 = new GetRequest.Builder();
                builder1.index(indexName);
                builder1.id(voteId);

                GetResponse<EsVotePojo> esVotePojoGetResponse = client.get(builder1.build(), EsVotePojo.class);
                EsVotePojo esVotePojo = esVotePojoGetResponse.source();
                if(esVotePojo != null){
                    Set<String> allowUserList = esVotePojo.getAllowTopicUserIds();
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
                    UpdateRequest.Builder<EsVotePojo, EsVotePojo> build = new UpdateRequest.Builder<EsVotePojo, EsVotePojo>().index(indexName).id(esVotePojo.getVoteId()).doc(esVotePojo);
                    build.ifSeqNo(esVotePojoGetResponse.seqNo());
                    build.ifPrimaryTerm(esVotePojoGetResponse.primaryTerm());
                    client.update(build.build(), EsVotePojo.class);
                }


            } catch (IOException exception) {
                throw new RuntimeException(exception);
            }
        });
    }

    public void deleteByTenantId(String tenantId){

        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsVotePojo.class);

        DeleteRequest.Builder builder = new DeleteRequest.Builder();
        builder.index(tenantIndexName);
        DeleteRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            client.delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定租户的投票index失败，id={0}", tenantId), e);
        }

    }

    public void deleteAll(){

    }
}
