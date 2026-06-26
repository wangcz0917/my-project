package com.deskmedia.core;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import co.elastic.clients.transport.ElasticsearchTransport;
import co.elastic.clients.transport.rest_client.RestClientTransport;
import org.apache.http.Header;
import org.apache.http.HttpHost;
import org.apache.http.message.BasicHeader;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;

public class EsClient {

    static String apiKey = "";

    private static ElasticsearchClient esClient;


    private EsClient() {
    }

    public static ElasticsearchClient initClient(String serverUrl){

        RestClientBuilder restClientBuilder = RestClient.builder(HttpHost.create(serverUrl));
        restClientBuilder.setDefaultHeaders(new Header[]{
                new BasicHeader("Authorization", "ApiKey " + apiKey)
        });



        RestClient restClient = restClientBuilder.build();
        ElasticsearchTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
        esClient = new ElasticsearchClient(transport);



        return esClient;
    }

    public static ElasticsearchClient client(){
        return esClient;
    }

}
