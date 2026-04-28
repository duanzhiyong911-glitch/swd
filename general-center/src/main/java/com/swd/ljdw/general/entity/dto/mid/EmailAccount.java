package com.swd.ljdw.general.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
public class EmailAccount {

    /** host */
    private String host;
    /** 发送方 */
    private String from;
    /** 发送用户 */
    private String user;
    /** 发送用户密码 */
    private String password;

}
