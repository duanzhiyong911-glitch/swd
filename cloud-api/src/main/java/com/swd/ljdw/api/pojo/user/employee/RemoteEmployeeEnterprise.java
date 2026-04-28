package com.swd.ljdw.api.pojo.user.employee;

import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteEmployeeEnterprise extends RemoteEnterprise {

    private Long employeeId;
    private String userName;

}
