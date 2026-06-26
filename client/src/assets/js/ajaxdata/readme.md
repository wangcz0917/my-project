# dmApi
``` JavaScript

var dmApi = {
    // 系统级配置、参数
    config: {
        // 系统枚举
        enums: {
            // 登录方式
            loginType: {
                //账户
                account: "account",
                //入座
                seating: "seating",
                //人脸
                face: "face",
                //指纹
                fingerprint: "fingerprint"
            }
            ...
        },
        // 系统配置
        system: {
            // 服务器时间
            "serverTime": '1702952826839',
            // 客户端初始加载图
            "rearScreenBg": '/UploadFile/UpDataClient/bg.jpg',
            // 系统logo
            "logoSource": "/UploadFile/LogoImg/logo.png",
            // 来宾 别名
            "guestName": "来宾",
            // 离线模式
            "offlineModel": "offline",
            // websocket地址
            "websocket": "ws://192.168.88.3:8070/socket/init",
            // 大图切版
            // "imageCut": '0',
            // 是否允许账号登录 --- 讨论
            "secondaryValidation": '0',
            // 登录方式 指纹 刷卡 人脸 -- 讨论
            "authentication": "",
            ...
        },
        fileExt: [
            {
                "bigIcon": "http://192.168.19.119:8072/UploadFile/IconImg/e96099d3-2fbb-4e37-a0c8-2c192ca9f4b6.png",
                "extensionName": "bmp",
                "fillTime": "2018-12-22 09:40:23",
                "id": 2,
                "limit": "",
                "littleIcon": "http://192.168.19.119:8072/UploadFile/IconImg/24fc535a-50b1-4e9f-a704-7397401c7f07.png",
                "maxSize": 2048,
                "model": 4,
                "name": "BMP"
            }
            ...
        ],
        rooms: [
            {
                config: {
                    "doorplateSignMethod": "doorplateSignButton"
                }
                ,
                "id": "1",
                "name": "默认会议室",
                "roomNo": "DEFAULT",
                nodes: [{
                    "deviceNo": "Big1",
                    "id": 9,
                    "live": "",
                    "mac": "Big1",
                    "nodeNo": "Big1",
                    "nodeType": 2,
                    "roomNos": "DEFAULT",
                    "signalType": "",
                    "vgaPort": "",
                    "vgaPort2": ""
                }]
            }
        ]
    },
    // 当前终端
    node: {
        // 终端编号
        "id": 0,
        "deviceNo": "Pad1",
        "live": "",
        "mac": "Pad1",
        "nodeNo": "Pad1",
        // 终端类型
        "nodeType": 3,
        "roomNos": [
            "DEFAULT"
        ],
        "signalType": "",
        "vgaPort": "",
        "vgaPort2": "",
        "loginUser": ""
    },
    // 会议列表
    meetings: [
        {
            // 会议id
            id: "",
            // 当前查看的会议
            isCurrent: true,
            // 会议状态
            status: "1",
            // 会议名
            meetingName: "",
            // 开会时间
            openTime: "",
            // 闭会时间
            closeTime: "",
            // 会议室
            "roomNos": [
                "DEFAULT"
            ],
            "meetingRemark": "",
            "introduction": "",
            "updateTime": "1705142230000",
            // 进入系统是否为自定义布局
            "sysThemeCustom": false,
            'sort': 100,
            // 预开始欢迎词
            'bigScreenWelcome': "",
            'isFileEncry': false,
            // 参数
            'config': {
                // 会议最小单位 
                meetingUnit: 'Meeting',
                //主题
                themeType: 'artblue'
                ...
            },
            // 自定义属性
            extendProperties: [
                { propertyName: '', propertyValue: '' }
                ...
            ],
            // 自定义布局数据
            customData: {
                backgroundimg: "",
                LayoutTempDetailList: [
                    {
                        // 类别
                        "elementtype": "",
                        "width": '',
                        "height": '',
                        "top": '',
                        "left": '',
                        "font-size": '',
                        "font-family": '',
                        "color": '',
                    }
                ...
                ]
            },
            topics: [
                {
                    "id": "5203",
                    "status": 3,
                    "title": "默认议题",
                    "content": "",
                    "fillTime": "2023-12-14 13:28:32",
                    // 汇报人
                    "presenterArray": "",
                    // 列席
                    "confereeArray": "",
                    users: [
                    {
                        "id": "a62202dfbb7243f88fd6e6b529d6d5b4",
                        "topicUserId": "160dede711fc4b828687998e3b5389ef",
                        "avatarPath": "",
                        "company": "公司",
                        "contactInfo": "",
                        "encryptLevel": "",
                        "nickname": "张三",
                        "nodeId": "",
                        "signPath": "",
                        "userIsSign": "",
                        "userRank": "",
                        "userSex": 0,

                        "participateRole": {
                            "id": "101",
                            "name": "参会人员",
                            permis: [
                            ]
                        },
                    }
                    ...
                    ],
                    "datums": [
                        {
                            "id": 3,
                            // "accessLimit": 1,
                            "cropStatus": 1,
                            "title": "QQ截图20230513110816.png",
                            // "updateSource": 0,
                            "initPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/02a762bac50140b08edb1fdfec957f3e/02a762bac50140b08edb1fdfec957f3e.png",
                            "realPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/02a762bac50140b08edb1fdfec957f3e/02a762bac50140b08edb1fdfec957f3e.png",
                            "size": 100960,
                            "ext": "png",
                            // 是否需要密码查看文件
                            "hasPassword": "",
                            "password": "对称加密再加一道对比",
                            // 时间
                            "fillTime": '2023-12-14 13:28:32',
                            pages: [
                                {
                                    "drawData": "",
                                    "fillTime": "2023-12-14 13:28:32",
                                    "id": 1,
                                    "imgHeight": 2339,
                                    "imgPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/22b66bf4862043618f2177e1745f6392/OriginalFigure/22b66bf4862043618f2177e1745f6392_0_docx.jpg",
                                    "imgSize": 592680,
                                    "imgWidth": 1654,
                                    "initImgPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/22b66bf4862043618f2177e1745f6392/OriginalFigure/22b66bf4862043618f2177e1745f6392_0_docx.jpg",
                                    "pageNum": 0,
                                    "thumbnail": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/22b66bf4862043618f2177e1745f6392/OriginalFigure/Thumbnail/22b66bf4862043618f2177e1745f6392_0_docx.jpg"
                                }
                            ],
                            downloadStatus: "noload",// "noload" || 'loading' || "loadend"
                            // 下载进度
                            progress: 0,
                        }
                    ],
                    "tasks": [
                        {
                            "pkid": 1,
                            "taskDetailsName": "测试任务01",
                            "fillTime": "2023-12-14 19:17:33"
                        }                         
                    ...
                    ],
                    // 中控布局
                    layout: {
                        layoutBg: "",
                        width: "",
                        height: "",
                        "...": ""
                    }
                }
            ],
            votes: [
                {
                    "id": 1,
                    "title": "测试默认投票-排除白居易",
                    "fillTime": "2023-12-14 14:41:08",
                    "isAnonymous": false,
                    "isHadVoted": false,
                    "isMultiple": 0,
                    "itemType": 1,
                    "status": 0,
                    "timing": 0,
                    items: [{
                        "id": 4,
                        "isDefault": false,
                        "itemName": "选项1",
                        "score": "",
                    }],
                    result: [
                        {
                            "itemId": 4,
                            "topicUserIds": [1, 2, 3, 4]
                        }
                    ]
                }
            ],
            // 消息
            notice: [
                {
                    time: "2020/08/15 13:00",
                    txt: "您好！",
                    type: "call"
                }, {
                    time: "2020/08/15 13:00",
                    title: "您好！",
                    txt: "您好！",
                    type: "notice"
                }
            ],
            // 会议记录
            meetingMinutes:[]
        }
    ],
    // 系统授权
    Auth_code: "",// "eyJhbGciOiJIUzI1NiIsInppcCI6IkdaSVAifQ.H4sIAAAAAAAAAKtWKi5NUrJSqo5RystPSfVMiVGyMtaBcgqAnBglQ0sjPUMzCz1DAz3DGCWonG9iMljSNbegpDJGqVapFgCO4IIDSgAAAA.BKq8o1LUMntNky-Ls51jeRuwzJulaPVz0xp1P6qNdB4",
    /**
     * 当前终端用户
     */
    user: {
        // 登录方式 "account（账户）/seating（入座）/face（人脸）/fingerprint（指纹）"
        loginType: "account",
        // 用户id
        "id": 443,
        "nickname": "白居易",
        "company": "杭州席媒",
        "userSex": 0,
        "participateRole": {
            "id": "101",
            "name": "参会人员",
            permis: [
            ]
        },
    }
}
```

## 终端 node_dc
``` 对象数据
{    
    "id": 5,
    "deviceNo": "Pad1",
    "live": "",
    "mac": _mac || "",
    "nodeNo": "Pad1",
    "nodeType": 3,
    "roomNos": ["DEFAULT"],
    "signalType": "",
    "vgaPort": "",
    "vgaPort2": "",
    <!-- 自定义 -->
    _bindUserKey:""
}
```
## 人员 user_dc
``` 对象数据
{    
    //登录方式 account（账户）/seating（入座）/face（人脸）/fingerprint（指纹）
    loginType: "seating",
    // 用户id
    "id": 443,
    "nickname": "白居易",
    "company": "杭州席媒",
    "userSex": 0
}
```

## 会议 meeting_dc

``` 对象数据
{    
    会议id
    id: "",
    // 当前查看的会议
    isCurrent: true,
    // 会议状态
    status: "1",
    // 会议名
    meetingName: "",
    // 开会时间
    openTime: "",
    // 闭会时间
    closeTime: "",
    roomNos: [],//["DEFAULT"],
    isFileEncry: false,
    // 自定义属性
    extendProperties: [],
    config: {
        // // 会议最小单位 
        "MeetingUnit": 'Meeting',
        // //主题
        "themeType": 'artblue',
    },
    // 自定义布局数据
    customData: {},
    // 议题
    topics: [],
    // 投票
    votes: [],
    // 消息
    notice: []
}
```
## 议题 topic_dc
``` 对象数据
{    
    "id": "5203",
    "status": 3,
    "title": "默认议题",
    "content": "",
    "fillTime": "2023-12-14 13:28:32",
    // 汇报人
    "presenterArray": "",
    // 列席
    "confereeArray": "",
    "users": [],
    "datums": [],
    "tasks": [],
    // 中控布局
    "layout": {}
}
```
## 资料 datum_dc
``` 对象数据
{    
    "id": 3,
    "cropStatus": 1,
    "title": "QQ截图20230513110816.png",
    "updateSource": 0,
    "initPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/02a762bac50140b08edb1fdfec957f3e/02a762bac50140b08edb1fdfec957f3e.png",
    "realPath": "http://192.168.19.119:8072/UploadFile/DaumFile/2824/02a762bac50140b08edb1fdfec957f3e/02a762bac50140b08edb1fdfec957f3e.png",
    "size": 100960,
    "ext": "png",
    // 是否需要密码查看文件
    "hasPassword": "",
    "password": "对称加密再加一道对比",
    // 时间
    "fillTime": '2023-12-14 13:28:32',
    formatModel: 3,
    pages: [],
    <!-- 页面状态 -->
    // 下载状态 "noload" || 'loading' || "loadend"
    downloadStatus: "noload",
    // 下载进度
    progress: 0,
}
```
## 会议室 room_dc
``` 对象数据
{    
    config: {
        //"doorplateSignMethod": "doorplateSignButton"
    },
    "id": "1",
    "name": "默认会议室",
    "roomNo": "DEFAULT",
    nodes: []
}
```
## 投票 vote_dc
``` 对象数据
{    
    "id": "1",
    "title": "测试默认投票-排除白居易",
    "fillTime": "2023-12-14 14:41:08",
    "isAnonymous": false,
    "isHadVoted": false,
    "isMultiple": 0,
    "itemType": 1,
    "status": 0,
    "timing": 0,
    // 投票项
    items: [],
    // 投票结果
    result: []
}
```
## 配置项 config_dc
``` 对象数据
{    
    "enums": {
        loginType: {
            //账户
            account: "account",
            //入座
            seating: "seating",
            //人脸
            face: "face",
            //指纹
            fingerprint: "fingerprint"
        }
    },
    // 系统配置
    "system": {},
    // 文件格式
    "fileExt": [],
    // 会议室集合
    "rooms": [],
    // 呼叫服务类型
    "shoutList": []
}
```