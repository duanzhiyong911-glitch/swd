package com.swd.ljdw.device.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Data
@Component
public class FilePathConfig {
    @Value("${file-path.annex-file}")
    private String annexFile;
}
