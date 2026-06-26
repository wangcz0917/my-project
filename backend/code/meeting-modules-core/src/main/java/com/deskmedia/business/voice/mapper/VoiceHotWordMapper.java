package com.deskmedia.business.voice.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.deskmedia.base.BaseMapper;
import com.deskmedia.business.voice.entity.VoiceHotWord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Mapper
public interface VoiceHotWordMapper extends BaseMapper<VoiceHotWord> {

    IPage<VoiceHotWord> findVoiceHotWordPage(IPage<VoiceHotWord> page, @Param("search") String search);


    /**
     * 更新为禁用
     *
     * @param disableStatus
     * @param enableStatus
     * @return void
     * @author chenjiacheng
     * @since 2020/9/7 14:07
     */
    void updateVoiceHotWordDisable(@Param("disableStatus") Integer disableStatus, @Param("enableStatus") Integer enableStatus);

    List<String> findHotWordRealidByids(@Param("ids") List<String> ids);

}
