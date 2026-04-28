// package com.swd.ljdw.multimedia.elasticjob;
//
// import com.dangdang.ddframe.job.api.ShardingContext;
// import com.swd.ljdw.base.core.annotation.CustomJob;
// import com.swd.ljdw.base.core.service.BaseSimpleJob;
// import com.swd.ljdw.commons.constant.JobStrategy;
// import com.swd.ljdw.multimedia.config.FtpConfig;
// import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
// import com.swd.ljdw.multimedia.mapper.core.VideoStorageMapper;
// import com.swd.ljdw.multimedia.util.FtpUtil;
// import com.swd.ljdw.multimedia.util.LogUtil;
// import lombok.extern.slf4j.Slf4j;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.stereotype.Component;
//
// import java.util.List;
// import java.util.stream.Collectors;
//
// /**
//  * @Description FtpVideoClearJob
//  * @Author wangyi
//  * @Date 2024-11-02
//  */
// @Component
// @CustomJob(cron="0 0 0 1 * ?", jobStrategy = JobStrategy.SIMPLE)
// @Slf4j
// public class FtpVideoClearJob extends BaseSimpleJob {
//
//     @Autowired
//     private VideoStorageMapper videoStorageMapper;
//
//     @Override
//     protected void doExecute(ShardingContext shardingContext) {
//         try {
//             // 获取全部数据
//             List<VideoStorage> videoStorageList = videoStorageMapper.selectList(null);
//             if (videoStorageList == null) {
//                 LogUtil.info("定时清除视频存证列表,列表为空,无需清理");
//                 return;
//             }
//             // 获取成功的path
//             List<String> successPath = videoStorageMapper.selectSuccessPath().stream().map(path -> {
//                 String basePath = path.replaceFirst(FtpConfig.getBaseUrl(), "");
//                 return basePath.substring(basePath.indexOf("/", 1));
//             }).distinct().collect(Collectors.toList());
//
//             // 获取全部path并过滤成功的path
//             List<String> pathList = videoStorageList.stream().map(vs -> {
//                         String downloadUrl = vs.getDownloadUrl();
//                         String basePath = downloadUrl.replaceFirst(FtpConfig.getBaseUrl(), "");
//                         return basePath.substring(basePath.indexOf("/", 1));
//                     }).distinct()
//                     .filter(path -> !successPath.contains(path))
//                     .collect(Collectors.toList());
//             FtpUtil.deleteBatch(pathList);
//         } catch (Exception e) {
//             LogUtil.error("定时清除视频存证列表失败, 错误: {}", e);
//             throw new RuntimeException(e);
//         }
//     }
// }
