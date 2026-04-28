package com.swd.ljdw.protocol.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data
public class FtpUploadConfig {

    @Value("${ftp.server.ip}")
    private String ip;

    @Value("${ftp.server.port}")
    private Integer port;

    @Value("${ftp.server.username}")
    private String username;

    @Value("${ftp.server.password}")
    private String password;

    @Value("${ftp.server.base.path}")
    private String basePath;
}
