package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordDTO;
import com.swd.ljdw.device.entity.dto.ClientImeiImportRecordQueryDTO;
import com.swd.ljdw.device.entity.po.ClientImeiImportRecord;
import com.swd.ljdw.device.entity.pojo.vo.ClientImeiImportRecordVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @ClassName ClientImeiImportRecordDao
 * @Description C端导入记录数据操作层
 * @Author wuyz
 * @Date 2023/2/21 16:50
 **/
public interface ClientImeiImportRecordDao {

    Long getMaxBatchNum();

    void batchInsert(@Param("list") List<ClientImeiImportRecord> list);

    List<ClientImeiImportRecordVo> getList(ClientImeiImportRecordDTO dto);

    Integer getListCount(ClientImeiImportRecordDTO dto);

    List<ClientImeiImportRecordVo> getExportList(ClientImeiImportRecordDTO dto);

    List<ClientImeiImportRecordQueryDTO> getDetailByBatchNum(ClientImeiImportRecordQueryDTO queryDTO);

    /**
     * 导入记录详情查询总数，即某一次导入的设备总数
     * @param queryDTO
     * @return
     */
    Integer getDetailCount(ClientImeiImportRecordQueryDTO queryDTO);
}
