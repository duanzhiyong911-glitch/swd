package com.swd.ljdw.function.pack.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.pojo.Package.ClientPackageAgentConfig;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.ClientAgentConfigCreateDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageAgentConfigDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.ClientPackageAgentListVO;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * <p>
 * C端-代理配置表; 服务类
 * </p>
 *
 * @author ch
 * @since 2023-04-04
 */
public interface ClientPackageAgentConfigService extends IService<ClientPackageAgentConfig> {


    /**
     * 代理新增
     *
     * @param clientAgentConfig
     * @return
     */
    JsonResult create(ClientAgentConfigCreateDTO clientAgentConfig);

    /**
     * 根据id删除代理
     *
     * @param agentConfigId
     * @return
     */
    int deleteAgentConfigById(Long agentConfigId);

    /**
     * 条件修改代理信息
     *
     * @param clientPackageAgentConfig
     * @return
     */
    JsonResult updateConfigAgentCondition(ClientPackageAgentConfig clientPackageAgentConfig);

    /**
     * 套餐查询
     *
     * @param agentConfigDTO
     * @return
     */
    JsonResult<List<ClientPackageAgentListVO>> selectAgentConfigListVo(PackageAgentConfigDTO agentConfigDTO);

    /**
     * 套餐导出
     * @param agentConfigDTO
     * @param response
     */
    void export(PackageAgentConfigDTO agentConfigDTO, HttpServletResponse response);


    ClientPackageAgentListVO getClientAgentConfig(Long packId, Long serviceProviderId);
}
