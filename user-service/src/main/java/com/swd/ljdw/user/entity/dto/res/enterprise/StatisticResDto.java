package com.swd.ljdw.user.entity.dto.res.enterprise;

import com.swd.ljdw.commons.constant.EntType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.CollectionUtils;

import java.util.LinkedList;
import java.util.List;

/**
 * @author LSY
 * @since 2023/12/1
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("企业统计实体")
public class StatisticResDto extends BriefResDto {
    @ApiModelProperty("经销商下级数量")
    private Integer distributorCnt;
    @ApiModelProperty("服务商下级数量")
    private Integer serviceProviderCnt;
    @ApiModelProperty("政企下级数量")
    private Integer govEnterpriseCnt;
    @ApiModelProperty("下级列表")
    private List<StatisticResDto> subList;

    public void addSub(StatisticResDto statisticResDto) {
        if (CollectionUtils.isEmpty(subList)) {
            subList = new LinkedList<>();
        }
        subList.add(statisticResDto);
    }

    private void statics() {
        this.distributorCnt = 0;
        this.serviceProviderCnt = 0;
        this.govEnterpriseCnt = 0;
        List<StatisticResDto> subList = getSubList();
        if (CollectionUtils.isEmpty(subList)) {
            return;
        }
        subList.forEach(sub -> {
            sub.statics();
            this.distributorCnt += sub.getDistributorCnt();
            this.serviceProviderCnt += sub.getServiceProviderCnt();
            this.govEnterpriseCnt += sub.getGovEnterpriseCnt();
            if (EntType.DISTRIBUTOR.getValue().equals(sub.getEntType())) {
                this.distributorCnt++;
            }
            if (EntType.SERVICE_PROVIDER.getValue().equals(sub.getEntType())) {
                this.serviceProviderCnt++;
            }
            if (EntType.GOVERNMENT_ENTERPRISE.getValue().equals(sub.getEntType())) {
                this.govEnterpriseCnt++;
            }
        });
    }

    public static StatisticResDto getAndStatistic(List<StatisticResDto> subList) {
        StatisticResDto statisticResDto = new StatisticResDto();
        statisticResDto.setSubList(subList);
        statisticResDto.statics();
        return statisticResDto;
    }
}
