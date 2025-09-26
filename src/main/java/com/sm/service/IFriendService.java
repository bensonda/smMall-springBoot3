package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.domain.po.Friend;

import java.util.List;

public interface IFriendService extends IService<Friend> {
    List<Long> queryFriends();
}
