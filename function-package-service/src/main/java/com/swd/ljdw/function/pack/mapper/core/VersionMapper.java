package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.dto.version.ProductVersionQueryDto;
import com.swd.ljdw.function.pack.entity.dto.version.VersionQueryDTO;
import com.swd.ljdw.function.pack.entity.po.Version;
import com.swd.ljdw.function.pack.entity.vo.version.ProductVersionDto;
import com.swd.ljdw.function.pack.entity.vo.version.VersionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author zcone
 */
public interface VersionMapper extends BaseMapper<Version> {

    List<VersionVO> getList(VersionQueryDTO versionQueryDTO);

    /**
     * 获取产品服务模块的版本、功能、版本价格
     * @param queryDto 查询条件
     * @return s
     */
    List<ProductVersionDto> getProductVersionList(@Param("queryDto") ProductVersionQueryDto queryDto);

}
