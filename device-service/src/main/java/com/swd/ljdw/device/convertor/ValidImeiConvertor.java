package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.RemoteValidImeiReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidInfoResVo;
import com.swd.ljdw.device.entity.dto.req.ValidImportImeiReqInfo;
import com.swd.ljdw.device.entity.dto.req.ValidRefillImeiReqDto;
import com.swd.ljdw.device.entity.dto.req.ValidUpgradeImeiReqDto;
import com.swd.ljdw.device.entity.dto.res.ImportInfoResDto;
import com.swd.ljdw.device.entity.dto.res.RefillInfoResDto;
import com.swd.ljdw.device.entity.dto.res.UpgradeInfoResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @Description ValidImeiConvertor
 * @Author wangyi
 * @Date 2024-11-27
 */
@Mapper(uses = {InvalidInfoResConvertor.class})
public interface ValidImeiConvertor {
    
    ValidImeiConvertor INSTANCE = Mappers.getMapper(ValidImeiConvertor.class);
    ValidImportImeiReqInfo remote2ImportReq(RemoteValidImeiReqDto reqDto);
    ValidUpgradeImeiReqDto remote2UpgradeReq(RemoteValidImeiReqDto reqDto);
    ValidRefillImeiReqDto remote2RefillReq(RemoteValidImeiReqDto reqDto);
    RemoteValidInfoResVo importRes2Remote(ImportInfoResDto reqDto);
    RemoteValidInfoResVo upgradeRes2Remote(UpgradeInfoResDto reqDto);
    RemoteValidInfoResVo refillRes2Remote(RefillInfoResDto reqDto);
}
