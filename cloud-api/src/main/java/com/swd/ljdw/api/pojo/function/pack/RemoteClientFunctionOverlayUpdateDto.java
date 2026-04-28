package com.swd.ljdw.api.pojo.function.pack;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteClientFunctionOverlayUpdateDto {

    private Long id;

    private Date expTime;

}
