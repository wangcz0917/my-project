package com.deskmedia.business.voice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseService;
import com.deskmedia.business.voice.entity.VoiceHotWord;


import java.util.List;

public interface VoiceHotWordService extends BaseService<VoiceHotWord> {


	IPage<VoiceHotWord> findVoiceHotWordPage(int pageNo, int pageSize, String search);

	/**
	 * 批量删除热词
	 * @author chenjiacheng
	 * @since 2020/9/2 11:25
	 * @param ids
	 * @return void
	 */
	void deleteVoiceHotWordIds(List<String> ids);


	/**
	 * 获取当前启用的热词
	 * @author chenjiacheng
	 * @since 2020/9/7 10:05
	 */
	VoiceHotWord findEnableHotWord();


	/**
	 * 获取所有热词真实ID
	 */
	List<String> findHotWordRealidByids(List<String> ids);


	/**
	 * 保存热词
	 * @author chenjiacheng
	 * @since 2020/9/7 14:02
	 * @param voiceHotWord
	 * @return void
	 */
	void saveVoiceHotWord(VoiceHotWord voiceHotWord);

	/**
	 * 切换热词
	 * @author chenjiacheng
	 * @since 2020/9/7 14:00
	 * @param voiceHotWord
	 * @return void
	 */
	void updateSwitchingVoiceHotWord(VoiceHotWord voiceHotWord);

}
