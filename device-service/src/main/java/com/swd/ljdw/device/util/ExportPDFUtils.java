package com.swd.ljdw.device.util;

import cn.hutool.core.collection.CollUtil;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import org.apache.commons.collections.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 导出PDF
 * @author gsb
 *
 */
public class ExportPDFUtils {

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
			response.setHeader("Content-Disposition", "attachment;filename=" + new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO8859-1") + ".pdf");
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
	public static InputStream getPDFStreamByList(String headers, List<List<String>> lists)  {
		Document document = new Document(PageSize.A4);
		try {
			BaseFont baseFont = BaseFont.createFont("STSongStd-Light", "UniGB-UCS2-H", false);

			com.itextpdf.text.Font font = new com.itextpdf.text.Font(baseFont, 11);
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


	/***
	 *
	 * @param response
	 * @param fileName
	 * @param lists
	 * @param isAppendTime
	 */
	public static void exprotPDFByList2(HttpServletResponse response, String fileName, String headers, List<List<String>> lists, boolean isAppendTime)  {
		setHeaderAndFileName(response, fileName, isAppendTime);
		Document document = new Document(PageSize.A4);
		try {
			BaseFont baseFont = BaseFont.createFont("STSongStd-Light", "UniGB-UCS2-H", false);

			com.itextpdf.text.Font font = new com.itextpdf.text.Font(baseFont, 11);
			com.itextpdf.text.Font titleFont = new com.itextpdf.text.Font(baseFont, 14);
			PdfWriter.getInstance(document, response.getOutputStream());
			document.open();
			Integer numColumns = null;
			PdfPTable table = null;
			if (!CollUtil.isEmpty(lists)) {
				table = new PdfPTable(lists.get(0).size());
				numColumns = lists.get(0).size();
			}else {
				String[] headLines = headers.split("\\;");
				String headLine = headLines[headLines.length - 1];
				String[] headCols = headLine.split("\\#");
				table = new PdfPTable(headCols.length);
				numColumns = headCols.length;
			}
			// 动态调整字体大小
			float baseFontSize = 12; // 基本字体大小
			float fontSize = Math.max(baseFontSize * 10 / numColumns, 6); // 根据列数调整字体大小，最小为6
			Font fontRow = new Font(baseFont, fontSize);
			table.setWidthPercentage(100);
			if(headers != null){
				setPDFHeader(headers, table, font, titleFont);
			}
			if (lists.size() > 0 && lists != null) {
				for (int i = 0; i < lists.size(); i++) {
					PdfPCell cell = new PdfPCell();
					if (i == 0 && headers == null) {
						if (lists.get(i).size() > 0 && lists.get(i) != null) {
							for (int j = 0; j < lists.get(i).size(); j++) {
								Paragraph p=new Paragraph(lists.get(i).get(j), fontRow);
								p.setFont(titleFont);
								// 水平居中
								cell.setHorizontalAlignment(Element.ALIGN_CENTER);
								cell.setPhrase(p);
								cell.setBackgroundColor(new BaseColor(204, 204, 204));
								// 文档中加入该段落
								table.addCell(cell);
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
							}
						}
					}
				}
			}
			document.add(table);
		} catch (Exception e) {
			throw new BaseException(SourceErrorType.SERVICE);
		}finally {
			document.close();
		}
	}


	/**
	 * 设置 自定义pdf 表头
	 *
	 * @author: zzc
	 * @Date: 2021/9/9  10:00
	 */
	public static void setPDFHeader(String headers, PdfPTable table, com.itextpdf.text.Font font, com.itextpdf.text.Font titleFont) {
		String[] headLines = headers.split("\\;");
		for (int rowIndex = 0; rowIndex < headLines.length; rowIndex++) {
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
					cell.setHorizontalAlignment(Element.ALIGN_LEFT);
				}

				cell.setPhrase(p);
				// 文档中加入该段落
				table.addCell(cell);
			}
		}
	}
}
