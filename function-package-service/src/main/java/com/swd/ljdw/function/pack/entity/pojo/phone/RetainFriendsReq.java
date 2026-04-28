package com.swd.ljdw.function.pack.entity.pojo.phone;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "保留好友列表请求体")
public class RetainFriendsReq {

    @ApiModelProperty("要保留的用户id列表")
    List<Long> userIdList;
}
