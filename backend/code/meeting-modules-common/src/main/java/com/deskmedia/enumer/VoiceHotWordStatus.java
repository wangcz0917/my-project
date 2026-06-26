package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * 热词状态
 * @author chenjiacheng
 * @since 2020/9/2 11:34
 */
public enum VoiceHotWordStatus implements BaseEnum<String, Integer> {

	disable(0, "禁用"),
	enable(1, "启用"),
	;

	Integer value;
	String name;

	VoiceHotWordStatus(Integer value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public Integer getValue() {
		return value;
	}

	@Override
	public VoiceHotWordStatus setValue(Integer value) {
		this.value = value;
		return this;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public VoiceHotWordStatus setName(String name) {
		this.name = name;
		return this;
	}
}
