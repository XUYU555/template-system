package com.template.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

/**
 * 模板分类输出类
 *
 * @author xuyu555
 * @date 2026/2/24 21:42
 */

@Data
public class ClassificationVO {

    private Long id;

    private String categoryName;

    private Long parentId;

    private Long sort;

    private String remark;

    private String createBy;

    private String updateBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}