package com.template.mapper;

import com.template.domain.vo.TemplateVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 算法模板mapper
 *
 * @author xuyu555
 * @date 2026/1/23 17:12
 */
@Mapper
public interface TemplateMapper {

    public List<TemplateVO> selectTemplateByUserId(Long userId);

}