/**
 * 
 */
package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddBatchReqDto;
import com.swd.ljdw.user.entity.dto.req.UserPreferenceAddReqDto;
import com.swd.ljdw.user.entity.pojo.Userperfence;

import java.util.List;

/**偏好设置service
 *  @author gsb
 *
 * @date 2020年4月8日  
 */
public interface UserPerfenceService {
	
	/**
	 * 添加
	 * @param perfence
	 */
    void add(Userperfence perfence);
    
    /**
     * 更新
     * @param userId
     * @param perfenceId
     */
    void update(Long userId, Integer fkIdType, Long perfenceId,String perfenceString);
    
    /**
     * 删除
     * @param userId
     * @param perfenceId
     */
    void del(Long userId, Integer fkIdType, Long perfenceId);
    
    /**
     * 根据userId perfenceId查询
     *
     * @param userId
     * @param fkIdType
     * @param perfenceId
     * @return
     */
    Userperfence queryByUserIdAndPerfenceId(Long userId, Integer fkIdType, Long perfenceId);

    void addOrUpdateBatch(TokenUser user, UserPreferenceAddBatchReqDto userPreferenceAddBatchReqDto);

    void addOrUpdate(TokenUser user, UserPreferenceAddReqDto userPreferenceAddReqDto);
    
    List<Userperfence> getByUserId(Long fkId, Integer fkIdType);

    boolean sendEmailByPerfence(TokenUser user, String title, String context);

    void addFeedbackConfig(Boolean open, String emails);

    String getUserMileagePerfence(Long fkId, Integer fkIdType);
}
