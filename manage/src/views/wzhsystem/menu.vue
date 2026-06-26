<style>
    .ivu-tree{ width:100%; display:inline-block;}
    .ivu-tree ul{ font-size:16px;}
    .ivu-tree ul li>span:nth-child(2){
        border-bottom:1px #eee solid; padding:5px 0;
    }
        .ivu-tree ul li>span:nth-child(2):hover{
	background-color: #F5F6F8;
}
</style>
<template>
    <div>
        <Card shadow="" style="width:100%;">
            <p slot="title" style="height:34px; line-height:34px;">
                系统菜单配置
            </p>
            <Tree :data="menuList" :render="renderContent"></Tree>
            <!--删除提示框-->
            <Modal :mask-closable="false" v-model.trim="modal2" width="360">
              <p slot="header" style="color:#f60;text-align:center">
                <Icon type="information-circled"></Icon>
                <span>确认删除</span>
              </p>
              <div style="text-align:center">
                <p>删除后将无法恢复</p>
              </div>
              <div slot="footer">
                <Button type="error" size="large" long :loading="modal_loading" @click="delitem">删除</Button>
              </div>
            </Modal>
        </Card>
    </div>
</template>
<script>
    export default {
        data () {
            return {
                rootTemp:[],
                nodeTemp:[],
                dataTemp:[],
                modal2: false,
                modal_loading: false,
                menuList: [],
                buttonProps: {
                    type: 'ghost',
                    size: 'small',
                }
            }
        },
        methods: {
            renderContent (h, { root, node, data }) {

                //最高节点不能被操作
                if(data.menuId == 0){
                    return h('span', {
                        style: {
                            display: 'inline-block',
                            width: '100%'
                        },
                         on:{
                            "click":()=>{
                                data.expand =!data.expand
                            }
                        }
                    }, [
                        h('span', [
                            h('Icon', {
                                props: {
                                    type: 'ios-paper-outline'
                                },
                                style: {
                                    marginRight: '8px'
                                }
                            }),
                            h('span', data.title)
                        ]),
                        h('span', {
                            style: {
                                display: 'inline-block',
                                float: 'right',
                                marginRight: '32px'
                            }
                        }, [
                            h('Tooltip', {
                                props: {
                                    content: "添加",
                                    placement: 'top'
                                }
                            }, [
                                h('Button', {
                                    props: Object.assign({}, this.buttonProps, {
                                        icon: 'ios-plus-empty',
                                        type:'primary'
                                    }),
                                    style: {
                                        width: '85px'
                                    },
                                    on: {
                                        click: (e) => {e.stopPropagation(); this.add(root, node, data) }
                                    }
                                })
                            ]),

                        ])
                    ]);
                    return;
                }

                return h('span', {
                    style: {
                        display: 'inline-block',
                        width: '100%'
                    },
                     on:{
                            "click":()=>{
                                data.expand =!data.expand
                            }
                        }
                }, [
                    h('span', [
                        h('Icon', {
                            props: {
                                type: 'ios-paper-outline'
                            },
                            style: {
                                marginRight: '8px'
                            }
                        }),
                        h('span', data.title)
                    ]),
                    h('span', {
                        style: {
                            display: 'inline-block',
                            float: 'right',
                            marginRight: '32px'
                        }
                    }, [
                        h('Tooltip', {
                            props: {
                                content: "修改",
                                placement: 'top'
                            }
                        }, [
                            h('Button', {
                                props: Object.assign({}, this.buttonProps, {
                                    icon: 'ios-compose-outline',
                                    type:'primary'
                                }),
                                style: {
                                    marginRight: '8px'
                                },
                                on: {
                                    click: (e) => {e.stopPropagation(); this.edit(root, node, data) }
                                }
                            })
                        ]),
                        h('Tooltip', {
                            props: {
                                content: "添加",
                                placement: 'top'
                            }
                        }, [
                            h('Button', {
                                props: Object.assign({}, this.buttonProps, {
                                    icon: 'ios-plus-empty',
                                    type:'primary'
                                }),
                                style: {
                                    marginRight: '8px'
                                },
                                on: {
                                    click: (e) => { e.stopPropagation();this.add(root, node, data) }
                                }
                            })
                        ]),
                        h('Tooltip', {
                            props: {
                                content: "删除",
                                placement: 'top'
                            }
                        }, [
                            h('Button', {
                                props: Object.assign({}, this.buttonProps, {
                                    icon: 'ios-minus-empty',
                                    type:'primary'
                                }),
                                on: {
                                    click: (e) => {
                                        e.stopPropagation();
                                        this.modal2 = true;
                                        this.rootTemp=root;
                                        this.nodeTemp=node;
                                        this.dataTemp=data;
                                    }
                                }
                            })
                        ])
                    ])
                ]);
            },
            add (root, node, data) {
                this.$Modal.confirm({
                    render: (h) => {
                        return h('Input', {
                            props: {
                                value: '',
                                autofocus: true,
                                placeholder: '请输入项名称'
                            },
                            on: {
                                input: (val) => {
                                    this.value = val;
                                }
                            }
                        })
                    },
                    onOk:()=>{

                        this.save(data.menuId,'', this.value);
                    }
                })
            },
            edit (root, node, data) {

                this.$Modal.confirm({
                    render: (h) => {
                        return h('Input', {
                            props: {
                                value: data.title,
                                autofocus: true,
                                placeholder: '请输入项名称'
                            },
                            on: {
                                input: (val) => {
                                    this.value = val;
                                }
                            }
                        })
                    },
                    onOk:()=>{
                        this.save(data.parentId,data.menuId,this.value);
                    }
                })
            },
            save(parentId, menuId, menuName){

                this.$app.post("/menu/save", {"parentId":parentId,"menuId":menuId,"menuName":menuName}).then(res => {
                    if(res.data.code == 0){
                        this.initMenuList();
                        this.$Message.success('保存成功');
                    }

                });

            },
            //删除提示
            delitem(){
                this.$app.post("/menu/del", {"menuIds":[this.dataTemp.menuId]}).then(res => {
                    if(res.data.code == 0){
                        this.initMenuList();
                        this.modal2 = false;
                        this.$Message.success('删除成功');
                    }

                });
            },
            initMenuList(){
                this.$app.post("/menu/list").then(res => {
                    if(res.data.code == 0){
                        this.menuList = res.data.data;

                    }

                });
            }
        },
        created(){

            this.initMenuList();

        }
    }
</script>
