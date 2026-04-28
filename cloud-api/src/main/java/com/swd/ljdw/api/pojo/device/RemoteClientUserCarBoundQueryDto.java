package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientUserCarBoundQueryDto {

    private Long userId;

    private List<Long> carIds;

}
