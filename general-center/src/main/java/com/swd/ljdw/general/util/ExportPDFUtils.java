package com.swd.ljdw.general.util;

import cn.hutool.core.collection.CollUtil;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import org.apache.commons.collections.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 导出PDF
 * @author gsb
 *
 */
public class ExportPDFUtils {

	public static void main(String[] args) {
		try {
			// 模拟表头（格式：字段名|行合并,列合并）
			String tableHeads = "序号|0,0#设备名称|1,1#开始时间|2,2#结束时间|3,3#里程（km）|4,4#" +
					"行驶时长|5,5#平均速度（km/h）|6,6#最高速度（km/h）|7,7#开始位置|8,8#结束位置|9,9";

			int totalRows = 1000000; //
			List<List<String>> values = new ArrayList<>();

			for (int i = 0; i < totalRows; i++) {
				values.add(Arrays.asList(
						String.valueOf(i + 1),
						"R12L-F-664133",
						"2025-10-13 17:30:02",
						"2025-10-13 17:41:47",
						"6.58",
						"11分45秒",
						"53km/h",
						"108km/h",
						"https://www.google.com/maps?",
						"https://www.google.com/maps?"
				));
			}

			InputStream pdfStream = getPDFStreamByList(tableHeads, values, 1);

			// 保存到本地
			File outputFile = new File("output_100_rows.pdf");
			try (FileOutputStream fos = new FileOutputStream(outputFile)) {
				byte[] buffer = new byte[8192];
				int len;
				while ((len = pdfStream.read(buffer)) != -1) {
					fos.write(buffer, 0, len);
				}
			}

			System.out.println("PDF 已生成：" + outputFile.getAbsolutePath());
			pdfStream.close();

		} catch (Throwable e) {
			e.printStackTrace();
		}
	}


	private static final int ALARM_COLUME = 7;

	/**
	 * 设置头部格式，编码以及文件名称
	 *
	 * @author: saiuna
	 * @Date: 2020/9/29  11:56
	 */
	private static void setHeaderAndFileName(HttpServletResponse response, String fileName,  boolean isAppendTme) {
		/** 头设置 */
		if (isAppendTme) {
			fileName = fileName + "_" + DateTimeUtil.getNowTimeYMD();
		}
		//设置浏览器打开文件格式
		response.setContentType("application/pdf");
		//下载文件的默认名称
		try {
			/** gb2312才能兼容所有浏览器 */
			response.setHeader("Content-Disposition", "attachment;filename=" + new String(fileName.getBytes("utf-8"), "ISO8859-1") + ".pdf");
		} catch (UnsupportedEncodingException e) {
			throw new BaseException(SourceErrorType.SERVICE);
		}
		response.setCharacterEncoding("UTF-8");
	}

	public static void exprotPDF(HttpServletResponse response,List<List<String>>lists,String fileName)  {
		exprotPDFByList(response,  fileName, null, lists, false);
	}

	public static void exprotPDF(HttpServletResponse response, String fileName, String headers, List<List<String>> lists)  {
		exprotPDFByList(response, fileName, headers, lists, false);
	}

	/***
	 *
	 * @param response
	 * @param fileName
	 * @param lists
	 * @param isAppendTime
	 */
	public static void exprotPDFByList(HttpServletResponse response, String fileName, String headers, List<List<String>> lists, boolean isAppendTime)  {
		setHeaderAndFileName(response, fileName, isAppendTime);
		Document document = new Document(PageSize.A4);
		try {
			BaseFont baseFont = BaseFont.createFont("STSongStd-Light", "UniGB-UCS2-H", false);

			com.itextpdf.text.Font font = new com.itextpdf.text.Font(baseFont, 11);
			com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(baseFont, 14);
			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();

			if(headers != null){
				setPDFHeader(headers, lists.get(0).size(), document, font, titleFont);
			}

			 if (lists.size() > 0 && lists != null) {
				  for (int i = 0; i < lists.size(); i++) {
					  PdfPTable table = new PdfPTable(lists.get(i).size());
					  table.setWidthPercentage(100);
					  PdfPCell cell = new PdfPCell();
					  if (i == 0 && headers == null) {
						  if (lists.get(i).size() > 0 && lists.get(i) != null) {
							  for (int j = 0; j < lists.get(i).size(); j++) {
								  Paragraph p=new Paragraph(lists.get(i).get(j), titleFont);
								  p.setFont(titleFont);
								  // 水平居中
								  cell.setHorizontalAlignment(Element.ALIGN_CENTER);
								  cell.setPhrase(p);
								  cell.setBackgroundColor(new BaseColor(204, 204, 204));
								  // 文档中加入该段落
								  table.addCell(cell);
								  document.add(table);
							  }
						  }
					  }else {
						  if (lists.get(i).size() > 0 && lists.get(i) != null) {
							  for (int j = 0; j < lists.get(i).size(); j++) {
								  Paragraph p=new Paragraph(lists.get(i).get(j),font);
								  p.setFont(font);
								  // 设置段落居中，其中1为居中对齐，2为右对齐，3为左对齐
								  cell.setHorizontalAlignment(Element.ALIGN_CENTER);
								  cell.setPhrase(p);
								  table.addCell(cell);
								  document.add(table);
							  }
						  }
					  }
				  }

			  }
		} catch (Exception e) {
			throw new BaseException(SourceErrorType.SERVICE);
		}finally {
			document.close();
		}
	}

	/**
	 * 列表数据生成输入流
	 * @param headers 文件头
	 * @param lists 列表数据
	 * @return InputStream
	 */
	public static InputStream getPDFStreamByList(String headers, List<List<String>> lists, int exportType)  {
		Document document = new Document(PageSize.A4);
		try {
			BaseFont baseFont = BaseFont.createFont("STSongStd-Light", "UniGB-UCS2-H", false);

			com.itextpdf.text.Font font = new com.itextpdf.text.Font(baseFont, 9);
			com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(baseFont, 14);
//			ByteArrayOutputStream os = new ByteArrayOutputStream();
			File tempFile = File.createTempFile("temp", ".pdf");
			PdfWriter.getInstance(document, new FileOutputStream(tempFile));
			document.open();

			if (CollUtil.isEmpty(lists)) {
				document.add(new Paragraph("no data!"));
				FileInputStream fileInputStream = new FileInputStream(tempFile);
				tempFile.delete();
				return fileInputStream;
			}

			if (ExportTaskConstant.ExportType.alarmTypeList.contains(exportType) && lists.get(0).size() -1 > 10) {
				constructAlarmPdf(headers, lists, document, font, titleFont, ALARM_COLUME);
			} else {
				constructDefaultPdf(headers, lists, document, font, titleFont);
			}

			FileInputStream fileInputStream = new FileInputStream(tempFile);
			tempFile.delete();
			return fileInputStream;
		} catch (Exception e) {
			throw new BaseException(SourceErrorType.SERVICE);
		} finally {
			document.close();
		}
	}

	/**
	 * 需要横向分页的pdf走此方法
	 * @param headers 表头
	 * @param lists 元素
	 * @param document 输出流
	 * @param font 默认字体
	 * @param titleFont 表头字体
	 * @param maxColume 每页最大列数
	 */
	private static void constructAlarmPdf(String headers, List<List<String>> lists, Document document, Font font, Font titleFont, int maxColume) throws Exception {
		List<PdfPTable> titelTables = new ArrayList<>();
		if (headers != null) {
			String[] headLines = headers.split("\\;");
			titelTables = setAlarmPdfHeader(headLines, maxColume, font, titleFont);
		}

		// 横向分页
		List<List<List<String>>> content = ListUtils.subList(lists, maxColume);
		for (int i = 0; i < content.size(); i++) {
			List<List<String>> columeList = content.get(i);
			for (PdfPTable titelTable : titelTables) {
				document.add(titelTable);
			}
			createAlarmTable(headers, columeList, document, font);
			if (i != content.size() - 1) {
				// 手动分页
				document.newPage();
			}
		}
	}

	/**
	 * 填充页面
	 *
	 * @param headers
	 * @param columeList
	 * @param document
	 * @param font
	 */
	private static void createAlarmTable(String headers, List<List<String>> columeList, Document document, Font font) throws Exception {
		String[] head = new String[columeList.size()];
		if (StringUtil.isNotBlank(headers)) {
			String[] headerArr = headers.split("\\;");
			head = headerArr[headerArr.length - 1].split("\\#");
		}

		// 行数
		for (int j = 0; j < columeList.get(0).size() ; j++) {
			int columeSize = columeList.size();
			PdfPTable table = new PdfPTable(columeSize+1);
			table.setWidthPercentage(100);
			// 添加第一列
			if (!head[j].isEmpty()) {
				PdfPCell cell = new PdfPCell();
				cell.setHorizontalAlignment(Element.ALIGN_CENTER);
				cell.setPhrase(new Phrase(head[j].split("\\|")[0], font));
				table.addCell(cell);
			}
			// 列数
			for (int i = 0; i < columeSize; i++) {
				PdfPCell cell = new PdfPCell();
				cell.setHorizontalAlignment(Element.ALIGN_CENTER);
				cell.setPhrase(new Phrase(columeList.get(i).get(j), font));
				table.addCell(cell);
			}
			document.add(table);
		}
	}

	private static List<PdfPTable> setAlarmPdfHeader(String[] headLines, int maxColume, Font font, Font titleFont){
		List<PdfPTable> titelTables = new ArrayList<>();
		// header的最后一行不显示
		for (int rowIndex = 0; rowIndex < headLines.length - 1; rowIndex++) {

			PdfPTable table = new PdfPTable(maxColume);
			table.setWidthPercentage(100);

			String headLine = headLines[rowIndex];
			String[] headCols = headLine.split("\\#");

			for (int j = 0; j < headCols.length; j++) {
				PdfPCell cell = new PdfPCell();

				String headCol = headCols[j];
				String[] contentCol = headCol.split("\\|");
				String[] colSpan = contentCol[1].split("\\,");
				int firstCol = Integer.valueOf(colSpan[0]);
				int lastCol = Integer.valueOf(colSpan[1]);
				if (lastCol > firstCol) {
					cell.setColspan(lastCol - firstCol + 1);
				}

				Paragraph p;
				if(rowIndex == 0) {
					p = new Paragraph(contentCol[0], titleFont);
					p.setFont(titleFont);
					// 水平居中
					cell.setHorizontalAlignment(Element.ALIGN_CENTER);
					cell.setBackgroundColor(new BaseColor(204, 204, 204));
				}else {
					p =new Paragraph(contentCol[0],font);
					p.setFont(font);
				}

				cell.setPhrase(p);
				// 文档中加入该段落
				table.addCell(cell);
			}
			titelTables.add(table);
		}
		return titelTables;
	}

	private static void constructDefaultPdf(String headers, List<List<String>> lists, Document document, Font font, Font titleFont) throws Exception {
			if (headers != null) {
				setPDFHeader(headers, lists.get(0).size(), document, font, titleFont);
			}

			if (lists.size() > 0) {
				for (int i = 0; i < lists.size(); i++) {
					PdfPTable table = new PdfPTable(lists.get(i).size());
					table.setWidthPercentage(100);
					PdfPCell cell = new PdfPCell();
					if (i == 0 && headers == null) {
						if (lists.get(i).size() > 0 && lists.get(i) != null) {
							for (int j = 0; j < lists.get(i).size(); j++) {
								Paragraph p = new Paragraph(lists.get(i).get(j), titleFont);
								p.setFont(titleFont);
								// 水平居中
								cell.setHorizontalAlignment(Element.ALIGN_CENTER);
								cell.setPhrase(p);
								cell.setBackgroundColor(new BaseColor(204, 204, 204));
								// 文档中加入该段落
								table.addCell(cell);
								document.add(table);
							}
						}
					} else {
						if (lists.get(i).size() > 0 && lists.get(i) != null) {
							for (int j = 0; j < lists.get(i).size(); j++) {
								Paragraph p = new Paragraph(lists.get(i).get(j), font);
								p.setFont(font);
								// 设置段落居中，其中1为居中对齐，2为右对齐，3为左对齐
								cell.setHorizontalAlignment(Element.ALIGN_CENTER);
								cell.setPhrase(p);
								table.addCell(cell);
								document.add(table);
							}
						}
					}
				}
			}
	}

	/**
	 * 设置 自定义pdf 表头
	 *
	 * @author: zzc
	 * @Date: 2021/9/9  10:00
	 */
	public static void setPDFHeader(String headers, int rows, Document document, com.itextpdf.text.Font font, com.itextpdf.text.Font titleFont) throws Exception{

		String[] headLines = headers.split("\\;");
		for (int rowIndex = 0; rowIndex < headLines.length; rowIndex++) {

			PdfPTable table = new PdfPTable(rows);
			table.setWidthPercentage(100);

			String headLine = headLines[rowIndex];
			String[] headCols = headLine.split("\\#");


			for (int j = 0; j < headCols.length; j++) {
				PdfPCell cell = new PdfPCell();

				String headCol = headCols[j];
				String[] contentCol = headCol.split("\\|");
				String[] colSpan = contentCol[1].split("\\,");
				int firstCol = Integer.valueOf(colSpan[0]);
				int lastCol = Integer.valueOf(colSpan[1]);
				if (lastCol > firstCol) {
					cell.setColspan(lastCol - firstCol + 1);
				}

				Paragraph p;
				if(rowIndex == 0) {
					p = new Paragraph(contentCol[0], titleFont);
					p.setFont(titleFont);
					// 水平居中
					cell.setHorizontalAlignment(Element.ALIGN_CENTER);
					cell.setBackgroundColor(new BaseColor(204, 204, 204));
				}else {
					p =new Paragraph(contentCol[0],font);
					p.setFont(font);
					// 每个字段描述表头也居中
					if(headCols.length == rows){
						cell.setHorizontalAlignment(Element.ALIGN_CENTER);
					}
				}

				cell.setPhrase(p);
				// 文档中加入该段落
				table.addCell(cell);
			}
			document.add(table);
		}
	}

	/**
	 * @author: saiuna
	 * @Date: 2021/1/20  17:13
	 */
	public static void exprotPDF(HttpServletResponse response, String fileName, List<String[]> lists) {
		exprotPDF(response, fileName, lists, false);

	}

	/**
	 * @author: saiuna
	 * @Date: 2021/1/20  17:13
	 */
	public static void exprotPDF(HttpServletResponse response, String fileName, List<String[]> lists, boolean isAppendTime)  {
		setHeaderAndFileName(response, fileName, isAppendTime);
		Document document = new Document(PageSize.A4);
		try {
			BaseFont baseFont = BaseFont.createFont("STSongStd-Light", "UniGB-UCS2-H", false);
			com.itextpdf.text.Font font = new com.itextpdf.text.Font(baseFont, 11);
			com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(baseFont, 14);
			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();
			if (CollectionUtils.isNotEmpty(lists)) {
				for (int i = 0; i < lists.size(); i++) {
					String[] strList = lists.get(i);
					if (strList.length == 0 || strList == null) {
						continue;
					}

					PdfPTable table = new PdfPTable(strList.length);
					table.setWidthPercentage(100);
					PdfPCell cell = new PdfPCell();
					if (i == 0) {
						for (String s : strList) {
							Paragraph p = new Paragraph(s, titleFont);
							p.setFont(titleFont);
							// 水平居中
							cell.setHorizontalAlignment(Element.ALIGN_CENTER);
							cell.setPhrase(p);
							cell.setBackgroundColor(new BaseColor(204, 204, 204));
							// 文档中加入该段落
							table.addCell(cell);
							document.add(table);
						}
					} else {
						for (String s : strList) {
							Paragraph p = new Paragraph(s, font);
							p.setFont(font);
							// 设置段落居中，其中1为居中对齐，2为右对齐，3为左对齐
							cell.setHorizontalAlignment(Element.ALIGN_CENTER);
							cell.setPhrase(p);
							table.addCell(cell);
							document.add(table);
						}
					}
				}
			}
		} catch (Exception e) {
			throw new BaseException(SourceErrorType.SERVICE);
		} finally {
			document.close();
		}
	}
}
