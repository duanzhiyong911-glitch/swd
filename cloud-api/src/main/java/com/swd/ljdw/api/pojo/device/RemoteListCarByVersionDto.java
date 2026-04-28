package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteListCarByVersionDto {

    private Long functionId;

    private Long entId;

    private Integer subFlag;

    private Long groupId;

    private List<Integer> machineTypes;

}
