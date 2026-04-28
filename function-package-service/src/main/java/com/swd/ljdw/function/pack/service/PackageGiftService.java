package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;

/**
 * @author zcone
 */
public interface PackageGiftService {

    void settingPackage(TokenUser userToken, MultipartFile file, Long packId, Integer uploadType, String[] imeis, HttpServletResponse response);

}
