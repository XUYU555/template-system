package com.template.service;

import com.template.domain.vo.TemplateVO;

import java.util.List;

/**
 * 模板控制器实现接口
 *
 * @author xuyu555
 * @date 2026/1/23 16:45
 */

public interface ITemplateService {

    public List<TemplateVO> selectByUserId(Long userId );
}