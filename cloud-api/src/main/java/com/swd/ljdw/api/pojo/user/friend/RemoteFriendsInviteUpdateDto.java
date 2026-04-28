package com.swd.ljdw.api.pojo.user.friend;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class RemoteFriendsInviteUpdateDto {
    @ApiModelProperty(value = "消息id集合",notes = "")
    private List<String> ids;
    @ApiModelProperty(value = "接收人id",notes = "")
    @JsonIgnore
    private Long sendeeId;
}
