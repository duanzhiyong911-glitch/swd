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
public class RemoteCarImeiReqDto {

    private List<String> imeis;

    private List<Long> entIds;

    public RemoteCarImeiReqDto (List<String> imeis) {

        this.imeis = imeis;
    }
}
