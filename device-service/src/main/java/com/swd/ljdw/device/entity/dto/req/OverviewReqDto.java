package com.swd.ljdw.device.entity.dto.req;

import com.swd.ljdw.base.core.annotation.validate.NotBlank;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.pojo.business.PageDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 *
 * 到期时间对应时间传参：<br/>
 * 1. 全部：(30天内到期 + 已到期) <code>startTime</code>传null，<code>endTime</code>传30天后的UTC时间<br/>
 * 2. 30天内到期 <code>startTime</code>传当前UTC时间，<code>endTime</code>传30天后的UTC时间<br/>
 * 3. 7天内到期 <code>startTime</code>传当前UTC时间，<code>endTime</code>传7天后的UTC时间<br/>
 * 4。已到期 <code>startTime</code>传null，<code>endTime</code>传当前UTC时间<br/>
 *
 * @author LSY
 * @since 2024/6/14
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("过期概览请求实体")
public class OverviewReqDto extends PageDto {
    /**
     * true 转换为 <code>startTime</code>传null，<code>endTime</code>传当前UTC时间<br/>
     * false 转换为 <code>startTime</code>传当前UTC时间，<code>endTime</code>传30天后的UTC时间<br/>
     * null 转换为 <code>startTime</code>传null，<code>endTime</code>传30天后的UTC时间<br/>
     *
     * @deprecated 2025/5/20
     */
    @Deprecated
    @ApiModelProperty(value = "是否过期")
    private Boolean expired;

    @ApiModelProperty(value = "目标客户id，不传默认当前客户")
    private Long targetEntId;
    @ApiModelProperty(value = "是否包含下级")
    private Boolean subFlag;
    @ApiModelProperty(value = "到期类型，1：全部、2：用户到期、3：平台到期。默认值为1")
    private Integer expiredType = 1;
    @ApiModelProperty(value = "到期判定开始时间（UTC）")
    private String startTime;
    @ApiModelProperty(value = "到期判定结束时间（UTC），新接入接口此字段不允许为空")
    private String endTime;

    /**
     * true 转换为 <code>startTime</code>传null，<code>endTime</code>传当前UTC时间<br/>
     * false 转换为 <code>startTime</code>传当前UTC时间，<code>endTime</code>传30天后的UTC时间<br/>
     * null 转换为 <code>startTime</code>传null，<code>endTime</code>传30天后的UTC时间<br/>
     *
     * 兼容旧参数expired
     * @param params 参数
     */
    public static void compatibleWithExpired(OverviewReqDto params) {
        if (Objects.isNull(params)) {
            return;
        }
        ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
        ZonedDateTime soonExpiringDate = now.plusDays(CarConstant.SOON_EXPIRING_DAY);
        String nowString = now.format(DateTimeUtil.GENERAL_FORMATTER);
        String soonExpiringDateString = soonExpiringDate.format(DateTimeUtil.GENERAL_FORMATTER);
        if (Objects.isNull(params.getExpired())) {
            if (StringUtils.isBlank(params.getEndTime())) {
                params.setEndTime(soonExpiringDateString);
            }
        } else if (params.getExpired()) {
            params.setEndTime(nowString);
        } else {
            params.setStartTime(nowString);
            params.setEndTime(soonExpiringDateString);
        }
    }
}
