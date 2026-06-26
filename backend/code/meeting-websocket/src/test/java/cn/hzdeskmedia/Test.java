/*
package cn.hzdeskmedia;


import cn.hzdeskmedia.pojo.message.Command;
import com.alibaba.fastjson.JSON;

public class Test {


    public static void main(String[] args) {
        String json = "{\n" +
                "    \"CommandHeader\": {\n" +
                "        \"Visitor\": {\n" +
                "            \"Room\": \"DEFAULT\",\n" +
                "            \"Meeting\": 0,\n" +
                "            \"Node\": 0,\n" +
                "            \"User\": 0,\n" +
                "            \"VisitTime\": null\n" +
                "        },\n" +
                "        \"CommandType\": {\n" +
                "            \"Dispatch\": 1\n" +
                "        }\n" +
                "    },\n" +
                "    \"CommandData\": {\n" +
                "        \"Data\": {\n" +
                "            \"DataMarking\": \"\",\n" +
                "            \"DataContent\": \"\"\n" +
                "        },\n" +
                "        \"Target\": {\n" +
                "            \"Limit\": {\n" +
                "                \"Type\": \"Allow\",\n" +
                "                \"Meetings\": [\n" +
                "                    1\n" +
                "                ],\n" +
                "                \"Rooms\": [\n" +
                "                    \n" +
                "                ],\n" +
                "                \"Nodes\": [\n" +
                "                    \n" +
                "                ],\n" +
                "                \"Users\": [\n" +
                "                    \n" +
                "                ],\n" +
                "                \n" +
                "            }\n" +
                "        }\n" +
                "    }\n" +
                "}";
        Command command = JSON.parseObject(json, Command.class);
        System.out.println(command);
    }

}
*/
