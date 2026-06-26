package com.deskmedia.utils;

/**
 * 常量类
 * @author chenjc
 * @date 2024/2/21 14:46
 */
public class ElasticSearchConstKit {

    /**
     * 会议索引结构
     */
    public static final String MEETING_INDEX_JSON = "{\"mappings\":{\"dynamic\":true,\"properties\":{\"meeting_id\":{\"type\":\"keyword\",\"index\":true},\"meeting_name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"create_time\":{\"index\":false,\"type\":\"long\"},\"allow_user_ids\":{\"type\":\"text\"}}}}";

    /**
     * 会议资料索引结构
     */
    public static final String MEETING_DATUM_INDEX_JSON = "{\"mappings\":{\"dynamic\":true,\"properties\":{\"meeting_id\":{\"type\":\"keyword\",\"index\":true},\"topic_id\":{\"type\":\"keyword\",\"index\":true},\"meeting_datum_id\":{\"type\":\"keyword\",\"index\":true},\"file_name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"file_type\":{\"type\":\"keyword\",\"index\":false},\"create_time\":{\"index\":false,\"type\":\"long\"},\"file_content\":{\"type\":\"text\",\"analyzer\":\"ik_smart\"},\"allow_user_list\":{\"type\":\"text\"}}}}\n";

    /**
     * 投票索引结构
     */
    public static final String VOTE_INDEX_JSON = "{\"mappings\":{\"dynamic\":true,\"properties\":{\"meeting_id\":{\"type\":\"keyword\",\"index\":true},\"topic_id\":{\"type\":\"keyword\",\"index\":true},\"vote_id\":{\"type\":\"keyword\",\"index\":false},\"vote_name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"create_time\":{\"index\":false,\"type\":\"long\"},\"allow_user_list\":{\"type\":\"text\"}}}}";

    /**
     * 议题用户索引结构
     */
    public static final String TOPIC_TOPIC_USER_INDEX_JSON = "{\"mappings\":{\"dynamic\":false,\"properties\":{\"topic_user_id\":{\"type\":\"keyword\",\"index\":true},\"topic_id\":{\"type\":\"keyword\",\"index\":true},\"meeting_id\":{\"type\":\"keyword\",\"index\":true},\"user_id\":{\"type\":\"keyword\",\"index\":true},\"user_name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"nick_name\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"create_time\":{\"index\":false,\"type\":\"long\"}}}}";

    /**
     * 任务索引结构
     */
    public static final String ASSIGNMENT_INDEX_JSON = "{\"mappings\":{\"dynamic\":true,\"properties\":{\"assignment_id\":{\"type\":\"keyword\",\"index\":true},\"assignment_title\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"assignment_description\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"create_time\":{\"index\":false,\"type\":\"long\"},\"allow_user_ids\":{\"type\":\"text\"}}}}";

    /**
     * 批注历史索引结构
     */
    public static final String COMMENT_HISTORY_INDEX_JSON = "{\"mappings\":{\"dynamic\":true,\"properties\":{\"comment_object_id\":{\"type\":\"keyword\",\"index\":true},\"comment_object_type\":{\"type\":\"keyword\",\"index\":true},\"meeting_id\":{\"type\":\"keyword\",\"index\":true},\"title\":{\"type\":\"text\",\"analyzer\":\"ik_max_word\"},\"create_time\":{\"index\":false,\"type\":\"long\"},\"allow_user_list\":{\"type\":\"text\"}}}}";

    /**
     * 会议资料内容提取管道id
     */
    public static final String DATUM_ATTACHMENT_PIPELINE_ID = "datum_attachment_pipeline";


    /**
     * 会议资料内容提取管道索引结构-已废弃
     */
    public static final String DATUM_ATTACHMENT_PIPELINE_INDEX_JSON = "{\"description\":\"提取会议资料内容\",\"processors\":[{\"attachment\":{\"field\":\"file_content_base64\",\"ignore_missing\":true}},{\"remove\":{\"field\":\"file_content_base64\"}}]}";

    /**
     * 提取文件内容，限制最大文件字节 100MB
     */
    public static int FILE_CONTENT_EXTRACT_MAX_SIZE = 104857600;

    /**
     * 更新冲突尝试次数
     */
    public static int UPDATE_CONFLICT_REPETITION_TIME = 10;

    /**
     * 更新冲突后，重试前的等待时间（单位：毫秒）
     */
    public static int UPDATE_CONFLICT_REPETITION_WAIT_TIME = 1000;


    public static void main(String[] args) {

        System.out.println(MEETING_INDEX_JSON);
        System.out.println(MEETING_DATUM_INDEX_JSON);
        System.out.println(VOTE_INDEX_JSON);
        System.out.println(TOPIC_TOPIC_USER_INDEX_JSON);
        System.out.println(ASSIGNMENT_INDEX_JSON);
        System.out.println(COMMENT_HISTORY_INDEX_JSON);
        System.out.println(DATUM_ATTACHMENT_PIPELINE_ID);

    }

}
