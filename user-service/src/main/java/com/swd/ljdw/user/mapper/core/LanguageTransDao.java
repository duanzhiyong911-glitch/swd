package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.LangTrans;
import com.swd.ljdw.user.entity.pojo.LanguageTrans;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface LanguageTransDao {
    void save(LanguageTrans languageTrans);

    void update(LanguageTrans languageTrans);

    void updateSingle(@Param("id") Long id, @Param("language") String language, @Param("text") String text);

    List<LanguageTrans> findByEnOrCn(String value);


    String findByCn(@Param("yu")String yu,@Param("value") String value);

    /**
     * 根据翻译编码列表批量查询翻译列表
     * @param langCode 语言编码
     * @param codes 翻译编码列表
     * @return 翻译列表
     */
    List<LangTrans> findByCodes(@Param("langCode") String langCode, @Param("codes") List<String> codes);

    List<LanguageTrans> findAll();

    void delete(Long id);

    List<LanguageTrans> findAllByType(@Param("type")int type);

    List<LangTrans> findByIdsAndType(@Param("langCode") String langCode, @Param("ids") List<Long> ids,@Param("type")int type);
}
