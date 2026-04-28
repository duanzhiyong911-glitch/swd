package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.user.entity.dto.req.UserCustomFieldConfigUpdateReq;
import com.swd.ljdw.user.entity.pojo.UserCustomFieldConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author lrk
 * @date 2025/12/10
 */
@Mapper
public interface UserCustomFieldConfigMapper extends BaseMapper<UserCustomFieldConfig> {
    void saveOrUpdate(@Param("updateReq") UserCustomFieldConfigUpdateReq updateReq, @Param("fkId") Long fkId, @Param("fkIdType") Integer fkIdType);
}
