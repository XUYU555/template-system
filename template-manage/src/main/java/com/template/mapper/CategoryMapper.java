package com.template.mapper;

import com.template.domain.vo.TemplateCategoryVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 模板分类Mapper
 *
 * @author xuyu555
 * @date 2026/1/25 11:45
 */
@Mapper
public interface CategoryMapper {

    List<TemplateCategoryVO> selectCategoryByCategoryId(Long categoryId);
}