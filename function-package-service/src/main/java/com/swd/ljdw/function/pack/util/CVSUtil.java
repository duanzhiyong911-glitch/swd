package com.swd.ljdw.function.pack.util;

import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * CVS������
 * @author Leon 
 * 2018��10��24�� ����1:37:40
 */
public class CVSUtil {
	/**
	 * ��ȡCVS�ļ�
	 * @param path
	 * @return
	 */
	public static List<String> readCVS(String path){
		List<String> cars=new ArrayList<String>();
		
		File csv = new File(path); 
		BufferedReader br = null;
		try {
			br = new BufferedReader(new InputStreamReader(new FileInputStream(csv),"GBK"));
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		String line = "";
		String everyLine = "";
		try {
			while ((line = br.readLine()) != null){
				everyLine = line;
				cars.add(everyLine);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return cars;
	}

	public static List<String> readCVS(MultipartFile file){
		List<String> cars=new ArrayList<>();

		BufferedReader br;
		try {
			br = new BufferedReader(new InputStreamReader(file.getInputStream(), "gbk"));
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
		String line = "";
		String everyLine = "";
		try {
			while ((line = br.readLine()) != null){
				everyLine = line;
				cars.add(everyLine);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}

		return cars;
	}

}
