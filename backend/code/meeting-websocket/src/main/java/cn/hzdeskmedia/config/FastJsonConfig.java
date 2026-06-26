package cn.hzdeskmedia.config;

import com.alibaba.fastjson.serializer.PropertyFilter;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.alibaba.fastjson.support.spring.FastJsonHttpMessageConverter;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * fastJson 配置
 * @author Jun -> 2018/12/19 9:45
 * @since 1.0
 */
@Configuration
public class FastJsonConfig {
    /**
     * fastJson配置, 不会顶掉jackson json，因为swagger-ui需要
     * @return : fastJson
     */
    @Bean
    public HttpMessageConverters fastJsonHttpMessageConverters(){
        //1.需要定义一个convert转换消息的对象;
        FastJsonHttpMessageConverter fastJsonHttpMessageConverter = new FastJsonHttpMessageConverter();
        //2.添加fastJson的配置信息;
        com.alibaba.fastjson.support.config.FastJsonConfig fastJsonConfig = new com.alibaba.fastjson.support.config.FastJsonConfig();

        fastJsonConfig.setSerializerFeatures(
                //SerializerFeature.PrettyFormat,
                SerializerFeature.WriteMapNullValue,
                SerializerFeature.WriteNullNumberAsZero,
                SerializerFeature.WriteNullStringAsEmpty
        );
        //过滤空字段不返回客户端
        fastJsonConfig.setSerializeFilters((PropertyFilter) (object, name, value) -> !StringUtils.isEmpty(value));
        //3.处理中文乱码问题
        List<MediaType> fastMediaTypes = new ArrayList<>();
        fastMediaTypes.add(MediaType.APPLICATION_JSON_UTF8);
        //4.设置日期
        fastJsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss");
        //5.在convert中添加配置信息.
        fastJsonHttpMessageConverter.setSupportedMediaTypes(fastMediaTypes);
        fastJsonHttpMessageConverter.setFastJsonConfig(fastJsonConfig);
        //HttpMessageConverter<?> converter = fastJsonHttpMessageConverter;
        return new HttpMessageConverters(fastJsonHttpMessageConverter);
    }
}
