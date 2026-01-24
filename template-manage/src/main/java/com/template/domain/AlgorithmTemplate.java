package com.template.domain;

import com.ruoyi.common.core.domain.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 算法模板类
 *
 * @author xuyu555
 * @date 2026/1/21 17:32
 */

@EqualsAndHashCode(callSuper = true)
@Data
public class AlgorithmTemplate extends BaseEntity {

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

}