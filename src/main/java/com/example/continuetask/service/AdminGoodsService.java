package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.api.admin.goods.dto.SaveGoodsRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminGoodsService {
    private final GoodsMapper goodsMapper;

    public AdminGoodsService(GoodsMapper goodsMapper) {
        this.goodsMapper = goodsMapper;
    }

    /**
     * 管理端：礼品分页列表，支持名称模糊、上下架、积分价区间、库存区间筛选。
     */
    public PageResponse<Map<String, Object>> listPage(
            int pageNum,
            int pageSize,
            String name,
            Integer onSale,
            Integer minPointsPrice,
            Integer maxPointsPrice,
            Integer minStock,
            Integer maxStock
    ) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));
        long total = goodsMapper.selectCount(buildAdminListWrapper(name, onSale, minPointsPrice, maxPointsPrice, minStock, maxStock, false));
        LambdaQueryWrapper<GoodsEntity> w = buildAdminListWrapper(name, onSale, minPointsPrice, maxPointsPrice, minStock, maxStock, true);
        w.last("LIMIT " + ps + " OFFSET " + (long) (pn - 1) * ps);
        List<GoodsEntity> records = goodsMapper.selectList(w);
        List<Map<String, Object>> list = records.stream().map(this::toAdminRow).collect(Collectors.toList());
        return new PageResponse<>(total, pn, ps, list);
    }

    private LambdaQueryWrapper<GoodsEntity> buildAdminListWrapper(
            String name,
            Integer onSale,
            Integer minPointsPrice,
            Integer maxPointsPrice,
            Integer minStock,
            Integer maxStock,
            boolean orderOnly
    ) {
        LambdaQueryWrapper<GoodsEntity> w = Wrappers.lambdaQuery();
        if (StringUtils.hasText(name)) {
            w.like(GoodsEntity::getName, name.trim());
        }
        if (onSale != null) {
            w.eq(GoodsEntity::getOnSale, onSale);
        }
        if (minPointsPrice != null) {
            w.ge(GoodsEntity::getPointsPrice, minPointsPrice);
        }
        if (maxPointsPrice != null) {
            w.le(GoodsEntity::getPointsPrice, maxPointsPrice);
        }
        if (minStock != null) {
            w.ge(GoodsEntity::getStock, minStock);
        }
        if (maxStock != null) {
            w.le(GoodsEntity::getStock, maxStock);
        }
        if (orderOnly) {
            w.orderByDesc(GoodsEntity::getId);
        }
        return w;
    }

    private Map<String, Object> toAdminRow(GoodsEntity g) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", g.getId());
        m.put("name", g.getName());
        m.put("image", g.getImage());
        m.put("pointsPrice", g.getPointsPrice());
        m.put("stock", g.getStock());
        m.put("description", g.getDescription());
        m.put("onSale", g.getOnSale());
        return m;
    }

    @Transactional
    public Long save(SaveGoodsRequest req) {
        GoodsEntity g;
        if (req.getId() == null) {
            g = new GoodsEntity();
            g.setOnSale(1);
        } else {
            g = goodsMapper.selectById(req.getId());
            if (g == null) throw new BizException(404, "GOODS_NOT_FOUND");
        }
        g.setName(req.getName());
        g.setImage(req.getImage());
        g.setPointsPrice(req.getPointsPrice());
        g.setStock(req.getStock());
        g.setDescription(req.getDescription());
        if (req.getId() == null) goodsMapper.insert(g); else goodsMapper.updateById(g);
        return g.getId();
    }

    @Transactional
    public void offline(Long goodsId) {
        GoodsEntity g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new BizException(404, "GOODS_NOT_FOUND");
        }
        g.setOnSale(0);
        goodsMapper.updateById(g);
    }

    /** 重新上架（与下架接口对应）。 */
    @Transactional
    public void online(Long goodsId) {
        GoodsEntity g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new BizException(404, "GOODS_NOT_FOUND");
        }
        g.setOnSale(1);
        goodsMapper.updateById(g);
    }
}

