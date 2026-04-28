package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.dto.ClientUserCarBoundRelationDto;
import com.swd.ljdw.device.entity.pojo.vo.ClientUserCarBoundRelationVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ClientUserCarBoundRelationDao {

    /**
     * selectList
     * */
    List<ClientUserCarBoundRelationVo> selectList(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);

    /**
     * selectOne
     * */
    ClientUserCarBoundRelationVo selectByAmazonOrder(@Param("amazonOrder") String amazonOrder);

    /**
     * update
     * */
    int update(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);

    /**
     * insert  批量插入
     * */
    int insert(@Param("list") List<ClientUserCarBoundRelationDto> clientUserCarBoundRelationDto);

    /**
     * delete  批量刪除
     * */
    int delete(@Param("amazonOrderList") List<String> amazonOrderList);

    int total(ClientUserCarBoundRelationDto clientUserCarBoundRelationDto);

}
