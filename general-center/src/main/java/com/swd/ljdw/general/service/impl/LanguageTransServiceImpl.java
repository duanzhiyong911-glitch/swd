package com.swd.ljdw.general.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.map.CaseInsensitiveMap;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.swd.ljdw.api.pojo.general.LanguageTransVo;
import com.swd.ljdw.api.pojo.general.RemoteGetLanguageByCodeReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.service.translation.TranslationReader;
import com.swd.ljdw.commons.util.NormalizeTransUtil;
import com.swd.ljdw.general.constant.translate.DurationTranslation;
import com.swd.ljdw.general.convertor.LanguageTransConvertor;
import com.swd.ljdw.general.entity.dto.AddOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.GetOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.UpdateOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.mid.LangTransDto;
import com.swd.ljdw.general.entity.dto.req.DeleteLanguageTrans;
import com.swd.ljdw.general.entity.dto.req.LanguageTransDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import com.swd.ljdw.general.entity.pojo.CommonLocalCacheUpdateMqMsg;
import com.swd.ljdw.general.mapper.core.LanguageTransMapper;
import com.swd.ljdw.general.schedule.LanguageTransCacheJob;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.service.TranslationWriter;
import com.swd.ljdw.general.service.mq.MQProducer;
import com.swd.ljdw.general.util.RedisUtils;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class LanguageTransServiceImpl implements LanguageTransService {

    private static final int DAY = 24 * 60 * 60;
    private static final int HOUR = 60 * 60;
    private static final int MIN = 60;

    @Autowired
    private LanguageTransMapper languageTransMapper;
    @Autowired
    private TranslationWriter translationWriter;
    @Autowired
    private TranslationReader translationReader;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RedisService redisService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(LanguageTransDto languageTrans) {
        int affected = languageTransMapper.save(LanguageTransConvertor.INSTANCE.fromDto(languageTrans));
        if (affected > 0) {
            translationWriter.save(languageTrans);
        }

        CommonLocalCacheUpdateMqMsg<Integer> mqMsg = new CommonLocalCacheUpdateMqMsg<>();
        mqMsg.setOperateType(CommonLocalCacheUpdateMqMsg.OperateEnum.INSERT);
        mqMsg.setOperateTable(CommonLocalCacheUpdateMqMsg.OperateTable.LANGUAGE_TRANS);
        mqMsg.setData(languageTrans.getCode());
        mqProducer.send(RocketMQConstant.TOPIC_LOCAL_CACHE_UPDATE_OR_INSERT, JSON.toJSONString(mqMsg));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(LanguageTransDto languageTrans) {
        if(Objects.isNull(languageTrans)
                || Objects.isNull(languageTrans.getCode())
                || Objects.isNull(languageTrans.getType())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        int affected = languageTransMapper.update(LanguageTransConvertor.INSTANCE.fromDto(languageTrans));
        if (affected > 0) {
            translationWriter.save(languageTrans);
        }

        CommonLocalCacheUpdateMqMsg<Integer> mqMsg = new CommonLocalCacheUpdateMqMsg<>();
        mqMsg.setOperateType(CommonLocalCacheUpdateMqMsg.OperateEnum.UPDATE);
        mqMsg.setOperateTable(CommonLocalCacheUpdateMqMsg.OperateTable.LANGUAGE_TRANS);
        mqMsg.setData(languageTrans.getCode());
        mqProducer.send(RocketMQConstant.TOPIC_LOCAL_CACHE_UPDATE_OR_INSERT, JSON.toJSONString(mqMsg));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(DeleteLanguageTrans languageTrans) {
        if(Objects.isNull(languageTrans)
                || Objects.isNull(languageTrans.getCode())
                || Objects.isNull(languageTrans.getType())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        String type = languageTrans.getType();
        Integer code = languageTrans.getCode();
        languageTransMapper.delete(type, code);
        translationWriter.delete(type, code);
    }

    @Override
    public void refreshCacheByLang(List<String> langList) {
        if (CollectionUtils.isEmpty(langList)) {
            langList = Arrays.stream(LangEnum.values())
                    .map(LangEnum::getNormalizeLang)
                    .collect(Collectors.toList());
        } else {
            filterLang(langList);
        }

        langList.stream().parallel()
                .forEach(this::refreshCacheByLang);
    }

    private void filterLang(List<String> langList) {
        langList.removeIf(lang -> Arrays.stream(LangEnum.values())
                                        .noneMatch(langEnum -> Objects.equals(lang, langEnum.getNormalizeLang())));
    }

    private void refreshCacheByLang(String lang) {
        // 目前翻译数量不多，且只查询编码、类型和具体翻译，暂不分页查询
        List<LangTransDto> langTransDtoList = languageTransMapper.getAllByLang(lang);
        translationWriter.refreshCacheByLang(lang, langTransDtoList);
    }

    @Override
    public void refreshCacheByCode(List<Integer> codeList) {
        if (CollectionUtils.isEmpty(codeList)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }

        List<LanguageTrans> languageTransList = languageTransMapper.getByCodes(codeList);
        log.info("refreshCacheByCode languageTransList:{}", languageTransList);
        translationWriter.refreshCacheByCode(languageTransList);
    }

    @Override
    public String getCache(String type, String lang, Integer code) {
        String codeStr = Objects.toString(code);
        Map<String, String> translate = translationReader.translate(type, Collections.singletonList(codeStr), lang);
        return translate.get(codeStr);
    }

    @Override
    public IPage<LanguageTrans> getOrderTransPage(GetOrderTransReqDto dto) {
        return languageTransMapper.getOrderTransPage(Page.of(dto.getPageIndex(), dto.getPageSize()), dto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer addOrderTrans(AddOrderTransReqDto dto) {
        LanguageTrans languageTrans = LanguageTransConvertor.INSTANCE.fromAddOrderTransReqDto(dto);
        languageTrans.setType(TranslationTypeEnum.COMMAND.getType());
        languageTrans.setCode(getNextOrderTransCode());
        languageTransMapper.addOrderTrans(languageTrans);
        if (languageTransMapper.countByTrans(languageTrans) > 1) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        return languageTrans.getCode();
    }

    private Integer getNextOrderTransCode() {
        Long nextOrderTransCode = redisUtils.getNextOrderTransCode();
        if (nextOrderTransCode == 1) {
            Integer max = languageTransMapper.getMaxOrderTransCode();
            if (Objects.nonNull(max)) {
                nextOrderTransCode = max + 1L;
                redisUtils.setNextOrderTransCode(nextOrderTransCode);
            }
        }
        return Math.toIntExact(nextOrderTransCode);
    }

    @Override
    public List<LanguageTrans> getOrderTransCodeByCn(String cn) {
        return languageTransMapper.getOrderTransCodeByCn(cn);
    }

    @Override
    public void deleteOrderTrans(Long id) {
        languageTransMapper.deleteOrderTrans(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateOrderTrans(UpdateOrderTransReqDto dto) {
        LanguageTrans languageTrans = LanguageTransConvertor.INSTANCE.fromUpdateOrderTransReqDto(dto);
        languageTrans.setType(TranslationTypeEnum.COMMAND.getType());
        languageTransMapper.updateOrderTrans(languageTrans);
        if (languageTransMapper.countByTrans(languageTrans) > 1) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
    }

    private String translate(String type, String code, String lang) {
        return translationReader.translate(type, Collections.singletonList(code), lang)
                .get(code);
    }

    @Override
    public String translate(String type, Integer code, String lang) {
        return translate(type, Objects.toString(code), lang);
    }

    @Override
    public Map<Integer, String> translate(String type, List<Integer> keys, String lang) {
        keys = keys.stream().filter(key->Objects.nonNull(key)).collect(Collectors.toList());
        RemoteGetLanguageByCodeReqDto reqDto = new RemoteGetLanguageByCodeReqDto();
        reqDto.setCodes(keys);
        reqDto.setLang(lang);
        List<LanguageTransVo> languages = languageTransService.getLanguageByCodes(reqDto);
        if (languages.size() != keys.size()){
            log.error("translate keys:{}, languages:{}", keys, JSON.toJSONString(languages));
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        Map<Integer, String> translateMap = Maps.newHashMap();
        languages.stream().forEach(language->{
            translateMap.put(language.getCode(), language.getTrans());
        });
        return translateMap;
    }

    @Override
    public Map<String,String> translate(List<String> keys, String lang){
        if(CollUtil.isEmpty(keys)){
            return new HashMap<>();
        }
        lang = LangConstant.getTransLanCode(lang);

        Map<String, Map<String, String>> langMaps = redisService.getByHashIdsSlave(Lists.newArrayList(RedisConstant.LANG_TRANS), keys);
        Map<String, String> map = langMaps.get(RedisConstant.LANG_TRANS);
        // 忽略大小写
        CaseInsensitiveMap<String, String> caseInsensitiveMap = new CaseInsensitiveMap<>(map);

        Map<String,String> result = new HashMap<>();
        for (String key : keys) {
            String langStr = caseInsensitiveMap.get(key);
            if(StringUtil.isBlank(langStr)){
                result.put(key, key);
                continue;
            }
            String value = JSONObject.parseObject(langStr).getString(lang);
            if(StringUtil.isBlank(value)){
                result.put(key, key);
                continue;
            }
            result.put(key, value);
        }
        return result;
    }

    @Override
    public String getDateTimeString(Integer time, String lang) {
        Map<Integer, String> translate = translate(DurationTranslation.TRANS_TYPE.getType(), DurationTranslation.TRANS_CODE_LIST, lang);
        String dayTrans = translate.get(DurationTranslation.DAY.getTransCode());
        String hourTrans = translate.get(DurationTranslation.HOUR.getTransCode());
        String minuteTrans = translate.get(DurationTranslation.MINUTE.getTransCode());
        String secondTrans = translate.get(DurationTranslation.SECOND.getTransCode());

        StringBuilder result = new StringBuilder();

        Integer days,hours,mins,secs;
        if (time / DAY > 0) {
            days = time / DAY;
            hours = (time - DAY * days) / HOUR;
            mins = (time - DAY * days - hours * HOUR) / MIN;
            secs = time - DAY * days - hours * HOUR - MIN * mins;
            //D 天数 、 H 时  、 M 分、S 秒
            result.append(days).append(dayTrans)
                    .append(hours).append(hourTrans)
                    .append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else if (time / HOUR > 0) {
            hours = time / HOUR;
            mins = (time - hours * HOUR) / MIN;
            secs = time - HOUR * hours - MIN * mins;

            result.append(hours).append(hourTrans)
                    .append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else if (time / MIN > 0) {
            mins = time / MIN;
            secs = time - MIN * mins;

            result.append(mins).append(minuteTrans)
                    .append(secs).append(secondTrans);
        } else {
            secs = time;
            if (secs<0) {
                secs =0;
            }
            result.append(secs).append(secondTrans);
        }

        return result.toString();
    }

    @Override
    public String translate(TranslationTypeEnum type, Integer code, String lang) {
        return translate(type.getType(), code, lang);
    }

    @Override
    public Map<Integer, String> translate(TranslationTypeEnum type, List<Integer> keys, String lang) {
        return translate(type.getType(), keys, lang);
    }

    @Override
    public String transAlarmType(Integer alarmType, String lang) {
        Integer tranCode = AlarmTypeEnum.ALARM_TYPE_TRANS.get(alarmType);
        return translate(AlarmTypeEnum.TRANS_TYPE, tranCode, lang);
    }

    @Override
    public List<LanguageTrans> getAll() {
        return languageTransMapper.getAll();
    }

    @Override
    public LanguageTransVo getLanguageByCode(RemoteGetLanguageByCodeReqDto reqDto) {
        String lang = NormalizeTransUtil.normalizeLang(reqDto.getLang());
        if (CollectionUtils.isEmpty(reqDto.getCodes())||StringUtils.isBlank(lang)){
            return null;
        }
        LanguageTrans languageTrans = LanguageTransCacheJob.getLanguageTransByCode(reqDto.getCodes().get(0));
        if (Objects.isNull(languageTrans)){
            // 从数据库查询
            List<LanguageTrans> languageTransList = languageTransMapper.getByCodes(reqDto.getCodes());
            if (CollectionUtils.isEmpty(languageTransList)){
                return null;
            }
            languageTrans = languageTransList.get(0);
            LanguageTransCacheJob.addLanguageTransCache(reqDto.getCodes().get(0), languageTrans);
        }
        String trans = getLanguageTrans(languageTrans, lang);
        return  LanguageTransVo
                        .builder()
                        .code(languageTrans.getCode())
                        .trans(trans).build();
    }

    @Override
    public List<LanguageTransVo> getLanguageByCodes(RemoteGetLanguageByCodeReqDto reqDto) {
        String lang = NormalizeTransUtil.normalizeLang(reqDto.getLang());
        if (CollectionUtils.isEmpty(reqDto.getCodes())||StringUtils.isBlank(lang)){
            log.warn("getLanguageByCodes error, reqDto:{}", JSON.toJSONString(reqDto));
            return Collections.emptyList();
        }
        List<LanguageTrans> languageTrans = LanguageTransCacheJob.getLanguageTransByCodes(reqDto.getCodes());
        if (CollectionUtils.isEmpty(languageTrans)){
            // 从数据库查询
            languageTrans = languageTransMapper.getByCodes(reqDto.getCodes());
            if (CollectionUtils.isEmpty(languageTrans)){
                log.warn("getLanguageByCodes error, reqDto:{}", JSON.toJSONString(reqDto));
                return Collections.emptyList();
            } else {
                for (LanguageTrans trans : languageTrans) {
                    LanguageTransCacheJob.addLanguageTransCache(trans.getCode(), trans);
                }
            }
        } else if (languageTrans.size() != reqDto.getCodes().size()){
            List<Integer> selectCode = languageTrans.stream().map(LanguageTrans::getCode).distinct().collect(Collectors.toList());
            List<Integer> notExitCacheCode = reqDto.getCodes().stream()
                    .filter(code -> !selectCode.contains(code))
                    .distinct()
                    .collect(Collectors.toList());
            List<LanguageTrans> notExitCachelLang = languageTransMapper.getByCodes(notExitCacheCode);
            if (CollectionUtils.isNotEmpty(notExitCachelLang)){
                languageTrans.addAll(notExitCachelLang);
                for (LanguageTrans trans : notExitCachelLang) {
                    LanguageTransCacheJob.addLanguageTransCache(trans.getCode(), trans);
                }
            }
        }
        List<LanguageTransVo> voList = Lists.newArrayList();
        for (LanguageTrans languageTran : languageTrans) {
            String trans = getLanguageTrans(languageTran, lang);
            voList.add(LanguageTransVo.builder().code(languageTran.getCode()).trans(trans).build());
        }
        return voList;
    }

    private String getLanguageTrans(LanguageTrans languageTran, String lang) {
        String trans = "";
        if (Objects.equals(lang, "en")){
            trans = languageTran.getEn();
        } else if (Objects.equals(lang, "cn")){
            trans = languageTran.getCn();
        } else if (Objects.equals(lang, "hk")){
            trans = languageTran.getHk();
        } else if (Objects.equals(lang, "ar")){
            trans = languageTran.getAr();
        } else if (Objects.equals(lang, "de")){
            trans = languageTran.getDe();
        } else if (Objects.equals(lang, "es")){
            trans = languageTran.getEs();
        } else if (Objects.equals(lang, "fa")){
            trans = languageTran.getFa();
        } else if (Objects.equals(lang, "fr")){
            trans = languageTran.getFr();
        } else if (Objects.equals(lang, "yn")){
            trans = languageTran.getYn();
        } else if (Objects.equals(lang, "it")){
            trans = languageTran.getIt();
        } else if (Objects.equals(lang, "pt")){
            trans = languageTran.getPt();
        } else if (Objects.equals(lang, "ru")){
            trans = languageTran.getRu();
        } else if (Objects.equals(lang, "vi")){
            trans = languageTran.getVi();
        } else if (Objects.equals(lang, "bn")){
            trans = languageTran.getBn();
        } else if (Objects.equals(lang, "he")){
            trans = languageTran.getHe();
        } else if (Objects.equals(lang, "nl")){
            trans = languageTran.getNl();
        } else if (Objects.equals(lang, "tr")){
            trans = languageTran.getTr();
        } else if (Objects.equals(lang, "pl")){
            trans = languageTran.getPl();
        } else if (Objects.equals(lang, "mn")){
            trans = languageTran.getMn();
        } else if (Objects.equals(lang, "geo")){
            trans = languageTran.getGeo();
        } else if (Objects.equals(lang, "hindi")){
            trans = languageTran.getHindi();
        } else if (Objects.equals(lang, "ro")){
            trans = languageTran.getRo();
        } else if (Objects.equals(lang, "sq")){
            trans = languageTran.getSq();
        } else if (Objects.equals(lang, "lo")){
            trans = languageTran.getLo();
        } else if (Objects.equals(lang, "am")){
            trans = languageTran.getAm();
        }
        else if (Objects.equals(lang, "ja")){
            trans = languageTran.getJa();
        }else if (Objects.equals(lang, "ko")){
            trans = languageTran.getKo();
        }else if (Objects.equals(lang, "my")){
            trans = languageTran.getMy();
        }else if (Objects.equals(lang, "no")){
            trans = languageTran.getNo();
        }else if (Objects.equals(lang, "th")){
            trans = languageTran.getTh();
        }
        return trans;
    }
}
