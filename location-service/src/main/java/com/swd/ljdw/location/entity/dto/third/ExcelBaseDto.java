package com.swd.ljdw.location.entity.dto.third;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExcelBaseDto {
    private String tableHeaders;
    private List<List<String>> rows;
}
