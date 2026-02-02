package com.template.service;

import com.template.domain.vo.TemplateCategoryVO;
import com.template.domain.vo.TemplateVO;

import java.util.List;

/**
 * 模板控制器实现接口
 *
 * @author xuyu555
 * @date 2026/1/23 16:45
 */

public interface ITemplateService {

    List<TemplateVO> selectTemplateList(Long userId, Integer isCollect, String templateName, Integer categoryId);

    List<TemplateCategoryVO> selectCategoryList(Long categoryId);

    int deleteTemplates(Long[] ids);
}