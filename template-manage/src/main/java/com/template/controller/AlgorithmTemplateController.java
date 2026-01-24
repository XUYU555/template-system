package com.template.controller;


import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.page.TableDataInfo;
import com.template.domain.vo.TemplateVO;
import com.template.service.ITemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 算法模板控制类
 *
 * @author xuyu555
 * @date 2026/1/22 10:51
 */
@RestController
@RequestMapping(value = "/template")
public class AlgorithmTemplateController extends BaseController {

    @Autowired
    private ITemplateService templateService;

    @PreAuthorize("@ss.hasPermi('template:user:list')")
    @GetMapping(value = "/user/list")
    public TableDataInfo selectTemplateList(@RequestParam(name = "userId") Long userId) {
        startPage();
        List<TemplateVO> templateVOS = templateService.selectByUserId(userId);
        return getDataTable(templateVOS);
    }

}