package com.template.controller;


import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.template.domain.dto.TemplateCreateDto;
import com.template.domain.vo.TemplateVO;
import com.template.service.ITemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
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
    @GetMapping(value = "/list")
    public TableDataInfo getTemplateList(@RequestParam(name = "userId") Long userId,
                                            @RequestParam(name = "isCollect", required = false) Integer isCollect,
                                            @RequestParam(name = "templateName", required = false)  String templateName,
                                            @RequestParam(name = "categoryId", required = false) Integer categoryId) {
        startPage();
        List<TemplateVO> templateVOS = templateService.selectTemplateList(userId, isCollect, templateName, categoryId);
        return getDataTable(templateVOS);
    }

    @PreAuthorize("@ss.hasPermi('template:category:list')")
    @GetMapping(value = "/category/{categoryId}")
    public AjaxResult getCategoryList(@PathVariable Long categoryId) {
        return success(templateService.selectCategoryList(categoryId));
    }

    @Log(title = "算法模板管理", businessType = BusinessType.DELETE)
    @PreAuthorize("@ss.hasPermi('template:user:delete')")
    @DeleteMapping(value = "/delete")
    public AjaxResult delete(@RequestBody Long[] templateIds) {
        if (templateIds == null || templateIds.length == 0) {
            return AjaxResult.error("删除失败");
        }
        int rows = templateService.deleteTemplates(templateIds);
        return rows > 0 ?success("删除成功") :AjaxResult.error("删除失败");
    }

    @Log(title = "算法模板管理系统", businessType = BusinessType.INSERT)
    @PreAuthorize("@ss.hasPermi('template:user:add')")
    @PostMapping(value = "/add")
    public AjaxResult add(@Validated @RequestBody TemplateCreateDto templateCreateDto) {
        if(templateCreateDto == null) {
            return AjaxResult.error("请输入模板信息");
        }
        int rows = templateService.addTemplate(templateCreateDto);
        if (rows > 0) {
            return success("添加成功");
        }
        return AjaxResult.error("添加失败");
    }

    @Log(title = "算法模板管理系统", businessType = BusinessType.UPDATE)
    @PutMapping(value = "/update")
    public AjaxResult update(@Validated @RequestBody TemplateCreateDto templateCreateDto) {
        if(templateCreateDto == null) {
            return AjaxResult.error("请输入模板信息");
        }
        int row = templateService.update(templateCreateDto);
        if (row > 0) {
            return success("修改成功");
        }
        return AjaxResult.error("修改失败");
    }

}