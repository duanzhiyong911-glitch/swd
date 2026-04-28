package com.swd.ljdw.alarm.entity.dto.req;

import cn.hutool.core.text.CharSequenceUtil;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class PathPlanAddDto {
    @ApiModelProperty(value = "自编号")
    private String xh;
    @ApiModelProperty(value = "线宽")
    private Integer lineWidth;
    @ApiModelProperty(value = "路线颜色")
    private String lineColor;
    @ApiModelProperty(value = "路线里程")
    private Integer mileage;
    @ApiModelProperty(value = "路线开始点位精度")
    private Double startLon;
    @ApiModelProperty(value = "路线开始点位纬度")
    private Double startLat;
    @ApiModelProperty(value = "路线结束点位经度")
    private Double endLon;
    @ApiModelProperty(value = "路线结束点位纬度")
    private Double endLat;
    @ApiModelProperty(value = "路线开始点位地址")
    private String startAddress;
    @ApiModelProperty(value = "路线结束点位地址")
    private String endAddress;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "路线类型")
    private Integer type;
    @ApiModelProperty(value = "路线名称")
    private String name;
    @ApiModelProperty(value = "路线点位")
    private String points;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;


    public void checkParam(String lang){
        if (this.xh != null && String.valueOf(this.xh).length() > 10) {
            throw new BaseException(DetailedErrorType.MAXIMUM_NUMBER_CAN_ONLY_BE_10_DIGITS_ERROR);
        }
        if(this.getLineWidth() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(CharSequenceUtil.isBlank(this.getLineColor())){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getStartLon() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getStartLat() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getEndLon() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getEndLat() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getType() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if(this.getName() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        } else if (this.getName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new BaseException(DetailedErrorType.NAME_CAN_ONLY_BE_UP_TO_100_CHARACTERS_ERROR);
        }
        if(this.getPoints() == null ){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (StringUtils.isNotBlank(this.getRemark()) && this.getRemark().length() > BatchLimitConstant.MAX_COUNT_200){
            throw new BaseException(DetailedErrorType.NOTES_CAN_BE_ENTERED_UP_TO_200_CHARACTERS_ERROR,30302);
        }
    }
}
