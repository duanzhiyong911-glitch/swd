package com.swd.ljdw.function.pack.entity.pojo.phone.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class FriendsInviteUpdateDto {
    @ApiModelProperty(value = "消息id集合",notes = "")
    private List<String> ids;
    @ApiModelProperty(value = "接收人id",notes = "")
    @JsonIgnore
    private Long sendeeId;
}
