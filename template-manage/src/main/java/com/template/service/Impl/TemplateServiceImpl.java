package com.template.service.Impl;

import com.template.domain.vo.TemplateCategoryVO;
import com.template.domain.vo.TemplateVO;
import com.template.mapper.CategoryMapper;
import com.template.mapper.TemplateMapper;
import com.template.service.ITemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 模板管理服务类
 *
 * @author xuyu555
 * @date 2026/1/23 16:49
 */

@Service
public class TemplateServiceImpl implements ITemplateService {


    @Autowired
    private TemplateMapper templateMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<TemplateVO> selectTemplateList(Long userId, Integer isCollect, String templateName, Integer categoryId) {
        return templateMapper.selectTemplateList(userId, isCollect, templateName, categoryId);
    }

    @Override
    public List<TemplateCategoryVO> selectCategoryList(Long categoryId) {
        return categoryMapper.selectCategoryByCategoryId(categoryId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteTemplates(Long[] ids) {
        int count = 0;
        for (Long templateId : ids) {
            templateMapper.deleteTemplateById(templateId);
            count++;
        }
        return count;
    }
}
