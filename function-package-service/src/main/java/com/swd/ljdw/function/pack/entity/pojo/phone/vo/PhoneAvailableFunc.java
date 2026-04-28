package com.swd.ljdw.function.pack.entity.pojo.phone.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author yanzu
 * @description 手机用户可用功能
 * @create 2023-07-04 16:43
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PhoneAvailableFunc {

    @ApiModelProperty(value = "好友关联服务 1.未开通 2.已开通 3.已过期")
    private Integer relateFriends;

    @ApiModelProperty(value = "已关联人数")
    private Long relatedCount;

    @ApiModelProperty(value = "失效好友数量")
    private Long disableFriendCount;

    @ApiModelProperty(value = "有效好友数量")
    private Long enableFriendCount;

    @ApiModelProperty(value = "共可关联人数")
    private Long totalRelatedCount;
}
