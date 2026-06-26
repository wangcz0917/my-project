package com.deskmedia.api.response;

import com.deskmedia.base.BaseResponse;

/**
 * 版本信息
 * @Author chenjiacheng
 * @Date 2019/7/24 15:15
 */
public class SystemVersionResponse extends BaseResponse {

    /***
     * 版本号
     */
    private String version;

    /***
     * 访问/下载路径
     */
    private String url;

    public SystemVersionResponse() {
    }

    public SystemVersionResponse(String version, String url) {
        this.version = version;
        this.url = url;
    }

    public String getVersion() {
        return version;
    }

    public SystemVersionResponse setVersion(String version) {
        this.version = version;
        return this;
    }

    public String getUrl() {
        return url;
    }

    public SystemVersionResponse setUrl(String url) {
        this.url = url;
        return this;
    }
}
