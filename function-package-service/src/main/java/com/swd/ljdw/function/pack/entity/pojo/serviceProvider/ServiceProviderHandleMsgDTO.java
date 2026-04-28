package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

import lombok.Data;

/**
 * The type Service provider handle msg dto.
 * @author icxx
 */
@Data
public class ServiceProviderHandleMsgDTO {
    /**
     * 业务类型，新增:0 删除：1，转移：2
     */
   private Integer businessType ;
    /**
     * 当前操作的服务商信息
     */
   private ServiceProviderDTO current;
    /**
     * 一级服务上，需要根据current去判定获取
     */
   private ServiceProviderDTO levelOne;

    /**
     * 一级服务上，需要根据current去判定获取
     */
    private ServiceProviderDTO levelTwo;

    /**
     * 一级服务上，需要根据current去判定获取
     */
    private ServiceProviderDTO levelThree;
}
