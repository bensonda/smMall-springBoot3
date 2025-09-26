package com.sm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sm.common.domain.PageDTO;
import com.sm.common.domain.PageQuery;
import com.sm.domain.po.Favorites;
import com.sm.domain.vo.FavoritesVo;

import java.util.List;

public interface IFavoritesService extends IService<Favorites> {
    List<FavoritesVo> listFavorites();

    PageDTO<FavoritesVo> listFavoritesByPage(PageQuery query, String name);
}
