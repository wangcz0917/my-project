<style lang="less" scoped>
  .filesdirectory{
  .ivu-card-head p{height:34px; line-height:34px;}

  .fl{ float:left;}
  .fr{ float:right;}
  .m4{ margin:0 4px;}
  .mr24{ margin-right:24px;}
  .lh1{ line-height:1 !important;}
  .w12{ width:12px;}
  .w16{ width:16px;}
  .h24{ height:24px;}
  .db{ display:block;}
  .ml-16{ margin-left:-16px;}

  /*树一*/
  .ivu-tree{ min-width:50%; max-width:100%; display:inline-block;}
  .ivu-tree ul{ font-size:16px;}
  .ivu-tree ul li>span:nth-child(2){
    border-bottom:1px #eee solid; padding:5px 0;
  }
  /*树二*/
  .he-tree{
    padding: 30px 20px;
    min-width: 300px;
  }
  .tree-node{
  }
  .tree-node-inner{
    padding: 5px;
    border-bottom: 1px solid #eee;
    cursor: pointer;
  }
  .draggable-placeholder{
  }
  .draggable-placeholder-inner{
    border: 1px dashed #0088F8;
    box-sizing: border-box;
    background: rgba(0, 136, 249, 0.09);
    color: #0088f9;
    text-align: center;
    padding: 0;
    display: flex;
    align-items: center;
  }
  }

</style>
<template>
    <div class="filesdirectory">
        <Row>
            <Col span="12">
                <Card shadow="">
                    <p slot="title">
                        资料目录
                    </p>
                    <Tree :data="datamain" :render="renderContent"></Tree>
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
            </Col>
            <Col span="12">
                <Card shadow="">
                    <p slot="title">
                        资料目录
                    </p>

                    <Tooltip content="添加" placement="top" class="fr mr24">
                        <Button icon="ios-plus-empty" type="primary" @click="addTree()" class="h24 lh1"></Button>
                    </Tooltip>

                    <draggable-tree
                      :data="tree1data"
                      draggable="draggable"
                      cross-tree="cross-tree"
                      :ondragstart="drop"
                      :ondragend="change"
                      v-if="treeStatus"
                    >
                      <div slot-scope="{data, store}" @click="store.toggleOpen(data)">
                        <template v-if="!data.isDragPlaceHolder">
                          <b v-if="data.children &amp;&amp; data.children.length"  class="fl w16 db ml-16">
                              <Icon v-show="!data.open" type="arrow-right-b"></Icon>
                              <Icon v-show="data.open" type="arrow-down-b"></Icon>
                              &nbsp;</b>
                          <Icon type="ios-folder-outline" class="w12 m4"></Icon>
                          <span>{{data.text}}</span>
                          <span class="fr">
                              <Tooltip content="修改" placement="top">
                                  <Button icon="ios-compose-outline" type="primary" @click.stop="editNodeTree(data)" class="db fr lh1"></Button>
                              </Tooltip>
                              <Tooltip content="添加" placement="top">
                                  <Button icon="ios-plus-empty" type="primary" @click.stop="addNodeTree(data)" class="db fr lh1"></Button>
                              </Tooltip>
                              <Tooltip content="删除" placement="top">
                                  <Button icon="ios-minus-empty" type="primary" @click.stop="delNodeTree(data)" class="db fr lh1"></Button>
                              </Tooltip>
                          </span>
                        </template>
                      </div>
                    </draggable-tree>
                </Card>
            </Col>
        </Row>
    </div>
</template>
<script>
    import {DraggableTree} from 'vue-draggable-nested-tree'
    export default {
        components: {
            DraggableTree
        },
        data () {
            return {
                treeStatus:true,//是否显示树二，为了更新刷新
                tree1data:[
                  {text: 'node 1'},
                  {text: 'node 2'},
                  {text: 'node 3'},
                  {text: 'node 4'},
                  {text: 'node 5', children: [
                    {text: 'node 1'},
                    {text: 'node 2', children: [
                      {text: 'node 3'},
                    ]},
                    {text: 'node 2',children: [
                      {text: 'node 3'},
                      {text: 'node 4'},
                    ]}
                  ]}
                ],
                rootTemp:[],
                nodeTemp:[],
                dataTemp:[],
                modal2: false,
                modal_loading: false,
                datamain: [
                    {
                        title: 'parent 1',
                        expand: true,
                        render: (h, { root, node, data }) => {
                            return h('span', {
                                style: {
                                    display: 'inline-block',
                                    width: '100%'
                                }
                            }, [
                                h('span', [
                                    h('Icon', {
                                        props: {
                                            type: 'ios-folder-outline'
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
                                                click: () => { this.edit(root, node, data) }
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
                                                type: 'primary'
                                            }),
                                            style: {
                                                width: '52px'
                                            },
                                            on: {
                                                click: () => { this.add(root, node, data) }
                                            }
                                        })
                                    ])
                                ])
                            ]);
                        },
                        children: [
                            {
                                title: 'child 1-1',
                                expand: true,
                                children: [
                                    {
                                        title: 'leaf 1-1-1',
                                        expand: true
                                    },
                                    {
                                        title: 'leaf 1-1-2',
                                        expand: true
                                    }
                                ]
                            },
                            {
                                title: 'child 1-2',
                                expand: true,
                                children: [
                                    {
                                        title: 'leaf 1-2-1',
                                        expand: true
                                    },
                                    {
                                        title: 'leaf 1-2-1',
                                        expand: true
                                    }
                                ]
                            }
                        ]
                    }
                ],
                buttonProps: {
                    type: 'ghost',
                    size: 'small',
                }
            }
        },
        methods: {
            //树一
            renderContent (h, { root, node, data }) {
                return h('span', {
                    style: {
                        display: 'inline-block',
                        width: '100%'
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
                                    click: () => { this.edit(root, node, data) }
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
                                    click: () => { this.add(root, node, data) }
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
                                    click: () => {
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
                        this.append(data,this.value)
                    }
                })
            },
            append (data,txt) {
                const children = data.children || [];
                children.push({
                    title: txt,
                    expand: true
                });
                this.$set(data, 'children', children);
                this.$Message.success('添加成功');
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
                        data.title=this.value;
                        this.$Message.success('修改成功');
                    }
                })
            },
            //删除提示
            delitem(index){
                this.modal_loading = true;
                setTimeout(() => {
                    this.modal_loading = false;
                    this.modal2 = false;
                    this.$Message.success('删除成功');
                    this.remove(this.rootTemp, this.nodeTemp, this.dataTemp)
                }, 2000);
            },
            remove (root, node, data) {
                const parentKey = root.find(el => el === node).parent;
                const parent = root.find(el => el.nodeKey === parentKey).node;
                const index = parent.children.indexOf(data);
                parent.children.splice(index, 1);
            },

            //树二相关
            addTree(){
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
                      this.tree1data.push({text: this.value})
                    }
                })
            },
            //修改
            editNodeTree(data){
              this.value=data.text;
              this.$Modal.confirm({
                  render: (h) => {
                      return h('Input', {
                          props: {
                              value: data.text,
                              autofocus: true,
                              placeholder: '请输入项名称'
                          },
                          on: {
                              input: (val) => {
                                  this.value = val;
                              },
                          }
                      })
                  },
                  onOk:()=>{
                    data.text=this.value;
                  }
              })
            },
            //添加
            addNodeTree(data){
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
                    data.children.push({text: this.value})
                    //组件刷新处理
                    this.treeStatus=false;
                    var that=this;
                    setTimeout(function(){
                      that.treeStatus=true;
                    })
                  }
              })
            },
            //删除
            delNodeTree(data){
              if(data.parent.level==0){
                this.tree1data=$.grep(this.tree1data,function(n,i){
                  return n._id!=data._id;
                });
              }
              else{
                data.parent.children=$.grep(data.parent.children,function(n,i){
                  return n._id!=data._id;
                });
              }
            },
            //树二拖动
            drop(node, nodeVm, store){
              //
            },
            //树二结束
            change(node, nodeVm, store){
              //
            }
        },
        mounted() {

        }
    }
</script>
