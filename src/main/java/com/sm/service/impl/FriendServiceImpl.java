package com.sm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.common.utils.UserContext;
import com.sm.domain.po.Friend;
import com.sm.mapper.FriendMapper;
import com.sm.service.IFriendService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements IFriendService {
    @Override
    public List<Long> queryFriends() {
        List<Friend> list = lambdaQuery().eq(Friend::getUserId, UserContext.getUser()).orderByDesc(Friend::getUpdateTime).list();
        List<Long> relist = new ArrayList<>();
        for (Friend f :list){
            relist.add(f.getFriendId());
        }
        return relist;
    }
}
