package com.baidu.cloudjob3_2inventory.service;


import com.baidu.cloudjob3_2inventory.entity.Inventory;
import com.baidu.cloudjob3_2inventory.mapper.InventoryMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;


@Service
public class InventoryService {
    @Resource
    private InventoryMapper inventoryMapper;
    @Transactional
    public void insert(Inventory inventory) {
        inventoryMapper.insert(inventory);
    }

    @Transactional
    public void update(Inventory inventory) {
        UpdateWrapper<Inventory> wrapper = new UpdateWrapper<>();
        wrapper.eq("sku", inventory.getSku());
        wrapper.set("num", inventory.getNum());
        inventoryMapper.update(inventory,wrapper);
    }

    public Integer queryCount(Inventory inventory) {
        QueryWrapper<Inventory> wrapper = new QueryWrapper<>();
        wrapper.eq("sku", inventory.getSku());
        Inventory inventory1 = inventoryMapper.selectOne(wrapper);
        return inventory1.getNum();
    }
}
