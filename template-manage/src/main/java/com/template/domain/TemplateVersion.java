package com.template.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 算法模板版本
 *
 * @author xuyu555
 * @date 2026/1/22 10:18
 */
public class TemplateVersion extends BaseEntity {

    // 唯一标识
    private Long id;

    // 关联模板ID
    private Long templateId;

    // 版本号
    private String versionNum;

    // 增量存储：和上一版本的差异内容
    private String diffContent;

    // 版本备注
    private String versionRemark;

}