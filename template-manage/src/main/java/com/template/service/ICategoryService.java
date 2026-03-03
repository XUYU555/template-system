package com.template.service;

import com.template.domain.vo.ClassificationVO;

import java.util.List;

/**
 * 模板分类接口类
 *
 * @author xuyu555
 * @date 2026/2/24 21:39
 */
public interface ICategoryService {


    List<ClassificationVO> list(String categoryName);

    int addCategory(ClassificationVO classificationVO);

    int updateCategory(ClassificationVO classificationVO);

    int deleteCategoryById(Long id);
}