package com.swd.ljdw.function.pack.service;


import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PayCenterReqDTO;
import com.swd.ljdw.function.pack.entity.pojo.Package.vo.PayCenterRespVO;

public interface RemotePayCenterService {

    PayCenterRespVO getWxGetScanCodeUrl(PayCenterReqDTO reqDTO);

}
