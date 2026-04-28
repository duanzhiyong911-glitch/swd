package com.swd.ljdw.function.pack.entity.dto.mid;

import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfig;
import com.swd.ljdw.function.pack.entity.po.VersionAgentConfigDetail;
import com.swd.ljdw.function.pack.entity.po.VersionPeriod;
import lombok.Builder;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@Builder
public class VersionRelationDTO {

    private Version version;
    private VersionPeriod versionPeriod;
    private VersionAgentConfig versionAgentConfig;
    private VersionAgentConfigDetail versionAgentConfigDetail;

}
