package com.swd.ljdw.device.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件读取
 * @author Leon
 * 2013-12-20 上午11:32:33
 */
public class Text {
	/**读取txt*/
	public static List<String> readText(String filePath) {
		List<String> result=new ArrayList<String>();
		try {
			String encoding = "UTF-8";
			File file = new File(filePath);
			if (file.isFile() && file.exists()) {
				InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);
				BufferedReader bufferedReader = new BufferedReader(read);
				String lineTxt = null;
				while ((lineTxt = bufferedReader.readLine()) != null) {
					result.add(lineTxt);
				}
				read.close();
			} else {
				System.out.println("找不到指定的文件");
			}
		} catch (Exception e) {
			System.out.println("读取文件内容出错");
			e.printStackTrace();
		}
		return result;
	}

	/**读取txt*/
	public static Boolean readTextAndWrite(String filePath) {
		List<String> result=new ArrayList<String>();
		try {
			String encoding = "UTF-8";
			File file = new File(filePath);
			if (file.isFile() && file.exists()) {
				InputStreamReader read = new InputStreamReader(new FileInputStream(file), encoding);
				BufferedReader bufferedReader = new BufferedReader(read);
				String lineTxt = null;
				int count = 0;

				while ((lineTxt = bufferedReader.readLine()) != null) {

						lineTxt = lineTxt.replace("DOU", "','").replace("END", "');").replace("	", "")
								.replace("TOU", "INSERT INTO [dbo].[tPosition]([imei], [pointDt], [pointType], [lon], [lat], [altitude], [speed], [dir], [status], [alarm], [stopTime], [signalMile], [statFlag], [exData], [remark]) VALUES ('");
						result.add(lineTxt);

					count++;
				}
				read.close();
			} else {
				System.out.println("找不到指定的文件");
			}
		} catch (Exception e) {
			System.out.println("读取文件内容出错");
			e.printStackTrace();
		}


		// 标记文件生成是否成功
		// 生成json格式文件
		try {
			// 保证创建一个新文件
			File file = new File("D:\\dataSql2.txt");
			if (!file.getParentFile().exists()) { // 如果父目录不存在，创建父目录
				file.getParentFile().mkdirs();
			}
			if (file.exists()) { // 如果已存在,删除旧文件
				file.delete();
			}
			file.createNewFile();
			// 将格式化后的字符串写入文件
			Writer write = new OutputStreamWriter(new FileOutputStream(file), "UTF-8");
			for (String s : result) {
				write.append(s + "\r\n");
			}
			write.flush();
			write.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return Boolean.TRUE;
	}


	public static void main(String[] args){
		Boolean aBoolean = readTextAndWrite("D:\\data.txt");
		System.out.println("执行结果---" + aBoolean);
	}
}