package com.swd.ljdw.alarm.config;

import com.swd.ljdw.alarm.entity.dto.mid.OpenSourceAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.OpenSourcePosVo;
import com.swd.ljdw.alarm.entity.dto.mq.YunkangAlarmVo;
import com.swd.ljdw.alarm.entity.dto.mq.YunkangPosVo;
import lombok.Data;
import org.apache.http.Header;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author LSY
 * @since 2023/8/2
 */
@Configuration
public class OpenSourceSpecialConfig {

    /**
     * 云康数据推送实体转换
     * @param fkId 云康数据用户id
     * @return 推送实体转换配置
     */
    @Bean
    @ConditionalOnProperty(name = "open-source-special-config.yunkang.enable")
    public Config<YunkangPosVo, YunkangAlarmVo> yunkangOpenSourceSpecialConfig(@Value("${open-source-special-config.yunkang.fk-id}") Long fkId,
                                                                               @Value("${open-source-special-config.yunkang.fk-id-type}") Integer fkIdType,
                                                                               @Value("#{${open-source-special-config.yunkang.headers}}") Map<String, String> headerMap) {
        return new Config<>(fkId, fkIdType, YunkangPosVo::from, YunkangAlarmVo::formList, headerMap);
    }

    @Data
    public static class Config<P, A> {
        private Long fkId;
        private Integer fkIdType;
        private Function<OpenSourcePosVo, P> posFunc;
        private Function<List<OpenSourceAlarmDto>, A> alarmFunc;
        private List<Header> header;

        public Config(Long fkId, Integer fkIdType, Function<OpenSourcePosVo, P> posFunc, Function<List<OpenSourceAlarmDto>, A> alarmFunc) {
            this.fkId = Objects.requireNonNull(fkId);
            this.fkIdType = Objects.requireNonNull(fkIdType);
            this.posFunc = Objects.requireNonNull(posFunc);
            this.alarmFunc = Objects.requireNonNull(alarmFunc);
        }

        public Config(Long fkId, Integer fkIdType, Function<OpenSourcePosVo, P> posFunc, Function<List<OpenSourceAlarmDto>, A> alarmFunc, Map<String, String> headerMap) {
            this(fkId, fkIdType, posFunc, alarmFunc);
            headerMap = Optional.ofNullable(headerMap)
                    .orElse(Collections.emptyMap());
            this.header = headerMap.entrySet().stream()
                    .map(entry -> new BasicHeader(entry.getKey(), entry.getValue()))
                    .collect(Collectors.toList());
        }

        public static final Config<OpenSourcePosVo, List<OpenSourceAlarmDto>> DEFAULT = new Config<>(0L, 0, Function.identity(), Function.identity());
    }
}
