package com.baidu.cloudjob3_2points.service;


import com.baidu.cloudjob3_2points.entity.Points;
import com.baidu.cloudjob3_2points.mapper.PointsMapper;
import com.baidu.cloudjob3_2points.vo.ResponseVO;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.annotation.Resource;

@Service
public class PointsService {
    @Resource
    private PointsMapper pointsMapper;
    @Transactional
    public void insert(Points points) {
        pointsMapper.insert(points);
    }


    @Transactional
    public void update(@RequestBody Points points) {
        QueryWrapper<Points> wrapper = new QueryWrapper<>();
        wrapper.eq("user_Id", points.getUserId());
        Points selectOne = pointsMapper.selectOne(wrapper);
        UpdateWrapper<Points> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("user_Id", points.getUserId());
        if (selectOne == null) {
            updateWrapper.set("point", points.getPoint());
            pointsMapper.insert(points);
        }else{
            updateWrapper.set("point", points.getPoint().add(selectOne.getPoint()));
            pointsMapper.update(points, updateWrapper);
        }

    }


    }
