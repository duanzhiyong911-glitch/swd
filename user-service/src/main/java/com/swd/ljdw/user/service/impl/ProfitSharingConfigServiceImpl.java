package com.swd.ljdw.user.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.commons.constant.ProfitSharingConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfig;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigDTO;
import com.swd.ljdw.user.entity.pojo.profit.ProfitSharingConfigVersion;
import com.swd.ljdw.user.entity.pojo.profit.ServiceProviderDTO;
import com.swd.ljdw.user.mapper.core.ProfitSharingConfigMapper;
import com.swd.ljdw.user.mapper.core.ProfitSharingConfigVersionMapper;
import com.swd.ljdw.user.service.CarService;
import com.swd.ljdw.user.service.IProfitSharingConfigService;
import com.swd.ljdw.user.service.tree.TreeRestructionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Service
public class ProfitSharingConfigServiceImpl implements IProfitSharingConfigService {

    @Autowired
    private ProfitSharingConfigMapper profitSharingConfigMapper;

    @Autowired
    private ProfitSharingConfigVersionMapper profitSharingConfigVersionMapper;


    @Autowired
    private TreeRestructionService treeRestructionService;
    @Autowired
    private CarService carService;

    /**
     * 雪花算法
     *
     * @return the string
     */
    private Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

    @Override
    public ProfitSharingConfigDTO selectById(Long id) {
        return profitSharingConfigMapper.selectById(id);
    }

    @Deprecated
    @Override
    public ProfitSharingConfigDTO selectByServiceProviderId(Long serviceProviderId) {
        //平台服务商分账配置可能有多条，其他都是一对一的关系
        List<ProfitSharingConfigDTO> profitSharingConfigDTOS = profitSharingConfigMapper.selectByServiceProviderId(serviceProviderId);
        if(CollUtil.isNotEmpty(profitSharingConfigDTOS)){
            return profitSharingConfigDTOS.get(0);
        }
        return null;
    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderId(Long serviceProviderId) {
        return profitSharingConfigMapper.selectByServiceProviderId(serviceProviderId);
    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIds(List<Long> serviceProviderIds) {
        return profitSharingConfigMapper.selectByServiceProviderIds(serviceProviderIds);
    }

    @Override
    public void deleteBatchIds(List<Long> ids) {
        profitSharingConfigMapper.deleteByBatch(ids);
    }

    @Override
    public void deleteByServiceProviderIds(List<Long> ids) {
        profitSharingConfigMapper.deleteByServiceProviderIds(ids);
    }

    @Override
    public int insert(ProfitSharingConfig profitSharingConfig) {
        profitSharingConfig.setId(snowflakeId());
        Date date= DateTimeUtil.getUTCDate();
        profitSharingConfig.setCreateTime(date);
        profitSharingConfig.setUpdateTime(date);
        return profitSharingConfigMapper.insert(profitSharingConfig);
    }

    @Override
    public int update(ProfitSharingConfig profitSharingConfig) {
        Date date= DateTimeUtil.getUTCDate();
        profitSharingConfig.setUpdateTime(date);
        return profitSharingConfigMapper.update(profitSharingConfig);
    }

    @Override
    public void insertBatch(List<ProfitSharingConfig> profitSharingConfigList) {
        Date date= DateTimeUtil.getUTCDate();
        for (ProfitSharingConfig config : profitSharingConfigList) {
            config.setId(snowflakeId());
            config.setCreateTime(date);
            config.setUpdateTime(date);
        }
        profitSharingConfigMapper.insertBatch(profitSharingConfigList);
    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigByBisEntIds(List<Long> voEntIds) {
        return profitSharingConfigMapper.selectConfigByBisEntIds(voEntIds);
    }

//    @Override
//    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderId(Long serviceProviderId) {
//        return profitSharingConfigMapper.selectByServiceProviderId(serviceProviderId);
//    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIdSaas(Long serviceProviderId) {
        return profitSharingConfigMapper.selectByServiceProviderIdSaas(serviceProviderId);
    }

//    @Override
//    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIds(List<Long> serviceProviderIds) {
//        return profitSharingConfigMapper.selectByServiceProviderIds(serviceProviderIds);
//    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigsByServiceProviderIdsSaas(List<Long> serviceProviderIds) {
        return profitSharingConfigMapper.selectByServiceProviderIdsSaas(serviceProviderIds);
    }


//    @Override
//    public List<ProfitSharingConfigDTO> getConfigByImei(String imei) {
//        Car byImei = carDao.getByImei(imei);
//        if (byImei == null) {
//            return Collections.emptyList();
//        }
//        //获取用户
//        Long userId = byImei.getUserId();
//        // 获取用户所有上级
//        List<Long> list = treeRestructionService.getGroupParentList(userId);
//        Long belongServiceId = profitSharingConfigMapper.selectLevelOneByBisUserIds(list);
//        List<ProfitSharingConfigDTO> resultList = new ArrayList<>();
//        if (belongServiceId != null) {
//            List<ProfitSharingConfigDTO> linkList = profitSharingConfigMapper.selectByBelongServiceId(belongServiceId);
//            for (ProfitSharingConfigDTO dto : linkList) {
//                if (list.contains(dto.getBisUserId())) {
//                    resultList.add(dto);
//                }
//            }
//        } else {
//            //如果没有经销商，返回平台的配置
//            resultList.add(buildDefaultConfig());
//        }
//
//        return resultList;
//    }

    @Override
    public ProfitSharingConfigDTO buildDefaultConfig() {
        ProfitSharingConfigDTO dto = new ProfitSharingConfigDTO();
        dto.setBelongServiceId(ProfitSharingConstant.CONFIG_DEFAULT_BELONG_SERVICE_ID);
//        dto.setBisUserId(ProfitSharingConstant.CONFIG_DEFAULT_BIS_USER_ID);
        dto.setId(ProfitSharingConstant.CONFIG_DEFAULT_ID);
        dto.setProportion(BigDecimal.valueOf(100));
        dto.setEntId(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_ID);
        dto.setEntName(ProfitSharingConstant.CONFIG_DEFAULT_SERVICE_PROVIDER_NAME);
        dto.setType(ProfitSharingConstant.TYPE_PLATFORM);
        return dto;
    }

    @Override
    public List<ProfitSharingConfigDTO> selectConfigByBisUserIds(List<Long> bisUserIds){
        return profitSharingConfigMapper.selectConfigByBisUserIds(bisUserIds);
    }

    @Override
    public void updateProportion(BigDecimal proportion, ServiceProviderDTO serviceProvider, Integer packClassify) {
        Date utcDate = DateTimeUtil.getUTCDate();
        Long serviceProviderId = serviceProvider.getId();
        ProfitSharingConfigDTO profitSharingConfigDTO = profitSharingConfigMapper.selectByServiceProviderIdAndPackClassify(serviceProviderId, packClassify);
        profitSharingConfigMapper.updateProportion(proportion,utcDate,serviceProviderId,packClassify);
        //记录版本信息，后续分账用
        ProfitSharingConfigVersion version = new ProfitSharingConfigVersion();
        version.setId(snowflakeId());
        version.setType(serviceProvider.getType());
        version.setLevel(serviceProvider.getLevel());
        version.setBelongServiceId(profitSharingConfigDTO.getBelongServiceId());
        version.setEntId(serviceProvider.getId());
        version.setEntName(serviceProvider.getName());
        version.setParentEntId(serviceProvider.getParentId());
        version.setProportion(proportion);
        version.setPackClassify(packClassify);
        version.setCreateTime(utcDate);
        version.setUpdateTime(utcDate);
        profitSharingConfigVersionMapper.insert(version);
    }
}
