package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.ServiceTranfer;
import java.util.List;

/**
 * 平台时间对调
 * @author admin
 */
public interface ServiceTranferService {

    /**
     * 获取服务转交列表
     *
     * @param req  请求参数
     * @param user
     * @return List<ServiceTranfer>
     */
    JsonResult<List<ServiceTranfer>> getList(CommonBaseReq req, TokenUser user);

    Integer getListCount(CommonBaseReq req);

    /**
     * 通过id查询
     * @param transferId 服务转移id
     * @return ServiceTranfer
     */
    ServiceTranfer selectById(Long transferId);

    void insert(ServiceTranfer serviceTranfer);

    /**
     * 转移服务时间
     * @param userId
     * @param name
     * @param sourceCarDto
     * @param targetCarDto
     * @param remark
     */
    void tranfer(Long userId, String name, CarDto sourceCarDto, CarDto targetCarDto, String remark, boolean targetImeiNotExit);

    Boolean isExistByImei(String imei);
}

