<style lang="less">
    #wizard-main{
        background: url(/src/images/index/Navindex.png) no-repeat top center;
        background-size: 100%;
        height:100%;

        div ul{
            margin: 0px;
            padding: 0px;

            li{
                display: inline-block;
                margin: 10% 0px 29% 0px;
                width: 4vw; height:4vw;

                a{ display:block; width: 4vw; height:4vw;}

                &#search a{ background: url(/src/images/index/search.png) no-repeat; background-size: contain;}
                &#add a{background: url(/src/images/index/add.png) no-repeat; background-size: contain;}
                &#search a:hover,
                &#add a:hover{ transform: scale(1.4); }
            }
        }
    }
</style>

<template>
    <div>
        <Card>
            <div id="wizard-main">
                <div>
                    <ul>
                        <li id="search" style="margin-left:27%;" @click="changeMeeting">
                            <Tooltip content="选择会议" placement="top">
                                <a href='javascript:void(0)'></a>
                            </Tooltip>
                        </li>
                        <li id="add" style="margin-left:32%;" @click="addMeeting">
                            <Tooltip content="创建会议" placement="top">
                                <a href='javascript:void(0)' title="创建会议"></a>
                            </Tooltip>
                        </li>
                    </ul>
                </div>
            </div>
        </Card>
    </div>
</template>

<script>
    export default {
        data () {
            return {

            };
        },
        methods: {
            changeMeeting(){
                this.$router.push({
                    name: "meeting-list"
                });
            },
            addMeeting(){
                this.$router.push({
                    name: "wizard-start"
                });
            }



        }
    };
</script>
