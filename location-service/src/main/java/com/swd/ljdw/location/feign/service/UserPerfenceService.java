/**
 * 
 */
package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;

/**偏好设置service
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
public interface UserPerfenceService {

    RemoteUserperfenceDto queryByUserIdAndPerfenceId(Long userId, Long perfenceId);
    
    
}
