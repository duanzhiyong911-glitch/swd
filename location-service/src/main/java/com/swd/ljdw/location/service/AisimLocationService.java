package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.po.Position;

/**
 * @author zcone
 */
public interface AisimLocationService {

    void processLocation(Position position);

}
