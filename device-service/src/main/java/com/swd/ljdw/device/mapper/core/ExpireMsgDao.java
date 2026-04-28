package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.dto.req.ExpireMsgReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireMsgResDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExpireMsgDao {
    IPage<ExpireMsgResDto> getList(@Param("page") Page<ExpireMsgResDto> page, @Param("reqDto") ExpireMsgReqDto reqDto);

    void insertBatch(List<ExpireMsgResDto> expireMsgResDtos);

    void deleteByCreateTime(@Param("createTime") String createTime);

    List<ExpireMsgResDto> getByDetailId(@Param("detailId") String detailId);
}
