package com.swd.ljdw.general.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.general.entity.dto.res.SysDictTreeResDto;
import com.swd.ljdw.general.entity.po.SysDict;
import com.swd.ljdw.general.mapper.core.SysDictMapper;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.SysDictService;
import com.swd.ljdw.general.util.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
* @author 20438
* @description 针对表【sys_dict(系统字典表)】的数据库操作Service实现
* @createDate 2025-11-24 13:43:03
*/
@Slf4j
@Service
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDict> implements SysDictService{

    @Autowired
    private RedisUtils redisUtils;

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public List<SysDictTreeResDto> getDictTree(String groupCode, String lang) {
        String cacheKey = RedisConstant.getSysDictGroupCacheKey(groupCode, lang);
        Object cacheValue = redisUtils.get(cacheKey);
        if (cacheValue instanceof String && StringUtils.isNotBlank((String) cacheValue)) {
            return JSON.parseArray((String) cacheValue, SysDictTreeResDto.class);
        }
        List<SysDict> dictList = baseMapper.selectByGroupCode(groupCode);
        if (CollectionUtils.isEmpty(dictList)) {
            redisUtils.set(cacheKey, JSON.toJSONString(Collections.emptyList()), RedisConstant.REDIS_EXPIRE_24_HOURS);
            return Collections.emptyList();
        }

        Map<Integer, String> transMap = buildTransMap(dictList, lang);
        Map<Long, SysDictTreeResDto> nodeMap = dictList.stream()
                .collect(Collectors.toMap(SysDict::getId,
                        dict -> convert(dict, transMap),
                        (left, right) -> left,
                        LinkedHashMap::new));

        // 组建树结构
        List<SysDictTreeResDto> roots = new ArrayList<>();
        for (SysDictTreeResDto node : nodeMap.values()) {
            Long parentId = node.getParentId();
            if (parentId == null || parentId <= 0 || !nodeMap.containsKey(parentId)) {
                roots.add(node);
            } else {
                nodeMap.get(parentId).getChildren().add(node);
            }
        }
        roots.sort(buildDictComparator());
        roots.forEach(this::sortChildren);
        redisUtils.set(cacheKey, JSON.toJSONString(roots), RedisConstant.REDIS_EXPIRE_24_HOURS);
        return roots;
    }

    @Override
    public List<SysDictTreeResDto> getDictChildren(String groupCode, String code, String lang) {
        String cacheKey = RedisConstant.getSysDictCodeCacheKey(code, lang);
        Object cacheValue = redisUtils.get(cacheKey);
        if (cacheValue instanceof String && StringUtils.isNotBlank((String) cacheValue)) {
            return JSON.parseArray((String) cacheValue, SysDictTreeResDto.class);
        }
        List<SysDict> children = baseMapper.selectChildrenByGroupAndCode(groupCode, code);
        if (CollectionUtils.isEmpty(children)) {
            redisUtils.set(cacheKey, JSON.toJSONString(Collections.emptyList()), RedisConstant.REDIS_EXPIRE_24_HOURS);
            return Collections.emptyList();
        }
        Map<Integer, String> transMap = buildTransMap(children, lang);
        List<SysDictTreeResDto> result = children.stream()
                .map(child -> convert(child, transMap))
                .collect(Collectors.toList());
        redisUtils.set(cacheKey, JSON.toJSONString(result), RedisConstant.REDIS_EXPIRE_24_HOURS);
        return result;
    }

    private Map<Integer, String> buildTransMap(List<SysDict> dictList, String lang) {
        List<Integer> codes = dictList.stream()
                .map(SysDict::getTransCode)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(codes)) {
            return Collections.emptyMap();
        }
        try {
            return languageTransService.translate(TranslationTypeEnum.DICT, codes, lang);
        } catch (Exception ex) {
            log.warn("SysDict translate error, codes:{}, lang:{}, msg:{}", codes, lang, ex.getMessage());
            return Collections.emptyMap();
        }
    }

    private SysDictTreeResDto convert(SysDict dict, Map<Integer, String> transMap) {
        SysDictTreeResDto dto = new SysDictTreeResDto();
        BeanUtils.copyProperties(dict, dto);
        dto.setTransName(transMap.get(dict.getTransCode()));
        return dto;
    }

    private void sortChildren(SysDictTreeResDto node) {
        if (CollectionUtils.isEmpty(node.getChildren())) {
            return;
        }
        node.getChildren().sort(buildDictComparator());
        node.getChildren().forEach(this::sortChildren);
    }

    private Comparator<SysDictTreeResDto> buildDictComparator() {
        return Comparator
                .comparing(SysDictTreeResDto::getSort, Comparator.nullsLast(Integer::compareTo))
                .thenComparing(SysDictTreeResDto::getId, Comparator.nullsLast(Long::compareTo));
    }
}