package com.deskmedia.config;

import com.deskmedia.core.EsClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;


/**
 *
 * 初始化配置
 * 备注：可以在这里做一些初始化配置
 * @author chenjiacheng
 * @since 2020/6/12 14:38
 */
@Component
public class InitializeConfig implements ApplicationRunner {

	@Value("${elasticsearch.uris}")
	private String elasticsearchUris;


	@Override
	public void run(ApplicationArguments args) throws Exception {

		//初始化ES客户端连接
		EsClient.initClient(elasticsearchUris);

	}
}
