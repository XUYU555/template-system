package com.template.domain.dto;

import com.ruoyi.common.utils.StringUtils;
import com.template.domain.AlgorithmTemplate;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 模板创建Dto
 *
 * @author xuyu555
 * @date 2026/1/22 10:54
 */
@Data
public class TemplateCreateDto {

    private Long templateId;

    // 模板名称
    @NotNull(message = "模板名称不能为空")
    private String templateName;

    // 算法源代码
    @NotNull(message = "源代码不能为空")
    private String codeContent;

    // 代码备注
    private String codeRemark;

    // 算法运行说明
    private String runDesc;

    // 模板分类ID
    private Long[] categoryId;

    // 编程语言
    private String languageType;

    // 标签，用逗号分割
    private String[] tags;

    private Boolean permissionType;

    private Boolean isCollect ;

    public AlgorithmTemplate getTemplate() {
        AlgorithmTemplate algorithmTemplate = new AlgorithmTemplate();
        algorithmTemplate.setTemplateName(templateName);
        algorithmTemplate.setCodeContent(codeContent);
        algorithmTemplate.setCodeRemark(codeRemark);
        algorithmTemplate.setCategoryId(categoryId[categoryId.length - 1]);
        algorithmTemplate.setLanguageType(languageType);
        algorithmTemplate.setRunDesc(runDesc);
        algorithmTemplate.setTags(StringUtils.join(tags, ","));
        algorithmTemplate.setPermissionType(permissionType? "public": "private");
        algorithmTemplate.setIsCollect(isCollect? 1: 0);
        return algorithmTemplate;
    }
}