package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.ServiceTranfer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 对调服务时间
 */
@Mapper
public interface ServiceTranferDao {

    /**
     * 获取服务转交列表
     * @param params 请求参数
     * @return List<ServiceTranfer>
     */
    List<ServiceTranfer> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    ServiceTranfer selectById(@Param("transferId") Long transferId);

    void insert(ServiceTranfer serviceTranfer);

    ServiceTranfer queryIsExistByFullImei(@Param("fullImei") String fullImei);
}
