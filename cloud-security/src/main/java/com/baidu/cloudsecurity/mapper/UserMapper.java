package com.baidu.cloudsecurity.mapper;

import com.baidu.cloudsecurity.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import jakarta.annotation.Resource;

import java.util.List;

public interface UserMapper extends BaseMapper<User> {

    User selectByIdMap1();

    User selectByIdMap2();
    User selectByIdMap3();
    User selectByIdMap4();

    List<User> selectByIdMap5();
}
