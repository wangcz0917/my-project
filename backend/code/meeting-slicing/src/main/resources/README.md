#文件切图部分


##路径

> http://IP:PORT/slicing

##过程

1. 切图服务在收到请求时，会先检查参数中是否完整<br>
2. 将请求参数封装为`切图信息`并根据文件后缀验证如下信息<br>
	2.1. 文件是否能被切图，不能切图的文件会被过滤掉不参与后续的全部过程<br>
	2.2. 文件是否需要转为PDF再切图<br>
	2.3. 文件是否已经是PDF文件，如果是的话则不需要先转为PDF<br>
	2.4. 根据配置验证`是否需要切图`，不参与具体的切图过程
3. 循环处理每个`切图信息`，如果文件再第2步中需要转为PDF则调用`PDF转换程序`然后再切图
4. 如果文件被转为PDF则调用PDF处理器切图，否者使用`PPT处理器`切图<br>
	4.1. 目前有两个切图程序PDF处理器和`PPT处理器`它们都继承自`切图处理器`，如果需要增加不同的`切图处理器`也应继承`切图处理器`

5. `切图处理器`<br>
	>`PDF处理器`切图采用多线程的方式处理，具体过程如下<br>
	>1. 根据配置文件中决定当前同时进行切图的文件数量，超过的部分则进入队列等待<br>
	>2. 根据配置文件中`切图单个文件线程数`决定将文件分割为多少个小份文件，也就是每个线程处理多少页<br>
	>3. 计算公式为：多少个小份文件=文件总页数÷`切图单个文件线程数`，余数无限向上取整<br>
	>4. 将每个`切图信息`保存至`切图信息`中的`切图页列表`中<br>
	>5. 每个线程完成自己的切图页数后会将小份文件删除<br>
	<br>
	
	>`PPT处理器`切图采用多线程的方式处理，具体过程如下<br>
    >1. 根据配置文件中`切图总核心线程数`决定当前同时进行切图的文件数量，超过的部分则进入队列等待<br>
    >2. 根据配置文件中`切图单个文件线程数`决定每个线程处理多少页，但不将分割文件<br>
    >3. 需要注意的是如果某个线程只处理一页的情况下，就将这一页放到上一个线程处理以避免线程浪费<br>
    >4. 将每个`切图信息`保存至`切图信息`中的`切图页列表`中<br>
    <br>
    
    >`不切图处理器`具体过程如下<br>
    >1. 该处理器仅在不切图模式下工作<br>
    >2. 不切图处理器仅读取PDF文档，并根据页数生成每页对象返回给调用端<br>
    >2. 该处理器要求文档必须转换为PDF格式<br>
    <br>
    
6. 根据切图回调地址将`切图信息`以JSON的格式回传



##链接

[切图信息](../java/com/slicing/core/SlicingInfo.java)

[切图页列表](../java/com/slicing/core/SlicingPage.java)

[能被切图的后缀](../java/com/slicing/utils/ConstKit.java?ALLOW_SLICING_IMG_SUFFIX)

[需要转为PDF再切图的后缀](../java/com/slicing/utils/ConstKit.java?NEED_CONVER_PDF_SUFFIX)

[PDF转换程序](../java/com/slicing/core/ConvertPdf.java)

[PDF处理器](../java/com/slicing/core/SlicingPdfProcess.java)

[PPT处理器](../java/com/slicing/core/SlicingPptProcess.java)

[切图处理器](../java/com/slicing/core/SlicingProcess.java)


[是否需要切图](application-dev.properties?slicing.need)

[切图总核心线程数](application-dev.properties?slicing.core.number)

[切图单个文件线程数](application-dev.properties?slicing.single.number)





##参数

###参数说明
* uploadRootPath：文件上传根路径
* slicingFolderPath：切图存放路径
* callbakUrl：回调地址
* needEncode：是否需要加密（默认false）
* slicingNeed：是否进行文件（默认true，当为false时不进行具体的切图过程，仅将文件转为PDF）
* slicingFiles：需要切图的文件信息
	* meetingId：会议id
	* meetingDatumId：会议资料id
    * fileName：需要切图的文件名（含后缀）
###参数示例     
```json
{
    "uploadRootPath":"F:",
    "slicingFolderPath":"/UploadFile/DaumFile",
    "callbakUrl":"http://192.168.10.148:8074/slicing/slicingCallback",
    "needEncode":false,
    "slicingFiles":[
        {
            "meetingDatumId":22,
            "fileName":"6bcfded3048d4bf0a20d36293d87b5f7.docx",
            "meetingId":2816
        }
    ]
}
```


##结果

###结果说明
* code：切图结果状态码
* msg：切图结果信息
* meetingDatumId：会议资料id
* slicingPages：`切图页列表`（不切图时为空数组）
	* datumId：会议资料ID
	* pageNum：文件页数
	* fillTime：说明
	* imgSize：图片大小
	* imgWidth：图片宽度
	* imgHeight：图片高度
	* imgPath：切图（相对路径）
	* initImgPath：切图（相对路径）
	* thumbnail：缩略图（相对地址）
	* fillTime：操作时间（时间戳）

###结果示例

```json
{
    "code":0,
    "msg":"切图成功",
    "meetingDatumId":100,
    "slicingPages":[
        {
            "datumId":100,
            "pageNum":1,
            "fillTime":1589254117453,
            "imgSize":109485,
            "imgWidth":1074,
            "imgHeight":1520,
            "imgPath":"/UploadFile/DaumFile/2816/6bcfded3048d4bf0a20d36293d87b5f7/OriginalFigure/6bcfded3048d4bf0a20d36293d87b5f7_4_docx.jpg",
            "initImgPath":"/UploadFile/DaumFile/2816/6bcfded3048d4bf0a20d36293d87b5f7/OriginalFigure/6bcfded3048d4bf0a20d36293d87b5f7_4_docx.jpg",
            "thumbnail":"/UploadFile/DaumFile/2816/6bcfded3048d4bf0a20d36293d87b5f7/OriginalFigure/Thumbnail/6bcfded3048d4bf0a20d36293d87b5f7_4_docx.jpg"
        }
    ]
}
```

