package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.dto.mid.EnterpriseDTO;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/21
 */
public interface EnterpriseService {

    EnterpriseDTO getByEntId(Long entId);

    EnterpriseDTO getParentEntById(Long entId);

    List<EnterpriseDTO> getParentEntListById(Long entId);

    List<EnterpriseDTO> getChildEntListById(Long entId);
}
