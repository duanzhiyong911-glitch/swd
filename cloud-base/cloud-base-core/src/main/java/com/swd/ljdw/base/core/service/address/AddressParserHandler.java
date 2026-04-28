package com.swd.ljdw.base.core.service.address;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;

/**
 * @author zcone
 */
@Component
@Slf4j
public class AddressParserHandler {

//    @Autowired
//    private List<AddressParser> addressParserHandlerList;

//    private static Map<Integer, AddressParser> addressParserMap;

//    @PostConstruct
//    private void postConstruct() {
//        initAddressParserByPlatform();
//    }
//
//    private void initAddressParserByPlatform() {
//        if (CollectionUtils.isEmpty(addressParserHandlerList)) {
//            addressParserMap = Collections.emptyMap();
//            return;
//        }
//
//        Map<Integer, AddressParser> tempMap = new HashMap<>(addressParserHandlerList.size());
//        for (AddressParser addressParser : addressParserHandlerList) {
//            int addressParsePlatform = addressParser.getAddressParsePlatform();
//            AddressParser usedAddressParser = tempMap.putIfAbsent(addressParsePlatform, addressParser);
//            if (Objects.nonNull(usedAddressParser)) {
//                log.info("地址解析{}存在不同处理：已使用{}，未使用{}", addressParsePlatform, usedAddressParser, addressParser);
//            }
//        }
//        addressParserMap = Collections.unmodifiableMap(tempMap);
//    }

    public static AddressParser getAddressParser(Integer addressParsePlatform) {
        return AddressParser.addressParserMap.get(addressParsePlatform);
    }

}
