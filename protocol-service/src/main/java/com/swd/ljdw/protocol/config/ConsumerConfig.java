package com.swd.ljdw.protocol.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2023/3/14
 */

@Component
@Data
public class ConsumerConfig {

    @Value("#{'${consumer.lbs-location-only-first-allow-machine-ids}'.split(',')}")
    private List<Integer> lbsLocationOnlyFirstAllowMachineIds;

}
