package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.business.PageVO;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalQueryReqDto;
import com.swd.ljdw.device.entity.dto.req.DeviceRenewalSetReqDto;
import com.swd.ljdw.device.entity.dto.res.DeviceRenewalDto;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @author lrk
 * @date 2025/10/24
 */
public interface RenewalManageService {

    void setNoRenewalBatch(DeviceRenewalSetReqDto deviceRenewalSetReqDto);

    void del(List<Long> carIds);

    void updateEntId(Long entId, List<Long> carIds);

    PageVO<DeviceRenewalDto> pageList(TokenUser user, DeviceRenewalQueryReqDto deviceRenewalQueryReqDto);

    void export(HttpServletResponse response, TokenUser user, DeviceRenewalQueryReqDto deviceRenewalQueryReqDto);
}
