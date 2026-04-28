package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionFunctionRuleDTO;
import com.swd.ljdw.function.pack.entity.po.VersionFunctionRule;

import java.util.List;

/**
 * @author zcone
 */
@Deprecated
public interface VersionFunctionRuleService extends IService<VersionFunctionRule> {

    List<VersionFunctionRuleDTO> getListByVersionId(Long versionId);

}