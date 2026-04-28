package com.swd.ljdw.user.entity.pojo;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author yanzu
 * @description 增加型功能
 * @create 2023-08-09 20:43
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientFunctionAdd {

    private Long id;
    /**
     *车辆功能关联id
     */
    private Long carFuncId;
    /**
     *参数
     */
    private Integer param;
    /**
     * 生效时间
     */
    private Date validTime;
    /**
     *过期时间
     */
    private Date expireTime;
    /**
     *创建时间
     */
    private Date createTime;
    /**
     *更新时间
     */
    private Date updateTime;
}
