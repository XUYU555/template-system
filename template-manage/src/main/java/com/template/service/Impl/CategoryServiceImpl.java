package com.template.service.Impl;

import com.ruoyi.common.utils.SecurityUtils;
import com.template.domain.vo.ClassificationVO;
import com.template.mapper.CategoryMapper;
import com.template.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 模板分类实现器
 *
 * @author xuyu555
 * @date 2026/2/24 21:40
 */

@Service
public class CategoryServiceImpl implements ICategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<ClassificationVO> list(String categoryName) {
        String username = SecurityUtils.getUsername();
        return categoryMapper.selectClassificationByUserId(categoryName, username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int addCategory(ClassificationVO classificationVO) {
        String username = SecurityUtils.getUsername();
        classificationVO.setCreateBy(username);
        return categoryMapper.add(classificationVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateCategory(ClassificationVO classificationVO) {
        String username = SecurityUtils.getUsername();
        classificationVO.setUpdateBy(username);
        return categoryMapper.update(classificationVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteCategoryById(Long id) {
       int children = categoryMapper.selectChildrenByCategoryId(id);
       if(children != 0) {
           return 0;
       }
       return categoryMapper.deleteCategoryById(id);
    }
}