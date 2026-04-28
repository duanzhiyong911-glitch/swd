package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.MenuSaveDto;
import com.swd.ljdw.user.entity.dto.MenuUpdateDto;
import com.swd.ljdw.user.entity.po.Menu;
import com.swd.ljdw.user.entity.vo.MenuVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface MenuConvertor {

    MenuConvertor INSTANCE = Mappers.getMapper(MenuConvertor.class);

    Menu saveDtoToPo(MenuSaveDto saveDto);

    Menu updateDtoToPo(MenuUpdateDto updateDto);

    MenuVo poToVo(Menu menu);

    List<MenuVo> poListToVoList(List<Menu> menuList);

}
