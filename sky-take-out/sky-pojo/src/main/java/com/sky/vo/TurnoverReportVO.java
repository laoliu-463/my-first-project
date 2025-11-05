package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 营业额报表视图对象
 * 用于返回营业额报表数据，包含日期列表和营业额列表
 * 数据格式为逗号分隔的字符串，便于前端图表展示
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TurnoverReportVO implements Serializable {

    /**
     * 日期列表，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     */
    private String dateList;

    /**
     * 营业额列表，以逗号分隔，例如：406.0,1520.0,75.0
     */
    private String turnoverList;

}
