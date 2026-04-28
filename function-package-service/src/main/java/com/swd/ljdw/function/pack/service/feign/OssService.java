package com.swd.ljdw.function.pack.service.feign;

import java.util.List;

/**
 * @author zcone
 */
public interface OssService {

    List<String> listFileUrl(String path);

}
