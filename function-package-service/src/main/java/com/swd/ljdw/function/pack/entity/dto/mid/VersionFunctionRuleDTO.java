package com.swd.ljdw.function.pack.entity.dto.mid;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class VersionFunctionRuleDTO {

    private Long funcId;

    private Integer paramType;

    private String rule;

}
