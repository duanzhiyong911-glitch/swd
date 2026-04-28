package com.swd.ljdw.api.pojo.multimedia.openapi;

import com.swd.ljdw.commons.pojo.TokenUser;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteVideoStartPullDto {

    private RemoteMediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO;

    private TokenUser user;

    private Integer sourceFlag;

}
