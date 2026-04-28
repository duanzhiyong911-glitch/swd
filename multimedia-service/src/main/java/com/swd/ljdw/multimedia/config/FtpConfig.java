package com.swd.ljdw.multimedia.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * @Description FtpConfig
 * @Author wangyi
 * @Date 2024-07-09
 */
@Configuration
@ConfigurationProperties(prefix = "video")
public class FtpConfig {
    
    protected static String formatUrl;
    
    protected static String mergeVideoUrl;
    
    protected static String fileSizeUrl;
    
    protected static String deleteUrl;
    
    protected static String createDirUrl;
    
    protected static String storeUrl;
    
    protected static String baseUrl;
    
    protected static String webHookHost;
    
    protected static Integer webHookPort;
    // protected static String webHookUrl;
    
    protected static String deleteBatchUrl;
    
    protected static String downloadUrl;
    
    protected static Long waitMinutes;
    
    public void setDownloadUrl(String downloadUrl) {
        FtpConfig.downloadUrl = downloadUrl;
    }
    
    public void setWaitMinutes(Long waitMinutes) {
        FtpConfig.waitMinutes = waitMinutes;
    }
    
    public void setFileSizeUrl(String fileSizeUrl) {
        FtpConfig.fileSizeUrl = fileSizeUrl;
    }

    public void setFormatUrl(String formatUrl) {
        FtpConfig.formatUrl = formatUrl;
    }

    public void setMergeVideoUrl(String mergeVideoUrl) {
        FtpConfig.mergeVideoUrl = mergeVideoUrl;
    }
    
    public void setDeleteUrl(String deleteUrl) {
        FtpConfig.deleteUrl = deleteUrl;
    }
    
    public void setCreateDirUrl(String createDirUrl) {
        FtpConfig.createDirUrl = createDirUrl;
    }
    
    public void setStoreUrl(String storeUrl) {
        FtpConfig.storeUrl = storeUrl;
    }
    
    public void setBaseUrl(String baseUrl) {
        FtpConfig.baseUrl = baseUrl;
    }

    public void setWebHookHost(String webHookHost) {
        FtpConfig.webHookHost = webHookHost;
    }

    public void setWebHookPort(Integer webHookPort) {
        FtpConfig.webHookPort = webHookPort;
    }
    
    /*
    public void setWebHookUrl(String webHookUrl) {
        FtpConfig.webHookUrl = webHookUrl;
    }
   */
    
    public void setDeleteBatchUrl(String deleteBatchUrl) {
        FtpConfig.deleteBatchUrl = deleteBatchUrl;
    }
    
    /**
     * 获取
     * @return videoFormatUrl
     */
    public static String getFormatUrl() {
        return formatUrl;
    }
    
    /**
     * 获取
     * @return mergeVideoUrl
     */
    public static String getMergeVideoUrl() {
        return mergeVideoUrl;
    }
    
    /**
     * 获取
     * @return fileSizeUrl
     */
    public static String getFileSizeUrl() {
        return fileSizeUrl;
    }
    
    /**
     * 获取
     * @return deleteUrl
     */
    public static String getDeleteUrl() {
        return deleteUrl;
    }
    
    /**
     * 获取
     * @return createDirUrl
     */
    public static String getCreateDirUrl() {
        return createDirUrl;
    }
    
    /**
     * 获取
     * @return storeUrl
     */
    public static String getStoreUrl() {
        return storeUrl;
    }
    
    /**
     * 获取
     * @return baseUrl
     */
    public static String getBaseUrl() {
        return baseUrl;
    }
    
    /**
     * 获取
     * @return webHookHost
     */
    public static String getWebHookHost() {
        return webHookHost;
    }
    
    /**
     * 获取
     * @return webHookPort
     */
    public static Integer getWebHookPort() {
        return webHookPort;
    }
    
    /*
    /**
     * 获取
     * @return webHookUrl
     *
    public static String getWebHookUrl() {
        return webHookUrl;
    }
    */
    
    /**
     * 获取
     * @return deleteBatchUrl
     */
    public static String getDeleteBatchUrl() {
        return deleteBatchUrl;
    }
    
    /**
     * 获取
     * @return downloadUrl
     */
    public static String getDownloadUrl() {
        return downloadUrl;
    }
    
    /**
     * 获取
     * @return waitMinutes
     */
    public static Long getWaitMinutes() {
        return waitMinutes;
    }
    
    public String toString() {
        return "FtpConfig{videoFormatUrl = " + formatUrl + ", mergeVideoUrl = " + mergeVideoUrl + ", fileSizeUrl = " + fileSizeUrl + ", deleteUrl = " + deleteUrl + ", createDirUrl = " + createDirUrl + ", storeUrl = " + storeUrl + ", baseUrl = " + baseUrl + ", webHookHost = " + webHookHost + ", webHookPort = " + webHookPort + ", deleteBatchUrl = " + deleteBatchUrl + "}";
    }
}
