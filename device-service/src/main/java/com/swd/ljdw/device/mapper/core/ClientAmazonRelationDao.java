package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.ClientAmazonRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientAmazonRelationVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
@Mapper
public interface ClientAmazonRelationDao {
    int insert(ClientAmazonRelationDto clientAmazonRelationDto);

    ClientAmazonRelationVo selectByAmazonImei(@Param("imei")String imei);

    ClientAmazonRelationVo selectByCarId(Long carId);

    int delete(Long carId);

    List<ClientAmazonRelationVo> selectByAmazonIdList(@Param("list") List<Long> list);

}
