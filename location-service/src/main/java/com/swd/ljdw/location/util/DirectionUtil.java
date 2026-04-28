package com.swd.ljdw.location.util;
/**
 * 方向判断工具类
 * @author Leon
 * 2019年1月31日 上午9:40:24
 */
public class DirectionUtil {
	private static String[] directionCN={"北","东北","东","东南","南","西南","西","西北"};
	private static String[] directionEN={"North","EastNorth","East","EasSoutht","South","WestSouth","West","WestNorth"};
	
	/**
	 * 根据度数获取方向
	 * @param direction
	 * @param lang
	 * @return
	 */
	public static String getDirection(Integer direction,String lang){
		int index=0;
		if(direction>337&&direction<23){
			index=0;
		}else if(direction>23&&direction<68){
			index=1;
		}else if(direction>68&&direction<113){
			index=2;
		}else if(direction>113&&direction<158){
			index=3;
		}else if(direction>158&&direction<203){
			index=4;
		}else if(direction>203&&direction<248){
			index=5;
		}else if(direction>248&&direction<293){
			index=6;
		}else if(direction>293&&direction<337){
			index=7;
		}
		
		if(lang.contains("CN")){
			return directionCN[index];
		}else{
			return directionEN[index];
		}
		
	}

	public static void main(String[] args) {
		System.out.println(getDirection(90,"CN"));

	}

}
