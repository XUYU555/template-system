package com.template.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.template.domain.AlgorithmTemplate;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 算法模板输出类
 *
 * @author xuyu555
 * @date 2026/1/23 16:50
 */
@Data
public class TemplateVO {

    // 主键ID
    private Long id;

    // 创建者用户ID
    private Long userId;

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

    // 权限（公开/私人）
    private String permissionType;

    // 访问量
    private Integer visitCount;

    // 收藏标志
    private Integer isCollect;

    // 更新时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date updateTime;

    // 转化为VO类
    public static TemplateVO format(AlgorithmTemplate template) {
        TemplateVO templateVO = new TemplateVO();
        templateVO.setId(template.getId());
        templateVO.setUserId(template.getUserId());
        templateVO.setTemplateName(template.getTemplateName());
        templateVO.setCodeContent(template.getCodeContent());
        templateVO.setCodeRemark(template.getCodeRemark());
        templateVO.setRunDesc(template.getRunDesc());
        templateVO.setCategoryId(template.getCategoryId());
        templateVO.setLanguageType(template.getLanguageType());
        templateVO.setTags(template.getTags());
        templateVO.setPermissionType(template.getPermissionType());
        templateVO.setVisitCount(template.getVisitCount());
        templateVO.setIsCollect(template.getIsCollect());
        templateVO.setUpdateTime(template.getUpdateTime());
        return templateVO;
    }

    public static List<TemplateVO> formatList(List<AlgorithmTemplate> templateList) {
        List<TemplateVO> templateVOList = new ArrayList<>();
        for (AlgorithmTemplate template : templateList) {
            templateVOList.add(format(template));
        }
        return templateVOList;
    }
}