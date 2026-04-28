package com.swd.ljdw.function.pack.util;

import cn.hutool.core.text.CharSequenceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.StatusLine;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.net.ssl.*;
import javax.servlet.http.HttpServletRequest;
import java.io.*;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * HttpClient工具类
 * @author Leon
 * 2016-6-22 04:00:20
 */
@Slf4j
public class HttpClientUtil {

	private static final String UNKONW_CLIENT = "未知客户端类型";
	public static String getResponse(InputStream input) throws IOException {
		BufferedReader br = new BufferedReader(new InputStreamReader(input,"UTF-8"));
		StringBuffer stringBuffer = new StringBuffer();
		String str = "";
		while ((str = br.readLine()) != null) {
			stringBuffer.append(str);
		}

		return stringBuffer.toString();
	}

	public static String getClientName(HttpServletRequest request) {
		String clientName = "";
		String userAgent = request.getHeader("user-agent");
		if (CharSequenceUtil.isBlank(userAgent)) {
			return UNKONW_CLIENT;
		}

		userAgent = userAgent.toLowerCase();
		if(userAgent.indexOf("micromessenger")!= -1){
			clientName = "微信客户端";
		}else if(userAgent.contains("windows nt")||userAgent.contains("macintosh")) {
			clientName = "电脑网页端";
		}else if(userAgent.contains("mac os")||userAgent.contains("ios")||userAgent.contains("iphone")){
			clientName = "苹果APP";
		}else if(userAgent.contains("android")||userAgent.contains("okhttp")){
			clientName = "安卓APP";
		}else if(userAgent.startsWith("postman")){
			clientName = "Postman";
		}else{
			log.warn("未知userAgent:"+userAgent);
			clientName = UNKONW_CLIENT;
		}
		return clientName;
	}

	public static boolean isPC(HttpServletRequest request) {
		if (request == null) {
			request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		}
		String userAgent = request.getHeader("user-agent");
		//未携带的该请求的
		if (CharSequenceUtil.isBlank(userAgent)) {
			return false;
		}
		userAgent = userAgent.toLowerCase();
		//"微信客户端";
		if(userAgent.indexOf("micromessenger")!= -1) {
			return true;
		}

		//"电脑网页端";
		if(userAgent.contains("windows nt")||userAgent.contains("macintosh")) {
			return true;
		}

		//"苹果APP";
		if(userAgent.contains("mac os")||userAgent.contains("ios")||userAgent.contains("iphone")) {
			return false;
		}

		//"安卓APP";
		if(userAgent.contains("android")||userAgent.contains("okhttp")){
			return false;
		}

		if(userAgent.startsWith("postman")){
			return true;
		}
//		log.warn("未知userAgent:"+userAgent);
		return true;
	}

	/**
	 * 向指定 URL 发送POST方法的请求
	 *
	 * @param url
	 *            发送请求的 URL
	 * @param param
	 *            请求参数，请求参数应该是 name1=value1&name2=value2 的形式。
	 * @return 所代表远程资源的响应结果
	 */
	public static String sendPost(String url, String param){
		PrintWriter out = null;
		BufferedReader in = null;
		StringBuilder result = new StringBuilder();
		try{
			log.debug("http request[POST]:url={}, params={}",url,param);
			URL realUrl = new URL(url);
			// 打开和URL之间的连接
			URLConnection conn = realUrl.openConnection();
			// 设置通用的请求属性
			conn.setConnectTimeout(1000);
			conn.setReadTimeout(1000);
			conn.setRequestProperty("Content-Type", "text/html;charset=UTF-8");
			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
			// 发送POST请求必须设置如下两行
			conn.setDoOutput(true);
			conn.setDoInput(true);
			// 获取URLConnection对象对应的输出流
			out = new PrintWriter(conn.getOutputStream());
			// 发送请求参数
			out.print(param);
			// flush输出流的缓冲
			out.flush();
			// 定义BufferedReader输入流来读取URL的响应
			in = new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"));
			String line;
			while((line = in.readLine()) != null){
				result.append(line);
			}
		}catch(Exception e){
			log.error("http request failed[POST],url={},params={},result={};异常={}", url, param, result.toString(), e.getMessage());
		}finally{
			//使用finally块来关闭输出流、输入流
			try{
				if(out != null){
					out.close();
				}
				if(in != null){
					in.close();
				}
			}catch(IOException ex){
				ex.printStackTrace();
			}
		}
		log.debug("http response[POST]: url={},params={},result={}", url, param, result.toString());
		return result.toString();
	}

	/**
	 * 发送Http post请求, <br> content-Type = application/json
	 * @param jsonStr json转化成的字符串
	 * @param URL 请求url
	 * @return   respond string, return "" if exception
	 */
	public static String doHttpPost(String jsonStr, String URL, String token) {
		byte[] xmlData = jsonStr.getBytes();
		InputStream instr = null;
		try {
			URL url = new URL(URL);
			URLConnection urlCon = url.openConnection();
			urlCon.setDoOutput(true);
			urlCon.setDoInput(true);
			urlCon.setUseCaches(false);
			urlCon.setRequestProperty("content-Type", "application/json");
			if (CharSequenceUtil.isNotBlank(token)) {
				urlCon.setRequestProperty("token", token);
			}
			urlCon.setRequestProperty("charset", "utf-8");
			urlCon.setRequestProperty("Content-length", String.valueOf(xmlData.length));
			DataOutputStream printout = new DataOutputStream(urlCon.getOutputStream());
			printout.write(xmlData);
			printout.flush();
			printout.close();
			instr = urlCon.getInputStream();
			byte[] bis = IOUtils.toByteArray(instr);
			return new String(bis, "UTF-8");
		} catch (Exception e) {
			log.error("doHttpPost,url:{},param:{},error:{}",URL,jsonStr,e.getMessage());
			e.printStackTrace();
			return "";
		} finally {
			if (instr != null) {
				try {
					instr.close();
				} catch (Exception ex) {
					log.error("关闭http流链接失败 ", ex);
					return "";
				}
			}
		}
	}
	/**
	 * post请求（用于请求json格式的参数）
	 * @param url
	 * @param params
	 * @return
	 */
	public static String doPost(String url, String params) throws Exception {

		CloseableHttpClient httpclient = HttpClients.createDefault();
		HttpPost httpPost = new HttpPost(url);// 创建httpPost
		httpPost.setHeader("Accept", "application/json");
		httpPost.setHeader("Content-Type", "application/json");
		String charSet = "UTF-8";
		StringEntity entity = new StringEntity(params, charSet);
		entity.setContentType("application/json");
		httpPost.setEntity(entity);

		CloseableHttpResponse response = null;

		try {

			response = httpclient.execute(httpPost);
			StatusLine status = response.getStatusLine();
			int state = status.getStatusCode();
			if (state == HttpStatus.SC_OK) {
				HttpEntity responseEntity = response.getEntity();
				String jsonString = EntityUtils.toString(responseEntity);
				return jsonString;
			}
			else{
				log.error("请求返回:"+state+"("+url+")");
			}
		}
		finally {
			if (response != null) {
				try {
					response.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
			try {
				httpclient.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		return null;
	}

	public static String sendGet(String url){
		String result = "";
		try{
			URL realUrl = new URL(url);
			//打开和URL之间的连接
			URLConnection conn = realUrl.openConnection();
			//设置通用的请求属性
			conn.setRequestProperty("accept", "*/*");
			conn.setRequestProperty("connection", "Keep-Alive");
			conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");
			conn.setRequestProperty("Charset", "utf-8");
			//建立实际的连接
			conn.connect();
			// 定义 BufferedReader输入流来读取URL的响应
			BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream(),"UTF-8"));
			String line;
			while ((line = in.readLine()) != null) {
				result += line;
			}
		} catch (Exception e) {
			System.out.println("发送GET请求出现异常" + e);
			e.printStackTrace();
		}
		return result;
	}

//	public static String sendPostHttps(String url, String param) {
//		OutputStream out = null;
//		BufferedReader in = null;
//		StringBuilder result = new StringBuilder();
//		try {
//			// 创建SSLContext对象，并使用我们指定的信任管理器初始化
//			TrustManager[] tm = { new HttpsTrustClient() };
//			SSLContext sslContext = SSLContext.getInstance("SSL","SunJSSE");
//			sslContext.init(null, tm, new java.security.SecureRandom());
//			URL realUrl = new URL(url);
//			HostnameVerifier ignoreHostnameVerifier = new HostnameVerifier() {
//				@Override
//				public boolean verify(String s, SSLSession sslsession) {
//					System.out.println("WARNING: Hostname is not matched for cert.");
//					return true;
//				}
//			};
//
///*			SSLContext sslContext = SSLContext.getInstance("SSL");
//			sslContext.init(null, tm, new java.security.SecureRandom());
//
//			// 从上述SSLContext对象中得到SSLSocketFactory对象
//			SSLSocketFactory ssf = sslContext.getSocketFactory();
//			// 打开和URL之间的连接
//			URL realUrl = new URL(url);*/
//
//			HttpsURLConnection conn = (HttpsURLConnection) realUrl.openConnection();
//			HttpsURLConnection.setDefaultHostnameVerifier(ignoreHostnameVerifier);
//			HttpsURLConnection.setDefaultSSLSocketFactory(sslContext.getSocketFactory());
//			//conn.setSSLSocketFactory(ssf);
//			// 设置通用的请求属性
//			conn.setRequestMethod("POST");
//			conn.setRequestProperty("accept", "*/*");
//			conn.setRequestProperty("connection", "Keep-Alive");
//			conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
//
//			//conn.setRequestProperty("Content-Type", "application/json");
//			conn.setRequestProperty("user-agent", "Mozilla/4.0 (compatible; MSIE 6.0; Windows NT 5.1;SV1)");
//			//conn.setRequestProperty("Accept-Charset", "utf-8"); // 设置接收数据的格式
//
//
//			// 发送POST请求必须设置如下两行
//			conn.setDoOutput(true);
//			conn.setDoInput(true);
//
//			conn.connect();
//			log.info("sendPostHttps,url:{},param:{},建立连接成功",url,param);
//
//			// 获取URLConnection对象对应的输出流
//			out = conn.getOutputStream();
//			out.write(param.getBytes(StandardCharsets.UTF_8));
//			/*out = new PrintWriter(conn.getOutputStream());
//			// 发送请求参数
//			out.print(param);*/
//			// flush输出流的缓冲
//			out.flush();
//			//out.close();
//			//获取响应
//			log.info("sendPostHttps,url:{},param:{},发送数据成功",url,param);
//			in = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
//			log.info("sendPostHttps,url:{},param:{},responseCode:{},responseMsg:{}",url,param,conn.getResponseCode(),conn.getResponseMessage());
//
//			if (conn.getResponseCode() == 200) {
//				// 读取响应
//				String line ;
//				while ((line = in.readLine()) != null) {
//					log.info("sendPostHttps,url:{},param:{},result:{}",url,param,line);
//					result.append(line);
//				}
//			}
//
//		} catch (Exception e) {
//			log.error("sendPostHttps,url:{},param:{},errMsg:{}",url,param,e.getMessage());
//			e.printStackTrace();
//		} finally {// 使用finally块来关闭输出流、输入流
//			try {
//				if (out != null) {
//					out.close();
//				}
//				if (in != null) {
//					in.close();
//				}
//			} catch (IOException ex) {
//				ex.printStackTrace();
//			}
//		}
//		return result.toString();
//	}
	/**
	 * post请求以及参数是json
	 *
	 * @param url
	 * @param jsonParams
	 * @return
	 */
	public static String doPostForJson(String url, String jsonParams) {
		CloseableHttpClient httpClient = HttpClients.createDefault();
		HttpPost httpPost = new HttpPost(url);
		RequestConfig requestConfig = RequestConfig.custom().
				setConnectTimeout(180 * 1000).setConnectionRequestTimeout(180 * 1000)
				.setSocketTimeout(180 * 1000).setRedirectsEnabled(true).build();
		httpPost.setConfig(requestConfig);
		httpPost.setHeader("Content-Type", "application/json");
		try {
			httpPost.setEntity(new StringEntity(jsonParams, ContentType.create("application/json", "utf-8")));
			HttpResponse response = httpClient.execute(httpPost);
			if (response != null && response.getStatusLine().getStatusCode() == 200) {
				return EntityUtils.toString(response.getEntity());
			}
		} catch (Exception e) {
			log.error("sendPostHttps,url:{},param:{},errMsg:{}",url,jsonParams,e.getMessage());

			e.printStackTrace();
		} finally {
			if (null != httpClient) {
				try {
					httpClient.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}

		}

		return "";
	}

	public static void main(String[] args) {

//		CarInfo carInfo=new CarInfo();
//		carInfo.setCarNo("365-KT");
//		carInfo.setType("1");
//		carInfo.setCompany("和欣通運股份有限公司");
//		carInfo.setTaxID("86925451");
//
//		List<CarInfo>list=new ArrayList<>();
//		list.add(carInfo);
//
//		String url = "http://dci.taiwanbus.tw:20001/JointService/CarInfo.aspx";
//		try {
//			String sr = doPostForJson( url,JSONObject.toJSONString(list));
//			System.out.println(JSONObject.toJSONString(sr));
//		}catch (Exception e){
//			log.error(e.getMessage());
//		}

	}

}
