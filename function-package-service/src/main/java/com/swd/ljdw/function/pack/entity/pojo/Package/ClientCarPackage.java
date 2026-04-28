package com.swd.ljdw.function.pack.entity.pojo.Package;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @ClassName ClientCarPackage
 * @Author wuyz
 * @Date 2022/11/23 18:20
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientCarPackage {
    /**
     *车辆套餐id
     */
    private Long carPackId;

    /**
     *车辆id
     */
    private Long carId;

    /**
     *套餐id
     */
    private Long packId;

    /**
     *创建时间
     */
    private Date createTime;

    /**
     *更新时间
     */
    private Date updateTime;

    /**
     * 到期时间
     */
    private Date expireTime;

    /**
     * 所选套餐的类型：1.基本套餐 2.捆绑套餐
     */
    private Integer type;
}
