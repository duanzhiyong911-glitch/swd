package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.ProclamatRecipients;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【tproclamat_recipients(tproclamat受通知用户表)】的数据库操作Mapper
* @createDate 2025-10-21 14:58:20
* @Entity com.swd.ljdw.user.entity.pojo.ProclamatRecipients
*/
public interface ProclamatRecipientsMapper extends BaseMapper<ProclamatRecipients> {

    List<ProclamatRecipients> selectByProclamationId(Long proclamatId);

    List<Long> selectByProclamationIdsAndEntId(@Param("proclamationIds") List<Long> proclamatIds, @Param("entId") Long entId);

    void deleteByProclamationId(Long proclamatId);
}




