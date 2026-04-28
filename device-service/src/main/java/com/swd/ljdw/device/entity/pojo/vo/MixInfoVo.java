package com.swd.ljdw.device.entity.pojo.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
public class MixInfoVo {
    @ApiModelProperty("类型 1.设备 2.组织")
    private Integer type;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    @ApiModelProperty("imei")
    private String imei;

    public enum typeEnm {
        /**
         * 设备
         */
        MACHINE(1),
        /**
         * 组织
         */
        ENTERPRISE(2);

        private Integer typeId;

        typeEnm(Integer typeId) {
            this.typeId = typeId;
        }

        public Integer getTypeId() {
            return typeId;
        }

        public void setTypeId(Integer typeId) {
            this.typeId = typeId;
        }
    }
}
