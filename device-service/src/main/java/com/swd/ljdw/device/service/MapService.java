package com.swd.ljdw.device.service;

import java.util.Map;

public interface MapService {

    String getAddress(Double lon, Double lat, String lang, Boolean customUser);

    String getAddressForApi(Double lon, Double lat);
}
