package com.swd.ljdw.user.mapper.core;


import com.swd.ljdw.user.entity.po.SaasMenu;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/21
 */
@Mapper
public interface SaasMenuDao {


    List<SaasMenu> getMenuList();

}
