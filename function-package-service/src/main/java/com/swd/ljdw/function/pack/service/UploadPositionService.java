package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.function.pack.entity.pojo.phone.vo.PhoneAvailableFunc;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @author yanzu
 * @description 上传位置信息
 * @create 2023-06-26 14:24
 **/
public interface UploadPositionService {

    PhoneAvailableFunc getPhoneAvailableFunc(Long userId);

    Map<String, List<String>> settingPackage(TokenUser userToken, MultipartFile file, Long packId, Integer uploadType, String[] phones);
}
