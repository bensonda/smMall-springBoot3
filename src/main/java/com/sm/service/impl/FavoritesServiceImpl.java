package com.sm.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sm.common.domain.PageDTO;
import com.sm.common.domain.PageQuery;
import com.sm.common.utils.BeanUtils;
import com.sm.common.utils.UserContext;
import com.sm.domain.dto.ItemDTO;
import com.sm.domain.po.Favorites;
import com.sm.domain.vo.FavoritesVo;
import com.sm.mapper.FavoritesMapper;
import com.sm.service.IFavoritesService;
import com.sm.service.IItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FavoritesServiceImpl extends ServiceImpl<FavoritesMapper, Favorites> implements IFavoritesService {

    private final IItemService itemService;

    @Override
    public List<FavoritesVo> listFavorites() {
        List<Favorites> list = list(new LambdaQueryWrapper<Favorites>().eq(Favorites::getUserId, UserContext.getUser()));
        ArrayList<Long> longs = new ArrayList<>();
        for (Favorites f:list){
            longs.add(f.getItemId());
        }
        if(longs.isEmpty()) return new ArrayList<>();
        List<ItemDTO> itemDTOS = itemService.queryItemByIds(longs);
        return BeanUtils.copyList(itemDTOS,FavoritesVo.class);
    }

    @Override
    public PageDTO<FavoritesVo> listFavoritesByPage(PageQuery query, String name) {
        Page<Favorites> pageParam = query.toMpPage("create_time", false);
        Page<FavoritesVo> result;
        if (name!=null&& !name.isEmpty()){
            result = baseMapper.selectFavoritesWithItemsAndName(pageParam, UserContext.getUser(),name);
        }else{
            result = baseMapper.selectFavoritesWithItems(pageParam, UserContext.getUser());
        }
        return PageDTO.of(result, FavoritesVo.class);
    }
}
