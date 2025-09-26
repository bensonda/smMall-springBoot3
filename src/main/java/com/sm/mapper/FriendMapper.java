package com.sm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sm.domain.po.Friend;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FriendMapper extends BaseMapper<Friend> {
}
