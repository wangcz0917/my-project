package com.deskmedia;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch.core.IndexRequest;
import co.elastic.clients.elasticsearch.core.IndexResponse;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import com.deskmedia.annotation.EsDocument;
import com.deskmedia.core.EsClient;
import com.deskmedia.core.service.EsMeetingService;
import com.deskmedia.pojo.EsBasePojo;
import com.deskmedia.pojo.EsMeetingPojo;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.message.BasicHeader;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;

import java.io.File;
import java.io.IOException;

public class Test {

    static String serverUrl = "127.0.0.1:9200";
    static String apiKey = "";

    public static void main2(String[] args) {


        //初始化ES客户端连接
        EsClient.initClient("http://127.0.0.1:9200");


        EsMeetingPojo esMeetingPojo = new EsMeetingPojo();
        esMeetingPojo.setMeetingId("M101");
        esMeetingPojo.setMeetingName("手动测试es会议1");
        esMeetingPojo.setCreateTime(System.currentTimeMillis());
        EsMeetingService esMeetingService = new EsMeetingService();
        esMeetingService.saveMeeting("2", esMeetingPojo);
        //esMeetingService.deleteMeeting("2", esMeetingPojo);
    }



    public static void main(String[] args) throws IOException {
        // Create the low-level client
        RestClientBuilder restClientBuilder = RestClient.builder(HttpHost.create(serverUrl));
        restClientBuilder.setDefaultHeaders(new Header[]{
                new BasicHeader("Authorization", "ApiKey " + apiKey)
        });

        RestClient restClient = restClientBuilder.build();
        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
        ElasticsearchClient esClient = new ElasticsearchClient(transport);


        /*EsMeetingDatumData esMeetingDatumData = new EsMeetingDatumData();
        esMeetingDatumData.setMeetingDatumId("F1005");
        esMeetingDatumData.setFileName(file.getName());
        esMeetingDatumData.setFileType(FileUtil.getType(file));
        esMeetingDatumData.setCreateTime(System.currentTimeMillis());
        esMeetingDatumData.setFileContentBase64(Base64.getEncoder().encodeToString(FileUtil.readBytes(file)));
        IndexRequest<EsMeetingDatumData> fileDataIndexRequest = new IndexRequest.Builder<EsMeetingDatumData>().index(annotation.indexName()).pipeline("attachment").id(esMeetingDatumData.getMeetingDatumId()).document(esMeetingDatumData).build();
        IndexResponse index = esClient.index(fileDataIndexRequest);
        System.out.println(index);*/


        /*SearchRequest.Builder builder = new SearchRequest.Builder();
        builder.index(annotation.indexName());
        builder.query(query -> {
            query.multiMatch(multiMactch -> {
                multiMactch.analyzer("ik_smart");
                multiMactch.query("杭州");
                multiMactch.fields("attachment.content");
                return multiMactch;
            });
            return query;
        });
        SearchResponse<EsMeetingDatumData> search = esClient.search(builder.build(), EsMeetingDatumData.class);
        System.out.println(JSONObject.toJSONString(search));*/

        /*DeleteIndexRequest.Builder builder = new DeleteIndexRequest.Builder();
        builder.index(Arrays.asList("test_1", "test_2", "test_3"));
        DeleteIndexRequest deleteRequest = builder.build();
        DeleteIndexResponse delete = esClient.indices().delete(deleteRequest);*/


        String tenantId = "2";

        EsMeetingPojo esMeetingPojo = new EsMeetingPojo();
        esMeetingPojo.setMeetingId("M206");
        esMeetingPojo.setMeetingName("手动测试es会议6");
        esMeetingPojo.setCreateTime(System.currentTimeMillis());


        String tenantIndexName = EsBasePojo.getTenantIndexName(tenantId, EsMeetingPojo.class);

        //设置创建时间
        esMeetingPojo.setCreateTime(System.currentTimeMillis());
        IndexRequest<EsMeetingPojo> fileDataIndexRequest = new IndexRequest.Builder<EsMeetingPojo>().index(tenantIndexName).id(esMeetingPojo.getMeetingId()).document(esMeetingPojo).build();
        IndexResponse index = null;
        index = esClient.index(fileDataIndexRequest);

        System.out.println(index);
    }
}
