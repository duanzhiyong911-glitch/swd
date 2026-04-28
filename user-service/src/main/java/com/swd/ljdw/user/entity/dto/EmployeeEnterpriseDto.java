package com.swd.ljdw.user.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEnterpriseDto extends EnterpriseDto {

    private Long employeeId;
    private String userName;

}
