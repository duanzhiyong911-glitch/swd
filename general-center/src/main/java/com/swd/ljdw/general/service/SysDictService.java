package com.swd.ljdw.general.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.general.entity.dto.res.SysDictTreeResDto;
import com.swd.ljdw.general.entity.po.SysDict;

import java.util.List;

/**
* @author 20438
* @description 针对表【sys_dict(系统字典表)】的数据库操作Service
* @createDate 2025-11-24 13:43:03
*/
public interface SysDictService extends IService<SysDict> {

    /**
     * 根据分组编码获取字典树
     * @param groupCode 字典分组编码
     * @param lang 语言
     * @return 字典树
     */
    List<SysDictTreeResDto> getDictTree(String groupCode, String lang);

    /**
     * 根据字典编码获取直接子节点
     * @param groupCode 字典分组编码
     * @param code 字典编码
     * @param lang 语言
     * @return 子节点列表
     */
    List<SysDictTreeResDto> getDictChildren(String groupCode, String code, String lang);

}
