package com.swd.ljdw.api.pojo.function.pack;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientVoiceBalanceDto {

    private Long carId;

    private Long funcId;

    private String time;

}
