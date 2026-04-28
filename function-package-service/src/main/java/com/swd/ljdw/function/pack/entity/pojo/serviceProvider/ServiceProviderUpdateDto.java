package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;


/**
 * 服务商
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ServiceProviderUpdateDto implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 服务商名称
     */
    private String name;

    /**
     * B端用户id
     */
    private Long bisUserId;

    /**
     * 占比
     */
    private BigDecimal proportion;


    private ServiceProviderDTO dto;
}
