package com.swd.ljdw.user.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Random;

/**
 * 图形验证码
 * @author saiuna
 * @Date: 2021/2/25  14:10
 */
public final class ImageUtil {
	// 验证码字符集
	private static final String strChar = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ" ;
	// 字符数量
	private static final int SIZE = 4;
	// 干扰线数量
	private static final int LINES = 5;
	// 宽度
	private static final int WIDTH = 80;
	// 高度
	private static final int HEIGHT = 40;
	// 字体大小
	private static final int FONT_SIZE = 30;

	/**
	 * 生成随机验证码及图片
	 * @return  Object[0]：验证码字符串； Object[1]：验证码图片。
	 * @author saiuna
	 * @Date: 2021/2/25  14:08
	 */
	public static Object[] createImage() {
		StringBuffer sb = new StringBuffer();
		// 创建空白图片
		BufferedImage image = new BufferedImage(
				WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
		Graphics graphic = image.getGraphics();
		graphic.setColor(Color.LIGHT_GRAY);
		// 绘制矩形背景
		graphic.fillRect(0, 0, WIDTH, HEIGHT);
		// 画字符
		Random ran = new Random();
		for (int i = 0; i <SIZE; i++) {
			int n = ran.nextInt(strChar.length());
			graphic.setColor(getRandomColor());
			graphic.setFont(new Font(
					null, Font.BOLD + Font.ITALIC, FONT_SIZE));
			graphic.drawString(
					strChar.charAt(n) + "", i * WIDTH / SIZE, HEIGHT*2/3);
			sb.append(strChar.charAt(n));
		}
		// 画干扰线
		for (int i = 0; i < LINES; i++) {
			graphic.setColor(getRandomColor());
			graphic.drawLine(ran.nextInt(WIDTH), ran.nextInt(HEIGHT),
					ran.nextInt(WIDTH), ran.nextInt(HEIGHT));
		}
		return new Object[]{sb.toString(), image};
	}

	/**
	 * 随机取色
	 */
	public static Color getRandomColor() {
		Random ran = new Random();
		Color color = new Color(ran.nextInt(256),ran.nextInt(256), ran.nextInt(256));
		return color;
	}
	
	public static void main(String[] args) throws IOException {
		Object[] objs = createImage();
		BufferedImage image = (BufferedImage) objs[1];
		try(OutputStream os = new FileOutputStream("d:/captcha.png");) {
			ImageIO.write(image, "png", os);
		} catch (Exception e) {
			e.printStackTrace();
		}
		System.out.println(objs[0]);
	}
 
}