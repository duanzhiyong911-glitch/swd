package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.DriverDTO;
import com.swd.ljdw.user.entity.pojo.Driver;
import com.swd.ljdw.user.entity.vo.DriverVO;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description 司机service
 * @Author ZCone
 * @Since 2023/6/21 9:41
 */
public interface DriverService extends IService<Driver> {

    /**
     * 新增司机
     * @param driverDTO 司机DTO
     * @return Integer
     */
    Integer insert(DriverDTO driverDTO,String lang);

    /**
     * 更新司机
     * @param driverDTO 司机DTO
     * @return Integer
     */
    Integer update(DriverDTO driverDTO,String lang);

    /**
     * 获取司机列表
     *
     * @param driverDTO 司机DTO
     * @param tokenUser
     * @return DriverVO
     */
    JsonResult<List<DriverVO>> getList(DriverDTO driverDTO, TokenUser tokenUser);

    /**
     * 批量绑定
     * @param driverDTOs 司机DTO
     * @param user 用户
     */
    void boundBatch(List<DriverDTO> driverDTOs, TokenUser user);

    /**
     * 批量解绑
     * @param ids 主键ids
     */
    void unBoundBatch(List<String> ids);

    /**
     * 列表导出
     * @param driverDTO 司机DTO
     * @param user 用户
     * @param response 返回
     */
    void getListExport(DriverDTO driverDTO, TokenUser user, HttpServletResponse response);

    /**
     * 根据id获取司机
     *
     * @param id   主键id
     * @param user 登录用户
     * @return DriverVO
     */
    DriverVO getById(Long id, TokenUser user);

    String improtExcel(MultipartFile multipartFile, TokenUser user, Long beLongUserId);

    String getImprotExcelUrl(TokenUser tokenUser);
}
