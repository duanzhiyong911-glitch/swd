package com.swd.ljdw.api.pojo.user.punchrecord;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.Serializable;
import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemotePunchRecordListDto {

    private List<String> imeiList;
    private String startTime;
    private String endTime;
    private Integer timeZoneSecond;

}
