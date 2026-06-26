package com.deskmedia.helper;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.ReindexRequest;
import co.elastic.clients.elasticsearch.core.ReindexResponse;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import co.elastic.clients.elasticsearch.ingest.GetPipelineResponse;
import co.elastic.clients.elasticsearch.ingest.PutPipelineRequest;
import com.deskmedia.core.EsClient;
import com.deskmedia.exception.EsIndexException;
import com.deskmedia.utils.ElasticSearchConstKit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.text.MessageFormat;


@Slf4j
@Component
public class EsIndexHelper {


    public synchronized static void createTenantIndex(String indexName, String indexJson) throws IOException {

        ElasticsearchClient client = EsClient.client();

        boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
        if(indexExists){
            log.warn("索引已存在，不能重新创建");
            return;
        }

        try(ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(indexJson.getBytes())){

            CreateIndexRequest.Builder builder = new CreateIndexRequest.Builder();
            builder.index(indexName);
            builder.withJson(byteArrayInputStream);
            CreateIndexRequest createIndexRequest = builder.build();


            boolean created = client.indices().create(createIndexRequest).acknowledged();

            if(!created){
                throw new RuntimeException(MessageFormat.format("创建索引失败，索引名={0}，索引结构={1}", indexName, indexJson));
            }
        }

    }

    public synchronized static void updateTenantIndex(String indexName, String indexJson) throws IOException {

        ElasticsearchClient client = EsClient.client();

        boolean indexExists = client.indices().exists(e -> e.index(indexName)).value();
        if(!indexExists){
            throw new EsIndexException(MessageFormat.format("更新索引失败，索引不存在。索引名={0}", indexName));
        }

        try(ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(indexJson.getBytes())){

            ReindexRequest.Builder builder = new ReindexRequest.Builder();
            builder.withJson(byteArrayInputStream);
            ReindexRequest reIndexRequest = builder.build();

            ReindexResponse reindex = client.reindex(reIndexRequest);
            if(reindex.updated() == 0){
                throw new RuntimeException(MessageFormat.format("创建索引失败，索引名={0}，索引结构={1}", indexName, indexJson));
            }
        }

    }

    public static void createPipeline(String createPipelineJson) throws IOException {

        try(ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(createPipelineJson.getBytes())){

            PutPipelineRequest.Builder putPipelineRequestBuilder = new PutPipelineRequest.Builder();
            putPipelineRequestBuilder.id(ElasticSearchConstKit.DATUM_ATTACHMENT_PIPELINE_ID);
            putPipelineRequestBuilder.withJson(byteArrayInputStream);
            ElasticsearchClient client = EsClient.client();

            boolean created = client.ingest().putPipeline(putPipelineRequestBuilder.build()).acknowledged();

            if(!created){
                throw new RuntimeException(MessageFormat.format("创建会议资料提取管道失败，索引结构={0}", createPipelineJson));
            }
        }

    }

    public static GetPipelineResponse getPipeline(String pipelineId) throws IOException {
        ElasticsearchClient client = EsClient.client();
        GetPipelineResponse pipeline = client.ingest().getPipeline(p -> p.id(pipelineId));
        return pipeline;
    }


}
