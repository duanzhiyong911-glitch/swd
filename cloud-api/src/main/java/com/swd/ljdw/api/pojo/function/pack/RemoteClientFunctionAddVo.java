package com.swd.ljdw.api.pojo.function.pack;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RemoteClientFunctionAddVo {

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
