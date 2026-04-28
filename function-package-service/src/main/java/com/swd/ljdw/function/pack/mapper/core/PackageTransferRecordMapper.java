package com.swd.ljdw.function.pack.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.function.pack.entity.pojo.Package.PackageTransferRecord;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordExcelDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PackageTransferRecordQueryDTO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 *  Mapper 接口
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Mapper
public interface PackageTransferRecordMapper extends BaseMapper<PackageTransferRecord> {
    /**
     * Excel导出，查询client_package_transfer_record表和client_package_transfer_detail表（一对多）
     * @param queryDTO
     * @return
     */
    List<PackageTransferRecordExcelDTO> selectRecordList(PackageTransferRecordQueryDTO queryDTO);
}
