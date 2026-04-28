package com.swd.ljdw.function.pack.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.function.pack.entity.dto.mid.VersionRelationDTO;
import com.swd.ljdw.function.pack.entity.po.SaasOrderVersionLog;

/**
 * @author zcone
 */
public interface SaasOrderVersionLogService extends IService<SaasOrderVersionLog> {

    Long saveVersionLog(VersionRelationDTO relationDTO);

}
