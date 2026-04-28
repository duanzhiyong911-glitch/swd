package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.req.CarAllocateDetailReq;
import com.swd.ljdw.device.entity.dto.res.CarAllocateDetailDto;
import com.swd.ljdw.device.entity.po.CarAllocate;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarAllocateDao;
import com.swd.ljdw.device.mapper.core.CarAllocateDetailDao;
import com.swd.ljdw.device.service.CarAllocateDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Service
public class CarAllocateDetailServiceImpl implements CarAllocateDetailService {
    @Autowired
    private CarAllocateDao carAllocateDao;
    @Autowired
    private CarAllocateDetailDao carAllocateDetailDao;
    @Autowired
    private UserService userService;
    @Override
    public IPage<CarAllocateDetailDto> getList(TokenUser tokenUser, CarAllocateDetailReq req) {
        CarAllocate carAllocate = carAllocateDao.get(req.getAllocateId());
        Long deptId = userService.getDeptIdByEmployeeId(tokenUser.getUserId());
        List<Long> deptIdList = userService.getDeptIdListByEmployee(tokenUser.getUserId(), deptId);
        if (!deptIdList.contains(carAllocate.getTargetDeptId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        IPage<CarImportDetailResDto> page = Page.of(PageUtils.toCurrentPage(req.getOffset(), req.getPageSize()), req.getPageSize());
        return carAllocateDetailDao.getList(page, req);
    }
}
