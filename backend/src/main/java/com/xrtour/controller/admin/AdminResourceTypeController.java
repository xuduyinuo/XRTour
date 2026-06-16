package com.xrtour.controller.admin;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xrtour.common.Result;
import com.xrtour.dto.ResourceTypeRequest;
import com.xrtour.entity.ResourceTypeDict;
import com.xrtour.service.ResourceTypeDictService;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/resource-types")
public class AdminResourceTypeController {
    private final ResourceTypeDictService resourceTypeService;

    public AdminResourceTypeController(ResourceTypeDictService resourceTypeService) {
        this.resourceTypeService = resourceTypeService;
    }

    @GetMapping
    public Result<List<ResourceTypeDict>> list() {
        return Result.ok(resourceTypeService.list(Wrappers.<ResourceTypeDict>lambdaQuery()
                .orderByAsc(ResourceTypeDict::getSort)
                .orderByDesc(ResourceTypeDict::getCreateTime)));
    }

    @PostMapping
    public Result<ResourceTypeDict> create(@Valid @RequestBody ResourceTypeRequest request) {
        ResourceTypeDict type = new ResourceTypeDict();
        BeanUtils.copyProperties(request, type);
        type.setStatus(type.getStatus() == null ? 1 : type.getStatus());
        type.setSort(type.getSort() == null ? 0 : type.getSort());
        resourceTypeService.save(type);
        return Result.ok(type);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ResourceTypeRequest request) {
        ResourceTypeDict type = new ResourceTypeDict();
        BeanUtils.copyProperties(request, type);
        type.setId(id);
        resourceTypeService.updateById(type);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resourceTypeService.removeById(id);
        return Result.ok();
    }
}
