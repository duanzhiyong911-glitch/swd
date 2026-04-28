package com.swd.ljdw.function.pack.entity.pojo.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MenuButtonIconVO {
    /**
     * 按钮id
     * 1：轨迹回放
     * 2：远程控制
     * 3：防盗录音
     * 4：围栏管理
     * 5：数据统计
     * 6：报警设置
     * 7：增值服务
     * 8：亲友守护
     * 9：导航寻车
     * 10：导航查 TA
     * 11：远程查找
     * 12：寻宠启示
     * 13：行程记录
     * 14：详情
     */
    @ApiModelProperty(value = "按钮id")
    private Integer buttonId;
    @ApiModelProperty(value = "图片 url")
    private String imgUrl;
}
