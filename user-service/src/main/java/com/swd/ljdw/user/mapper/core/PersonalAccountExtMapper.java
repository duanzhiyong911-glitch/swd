package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsDTO;
import com.swd.ljdw.user.entity.pojo.profit.AccountChangeRecordsVO;
import com.swd.ljdw.user.entity.pojo.profit.PersonalAccountExt;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 账号信息扩展个人账号 Mapper 接口
 *
 * @author : icxx
 * @since 2023-07-20
 * @version 1.0
 */
@Mapper
public interface PersonalAccountExtMapper extends BaseMapper<PersonalAccountExt> {


    /**
     * 根据服务商id获取个人账户变更记录
     * @param accountChangeRecordsDTO 账户变更记录DTO
     * @return
     */
    List<AccountChangeRecordsVO> getAccountChangeRecords(@Param("param") AccountChangeRecordsDTO accountChangeRecordsDTO);

    /**
     * 根据服务商id获取个人账户变更记录总数
     * @param accountChangeRecordsDTO
     * @return
     */
    Long getAccountChangeRecordsCount(@Param("param") AccountChangeRecordsDTO accountChangeRecordsDTO);

}
