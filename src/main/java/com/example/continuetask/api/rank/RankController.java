package com.example.continuetask.api.rank;

import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.service.RankService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mp/rank")
public class RankController {
    private final RankService rankService;

    public RankController(RankService rankService) {
        this.rankService = rankService;
    }

    @GetMapping("/continuous")
    public ApiResponse<PageResponse<Map<String, Object>>> continuous(
            @RequestParam(defaultValue = "total") String rankType,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.success(rankService.topContinuous(rankType, pageNum, pageSize));
    }
}

