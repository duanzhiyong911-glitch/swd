package com.swd.ljdw.device.util;

import java.io.*;


/**
 * 文件工具类
 * 
 * @author Leon 2014-5-16 上午09:32:09
 */
public class FileUtils {

	/**
	 * 删除单个文件
	 * @param sPath  被删除文件的文件名
	 * @return 单个文件删除成功返回true，否则返回false
	 */
	public static boolean deleteFile(String sPath) {
		boolean flag = false;
		File file = new File(sPath);
		// 路径为文件且不为空则进行删除
		if (file.isFile() && file.exists()) {
			file.delete();
			flag = true;
		}
		return flag;
	}

	/**
	 * 递归删除文件
	 */
	public static void deleteRecursionFile(File file){
		if(file.isFile()){
			file.delete();
		}else {
			for (File listFile : file.listFiles()) {
				deleteRecursionFile(listFile);
			}
			file.delete();
		}
	}
	
	/**
	* 创建目录
	* @param destDirName 目标目录名
	* @return 目录创建成功返回true，否则返回false
	*/
	public static boolean createDir(String destDirName) {
	    File dir = new File(destDirName);
	    if(dir.exists()) {
	     return false;
	    }
	    if(!destDirName.endsWith(File.separator))
	     destDirName = destDirName + File.separator;
	    // 创建单个目录
	    if(dir.mkdirs()) {
	     return true;
	    } else {
	     return false;
	    }
	}
	
	/** 
	  * 创建文件 
	  * @param fileName 
	  * @return 
	  */  
	public static boolean createFile(String fileName) {
		try {
			File file=new File("D://a.txt");
			if (!file.exists()) {
				file.createNewFile();
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return true;
	}
	
	/**
	 * 写txt文本
	 * @param content
	 * @param path
	 * @return
	 */
	public static boolean writeTxtFile(String content, String path) {
		RandomAccessFile mm = null;
		boolean flag = false;
		FileOutputStream o = null;
		try {
			File file=new File(path);
			if (!file.exists()) {
				file.createNewFile();
			}
			o = new FileOutputStream(file);
			o.write(content.getBytes("GBK"));
			o.close();
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (mm != null) {
				try {
					mm.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
		return flag;
	}
	
	public static String readFileToString(String resFilePath)throws IOException {
		return readFileToString(resFilePath,"UTF-8");
	}
	
	public static String readFileToString(String resFilePath,String encoding)throws IOException {
		File resFile = new File(resFilePath);
		String content = org.apache.commons.io.FileUtils.readFileToString(resFile, encoding);
		return content;
	}


	public static void close(Closeable closeable) throws Exception{
		if(closeable != null){
			closeable.close();
		}
	}
	
	public static void main(String[] args){
		writeTxtFile("aaaa\r\nddd\r\nccc","D://a.txt");
	}

}
