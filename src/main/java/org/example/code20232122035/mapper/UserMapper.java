package org.example.code20232122035.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.example.code20232122035.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}