package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.GiftReturnPostEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

public interface GiftReturnPostMapper extends BaseMapper<GiftReturnPostEntity> {

    @Select("SELECT * FROM gift_return_post WHERE order_id = #{orderId} LIMIT 1")
    GiftReturnPostEntity selectByOrderId(@Param("orderId") Long orderId);

    @Update("UPDATE gift_return_post SET goods_id = #{goodsId}, image_url = #{imageUrl}, content = #{content} WHERE order_id = #{orderId}")
    int updateByOrderId(@Param("orderId") Long orderId,
                          @Param("goodsId") Long goodsId,
                          @Param("imageUrl") String imageUrl,
                          @Param("content") String content);
}

