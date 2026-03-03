package com.template.controller;

import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.template.domain.vo.ClassificationVO;
import com.template.service.ICategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 模板分类控制器
 *
 * @author xuyu555
 * @date 2026/2/24 21:35
 */

@RestController
@RequestMapping(value = "/category")
public class TemplateCategoryController extends BaseController {

    @Autowired
    public ICategoryService categoryService;

    @PreAuthorize("@ss.hasPermi('template:category:list')")
    @GetMapping(value = "/list")
    public AjaxResult list(@RequestParam(name = "classificationName", required = false) String categoryName) {
        List<ClassificationVO> classificationVOList = categoryService.list(categoryName);
        return success(classificationVOList);
    }

    @PreAuthorize("@ss.hasPermi('template:category:add')")
    @PostMapping(value = "/add")
    public AjaxResult add(@RequestBody ClassificationVO classificationVO) {
        int row = categoryService.addCategory(classificationVO);
        if(row>0){
            return AjaxResult.success("添加成功");
        }
        return error("添加失败");
    }

    @PreAuthorize("@ss.hasPermi('template:category:update')")
    @PutMapping(value = "/update")
    public AjaxResult update(@RequestBody ClassificationVO classificationVO) {
        int row = categoryService.updateCategory(classificationVO);
        if(row>0){
            return success("修改成功");
        }
        return error("修改失败");
    }

    @DeleteMapping(value = "/delete/{id}")
    public AjaxResult deleteById(@PathVariable(value = "id")Long id) {
        int row = categoryService.deleteCategoryById(id);
        if (row > 0) {
            return success("删除成功");
        }
        return warn("存在子分类，不允许删除");
    }
}