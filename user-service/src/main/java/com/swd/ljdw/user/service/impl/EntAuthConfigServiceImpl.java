package com.swd.ljdw.user.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.convertor.EntAuthConfigConvertor;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigInsertReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigSearchReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigUpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;
import com.swd.ljdw.user.entity.pojo.EntAuthConfig;
import com.swd.ljdw.user.mapper.core.EntAuthConfigMapper;
import com.swd.ljdw.user.service.EnterpriseService;
import com.swd.ljdw.user.service.EntAuthConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:00
 */
@Service
public class EntAuthConfigServiceImpl implements EntAuthConfigService {

    @Autowired
    private EntAuthConfigMapper entAuthConfigMapper;
    @Autowired
    private EnterpriseService enterpriseService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(EntAuthConfigInsertReqDto entAuthConfigInsertReqDto) {
        EntAuthConfig entAuthConfig = entAuthConfigMapper.getByEntId(entAuthConfigInsertReqDto.getEntId());
        if (Objects.nonNull(entAuthConfig)) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
        entAuthConfig = EntAuthConfigConvertor.INSTANCE.formEntAuthConfigInsertReqDto(entAuthConfigInsertReqDto);
        try {
            if (StringUtils.isNotBlank(entAuthConfig.getRemark()) && entAuthConfig.getRemark().length() > BatchLimitConstant.MAX_COUNT_200){
                throw new BaseException("10081", "30003", "最多可输入200个字符", null);
            }
            entAuthConfigMapper.insert(entAuthConfig);
        } catch (DuplicateKeyException duplicateKeyException) {
            throw new BaseException(DetailedErrorType.DATA_ALREADY_EXISTS);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(EntAuthConfigUpdateReqDto entAuthConfigUpdateReqDto) {
        EntAuthConfig entAuthConfig = EntAuthConfigConvertor.INSTANCE.fromEntAuthConfigUpdateReqDto(entAuthConfigUpdateReqDto);
        if (StringUtils.isNotBlank(entAuthConfig.getRemark()) && entAuthConfig.getRemark().length() > BatchLimitConstant.MAX_COUNT_200){
            throw new BaseException("10081", "30003", "最多可输入200个字符", null);
        }
        entAuthConfigMapper.update(entAuthConfig);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        entAuthConfigMapper.deleteById(id);
    }

    @Override
    public IPage<EntAuthConfigResDto> getListByCondition(EntAuthConfigSearchReqDto entAuthConfigDTO) {
        EntAuthConfig entAuthConfig = EntAuthConfigConvertor.INSTANCE.fromEntAuthConfigSearchReqDto(entAuthConfigDTO);
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
        entAuthConfig.setEntId(Objects.isNull(entAuthConfig.getEntId())?tokenUser.getEntId():entAuthConfig.getEntId());
        return entAuthConfigMapper.getListByCondition(Page.of(entAuthConfigDTO.getPageIndex(), entAuthConfigDTO.getPageSize()), entAuthConfig);
    }

    @Override
    public EntAuthConfigResDto getByEntId(Long entId) {
        //获取所有父级id（包含自己）
        List<Long> entIdList = enterpriseService.getEntIdListParentLink(entId);
        List<EntAuthConfigResDto> resDtoList = entAuthConfigMapper.getByEntIdList(entIdList);
        Map<Long, EntAuthConfigResDto> entAuthConfigResDtoMap = resDtoList.stream()
                .collect(Collectors.toMap(EntAuthConfigResDto::getEntId, Function.identity(), (oldVal, newVal) -> oldVal));
        Collections.reverse(entIdList);
        EntAuthConfigResDto entAuthConfigResDto = null;
        for (Long id : entIdList) {
            entAuthConfigResDto = entAuthConfigResDtoMap.get(id);
            if (Objects.isNull(entAuthConfigResDto)) {
                continue;
            }
            //自身有设置配置项则直接返回
            if (Objects.equals(entId, id)) {
                break;
            }
            //上级有设置配置项但不包含下级的话，该客户也拿不到
            if (!entAuthConfigResDto.getIsChild()) {
                entAuthConfigResDto = null;
            }
            break;
        }
        return entAuthConfigResDto;
    }

}
