package com.swd.ljdw.location.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.location.entity.po.ClientExpirePosition;

import java.util.List;

/**
 * @author Jaffer
 */
public interface ClientExpirePositionService extends IService<ClientExpirePosition> {
    /**
     * 查询好友位置信息
     * 规则：查询当前登录用户的关系表，主动关联则校验当前登录用户的服务过期时间，被动关联则校验目标用户服务过期时间，过期则返回最后一个位置，否则实时位置
     * @param userId 当前登录用户id
     * @param targetUserId 目标用户id
     * @return ClientExpirePosition
     */
    ClientExpirePosition getPosition(Long userId, Long targetUserId);

    /**
     * 根据关系Id逻辑删除
     * @param relateIds
     * @return
     */
    Integer logicDeleteByRelateIds(List<Long> relateIds);

    ClientExpirePosition selectByRelateId(Long userRelateId);

}
