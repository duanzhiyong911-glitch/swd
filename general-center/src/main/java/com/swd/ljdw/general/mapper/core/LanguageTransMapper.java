package com.swd.ljdw.general.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.general.entity.dto.GetOrderTransReqDto;
import com.swd.ljdw.general.entity.dto.mid.LangTransDto;
import com.swd.ljdw.general.entity.po.LanguageTrans;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LanguageTransMapper {
    int save(LanguageTrans languageTrans);

    int update(LanguageTrans languageTrans);

    int delete(@Param("type") String type, @Param("code") Integer code);

    List<LangTransDto> getAllByLang(String lang);

    List<LanguageTrans> getByCodes(@Param("codeList") List<Integer> codeList);

    IPage<LanguageTrans> getOrderTransPage(@Param("page") Page<LanguageTrans> page, @Param("param") GetOrderTransReqDto dto);

    Integer getMaxOrderTransCode();

    void addOrderTrans(LanguageTrans languageTrans);

    List<LanguageTrans> getOrderTransCodeByCn(String cn);

    void deleteOrderTrans(Long id);

    void updateOrderTrans(LanguageTrans languageTrans);

    List<LanguageTrans> getAll();

    int countByTrans(LanguageTrans languageTrans);
}
