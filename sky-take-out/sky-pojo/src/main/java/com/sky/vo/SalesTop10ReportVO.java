package com.sky.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 销量排名Top10报表视图对象
 * 用于返回销量排名前10的商品数据，包含商品名称列表和销量列表
 * 数据格式为逗号分隔的字符串，便于前端图表展示
 * 
 * @author sky
 * @since 2024-01-01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SalesTop10ReportVO implements Serializable {

    /**
     * 商品名称列表，以逗号分隔，例如：鱼香肉丝,宫保鸡丁,水煮鱼
     */
    private String nameList;

    /**
     * 销量列表，以逗号分隔，例如：260,215,200
     */
    private String numberList;

}
