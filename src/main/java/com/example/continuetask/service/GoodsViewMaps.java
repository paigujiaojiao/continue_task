package com.example.continuetask.service;

import com.example.continuetask.persistence.entity.GoodsEntity;

import java.util.HashMap;
import java.util.Map;

public final class GoodsViewMaps {
    private GoodsViewMaps() {
    }

    public static Map<String, Object> full(GoodsEntity g) {
        Map<String, Object> m = new HashMap<>();
        if (g == null) {
            return m;
        }
        m.put("id", g.getId());
        m.put("name", g.getName());
        m.put("image", g.getImage());
        m.put("pointsPrice", g.getPointsPrice());
        m.put("stock", g.getStock());
        m.put("description", g.getDescription());
        m.put("onSale", g.getOnSale());
        return m;
    }
}
