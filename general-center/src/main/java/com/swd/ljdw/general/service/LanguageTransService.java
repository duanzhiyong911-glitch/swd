package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.general.entity.dto.AddOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.GetOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.UpdateOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.req.DeleteLanguageTrans;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;

import java.util.List;
import java.util.Map;

public interface LanguageTransService {

    void save(LanguageTransDto languageTrans);

    void update(LanguageTransDto languageTrans);

    void delete(DeleteLanguageTrans languageTrans);

    void refreshCacheByLang(List<String> langList);

    void refreshCacheByCode(List<Integer> codeList);

    String getCache(String type, String lang, Integer code);

    IPage<LanguageTrans> getOrderTransPage(GetOrderTransReqDto dto);

    Integer addOrderTrans(AddOrderTransReqDto dto);

    List<LanguageTrans> getOrderTransCodeByCn(String cn);

    void deleteOrderTrans(Long id);

    void updateOrderTrans(UpdateOrderTransReqDto dto);

    String translate(String type, Integer code, String lang);

    Map<Integer,String> translate(String type, List<Integer> keys, String lang);

    String translate(TranslationTypeEnum type, Integer code, String lang);

    Map<Integer,String> translate(TranslationTypeEnum type, List<Integer> keys, String lang);
    /**
     * 时间翻译
     * @param time 时间
     * @param lang 语言
     * @return 时间翻译值
     */
    String getDateTimeString(Integer time, String lang);

    Map<String,String> translate(List<String> keys, String lang);

    /**
     * 告警类型翻译
     */
    String transAlarmType(Integer alarmType, String lang);

    /**
     * 告警类型翻译
     */
    List<LanguageTrans> getAll();

    LanguageTransVo getLanguageByCode(RemoteGetLanguageByCodeReqDto reqDto);

    List<LanguageTransVo> getLanguageByCodes(RemoteGetLanguageByCodeReqDto reqDto);
}
