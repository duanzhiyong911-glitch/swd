package com.swd.ljdw.user.entity.po;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeEnterprise extends Enterprise {

    private Long employeeId;
    private String userName;

}
