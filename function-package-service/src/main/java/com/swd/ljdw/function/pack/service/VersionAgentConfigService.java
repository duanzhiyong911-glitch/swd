package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntDeleteReqDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteEntUpdateReqDto;
import com.swd.ljdw.api.pojo.function.pack.UpdateChildEntVersionReqDto;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigDeleteDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigQueryDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigSaveDTO;
import com.swd.ljdw.function.pack.entity.dto.versionAgent.VersionAgentConfigUpdateDTO;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfig;
import com.swd.ljdw.function.pack.entity.vo.versionAgent.VersionAgentConfigVO;

import java.math.BigDecimal;

/**
 * @author zcone
 */
public interface VersionAgentConfigService extends IService<VersionAgentConfig> {

    /**
     * 新增版本代理配置表
     *
     * @param versionAgentConfigSaveDTO 新增对象
     */
    void save(VersionAgentConfigSaveDTO versionAgentConfigSaveDTO);

    /**
     * 更新版本代理配置表
     *
     * @param versionAgentConfigUpdateDTO 修改对象
     */
    void update(VersionAgentConfigUpdateDTO versionAgentConfigUpdateDTO);

    /**
     * 删除自身及其下级的代理配置
     *
     * @param deleteDTO 版本代理配置删除dto
     */
    void deleteSelfAndChildAgentConfig(VersionAgentConfigDeleteDTO deleteDTO);

    /**
     * 通过ID查询版本代理配置表
     *
     * @param id 主键
     * @return 返参对象
     */
    VersionAgentConfigVO queryById(Long id);

    /**
     * 分页查询版本代理配置表列表
     *
     * @param versionAgentConfigQueryDTO 查询对象
     * @return 返参对象Page
     */
    Page<VersionAgentConfigVO> getList(VersionAgentConfigQueryDTO versionAgentConfigQueryDTO);

    BigDecimal getSingleVersionPeriodAgentPrice(Long entId, Long versionId, Long periodId);

    void updateChildEntVersionConfig(UpdateChildEntVersionReqDto reqDto);

    Boolean checkSaasVersionAgentConfigExists(Long entId, Long versionId);

    void updateEnt(RemoteEntUpdateReqDto entUpdateReqDto);

    void deleteEnt(RemoteEntDeleteReqDto entDeleteReqDto);
}