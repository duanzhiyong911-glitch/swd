package com.swd.ljdw.user.entity.openapi;

import java.util.List;

/**
 * @author LSY
 * @since 2022/8/5
 */
public class BaiduReverseGeocoding {

    private Integer status;
    private ResultDTO result;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public ResultDTO getResult() {
        return result;
    }

    public void setResult(ResultDTO result) {
        this.result = result;
    }

    public static class ResultDTO {
        private LocationDTO location;
        private String formattedAddress;
        private String business;
        private AddressComponentDTO addressComponent;
        private List<?> pois;
        private List<?> roads;
        private List<?> poiRegions;
        private String sematicDescription;
        private Integer cityCode;

        public LocationDTO getLocation() {
            return location;
        }

        public void setLocation(LocationDTO location) {
            this.location = location;
        }

        public String getFormattedAddress() {
            return formattedAddress;
        }

        public void setFormattedAddress(String formattedAddress) {
            this.formattedAddress = formattedAddress;
        }

        public String getBusiness() {
            return business;
        }

        public void setBusiness(String business) {
            this.business = business;
        }

        public AddressComponentDTO getAddressComponent() {
            return addressComponent;
        }

        public void setAddressComponent(AddressComponentDTO addressComponent) {
            this.addressComponent = addressComponent;
        }

        public List<?> getPois() {
            return pois;
        }

        public void setPois(List<?> pois) {
            this.pois = pois;
        }

        public List<?> getRoads() {
            return roads;
        }

        public void setRoads(List<?> roads) {
            this.roads = roads;
        }

        public List<?> getPoiRegions() {
            return poiRegions;
        }

        public void setPoiRegions(List<?> poiRegions) {
            this.poiRegions = poiRegions;
        }

        public String getSematicDescription() {
            return sematicDescription;
        }

        public void setSematicDescription(String sematicDescription) {
            this.sematicDescription = sematicDescription;
        }

        public Integer getCityCode() {
            return cityCode;
        }

        public void setCityCode(Integer cityCode) {
            this.cityCode = cityCode;
        }

        public static class LocationDTO {
            private Double lng;
            private Double lat;

            public Double getLng() {
                return lng;
            }

            public void setLng(Double lng) {
                this.lng = lng;
            }

            public Double getLat() {
                return lat;
            }

            public void setLat(Double lat) {
                this.lat = lat;
            }
        }

        public static class AddressComponentDTO {
            private String country;
            private Integer countryCode;
            private String countryCodeIso;
            private String countryCodeIso2;
            private String province;
            private String city;
            private Integer cityLevel;
            private String district;
            private String town;
            private String townCode;
            private String distance;
            private String direction;
            private String adcode;
            private String street;
            private String streetNumber;

            public String getCountry() {
                return country;
            }

            public void setCountry(String country) {
                this.country = country;
            }

            public Integer getCountryCode() {
                return countryCode;
            }

            public void setCountryCode(Integer countryCode) {
                this.countryCode = countryCode;
            }

            public String getCountryCodeIso() {
                return countryCodeIso;
            }

            public void setCountryCodeIso(String countryCodeIso) {
                this.countryCodeIso = countryCodeIso;
            }

            public String getCountryCodeIso2() {
                return countryCodeIso2;
            }

            public void setCountryCodeIso2(String countryCodeIso2) {
                this.countryCodeIso2 = countryCodeIso2;
            }

            public String getProvince() {
                return province;
            }

            public void setProvince(String province) {
                this.province = province;
            }

            public String getCity() {
                return city;
            }

            public void setCity(String city) {
                this.city = city;
            }

            public Integer getCityLevel() {
                return cityLevel;
            }

            public void setCityLevel(Integer cityLevel) {
                this.cityLevel = cityLevel;
            }

            public String getDistrict() {
                return district;
            }

            public void setDistrict(String district) {
                this.district = district;
            }

            public String getTown() {
                return town;
            }

            public void setTown(String town) {
                this.town = town;
            }

            public String getTownCode() {
                return townCode;
            }

            public void setTownCode(String townCode) {
                this.townCode = townCode;
            }

            public String getDistance() {
                return distance;
            }

            public void setDistance(String distance) {
                this.distance = distance;
            }

            public String getDirection() {
                return direction;
            }

            public void setDirection(String direction) {
                this.direction = direction;
            }

            public String getAdcode() {
                return adcode;
            }

            public void setAdcode(String adcode) {
                this.adcode = adcode;
            }

            public String getStreet() {
                return street;
            }

            public void setStreet(String street) {
                this.street = street;
            }

            public String getStreetNumber() {
                return streetNumber;
            }

            public void setStreetNumber(String streetNumber) {
                this.streetNumber = streetNumber;
            }
        }
    }
}
