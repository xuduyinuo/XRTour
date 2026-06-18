package com.xrtour.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xrtour.dto.KnowledgeItemRequest;
import com.xrtour.entity.KnowledgeItem;
import com.xrtour.exception.BizException;
import com.xrtour.mapper.KnowledgeItemMapper;
import com.xrtour.service.KnowledgeItemService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class KnowledgeItemServiceImpl extends ServiceImpl<KnowledgeItemMapper, KnowledgeItem> implements KnowledgeItemService {
    @Override
    public KnowledgeItem create(KnowledgeItemRequest request) {
        assertTitleUnique(request.getTitle(), null);
        KnowledgeItem item = new KnowledgeItem();
        BeanUtils.copyProperties(request, item);
        item.setTitle(request.getTitle().trim());
        item.setStatus(item.getStatus() == null ? 1 : item.getStatus());
        item.setSort(item.getSort() == null ? 0 : item.getSort());
        save(item);
        return item;
    }

    @Override
    public KnowledgeItem update(Long id, KnowledgeItemRequest request) {
        if (getById(id) == null) {
            throw new BizException("知识条目不存在");
        }
        assertTitleUnique(request.getTitle(), id);
        KnowledgeItem item = new KnowledgeItem();
        BeanUtils.copyProperties(request, item);
        item.setId(id);
        item.setTitle(request.getTitle().trim());
        updateById(item);
        return getById(id);
    }

    @Override
    public void changeStatus(Long id, Integer status) {
        KnowledgeItem item = getById(id);
        if (item == null) {
            throw new BizException("知识条目不存在");
        }
        item.setStatus(status);
        updateById(item);
    }

    private void assertTitleUnique(String title, Long ignoreId) {
        String value = title == null ? "" : title.trim();
        if (value.isEmpty()) {
            return;
        }
        Long count = count(Wrappers.<KnowledgeItem>lambdaQuery()
                .eq(KnowledgeItem::getTitle, value)
                .ne(ignoreId != null, KnowledgeItem::getId, ignoreId));
        if (count > 0) {
            throw new BizException("知识库标题已存在");
        }
    }
}
