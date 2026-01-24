package com.template.service.Impl;

import com.template.domain.AlgorithmTemplate;
import com.template.domain.vo.TemplateVO;
import com.template.mapper.TemplateMapper;
import com.template.service.ITemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    @Override
    public List<TemplateVO> selectByUserId(Long userId) {
        List<AlgorithmTemplate> algorithmTemplates = templateMapper.selectTemplateByUserId(userId);
        return TemplateVO.formatList(algorithmTemplates);
    }
}
