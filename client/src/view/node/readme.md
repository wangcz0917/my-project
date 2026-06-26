## 后台对终端系统的菜单权限控制,除特定必须项外

``` javascript

var appModel = {
    children: [
        {
            alias: 'HOME', title: '首页', name: 'HOME', description: "主菜单页面",
            children: [
                {
                    alias: 'HOME-CHRY', title: '参会人员', name: 'CHRY', description: "参会人员列表,可点击查看详情"
                },
                {
                    alias: 'HOME-HYYC', title: '会议议程', name: 'HYYC', description: "当前会议的议题信息,包含自定义属性,如列席人员等"
                },
                {
                    alias: 'HOME-YTWJ', title: '议题文件', name: 'YTWJ', description: "议题文件主页,无论是否包含多级目录,以议题为主,平级展示文件"
                },
                {
                    alias: 'HOME-HYTP', title: '会议投票', name: 'HYTP', description: "当前会议的投票列表,主持人有控制权限,其他人只能查看或进行投票"
                },
                {
                    alias: 'HOME-MORE', title: '更多菜单', name: 'MORE', description: "显示更多的菜单项"
                }
            ]
        },
        {
            alias: 'MENU', title: '菜单页', name: 'MENU', description: "更多菜单页面",
            children: [

                {
                    alias: 'MENU-CHRY', title: '参会人员', name: 'CHRY', description: "参会人员列表,可点击查看详情"
                },
                {
                    alias: 'MENU-HYYC', title: '会议议程', name: 'HYYC', description: "当前会议的议题信息,包含自定义属性,如列席人员等"
                },
                {
                    alias: 'MENU-FOLD', title: '议题文件', name: 'FOLD', description: "以目录树的形式展示议题文件"
                },
                {
                    alias: 'MENU-HYTP', title: '会议投票', name: 'HYTP', description: "当前会议的投票列表,主持人有控制权限,其他人只能查看或进行投票"
                },
                {
                    alias: 'MENU-HYQD', title: '会议签到', name: 'HYQD', description: "手写签到,可重复签到"
                },
                {
                    alias: 'MENU-YTRW', title: '议题任务', name: 'YTRW', description: "与当前会议有关的议题任务,可查看进度或新增"
                },
                {
                    alias: 'MENU-HJFW', title: '呼叫服务', name: 'HJFW', description: "可向会务人员以聊天方式发送消息,会务通过通知方式发送给用户"
                },
                {
                    alias: 'MENU-JLTS', title: '交流提示', name: 'JLTS', description: "可向同会议内的参会人员发送聊天消息"
                },
                {
                    alias: 'MENU-DZBB', title: '电子白板', name: 'DZBB', description: "白板功能,可进行协同讨论"
                },
                {
                    alias: 'MENU-USB', title: 'U盘上传', name: 'USB', description: "支持USB的终端特有功能,可通过选择文件上传到指定的议题中"
                },
                {
                    alias: 'MENU-JSQ', title: '计算器', name: 'JSQ', description: "小型计算器,可支持加减乘除操作"
                },
                {
                    alias: 'MENU-HYJL', title: '会议记录', name: 'HYJL', description: "与转写引擎配合,支持语音转写及查看,无引擎下可手动编辑"
                },
                {
                    alias: 'MENU-WZLL', title: '网站浏览', name: 'WZLL', description: "通过外部浏览器,点击跳转"
                },
                {
                    alias: 'MENU-GB', title: '关闭应用', name: 'GB', description: "关闭应用"
                }
            ]
        },
        {
            alias: 'HOST', title: '主持功能', name: 'HOST', description: "有主持权限的特有功能",
            children: [
                {
                    alias: 'HOST-SQ', title: '交互申请', name: 'SQ', description: "协同、同屏等用户的申请列表"
                },
                {
                    alias: 'HOST-ZCKZ', title: '主持控制', name: 'ZCKZ', description: "可控制会议进程,终端控制,人员控制等"
                },
                {
                    alias: 'HOST-XHKZ', title: '设备管控', name: 'XHKZ', description: "MDM管控分组开关"
                },
                {
                    alias: 'HOST-QHHY', title: '切换会议', name: 'QHHY', description: "控制会议的切换,同一会议室下同一参会人员都拥有主持权限的情况下,可切换会议"
                },
                {
                    alias: 'HOST-QHYT', title: '切换议题', name: 'QHYT', description: "议题模式下，控制议题的切换,同一会议下不同的议题均拥有主持权限的情况下,可切换议题"
                }
            ]
        },
        {
            alias: 'TASKBAR', title: '任务栏', name: 'TASKBAR', description: "任务栏快捷图标",
            children: [
                {
                    alias: 'TASKBAR-SQ', title: '交互申请', name: 'SQ', description: "非平板终端下，协同、同屏等用户的申请提示"
                },
                {
                    alias: 'TASKBAR-HJFW', title: '呼叫服务', name: 'HJFW', description: "非平板终端下，快捷入口，消息提示"
                },
                {
                    alias: 'TASKBAR-JLTS', title: '交流提示', name: 'JLTS', description: "非平板终端下，快捷入口，聊天提示"
                }
            ]
        },
        {
            alias: 'SEARCH', title: '搜索框', name: 'SEARCH', description: "搜索框",
            children: [
                {
                    alias: 'SEARCH-MEETING', title: '会议文件', name: 'SEARCH-MEETING', description: "搜索当前会议中的会议文件"
                },
                {
                    alias: 'SEARCH-VOTE', title: '会议投票', name: 'SEARCH-VOTE', description: "搜索当前会议中的会议投票"
                },
                {
                    alias: 'SEARCH-USER', title: '通讯录', name: 'SEARCH-USER', description: "搜索当前会议中的参会人员"
                },
                {
                    alias: 'SEARCH-TASK', title: '我的任务', name: 'SEARCH-TASK', description: "搜索当前会议中的个人任务"
                },
                {
                    alias: 'SEARCH-MEFILE', title: '批注记录', name: 'SEARCH-MEFILE', description: "搜索当前会议中的批注文件记录"
                }
            ]
        },
        {
            alias: 'PERSONAL', title: '个人中心', name: 'PERSONAL', description: "个人中心模块",
            children: [
                {
                    alias: 'PERSONAL-INFO', title: '个人信息', name: 'PERSONAL-INFO', description: "个人中心模块-个人信息菜单"
                },
                {
                    alias: 'PERSONAL-MEETING', title: '我的会议', name: 'PERSONAL-MEETING', description: "个人中心模块-我的会议菜单"
                },
                {
                    alias: 'PERSONAL-TASK', title: '我的任务', name: 'PERSONAL-TASK', description: "个人中心模块-我的任务菜单"
                },
                {
                    alias: 'PERSONAL-APPROVE', title: '我的审批', name: 'PERSONAL-APPROVE', description: "个人中心模块-我的审批菜单",
                    children: [
                        {
                            alias: 'PERSONAL-APPROVE-MEETING', title: '会议列表', name: 'PERSONAL-APPROVE-MEETING', description: "会议审批列表"
                        },
                        {
                            alias: 'PERSONAL-APPROVE-TASK', title: '任务列表', name: 'PERSONAL-APPROVE-TASK', description: "任务审批列表"
                        },
                        {
                            alias: 'PERSONAL-APPROVE-TOPIC', title: '议题列表', name: 'PERSONAL-APPROVE-TOPIC', description: "议题审批列表"
                        }
                    ]
                }
            ]
        }
    ]
}
```