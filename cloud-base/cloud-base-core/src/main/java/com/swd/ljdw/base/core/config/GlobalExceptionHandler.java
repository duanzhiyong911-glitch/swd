package com.swd.ljdw.base.core.config;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.AbbreviatedErrorType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.internal.engine.ConstraintViolationImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import javax.servlet.http.HttpServletRequest;
import javax.validation.metadata.ConstraintDescriptor;
import java.util.*;

/**
 * 异常拦截
 *
 * @author Leon  2018年5月24日 下午4:06:36
 * @version 1.0
 * @since 2023 -08-03 11:18:08
 */
@Api(tags = "异常拦截")
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	/**
	 * 忽略的错误码。该对应的错误码会忽略打印堆栈
	 */
	private static final Set<String> IGNORE_ERROR_CODES = Collections.unmodifiableSet(new HashSet<String>() {{
		add(ErrorTranslateCode.PLEASE_UPDATE_VERSION.getErrorCode());
		add(ErrorTranslateCode.B_INCORRECT_ACCOUNT_OR_PASSWORD.getErrorCode());
		add("10004");
		add("40005");// 版本管控

        add("-10003");// 旧平台 用户名或者密码错误
	}});


	/**
	 * 自定义异常
	 *
	 * @param request the request
	 * @param e       the e
	 * @return json result
	 */
	@ExceptionHandler(value = { BaseException.class })
	public JsonResult<Object> handleBaseException(HttpServletRequest request, BaseException e){
		String transCode = e.getTransCode();
		String errorCode = e.getErrorCode();
		String message = e.getMessage();
		JsonResult<Object> fail = JsonResponseUtil.fail(errorCode, transCode, message, null, e.getErrorData(), e.getDialog());
		// 只有不在忽略列表中的错误码才会打印日志
		if (!IGNORE_ERROR_CODES.contains(errorCode)) {
			log.error("{}", fail, e);
		} else {
			log.warn("{}", fail);
		}
		return fail;
	}


	/**
	 * 校验异常
	 * org.springframework.web.bind.MethodArgumentNotValidException
	 * @param request the request
	 * @param e       the e
	 * @return json result
	 */
	@ExceptionHandler(value = { MethodArgumentNotValidException.class})
	public JsonResult<Void> handleValidateException(HttpServletRequest request, MethodArgumentNotValidException e){
		BindingResult bindingResult = e.getBindingResult();
		List<ObjectError> allErrors = bindingResult.getAllErrors();
		String defaultMessage = AbbreviatedErrorType.PARAM_ERROR.getErrorDesc();
		String transCode = AbbreviatedErrorType.PARAM_ERROR.getTransCode();
		if (CollectionUtils.isNotEmpty(allErrors)){
			FieldError fieldError = (FieldError)allErrors.get(0);
			defaultMessage = fieldError.getDefaultMessage();
			ConstraintViolationImpl constraintViolation = fieldError.unwrap(ConstraintViolationImpl.class);
			ConstraintDescriptor constraintDescriptor = constraintViolation.getConstraintDescriptor();
			Map<String, Object> attributes = constraintDescriptor.getAttributes();
			if (MapUtils.isNotEmpty(attributes) && attributes.containsKey(ResponseCode.TRANS_CODE)){
				transCode = attributes.get(ResponseCode.TRANS_CODE).toString();
			}
		}
		JsonResult<Void> fail = JsonResponseUtil.fail(
				AbbreviatedErrorType.PARAM_ERROR.getErrorCode(),
				transCode, defaultMessage,
				null,
				null
		);
		log.error("{}", fail, e);
		return fail;
	}

	/**
	 * @RequestParam注解校验异常
	 * org.springframework.web.bind.MissingServletRequestParameterException
	 * , MissingServletRequestParameterException
	 * @param request the request
	 * @param e       the e
	 * @return json result
	 */
	@ExceptionHandler(value = { MissingServletRequestParameterException.class})
	public JsonResult<Void> handleParameterMissingException(HttpServletRequest request, MissingServletRequestParameterException e){
		String message = e.getMessage();
		JsonResult<Void> fail = JsonResponseUtil.fail(
				AbbreviatedErrorType.PARAM_ERROR.getErrorCode(),
				AbbreviatedErrorType.PARAM_ERROR.getTransCode(), message,
				null,
				null
		);
		log.error("{}", fail, e);
		return fail;
	}

	/**
	 * 处理文件上传超出最大限制异常的处理器
	 * 当上传文件大小超过允许的最大值时，此方法将被调用以处理异常
	 *
	 * @param request HttpServletRequest对象，用于获取请求信息
	 * @param e MaxUploadSizeExceededException对象，表示文件上传大小超出限制的异常
	 * @return 返回一个JsonResult对象，其中包含错误信息
	 */
	@ExceptionHandler(value = { MaxUploadSizeExceededException.class})
	public JsonResult<Void> handleMaxUploadSizeExceededException(HttpServletRequest request, MaxUploadSizeExceededException e){
		String message = e.getMessage();
		JsonResult<Void> fail = JsonResponseUtil.fail(
				DetailedErrorType.FILE_SIZE_ERROR.getErrorCode(),
				DetailedErrorType.FILE_SIZE_ERROR.getTransCode(), DetailedErrorType.FILE_SIZE_ERROR.getErrorDesc(),
				null,
				null
		);
		log.error("{}, exception message: {}", fail, message, e);
		return fail;
	}

	@ExceptionHandler(value = { HttpMessageNotReadableException.class})
	public JsonResult<Void> handleHttpMessageNotReadableException(HttpServletRequest request, HttpMessageNotReadableException e){
		String message = e.getMessage();
		JsonResult<Void> fail = JsonResponseUtil.fail(
				AbbreviatedErrorType.REQUEST_ERROR.getErrorCode(),
				AbbreviatedErrorType.REQUEST_ERROR.getTransCode(), AbbreviatedErrorType.REQUEST_ERROR.getErrorDesc(),
				null,
				null
		);
		log.error("{}, exception message: {}", fail, message, e);
		return fail;
	}

	/**
	 * 兜底最大异常
	 *
	 * @param request the request
	 * @param e       the e
	 * @return json result
	 */
	@ExceptionHandler(value = { Exception.class })
	@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
	public JsonResult<Void> handleValidateException(HttpServletRequest request, Exception e){
		String message = e.getMessage();
		message = StringUtils.isBlank(message)?SourceErrorType.SERVICE.getErrorDesc():message;
		JsonResult<Void> fail = JsonResponseUtil.fail(
				SourceErrorType.SERVICE.getErrorCode(),
				SourceErrorType.SERVICE.getTransCode(), message,
				null,
				null
		);
		log.error("{}", fail, e);
		return fail;
	}

}
