package com.deskmedia.enumer;


import com.deskmedia.base.BaseEnum;

/**
 * 热词类型
 * @author chenjiacheng
 * @since 2020/9/2 11:34
 */
public enum VoiceHotWordType implements BaseEnum<String, Integer> {

	generic(1, "通用热词"),
	classes(2, "类热词"),
	;

	Integer value;
	String name;

	VoiceHotWordType(Integer value, String name) {
		this.value = value;
		this.name = name;
	}

	@Override
	public Integer getValue() {
		return value;
	}

	@Override
	public VoiceHotWordType setValue(Integer value) {
		this.value = value;
		return this;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public VoiceHotWordType setName(String name) {
		this.name = name;
		return this;
	}
}
