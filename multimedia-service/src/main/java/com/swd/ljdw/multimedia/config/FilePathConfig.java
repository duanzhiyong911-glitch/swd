package com.swd.ljdw.multimedia.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2023/3/14
 */
@Data
@Component
public class FilePathConfig {
    @Value("${file-path.voice-input}")
    private String voiceInput;
    @Value("${file-path.voice-output}")
    private String voiceOutput;
    @Value("${file-path.picture-output}")
    private String pictureOutput;
    @Value("${file-path.attach-file}")
    private String attachFile;
    @Value("${file-path.merge-voice}")
    private String mergeVoiceFile;
}
