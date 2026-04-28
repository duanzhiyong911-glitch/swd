package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.customapp.CustomAppDTO;
import com.swd.ljdw.user.entity.pojo.customapp.CustomApp;
import com.swd.ljdw.user.entity.vo.CustomAppVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;


/**
 * @author 20438
 */
@Mapper
public interface CustomAppConvertor {

    CustomAppConvertor INSTANCE = Mappers.getMapper(CustomAppConvertor.class);

    CustomApp customAppDTOtoCustomApp(CustomAppDTO customAppDTO);

    CustomAppVO customAppToCustomAppVO(CustomApp customApp);

}
