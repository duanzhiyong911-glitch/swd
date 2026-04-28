package com.swd.ljdw.device.entity.pojo.vo;

import com.swd.ljdw.device.entity.dto.mid.OnlineArchiveDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author Jaffer
 */
@Data
public class OnlineListVo {
    @ApiModelProperty(value = "激活数量")
    private Integer activeCount;
    @ApiModelProperty(value = "在线数量列表")
    private List<OnlineArchiveDto> onlineArchiveList;
}
