package com.swd.ljdw.base.core.service.address;

import com.google.common.collect.Maps;

import java.util.Map;

/**
 * @author zcone
 */
public interface AddressParser {

    Map<Integer, AddressParser> addressParserMap = Maps.newHashMap();

    int getAddressParsePlatform();

    String getAddressByPlatform(Double lon, Double lat, String geoKey);

}
