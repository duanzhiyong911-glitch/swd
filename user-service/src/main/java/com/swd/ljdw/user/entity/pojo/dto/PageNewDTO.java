package com.swd.ljdw.user.entity.pojo.dto;

import lombok.Data;

import java.util.List;

@Data
public class PageNewDTO<T> {

  private  List<T> list;

  private Integer totalCount;



}
