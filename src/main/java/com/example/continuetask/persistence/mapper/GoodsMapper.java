package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.GoodsEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface GoodsMapper extends BaseMapper<GoodsEntity> {

    @Select("SELECT * FROM goods WHERE id = #{id} FOR UPDATE")
    GoodsEntity selectByIdForUpdate(@Param("id") Long id);
}

