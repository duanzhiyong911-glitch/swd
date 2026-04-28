package com.swd.ljdw.user.controller;


import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.Place;
import com.swd.ljdw.user.entity.pojo.PlaceDTO;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.service.PlaceService;
import com.swd.ljdw.user.util.StringUtil;
import com.swd.ljdw.user.util.excel.ExcelPoiTools;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 地点
 * @author Leon 
 * 2017年2月24日 下午5:51:05
 */

@Api(tags = "POI兴趣点")
@Slf4j
@RestController
@RequestMapping("/place")
public class PlaceController extends AbstractController{
	@Autowired
	private PlaceService placeService;

	@ApiOperation("添加地点")
	@PostMapping(value = "/add")
	public JsonResult<Void> add(@RequestBody Place place) {
		TokenUser userToken = getTokenUser();
		placeService.insert(place, place.getMapType(), userToken);
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "批量添加POI")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "file", value = "文件", dataType = "MultipartFile", dataTypeClass = MultipartFile.class),
	})
	@PostMapping(value = "/addBatch")
	public JsonResult<List<PlaceDTO>> addBatch(@RequestParam("file") MultipartFile file) {
		TokenUser userToken = getTokenUser();
		String originalFilename = file.getOriginalFilename();
		if(CharSequenceUtil.isEmpty(originalFilename) || originalFilename.lastIndexOf(".") < 0){
			throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
		}
		//获取文件的后缀名
		String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
		if (suffix.equalsIgnoreCase(".sh")
			|| suffix.equalsIgnoreCase(".bat")
			|| suffix.equalsIgnoreCase(".cmd"))
		{
			log.warn("上传文件后缀名不合法，后缀名=" + suffix);
			throw new BaseException(DetailedErrorType.FILE_TYPE_NOT_SUPPORT);
		}
		List<PlaceDTO> errorData = new ArrayList<>();
		List<PlaceDTO> placeList = null;
		//解析excel
		try(InputStream inputStream = file.getInputStream())
		{
			//build Workbook
			Workbook workbook = WorkbookFactory.create(inputStream);
			//get Sheet who index with zero
			Sheet sheet = workbook.getSheetAt(0);
			//默认为0， 从第1行读取
			int startRow = 1;
			int endRow = sheet.getLastRowNum() + 1;
			if (endRow <= 1){
				return JsonResponseUtil.fail(AbbreviatedErrorType.UPLOAD_FILE_ERROR);
			}
			placeList = new ArrayList<>(endRow + 1);
			for (int i = startRow; i < endRow; i++) {
				//获取需要读取内容的行
				Row row = sheet.getRow(i);
				if (row == null) {
					continue;
				}
				PlaceDTO temp = new PlaceDTO();
				temp.setName(ExcelPoiTools.convertCell(row.getCell(0)));
				String iconType = ExcelPoiTools.convertCell(row.getCell(1));
				//特殊处理, 保持精度
				String strLon = String.valueOf(row.getCell(2));
				Double lon =  strLon.equalsIgnoreCase("null")  ? null : Double.valueOf(strLon);

				String strLat = String.valueOf(row.getCell(3));
				Double lat = strLat.equalsIgnoreCase("null")  ? null : Double.valueOf(strLat);
				temp.setLongitude(lon);
				temp.setLatitude(lat);
				temp.setRemark(ExcelPoiTools.convertCell(row.getCell(5)));
				temp.setGroupName(ExcelPoiTools.convertCell(row.getCell(4)));
				if (StringUtil.isBlank(temp.getName()) || lat == null || lon == null
						|| StringUtil.isBlank(iconType)) {
					temp.setIconType(null);
					temp.setId(i);
					errorData.add(temp);
				} else {
					temp.setIconType(Integer.valueOf(iconType));
					placeList.add(temp);
				}
			}
		} catch (Exception e) {
			log.error("addBatch error... ", e);
			throw new BaseException(SourceErrorType.SERVICE);
		}
		if (!errorData.isEmpty()) {
			return JsonResponseUtil.fail(SourceErrorType.SERVICE, errorData);
		}
		if (!placeList.isEmpty()){
			placeService.addBatch(placeList, userToken);
		}
		return JsonResponseUtil.succ(placeList);
	}

	@ApiOperation("修改地点")
	@PostMapping(value = "/update")
	public JsonResult<Void> update(@RequestBody Place place) {
		TokenUser tokenUser = getTokenUser();
		placeService.update(place, place.getMapType(), tokenUser);
		return JsonResponseUtil.succ();
	}

	@ApiOperation(value = "删除")
	@ApiImplicitParams({
			@ApiImplicitParam(name = "placeId", value = "地点ID", dataType = "Integer", dataTypeClass = Integer.class, required = true)
	})
	@PostMapping(value = "/del")
	public JsonResult<Void> del(@RequestParam Integer placeId) {
		placeService.delete(placeId);
		return JsonResponseUtil.succ();
	}

}