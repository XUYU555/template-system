package com.template.mapper;

import com.template.domain.AlgorithmTemplate;
import com.template.domain.dto.TemplateCreateDto;
import com.template.domain.vo.TemplateVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 算法模板mapper
 *
 * @author xuyu555
 * @date 2026/1/23 17:12
 */
@Mapper
public interface TemplateMapper{

    List<TemplateVO> selectTemplateList(@Param(value = "userId") Long userId,
                                        @Param(value = "isCollect") Integer isCollect,
                                        @Param(value = "templateName") String templateName,
                                        @Param(value = "categoryId") Integer categoryId);

    void deleteTemplateById(Long templateId);

    int insertTemplate(AlgorithmTemplate newTemplate);

    int updateTemplate(AlgorithmTemplate template);

    AlgorithmTemplate selectTemplateById(Long templateId);
}