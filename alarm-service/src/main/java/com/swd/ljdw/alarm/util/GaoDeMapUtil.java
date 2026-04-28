package com.swd.ljdw.alarm.util;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 爬围栏数据用
 *
 * @author: saiuna
 * @Date: 2020/12/1  17:06
 */
public class GaoDeMapUtil {

    private static final String GAODE = "https://geo.datav.aliyun.com/areas_v2/bound/";

    private static final String PATH = "C:" + File.separator + "Users" + File.separator + "seeworld" + File.separator + "Desktop" + File.separator
            + "geo";

    public static String getGaoDeJson(String name) {
        String url = GAODE + name;
        return httpRequest(url, null, null);
    }

    /**
     * 发起http请求
     *
     * @author: saiuna
     * @Date: 2020/12/1  17:07
     */
    public static String httpRequest(String requestUrl, String requestMethod, String outputStr) {
        StringBuffer buffer = null;
        try {
            URL url = new URL(requestUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            conn.setDoInput(true);

            conn.setRequestMethod(StringUtil.isBlank(requestMethod) ? "GET" : requestMethod);
            conn.connect();
            //往服务器端写内容 也就是发起http请求需要带的参数
            if (null != outputStr) {
                OutputStream os = conn.getOutputStream();
                os.write(outputStr.getBytes("utf-8"));
                os.close();
            }

            //读取服务器端返回的内容
            InputStream is = conn.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, "utf-8");
            BufferedReader br = new BufferedReader(isr);
            buffer = new StringBuffer();
            String line = null;
            while ((line = br.readLine()) != null) {
                buffer.append(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return buffer.toString();
    }


    public static void gentorFile(String name) {
        name += ".json";
        String gaoDeJson = getGaoDeJson(name);
        if (StringUtil.isBlank(gaoDeJson)) {
            System.out.println("失败的名称 -------------" + name);
            return;
        }

        String filePath = PATH + File.separator + name;

        // 标记文件生成是否成功
        // 生成json格式文件
        try {
            // 保证创建一个新文件
            File file = new File(filePath);
            if (!file.getParentFile().exists()) { // 如果父目录不存在，创建父目录
                file.getParentFile().mkdirs();
            }
            if (file.exists()) { // 如果已存在,删除旧文件
                file.delete();
            }
            file.createNewFile();
            // 将格式化后的字符串写入文件
            Writer write = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
            write.write(gaoDeJson);
            write.flush();
            write.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println(gaoDeJson);

    }

}
