package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户报表视图对象
 * 用于返回用户报表数据，包含日期列表、用户总量列表和新增用户列表
 * 数据格式为逗号分隔的字符串，便于前端图表展示
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserReportVO implements Serializable {

    /**
     * 日期列表，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     */
    private String dateList;

    /**
     * 用户总量列表，以逗号分隔，例如：200,210,220
     */
    private String totalUserList;

    /**
     * 新增用户列表，以逗号分隔，例如：20,21,10
     */
    private String newUserList;

}
