package com.template.domain.dto;

import lombok.Data;

/**
 * 模板创建Dto
 *
 * @author xuyu555
 * @date 2026/1/22 10:54
 */
@Data
public class TemplateCreateDto {
    // 主键ID
    private Long id;

    // 模板名称
    private String templateName;

    // 算法源代码
    private String codeContent;

    // 代码备注
    private String codeRemark;

    // 算法运行说明
    private String runDesc;

    // 模板分类ID
    private Long categoryId;

    // 编程语言
    private String languageType;

    // 标签，用逗号分割
    private String tags;
}