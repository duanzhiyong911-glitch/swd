package com.swd.ljdw.general.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.general.entity.po.SysDict;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【sys_dict(系统字典表)】的数据库操作Mapper
* @createDate 2025-11-24 13:43:03
* @Entity com.swd.ljdw.general.entity.po.SysDict
*/
public interface SysDictMapper extends BaseMapper<SysDict> {

    /**
     * 根据分组编码查询整棵树
     * @param groupCode 字典分组编码
     * @return 字典集合
     */
    List<SysDict> selectByGroupCode(@Param("groupCode") String groupCode);

    /**
     * 查询指定分组+父级code的直接子节点
     * @param groupCode 分组编码
     * @param code 父级字典编码
     * @return 子节点集合
     */
    List<SysDict> selectChildrenByGroupAndCode(@Param("groupCode") String groupCode, @Param("code") String code);

}




