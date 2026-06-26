/**
 * Copyright 2020 bejson.com
 */
package com.deskmedia.dto.message.messagequeue;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.experimental.Accessors;

/**
 * Auto-generated: 2020-08-03 11:30:32
 *
 * @author bejson.com (i@bejson.com)
 * @website http://www.bejson.com/java2pojo/
 */
@lombok.Data
@Accessors(chain = true)
public class VoiceData {

	@JSONField(name = "DataMarking")
	private String dataMarking;

	@JSONField(name = "DataContent")
	private String dataContent;

}