package com.swd.ljdw.function.pack.service.feign;

/**
 * @author zcone
 */
public interface ClientFriendService {

    Long getInitiativeRelateFriends(Long userId);

    Long getTotalRelateCount(Long userId);

    Long countValidFriends(Long userId);

    Long countFailureFriends(Long userId);

}
