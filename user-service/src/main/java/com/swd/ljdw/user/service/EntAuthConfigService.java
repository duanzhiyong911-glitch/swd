package com.swd.ljdw.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigInsertReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigSearchReqDto;
import com.swd.ljdw.user.entity.dto.req.EntAuthConfigUpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.EntAuthConfigResDto;

/**
 * @Description 客户权限配置
 * @Author ZCone
 * @Since 2023/2/17 10:00
 */
public interface EntAuthConfigService {

    /**
     * 插入
     * @param entAuthConfigInsertReqDto 客户权限配置入参
     */
    void insert(EntAuthConfigInsertReqDto entAuthConfigInsertReqDto);

    /**
     * 更新
     * @param entAuthConfigUpdateReqDto 客户权限配置入参
     */
    void update(EntAuthConfigUpdateReqDto entAuthConfigUpdateReqDto);

    /**
     * 删除
     * @param id 主键id
     */
    void deleteById(Long id);

    /**
     * 根据条件查询
     *
     * @param entAuthConfigDTO 客户权限配置入参
     * @return EntAuthConfigResDto
     */
    IPage<EntAuthConfigResDto> getListByCondition(EntAuthConfigSearchReqDto entAuthConfigDTO);

    /**
     * 根据客户id获取
     * @param entId 客户id
     * @return EntAuthConfigResDto
     */
    EntAuthConfigResDto getByEntId(Long entId);

}
