package com.deskmedia.core.service;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.indices.DeleteIndexRequest;
import co.elastic.clients.elasticsearch.indices.DeleteIndexResponse;
import com.deskmedia.core.EsClient;
import com.deskmedia.exception.EsOperateException;
import com.deskmedia.pojo.EsBasePojo;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EsTenantService {

    public void deleteAllIndexByTenantId(String tenantId){

        Set<String> esAllIndexNames = EsBasePojo.getEsAllIndexNames();
        List<String> tenantIndexNameList = esAllIndexNames.stream().map(indexName -> indexName.concat("_").concat(tenantId)).collect(Collectors.toList());
        DeleteIndexRequest.Builder builder = new DeleteIndexRequest.Builder();
        builder.index(tenantIndexNameList);
        DeleteIndexRequest deleteRequest = builder.build();
        ElasticsearchClient client = EsClient.client();

        try {
            DeleteIndexResponse delete = client.indices().delete(deleteRequest);
        } catch (IOException e) {
            throw new EsOperateException(MessageFormat.format("删除指定租户的所有index失败，租户id={0}", tenantId), e);
        }
    }

}
