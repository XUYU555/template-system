package com.template.mapper;

import com.template.domain.vo.ClassificationVO;
import com.template.domain.vo.TemplateCategoryVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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

    List<ClassificationVO> selectClassificationByUserId(@Param(value = "categoryName") String categoryName,
                                                        @Param(value = "createBy") String createBy);

    int add(ClassificationVO classificationVO);

    int update(ClassificationVO classificationVO);

    int selectChildrenByCategoryId(Long id);

    int deleteCategoryById(Long id);
}