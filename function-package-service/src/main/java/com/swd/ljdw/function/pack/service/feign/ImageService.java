package com.swd.ljdw.function.pack.service.feign;

import java.util.List;

/**
 * @author zcone
 */
public interface ImageService {

    List<String> selectUnionUserImageLatest(List<String> imageIds);

}
