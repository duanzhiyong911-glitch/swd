package com.swd.ljdw.api.pojo.user.enterprise;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/10
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetEnterpriseByEntIdListReqDto {
    List<Long> entIds;
}
