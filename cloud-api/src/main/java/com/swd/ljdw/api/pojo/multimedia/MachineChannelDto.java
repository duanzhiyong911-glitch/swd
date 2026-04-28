package com.swd.ljdw.api.pojo.multimedia;

import io.swagger.models.auth.In;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * <p>
 * 通道模板表
 * </p>
 *
 * @author ch
 * @since 2025-11-24
 */
@Getter
@Setter
@Accessors(chain = true)
public class MachineChannelDto {


    private Integer id;

    private Integer functionId;

    private String channelName;

    private Integer channelNumber;

    private Integer isChecked;

    private Integer playBackChecked;

    private LocalDateTime createTime;
}
