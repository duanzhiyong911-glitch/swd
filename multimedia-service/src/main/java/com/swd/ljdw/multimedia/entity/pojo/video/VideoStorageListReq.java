package com.swd.ljdw.multimedia.entity.pojo.video;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
// @SuperBuilder
public class VideoStorageListReq extends BaseDto {
    @ApiModelProperty(value = "查询部门id")
    private Long operateEntId;
    @ApiModelProperty(value = "设备名称/imei")
    private String searchValue;
    @ApiModelProperty(value = "开始时间（yyyy-MM-dd HH:mm:ss）")
    private String startTime;
    @ApiModelProperty(value = "结束时间（yyyy-MM-dd HH:mm:ss）")
    private String endTime;
    @ApiModelProperty(value = "0 上传中/1 已取消/ 2 上传失败/3 上传成功")
    private Integer downloadStatus;
    @ApiModelProperty(value = "是否包含下级")
    private Integer subFlag;
    // 设备id
    private List<Long> carIds;
    // 用户类型
    private Integer fkIdType;
}
