package com.baidu.cloudjob3_2points.controller;

import com.baidu.cloudjob3_2points.entity.Points;
import com.baidu.cloudjob3_2points.service.PointsService;
import com.baidu.cloudjob3_2points.vo.ResponseVO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
public class PointsController {
    @Resource
    PointsService pointsService;



    @PostMapping("/api/points/insert")
    public ResponseEntity<ResponseVO> insert(@RequestBody Points points) {
        pointsService.insert(points);
        return ResponseEntity.ok(new ResponseVO(points));
    }

    @PostMapping("/api/points/update")
    public ResponseEntity<ResponseVO> update(@RequestBody Points points) {
        pointsService.update(points);
        return ResponseEntity.ok(new ResponseVO(points));
    }

}
