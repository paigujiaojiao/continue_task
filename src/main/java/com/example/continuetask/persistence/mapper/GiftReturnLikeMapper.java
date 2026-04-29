package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.GiftReturnLikeEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface GiftReturnLikeMapper extends BaseMapper<GiftReturnLikeEntity> {

    @Select("SELECT COUNT(1) FROM gift_return_like WHERE post_id = #{postId} AND user_id = #{userId}")
    int countByPostIdAndUserId(@Param("postId") Long postId, @Param("userId") Long userId);

    @Select("SELECT COUNT(1) FROM gift_return_like WHERE post_id = #{postId}")
    int countByPostId(@Param("postId") Long postId);
}

