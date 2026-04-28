package com.swd.ljdw.function.pack.entity.pojo.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ListLabelVO {
    /**
     * 列表项 id
     * 1：绑定设备
     * 2：亲友守护
     * 3：订单列表
     * 4：权限授权
     * 5：修改密码
     * 6：设置密码
     * 7：我的服务商
     */
    @ApiModelProperty(value = "列表项 id")
    private Integer rowId;
    @ApiModelProperty(value = "图片 url")
    private String imgUrl;
}
