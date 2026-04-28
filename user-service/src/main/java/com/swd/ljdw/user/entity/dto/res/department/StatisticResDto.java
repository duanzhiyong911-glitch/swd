package com.swd.ljdw.user.entity.dto.res.department;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/30
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "部门统计实体", parent = AbstractDeptBriefTree.class)
public class StatisticResDto extends AbstractDeptBriefTree<StatisticResDto> {
    @ApiModelProperty("总成员数量(包括所有下级部门成员)")
    private Integer employeeCnt = 0;
    @ApiModelProperty("直属成员数量")
    private Integer directlyEmployeeCnt = 0;

    public void statics() {
        this.employeeCnt = this.directlyEmployeeCnt;
        List<StatisticResDto> subList = getSubList();
        if (CollectionUtils.isEmpty(subList)) {
            return;
        }
        subList.forEach(sub -> {
            sub.statics();
            this.employeeCnt += sub.getEmployeeCnt();
        });
    }
}
