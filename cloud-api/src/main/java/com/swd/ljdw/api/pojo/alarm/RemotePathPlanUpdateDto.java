package com.swd.ljdw.api.pojo.alarm;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

@Data
public class RemotePathPlanUpdateDto {
    @ApiModelProperty(value = "主键id")
    private Long id;
    @ApiModelProperty(value = "自编号")
    private Integer xh;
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
    @ApiModelProperty(value = "路线名称")
    private String name;
    @ApiModelProperty(value = "路线点位")
    private String points;
    @ApiModelProperty(value = "地图类型")
    private Integer mapType;



    public void checkParam(){
        if(this.getId() == null ){
            throw new IllegalStateException("id不能为null");
        }
        if(this.getLineWidth() == null ){
            throw new IllegalStateException("线宽不能为空");
        }
        if(CharSequenceUtil.isBlank(this.getLineColor())){
            throw new IllegalStateException("路线颜色不能为空");
        }
        if(this.getStartLon() == null ){
            throw new IllegalStateException("路线开始点位经度不能为空");
        }
        if(this.getStartLat() == null ){
            throw new IllegalStateException("路线开始点位纬度不能为空");
        }
        if(this.getEndLon() == null ){
            throw new IllegalStateException("路线结束点位经度不能为空");
        }
        if(this.getEndLat() == null ){
            throw new IllegalStateException("路线结束点位纬度不能为空");
        }
        if(this.getName() == null ){
            throw new IllegalStateException("路线名称不能为空");
        } else if (this.getName().length() > BatchLimitConstant.MAX_COUNT_100){
            throw new IllegalStateException("请输入100以内的字符");
        }

        if(this.getPoints() == null ){
            throw new IllegalStateException("路线点位不能为空");
        }
        if (StringUtils.isNotBlank(this.getRemark()) && this.getRemark().length() > BatchLimitConstant.MAX_COUNT_200){
            throw new IllegalStateException("请输入200以内的字符");
        }
    }

}
