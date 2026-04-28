package com.swd.ljdw.function.pack.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.function.pack.UpdateChildEntVersionReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.function.pack.convertor.VersionAgentConfigDetailConvertor;
import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.UpdateVersionAgentConfigDetailDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionAgentConfigDetailDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.*;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfig;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;
import com.swd.ljdw.function.pack.entity.po.VersionPeriod;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.PeriodAndAgentDetailVO;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigVO;
import com.swd.ljdw.function.pack.mapper.core.VersionAgentConfigDetailMapper;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.mapper.core.VersionAgentConfigMapper;
import com.swd.ljdw.function.pack.service.VersionAgentConfigDetailService;
import com.swd.ljdw.function.pack.service.VersionAgentConfigService;
import com.swd.ljdw.function.pack.service.VersionPeriodService;
import com.swd.ljdw.function.pack.service.VersionService;
import com.swd.ljdw.function.pack.service.feign.EnterpriseService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import com.swd.ljdw.function.pack.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Slf4j
@Service
public class VersionAgentConfigServiceImpl extends ServiceImpl<VersionAgentConfigMapper, VersionAgentConfig> implements VersionAgentConfigService {

    @Autowired
    private VersionAgentConfigMapper versionAgentConfigMapper;
    @Autowired
    @Lazy
    private VersionService versionService;
    @Autowired
    private VersionPeriodService versionPeriodService;
    @Autowired
    private VersionAgentConfigDetailService versionAgentConfigDetailService;
    @Autowired
    private EnterpriseService enterpriseService;
    @Autowired
    private VersionAgentConfigDetailMapper versionAgentConfigDetailMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(VersionAgentConfigSaveDTO reqDto) {
        List<EnterpriseDTO> enterpriseDTOList = enterpriseService.getParentEntListById(reqDto.getEntId());
        if (CollUtil.isEmpty(enterpriseDTOList)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        VersionVO versionVO = versionService.queryById(reqDto.getVersionId());
        if (Objects.isNull(versionVO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 父级版本周期代理价
        Map<Long, BigDecimal> parentAgentPriceMap = new HashMap<>();
        enterpriseDTOList.forEach(enterprise -> {
            LambdaQueryWrapper<VersionAgentConfig> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(VersionAgentConfig::getEntId, enterprise.getEntId());
            queryWrapper.eq(VersionAgentConfig::getVersionId, versionVO.getVersionId());
            queryWrapper.eq(VersionAgentConfig::getDeleted, 0);
            // 判断是否存在该记录
            VersionAgentConfig dbAgentConfig = versionAgentConfigMapper.selectOne(queryWrapper);
            if (Objects.isNull(dbAgentConfig)) {
                // 企业等级限制标识，超过3级的则该企业的代理价设置为其上级的代理价
                boolean entLevelLimit = false;
//                if (enterprise.getEntLevel() > 3) {
//                    entLevelLimit = true;
//                }
                insertVersionAgentConfig(enterprise, versionVO, reqDto.getAgentConfigDetailSaveDTOs(), entLevelLimit, parentAgentPriceMap);
            } else {
                LambdaQueryWrapper<VersionAgentConfigDetail> detailQuery = new LambdaQueryWrapper<>();
                detailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, dbAgentConfig.getId());
                List<VersionAgentConfigDetail> agentConfigDetails = versionAgentConfigDetailService.list(detailQuery);
                Map<Long, BigDecimal> agentPriceMap = agentConfigDetails.stream()
                        .collect(Collectors.toMap(VersionAgentConfigDetail::getPeriodId, VersionAgentConfigDetail::getAgentPrice));
                for (VersionAgentConfigDetailSaveDTO detail : reqDto.getAgentConfigDetailSaveDTOs()) {
                    Long periodId = detail.getPeriodId();
                    BigDecimal agentPrice = detail.getAgentPrice();
                    BigDecimal dbAgentPrice = agentPriceMap.get(periodId);
                    BigDecimal parentAgentPrice = parentAgentPriceMap.get(periodId);
                    if (Objects.isNull(parentAgentPrice)) {
                        parentAgentPrice = dbAgentPrice;
                    }
                    parentAgentPriceMap.put(periodId, dbAgentPrice);
                    // 判断当前创建代理的代理价是否大于父级代理商的代理价
                    if (agentPrice.compareTo(parentAgentPrice) < 0) {
                        throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
                    }
                    log.warn("已设置企业版本周期的代理配置，企业id：{}，版本id：{}，周期id：{}", enterprise.getEntId(), versionVO.getVersionId(), periodId);
                }
            }
        });
    }

    private void insertVersionAgentConfig(EnterpriseDTO enterpriseDTO, VersionVO versionVO, List<VersionAgentConfigDetailSaveDTO> agentConfigDetailSaveDTOs,
                                          boolean entLevelLimit, Map<Long, BigDecimal> parentAgentPriceMap) {
        // 新增版本代理配置
        VersionAgentConfig agentConfig = new VersionAgentConfig();
        agentConfig.setEntId(enterpriseDTO.getEntId());
        agentConfig.setEntType(enterpriseDTO.getEntType());
        agentConfig.setEntName(enterpriseDTO.getEntName());
        agentConfig.setEntParentId(enterpriseDTO.getParentId());
        agentConfig.setVersionId(versionVO.getVersionId());
        agentConfig.setEntLevel(enterpriseDTO.getEntLevel());
        versionAgentConfigMapper.insert(agentConfig);
        // 新增版本代理配置详情
        List<VersionAgentConfigDetail> agentConfigDetails = new ArrayList<>();
        agentConfigDetailSaveDTOs.forEach(val -> {
            VersionAgentConfigDetail agentConfigDetail = new VersionAgentConfigDetail();
            agentConfigDetail.setVersionAgentConfigId(agentConfig.getId());
            agentConfigDetail.setPeriodId(val.getPeriodId());
            BigDecimal agentPrice = val.getAgentPrice();
//            if (entLevelLimit) {
//                agentPrice = parentAgentPriceMap.get(val.getPeriodId());
//            }
            agentConfigDetail.setAgentPrice(agentPrice);
            agentConfigDetails.add(agentConfigDetail);
        });
        versionAgentConfigDetailService.saveBatch(agentConfigDetails);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(VersionAgentConfigUpdateDTO versionAgentConfigUpdateDTO) {
        VersionAgentConfigVO agentConfig = versionAgentConfigMapper.getByAgentConfigId(versionAgentConfigUpdateDTO.getId());
        if (Objects.isNull(agentConfig)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        EnterpriseDTO enterpriseDTO = enterpriseService.getByEntId(versionAgentConfigUpdateDTO.getEntId());
        if (Objects.isNull(enterpriseDTO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 超过5级的企业不可编辑代理价
        if (enterpriseDTO.getEntLevel() >= 5) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        // 获取自身代理配置详情
        LambdaQueryWrapper<VersionAgentConfigDetail> selfDetailQuery = new LambdaQueryWrapper<>();
        selfDetailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfig.getId());
        List<VersionAgentConfigDetail> selfAgentConfigDetails = versionAgentConfigDetailService.list(selfDetailQuery);
        // 获取上级代理配置
        LambdaQueryWrapper<VersionAgentConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(VersionAgentConfig::getVersionId, agentConfig.getVersionId());
        queryWrapper.eq(VersionAgentConfig::getEntId, agentConfig.getEntParentId());
        VersionAgentConfig parentAgentConfig = versionAgentConfigMapper.selectOne(queryWrapper);
        // 获取上级代理配置详情
        LambdaQueryWrapper<VersionAgentConfigDetail> detailQuery = new LambdaQueryWrapper<>();
        detailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, parentAgentConfig.getId());
        List<VersionAgentConfigDetail> parentAgentConfigDetails = versionAgentConfigDetailService.list(detailQuery);
        // 自身代理配置详情id列表
        List<Long> selfDetailIds = new ArrayList<>();
        // 自身版本周期代理价
        Map<Long, BigDecimal> selfAgentPriceMap = new HashMap<>();
        // 父级版本周期代理价
        Map<Long, BigDecimal> parentAgentPriceMap = parentAgentConfigDetails.stream()
                .collect(Collectors.toMap(VersionAgentConfigDetail::getPeriodId, VersionAgentConfigDetail::getAgentPrice));
        for (VersionAgentConfigDetailUpdateDTO detail : versionAgentConfigUpdateDTO.getAgentConfigDetailUpdateDTOs()) {
            Long periodId = detail.getPeriodId();
            BigDecimal agentPrice = detail.getAgentPrice();
            selfDetailIds.add(detail.getId());
            selfAgentPriceMap.put(periodId, agentPrice);
            BigDecimal parentAgentPrice = parentAgentPriceMap.get(periodId);
            // 判断当前创建代理的代理价是否大于父级代理商的代理价
            if (agentPrice.compareTo(parentAgentPrice) < 0) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
        }

        List<VersionAgentConfigDTO> agentConfigDTOs = new ArrayList<>();
        VersionAgentConfigDTO agentConfigDTO = BeanUtil.copyToEntity(agentConfig, VersionAgentConfigDTO.class);
        agentConfigDTO.setAgentConfigDetailDTOs(BeanUtil.copyToList(selfAgentConfigDetails, VersionAgentConfigDetailDTO.class));
        agentConfigDTOs.add(agentConfigDTO);
        List<VersionAgentConfigDTO> childAgentConfigDTOs = getChildAgentConfigs(agentConfigDTOs, agentConfigDTO);
        // 判断下级是否有低于上级价格
        for (VersionAgentConfigDTO childAgent : childAgentConfigDTOs) {
            List<VersionAgentConfigDetailDTO> childDetailDTOs = childAgent.getAgentConfigDetailDTOs();
            List<VersionAgentConfigDetail> updateDetailList = new ArrayList<>();
            for (VersionAgentConfigDetailDTO childDetailDTO : childDetailDTOs) {
                BigDecimal currentAgentPrice = selfAgentPriceMap.get(childDetailDTO.getPeriodId());
                // 如果下级代理价格小于当前代理价或者则修改下级代理价格
                if (childDetailDTO.getAgentPrice().compareTo(currentAgentPrice) < 0
                        || selfDetailIds.contains(childDetailDTO.getId())) {
                    VersionAgentConfigDetail detail = new VersionAgentConfigDetail();
                    detail.setId(childDetailDTO.getId());
                    detail.setPeriodId(childDetailDTO.getPeriodId());
                    detail.setAgentPrice(currentAgentPrice);
                    updateDetailList.add(detail);
                }
            }
            if (CollUtil.isNotEmpty(updateDetailList)) {
                versionAgentConfigDetailService.updateBatchById(updateDetailList);
            }
        }
    }

    private List<VersionAgentConfigDTO> getChildAgentConfigs(List<VersionAgentConfigDTO> agentConfigDTOs, VersionAgentConfigDTO agentConfig) {
        for (int i = 0; i < agentConfigDTOs.size(); i++) {
            // 获取下级版本代理配置
            LambdaQueryWrapper<VersionAgentConfig> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(VersionAgentConfig::getVersionId, agentConfig.getVersionId());
            queryWrapper.eq(VersionAgentConfig::getEntParentId, agentConfigDTOs.get(i).getEntId());
            List<VersionAgentConfig> childList = versionAgentConfigMapper.selectList(queryWrapper);
            List<VersionAgentConfigDTO> childDTOList = new ArrayList<>();
            for (VersionAgentConfig child : childList) {
                VersionAgentConfigDTO childAgentConfigDTO = BeanUtil.copyToEntity(child, VersionAgentConfigDTO.class);
                // 获取下级版本代理配置关联详情
                LambdaQueryWrapper<VersionAgentConfigDetail> detailQuery = new LambdaQueryWrapper<>();
                detailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, childAgentConfigDTO.getId());
                List<VersionAgentConfigDetail> childDetailList = versionAgentConfigDetailService.list(detailQuery);
                childAgentConfigDTO.setAgentConfigDetailDTOs(BeanUtil.copyToList(childDetailList, VersionAgentConfigDetailDTO.class));
                childDTOList.add(childAgentConfigDTO);
            }
            agentConfigDTOs.addAll(childDTOList);
            getChildAgentConfigs(childDTOList, agentConfigDTOs.get(i));
        }
        return agentConfigDTOs;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteSelfAndChildAgentConfig(VersionAgentConfigDeleteDTO deleteDTO) {
        VersionAgentConfig agentConfig = versionAgentConfigMapper.selectById(deleteDTO.getId());
        if (Objects.isNull(agentConfig)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 逻辑删除该企业所有下级的版本代理配置  t_saas_version_agent_config   t_saas_version_agent_config_detail
        List<EnterpriseDTO> enterpriseDTOList = enterpriseService.getChildEntListById(agentConfig.getEntId());
        List<Long> entIdList = enterpriseDTOList.stream().map(EnterpriseDTO::getEntId).collect(Collectors.toList());
        if (CollUtil.isEmpty(entIdList)) {
            return;
        }
        List<VersionAgentConfigVO> configVOList = versionAgentConfigMapper.getByVersionIdAndEntIds(agentConfig.getVersionId(), entIdList);
        versionAgentConfigMapper.delByVersionIdAndEntIds(agentConfig.getVersionId(),entIdList);
        List<Long> versionAgentConfigIds = configVOList.stream().map(VersionAgentConfigVO::getId).collect(Collectors.toList());
        versionAgentConfigDetailMapper.deleteByVersionAgentConfigId(versionAgentConfigIds);

//        versionAgentConfigDetailService.removeByMap(Collections.singletonMap("version_agent_config_id", agentConfig.getId()));
    }

    @Override
    public VersionAgentConfigVO queryById(Long id) {
        // 获取版本代理配置
        VersionAgentConfigVO agentConfigVO = versionAgentConfigMapper.getByAgentConfigId(id);
        if (Objects.isNull(agentConfigVO)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        List<VersionAgentConfigVO> list = new ArrayList<>();
        list.add(agentConfigVO);
        // 获取版本周期和对应的版本代理配置详情
        getAgentConfigDetails(list);
        return agentConfigVO;
    }

    @Override
    public Page<VersionAgentConfigVO> getList(VersionAgentConfigQueryDTO dto) {
        // 数据总数
        Long totalCount = versionAgentConfigMapper.getCount(dto.getEntId());
        // 分页获取版本代理配置
        List<VersionAgentConfigVO> agentConfigVOList = versionAgentConfigMapper.getPage(dto.getEntId(), dto.getOffset(), dto.getPageSize());
        // 获取版本周期和对应的版本代理配置详情
        this.getAgentConfigDetails(agentConfigVOList);
        // TODO 这个性能消耗很大 获取下级代理链路的版本代理配置
        this.getChildAgentConfigList(agentConfigVOList);
        Page<VersionAgentConfigVO> pageResult = new Page<>(dto.getPageIndex(), dto.getPageSize(), totalCount);
        pageResult.setRecords(agentConfigVOList);
        return pageResult;
    }

    /**
     * 获取版本周期和对应的版本代理配置详情
     */
    private void getAgentConfigDetails(List<VersionAgentConfigVO> agentConfigVOList) {
        //  太慢了，修改为批量方式
        List<Long> versionIds = agentConfigVOList.stream().map(VersionAgentConfigVO::getVersionId).distinct().collect(Collectors.toList());
        List<VersionPeriod> versionPeriodList = Lists.newArrayList();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(versionIds)){
            LambdaQueryWrapper<VersionPeriod> periodQuery = new LambdaQueryWrapper<>();
            periodQuery.eq(VersionPeriod::getDeleted, 0);
            periodQuery.in(VersionPeriod::getVersionId, versionIds);
            versionPeriodList = versionPeriodService.list(periodQuery);
        }
        List<Long> periodIds = versionPeriodList.stream().map(VersionPeriod::getPeriodId).distinct().collect(Collectors.toList());
        List<VersionAgentConfigDetail> versionAgentConfigDetailList = Lists.newArrayList();
        List<Long> agentConfigVOId = agentConfigVOList.stream().map(VersionAgentConfigVO::getId).collect(Collectors.toList());
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(periodIds) && org.apache.commons.collections4.CollectionUtils.isNotEmpty(agentConfigVOId)){
            LambdaQueryWrapper<VersionAgentConfigDetail> detailQuery = new LambdaQueryWrapper<>();
            detailQuery.in(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfigVOId);
            detailQuery.in(VersionAgentConfigDetail::getPeriodId, periodIds);
            versionAgentConfigDetailList = versionAgentConfigDetailService.list(detailQuery);
        }
        for (VersionAgentConfigVO agentConfigVO : agentConfigVOList) {
            List<PeriodAndAgentDetailVO> relateVoList = new ArrayList<>();
            List<VersionPeriod> periodList = versionPeriodList.stream()
                    .filter(period -> period.getVersionId().equals(agentConfigVO.getVersionId()))
                    .collect(Collectors.toList());

            for (VersionPeriod period : periodList) {
                PeriodAndAgentDetailVO relateVo = new PeriodAndAgentDetailVO();
                relateVo.setPeriodId(period.getPeriodId());
                relateVo.setLifetime(period.getLifetime());
                relateVo.setStartTime(period.getStartTime());
                relateVo.setEndTime(period.getEndTime());
                VersionAgentConfigDetail detail = versionAgentConfigDetailList
                        .stream()
                        .filter(configDetail -> configDetail.getPeriodId().equals(period.getPeriodId()) &&
                                configDetail.getVersionAgentConfigId().equals(agentConfigVO.getId()))
                        .findFirst().orElse(null);

//                LambdaQueryWrapper<VersionAgentConfigDetail> detailQuery = new LambdaQueryWrapper<>();
//                detailQuery.eq(VersionAgentConfigDetail::getVersionAgentConfigId, agentConfigVO.getId());
//                detailQuery.eq(VersionAgentConfigDetail::getPeriodId, period.getPeriodId());
//                VersionAgentConfigDetail detail = versionAgentConfigDetailService.getOne(detailQuery);

                relateVo.setAgentPrice(Objects.nonNull(detail)?detail.getAgentPrice():new BigDecimal(0));
                relateVoList.add(relateVo);
            }
            agentConfigVO.setPeriodAndDetailVOList(relateVoList);
        }
    }

    /**
     * 获取下级代理链路的版本代理配置
     */
    private void getChildAgentConfigList(List<VersionAgentConfigVO> agentConfigVOList) {
//        List<Long> entIds = agentConfigVOList.stream().map(VersionAgentConfigVO::getEntId).distinct().collect(Collectors.toList());
//        List<Long> versionIds = agentConfigVOList.stream().map(VersionAgentConfigVO::getVersionId).distinct().collect(Collectors.toList());
//        // todo 太慢了修改为批量方式
//        List<VersionAgentConfigVO> configVOList = versionAgentConfigMapper.getChildListBatch(entIds, versionIds);
        for (VersionAgentConfigVO agentConfigVO : agentConfigVOList) {
//            List<VersionAgentConfigVO> childList = configVOList.stream()
//                    .filter(config ->
//                            agentConfigVO.getEntId().equals(config.getEntId()) &&
//                            agentConfigVO.getVersionId().equals(config.getVersionId()))
//                    .collect(Collectors.toList());
            List<VersionAgentConfigVO> childList = versionAgentConfigMapper.getChildList(agentConfigVO.getEntId(), agentConfigVO.getVersionId());
            // 获取版本周期和对应的版本代理配置详情
            this.getAgentConfigDetails(childList);
            agentConfigVO.setChildList(childList);
            if (CollUtil.isNotEmpty(childList)) {
                getChildAgentConfigList(childList);
            }
        }
    }

    @Override
    public BigDecimal getSingleVersionPeriodAgentPrice(Long entId, Long versionId, Long periodId) {
        return versionAgentConfigMapper.getSingleVersionPeriodAgentPrice(entId, versionId, periodId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChildEntVersionConfig(UpdateChildEntVersionReqDto reqDto) {
        List<Long> entIdList = reqDto.getChildEntIdList();
        List<UpdateVersionAgentConfigDetailDTO> versionAgentConfigDetailList = versionAgentConfigMapper.getUpdateVersionAgentConfigDetailList(entIdList);
        if (CollectionUtils.isEmpty(versionAgentConfigDetailList)) {
            return;
        }

        Map<Long/* entId */, Map<String/* versionId:periodId */, UpdateVersionAgentConfigDetailDTO>> entConfigDetailMap = new HashMap<>();
        for (UpdateVersionAgentConfigDetailDTO dto : versionAgentConfigDetailList) {
            entConfigDetailMap.computeIfAbsent(dto.getEntId(), (ignore) -> new HashMap<>())
                    .put(getVersionAgentConfigDetailKey(dto), dto);
        }
        Map<String, UpdateVersionAgentConfigDetailDTO> parentConfigDetailMap = entConfigDetailMap.remove(reqDto.getParentEntId());
        if (CollectionUtils.isEmpty(parentConfigDetailMap)) {
            parentConfigDetailMap = Collections.emptyMap();
        }

        List<Long> deleteList = new ArrayList<>();
        List<VersionAgentConfigDetail> updateList = new ArrayList<>();
        for (Map.Entry<Long, Map<String, UpdateVersionAgentConfigDetailDTO>> configDetailMapEntry : entConfigDetailMap.entrySet()) {
            Map<String, UpdateVersionAgentConfigDetailDTO> configDetailMap = configDetailMapEntry.getValue();
            for (Map.Entry<String, UpdateVersionAgentConfigDetailDTO> configDetailEntry : configDetailMap.entrySet()) {
                String versionAgentConfigDetailKey = configDetailEntry.getKey();
                UpdateVersionAgentConfigDetailDTO detailDto = configDetailEntry.getValue();
                UpdateVersionAgentConfigDetailDTO parentDetailDto = parentConfigDetailMap.get(versionAgentConfigDetailKey);
                if (Objects.isNull(parentDetailDto)) {
                    deleteList.add(detailDto.getDetailId());
                    continue;
                }

                if (detailDto.getAgentPrice().compareTo(parentDetailDto.getAgentPrice()) > 0) {
                    detailDto.setAgentPrice(parentDetailDto.getAgentPrice());
                    updateList.add(VersionAgentConfigDetailConvertor.INSTANCE.fromUpdateVersionAgentConfigDetailDTO(detailDto));
                }
            }
        }

        Date utc = DateUtils.getUTC();
        if (!CollectionUtils.isEmpty(deleteList)) {
            versionAgentConfigDetailService.removeBatchByIds(deleteList);
            versionAgentConfigMapper.pruneByEntIdList(entIdList, utc);
        }
        if (!CollectionUtils.isEmpty(updateList)) {
            versionAgentConfigDetailService.updateBatchByIdIgnoreNull(updateList);
        }
        versionAgentConfigMapper.updateEntParentId(reqDto.getTargetEntId(), reqDto.getParentEntId(), reqDto.getEntLevel(), utc);
    }

    @Override
    public Boolean checkSaasVersionAgentConfigExists(Long entId, Long versionId) {
        LambdaQueryWrapper<VersionAgentConfig> wrapper = Wrappers.lambdaQuery(VersionAgentConfig.class)
                .eq(VersionAgentConfig::getEntId, entId)
                .eq(VersionAgentConfig::getVersionId, versionId);
        return versionAgentConfigMapper.exists(wrapper);
    }

    private String getVersionAgentConfigDetailKey(UpdateVersionAgentConfigDetailDTO dto) {
        return dto.getVersionId() + ":" + dto.getPeriodId();
    }

    @Override
    public void updateEnt(RemoteEntUpdateReqDto entUpdateReqDto) {
        LambdaQueryWrapper<VersionAgentConfig> query = Wrappers.lambdaQuery(VersionAgentConfig.class)
                .eq(VersionAgentConfig::getEntId, entUpdateReqDto.getEntId());
        List<VersionAgentConfig> versionAgentConfigList = versionAgentConfigMapper.selectList(query);
        if (CollUtil.isEmpty(versionAgentConfigList)) {
            return;
        }
        for (VersionAgentConfig versionAgentConfig : versionAgentConfigList) {
            versionAgentConfig.setEntName(entUpdateReqDto.getEntName());
        }
        updateBatchById(versionAgentConfigList);
    }

    @Override
    public void deleteEnt(RemoteEntDeleteReqDto entDeleteReqDto) {
        LambdaQueryWrapper<VersionAgentConfig> query = Wrappers.lambdaQuery(VersionAgentConfig.class)
                .eq(VersionAgentConfig::getEntId, entDeleteReqDto.getEntId());
        List<VersionAgentConfig> versionAgentConfigList = versionAgentConfigMapper.selectList(query);
        if (CollUtil.isNotEmpty(versionAgentConfigList)) {
            versionAgentConfigMapper.deleteBatchIds(versionAgentConfigList);
        }
    }
}