package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarIdReqDto {

    private List<Long> carIds;

}
