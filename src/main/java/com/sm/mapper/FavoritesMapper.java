package com.sm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sm.domain.po.Favorites;
import com.sm.domain.vo.FavoritesVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
@Mapper
public interface FavoritesMapper extends BaseMapper<Favorites> {

    @Select("SELECT f.*, i.name, i.price, i.image FROM favorites f " +
            "LEFT JOIN item i ON f.item_id = i.id " +
            "WHERE f.user_id = #{userId} " +
            "ORDER BY f.create_time DESC")
    Page<FavoritesVo> selectFavoritesWithItems(Page<Favorites> page, @Param("userId") Long userId);
    @Select("SELECT f.*, i.name, i.price, i.image FROM favorites f " +
            "LEFT JOIN item i ON f.item_id = i.id " +
            "WHERE f.user_id = #{userId} " +
            "And i.name like CONCAT('%', #{name}, '%')"+
            "ORDER BY f.create_time DESC")
    Page<FavoritesVo> selectFavoritesWithItemsAndName(Page<Favorites> pageParam,@Param("userId") Long userId,@Param("name") String name);
}
