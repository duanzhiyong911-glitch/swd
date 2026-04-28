package com.swd.ljdw.device.entity.dto;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.device.entity.pojo.CarAllMessage;
import com.swd.ljdw.device.entity.pojo.tree.TreeCar;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆分组
 *
 * @author Leon
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupDto {

    @ApiModelProperty(value = "车辆分组id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carGroupId;

    @ApiModelProperty(value = "部门id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "对象id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long objectId;

    @ApiModelProperty(value = "对象类型 1.组织 2.部门 3.个人")
    private Integer objectType;

    @ApiModelProperty(value = "分组名称，新增必填")
    private String name;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @ApiModelProperty(value = "直属车辆")
    private List<TreeCar> cars;

    @ApiModelProperty(value = "总数")
    private Integer allCount = 0;

    @ApiModelProperty(value = "在线数量")
    private Integer onlineCount = 0;

    @ApiModelProperty(value = "离线数量")
    private Integer offlineCount = 0;

    @ApiModelProperty(value = "未用数量")
    private Integer notActiveCount = 0;

    @ApiModelProperty(value = "所有车辆信息")
    private List<CarAllMessage> allCars;


    public CarGroupDto() {
        super();
    }

    public CarGroupDto(Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
        super();
        this.allCount = allCount;
        this.onlineCount = onlineCount;
        this.offlineCount = offlineCount;
        this.notActiveCount = notActiveCount;
    }

    public CarGroupDto(Long carGroupId, Long entId, String name, List<TreeCar> cars, Integer allCount) {
        super();
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
        this.cars = cars;
        this.allCount = allCount;
    }

    public CarGroupDto(Long carGroupId, Long entId, String name, List<TreeCar> cars, Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
        super();
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
        this.cars = cars;
        this.allCount = allCount;
        this.onlineCount = onlineCount;
        this.offlineCount = offlineCount;
        this.notActiveCount = notActiveCount;
    }

    public CarGroupDto(Long carGroupId, Long entId, String name, Integer allCount, List<CarAllMessage> allCars) {
        super();
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
        this.allCount = allCount;
        this.allCars = allCars;
    }

    public CarGroupDto(List<CarAllMessage> allCars, Long carGroupId, Long entId, String name, Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
        super();
        this.carGroupId = carGroupId;
        this.entId = entId;
        this.name = name;
        this.allCars = allCars;
        this.allCount = allCount;
        this.onlineCount = onlineCount;
        this.offlineCount = offlineCount;
        this.notActiveCount = notActiveCount;
    }


}
