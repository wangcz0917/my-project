``` 
/**
 * 文件协同动作
 */
var STEnum = {
    //打开文件
    Open,
    //关闭
    Close,
    //滚动 - 连页滚动
    Scroll,
    //翻页 - 横向翻页
    Flip,
    //缩放 - 大小图缩放
    Scale,
    //进度  - 视频播放
    Progress,
    //批注  - 文件批注
    Comment
}

/**
 * 文件查看方式
 */
var DisplayMethodEnum = {
    //源文件
    Source,
    //转换后PDF、图片
    Deskmedia,
    //在线编辑
    Online,
    //演示模式 - PPT演示
    Presentation
}


var shareDatumData = [
    {
        fileId: "1234"
        , action: STEnum.Scroll
        , command: {
            pageNum: 1
            , top: 0
            , left: 0
            , scale: 1
            , angle: 1
        }
    }
    , {
        fileId: "569"
        , action: STEnum.Scale
        , command: {
            pageNum: 1
            , top: 0
            , left: 0
            , scale: 1
            , angle: 1
        }
    }
    , {
        fileId: "89"
        , action: STEnum.Progress
        , command: {
            playProgress: "00:23:01 022"
        }
    }, {
        fileId: "1234"
        , action: STEnum.Comment
        , command: {
            pageNum: 1
            , drawData: ""
        }
    }, {
        fileId: "1234"
        , action: STEnum.Open
        , command: {
            DisplayMethod: DisplayMethodEnum.Deskmedia
        }
    }, {
        fileId: "1234"
        , action: STEnum.Close
    }];
``` 