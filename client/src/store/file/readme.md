### 文件下载

文件客户端下载格式,有zip包，对象下有两个集合，删除传路径saveDir

文件打开方式优先级：切图、pdf、h5、原文件、无

file.js 让客户端下载的文件集合

``` JavaScript

var fileDatas = [
    {
        //文件Id
        "fileId": "id",
        /** 保存的路径 - 可通过路径匹配清除客户端中的文件 */
        "saveDir": "/meetingId/topicId/datumId/",
        //文件是否加过密
        isEncryption: false,
        /** 下载文件信息 */
        "fileAddrs": [
            {
                //下载地址
                "url": ""
                //下载后文件保存名称
                , name: "xxx.pdf"
                //文件时间戳，在本地有该文件存在时来确定是否要重新下载
                , timestamp: ""
                //文件是否需要解压，针对切图文件的ZIP包
                , isDecompression: false
                // 0：未知（无法打开的文件路径格式）
                // 1：源文件
                // 2：转pdf文件
                // 3：切图包
                // 4：html文件包（pptx\xlsx）
                // 5：dzi大图包
                , fileType: 1
            },
            {
                "url": ""
                , name: "xxx.zip"
                , timestamp: ""
                , isDecompression: true
                // 0：未知（无法打开的文件路径格式）
                // 1：源文件
                // 2：转pdf文件
                // 3：切图包
                // 4：html文件包（pptx\xlsx）
                // 5：dzi大图包
                , fileType: 0
            }
        ]
    }];
```