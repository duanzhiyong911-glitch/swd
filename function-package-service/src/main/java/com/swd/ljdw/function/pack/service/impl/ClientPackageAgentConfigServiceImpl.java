package com.swd.ljdw.function.pack.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackage;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientAgentConfigCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientPackageAgentListVO;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.enums.CustomPackageTypeEnum;
import com.swd.ljdw.function.pack.mapper.core.ClientPackageMapper;
import com.swd.ljdw.function.pack.mapper.core.PackageAgentConfigMapper;
import com.swd.ljdw.function.pack.service.ClientPackageAgentConfigService;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * C端-代理配置表; 服务实现类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
@Slf4j
@Service
public class ClientPackageAgentConfigServiceImpl extends ServiceImpl<PackageAgentConfigMapper, ClientPackageAgentConfig> implements ClientPackageAgentConfigService {


    @Autowired
    private ClientPackageMapper clientPackageMapper;

    @Autowired
    private ServiceProviderService serviceProviderService;

    @Autowired
    private PackageAgentConfigMapper packageAgentConfigMapper;


    @Override
    @Transactional(rollbackFor = Exception.class,
            transactionManager = "coreTransactionManager")
    public JsonResult create(ClientAgentConfigCreateDTO clientAgentConfigDto) {
        int res = 0;
        // 获取指定服务商的上级服务商列表
        List<ServiceProviderDTO> serviceProviders = serviceProviderService.getLinkByIdWithPlatform(clientAgentConfigDto.getServiceProviderId());
        if (serviceProviders.size() > 1) {
            StringBuilder insertLogs = new StringBuilder("新增服务商：");
            // 获取当前套餐信息
            ClientPackage aClientPackage = clientPackageMapper.selectById(clientAgentConfigDto.getPackId());
            // 父级代理价
            BigDecimal parentAgentPrice = null;
            for (int i = 0; i < serviceProviders.size(); i++) {
                // 获取用户信息
                ServiceProviderDTO serviceProviderDTO = serviceProviders.get(i);
                LambdaQueryWrapper<ClientPackageAgentConfig> queryWrapper = Wrappers.lambdaQuery();
                queryWrapper.eq(ClientPackageAgentConfig::getPackId, clientAgentConfigDto.getPackId());
                queryWrapper.eq(ClientPackageAgentConfig::getEntId, serviceProviderDTO.getId());
                // 判断是否存在该记录
                ClientPackageAgentConfig clientAgent = packageAgentConfigMapper.selectOne(queryWrapper);
                // 如果配置不存在则创建
                if (Objects.isNull(clientAgent)) {
                    ClientPackageAgentConfig clientPackageAgentConfig = new ClientPackageAgentConfig();
                    clientPackageAgentConfig.setEntType(serviceProviderDTO.getType());
                    clientPackageAgentConfig.setEntParentId(serviceProviders.get(1).getId());
                    clientPackageAgentConfig.setEntId(serviceProviderDTO.getId());
                    clientPackageAgentConfig.setEntName(serviceProviderDTO.getName());
                    clientPackageAgentConfig.setPackId(clientAgentConfigDto.getPackId());
                    clientPackageAgentConfig.setAgentPrice(clientAgentConfigDto.getAgentPrice());
                    clientPackageAgentConfig.setOnSale(0);
                    clientPackageAgentConfig.setSalePrice(aClientPackage.getGuidingPrice());
                    clientPackageAgentConfig.setDiscount(100);
                    int insertRes = baseMapper.insert(clientPackageAgentConfig);
                    res += insertRes;
                    insertLogs.append(clientPackageAgentConfig.getAgentConfigId()).append(",");
                } else {
                    // 设置父级代理价
                    parentAgentPrice = clientAgent.getAgentPrice();
                    // 判断当前创建代理的代理价是否大于父级代理商的代理价
                    if (clientAgentConfigDto.getAgentPrice().compareTo(parentAgentPrice) < 0) {
                        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
                    }
                    log.warn("服务商Id：{}，已配置过套餐此套餐：{}", serviceProviderDTO.getId(), clientAgentConfigDto.getPackId());
                }
            }
            log.info(insertLogs.toString());
        }
        return JsonResponseUtil.succ(res);
    }

    @Override
    public int deleteAgentConfigById(Long agentConfigId) {
        return baseMapper.deleteById(agentConfigId);
    }

    @Override
    public JsonResult updateConfigAgentCondition(ClientPackageAgentConfig clientPackageAgentConfig) {
        // 查询当前套餐信息
        ClientPackageAgentConfig agentConfig = packageAgentConfigMapper.selectById(clientPackageAgentConfig.getAgentConfigId());
        if (Objects.isNull(agentConfig)) {
            return JsonResponseUtil.fail(DetailedErrorType.DATA_NOT_EXISTS);
        }
        // 上级服务商id
        Long parentId = agentConfig.getEntParentId();
        // 获取上级代理价
        LambdaQueryWrapper<ClientPackageAgentConfig> queryWrapper = Wrappers.lambdaQuery(ClientPackageAgentConfig.class);
        queryWrapper.eq(ClientPackageAgentConfig::getPackId, agentConfig.getPackId());
        queryWrapper.eq(ClientPackageAgentConfig::getEntId, parentId);
        ClientPackageAgentConfig parentAgentConfig = packageAgentConfigMapper.selectOne(queryWrapper);
        if (clientPackageAgentConfig.getAgentPrice().compareTo(parentAgentConfig.getAgentPrice()) < 0) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        int res = 0;
        // 获取当前代理价格
        BigDecimal nowAgentPrice = clientPackageAgentConfig.getAgentPrice();
        // 获取当前代理的所有下级代理配置信息
        List<ClientPackageAgentConfig> list = new ArrayList<>();
        list.add(agentConfig);
        List<ClientPackageAgentConfig> childConfigs = getChildConfig(list, agentConfig);
        // 判断下级是否有低于上级价格
        for (ClientPackageAgentConfig childAgent : childConfigs) {
            // 如果下级代理价格小于当前代理价或者则修改下级代理价格
            if (childAgent.getAgentPrice().compareTo(nowAgentPrice) < 0
                    || childAgent.getAgentConfigId().equals(clientPackageAgentConfig.getAgentConfigId())) {
                ClientPackageAgentConfig updateAgentConfig = new ClientPackageAgentConfig();
                updateAgentConfig.setAgentConfigId(childAgent.getAgentConfigId());
                updateAgentConfig.setAgentPrice(nowAgentPrice);
                // 修改下级代理价
                baseMapper.updateById(updateAgentConfig);
                ++res;
            }
        }
        return JsonResponseUtil.succ(res);
    }

    public List<ClientPackageAgentConfig> getChildConfig(List<ClientPackageAgentConfig> list, ClientPackageAgentConfig clientPackageAgentConfig) {
        for (int i = 0; i < list.size(); i++) {
            LambdaQueryWrapper<ClientPackageAgentConfig> queryWrapper = Wrappers.lambdaQuery(ClientPackageAgentConfig.class);
            queryWrapper.eq(ClientPackageAgentConfig::getPackId, clientPackageAgentConfig.getPackId());
            queryWrapper.eq(ClientPackageAgentConfig::getEntParentId, list.get(i).getEntId());
            List<ClientPackageAgentConfig> childlist = packageAgentConfigMapper.selectList(queryWrapper);
            list.addAll(childlist);
            getChildConfig(childlist, list.get(i));
        }
        return list;
    }

    @Override
    public JsonResult<List<ClientPackageAgentListVO>> selectAgentConfigListVo(PackageAgentConfigDTO agentConfigDTO) {

        int oldPageIndex = agentConfigDTO.getPageIndex();
        int pageIndex = (agentConfigDTO.getPageIndex() - 1) * agentConfigDTO.getPageSize();
        agentConfigDTO.setPageIndex(pageIndex);

        // 查询套餐信息
        List<ClientPackageAgentListVO> clientAgentConfigList = packageAgentConfigMapper.getClientAgentConfigList(agentConfigDTO, null, null);
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        // 获取子节点代理配置列表
        getChildAgentConfigList(clientAgentConfigList, nowDate);
        // 数据总数
        Long totalCount = packageAgentConfigMapper.getClientAgentConfigCount(agentConfigDTO);
        // 总页数
        Long totalPage = totalCount % agentConfigDTO.getPageSize() == 0 ?
                totalCount / agentConfigDTO.getPageSize() :
                totalCount / agentConfigDTO.getPageSize() + 1;
        return JsonResponseUtil.succ(clientAgentConfigList,
                Integer.valueOf(String.valueOf(totalCount)),
                Integer.valueOf(String.valueOf(oldPageIndex)),
                Integer.valueOf(String.valueOf(totalPage)));
    }

    /**
     * 构建代理树结构
     *
     * @param clientAgentConfigList
     * @param nowDate
     * @return
     */
    private List<ClientPackageAgentListVO> getChildAgentConfigList(List<ClientPackageAgentListVO> clientAgentConfigList, Date nowDate) {
        for (ClientPackageAgentListVO item : clientAgentConfigList) {
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                item.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                item.setPackStatus(1);
            }
            PackageAgentConfigDTO packageAgentConfigDTO = new PackageAgentConfigDTO();
            packageAgentConfigDTO.setPageSize(null);
            packageAgentConfigDTO.setPageIndex(null);
            List<ClientPackageAgentListVO> list = packageAgentConfigMapper.getClientAgentConfigList(packageAgentConfigDTO, item.getServiceProviderId(), item.getPackId());
            item.setChildren(list);
            if (!CollectionUtils.isEmpty(list)) {
                getChildAgentConfigList(list, nowDate);
            }
        }
        return clientAgentConfigList;
    }

    @Override
    public void export(PackageAgentConfigDTO agentConfigDTO, HttpServletResponse response) {
        // todo 后期拓展支持国际化
        // Long serviceProviderId = agentConfigDTO.getServiceProviderId();
        // ServiceProviderDTO serviceProvider = remoteServiceProviderService.getByServiceProviderId(serviceProviderId);

        String lang = "CN";
        List<String[]> result = new ArrayList<String[]>();//导出标题
        if (lang.contains("CN")) {
            String[] titles = {"服务商", "套餐名称", "套餐类型", "套餐状态", "代理价", "指导价"};
            result.add(titles);
        } else if (lang.contains("HK") || lang.contains("TW")) {
            String[] titles = {"服務商", "套餐名稱", "套餐類型", "套餐狀態", "代理價", "指導價"};
            result.add(titles);
        } else {
            String[] titles = {"Service Provider", "Package Name", "Type of package", "Package Status", "Agency Price", "Guide Price"};
            result.add(titles);
        }
        List<ClientPackageAgentListVO> clientAgentConfigList = packageAgentConfigMapper.getClientAgentConfigList(agentConfigDTO, null, null);
        // 判断是否在有效期内条件
        Date nowDate = DateTimeUtil.getUTCDate();
        // 获取子节点代理配置列表
        getChildAgentConfigListExport(clientAgentConfigList, nowDate, result);

        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result);

    }

    private List<ClientPackageAgentListVO> getChildAgentConfigListExport(List<ClientPackageAgentListVO> clientAgentConfigList, Date nowDate, List<String[]> result) {
        for (ClientPackageAgentListVO item : clientAgentConfigList) {
            // 失效
            if (item.getEndTime().compareTo(nowDate) < 0 || item.getStartTime().compareTo(nowDate) > 0) {
                item.setPackStatus(0);
            }
            // 有效
            if (item.getStartTime().compareTo(nowDate) <= 0 && item.getEndTime().compareTo(nowDate) >= 0) {
                item.setPackStatus(1);
            }
            result.add(new String[]{item.getServiceProviderName(),
                    item.getPackName(),
                    CustomPackageTypeEnum.map.get(item.getPackType()),
                    item.getPackStatus() == 0 ? "失效" : "生效",
                    String.valueOf(item.getAgentPrice()),
                    String.valueOf(item.getGuidingPrice())});

            PackageAgentConfigDTO packageAgentConfigDTO = new PackageAgentConfigDTO();
            packageAgentConfigDTO.setPageSize(null);
            packageAgentConfigDTO.setPageIndex(null);
            List<ClientPackageAgentListVO> list = packageAgentConfigMapper.getClientAgentConfigList(packageAgentConfigDTO, item.getServiceProviderId(), item.getPackId());
            item.setChildren(list);
            if (!CollectionUtils.isEmpty(list)) {
                getChildAgentConfigListExport(list, nowDate, result);
            }
        }
        return clientAgentConfigList;
    }

    @Override
    public ClientPackageAgentListVO getClientAgentConfig(Long packId, Long serviceProviderId) {
        return packageAgentConfigMapper.getClientAgentConfig(packId, serviceProviderId);
    }
}
