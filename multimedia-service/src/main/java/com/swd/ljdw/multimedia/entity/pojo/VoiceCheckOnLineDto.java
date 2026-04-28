package com.swd.ljdw.multimedia.entity.pojo;

import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.UserCarVo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/5/22 16:27
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class VoiceCheckOnLineDto {

    private RemoteControl remoteControl;

    private CarDto car;

    private UserCarVo userCarVo;
}
