package com.second.hand.trading.server.controller;

import com.second.hand.trading.server.model.IdleItemModel;
import com.second.hand.trading.server.service.RecommendationService;
import com.second.hand.trading.server.vo.ResultVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 推荐控制器
 * 用于处理商品推荐相关的请求
 */
@RestController
@RequestMapping("/recommendation")
public class RecommendationController {

    @Autowired
    private RecommendationService recommendationService;

    /**
     * 获取用户推荐商品
     * @param userId 用户ID
     * @param limit 推荐商品数量，默认为10
     * @return 推荐商品列表
     */
    @GetMapping("/user-recommendations")
    public ResultVo getUserRecommendations(@RequestParam("userId") Long userId,
                                           @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        List<IdleItemModel> recommendedItems = recommendationService.getRecommendedItems(userId, limit);
        return ResultVo.success(recommendedItems);
    }

    /**
     * 获取相似商品
     * @param idleId 商品ID
     * @param limit 推荐商品数量，默认为10
     * @return 相似商品列表
     */
    @GetMapping("/similar-items")
    public ResultVo getSimilarItems(@RequestParam("idleId") Long idleId,
                                    @RequestParam(value = "limit", defaultValue = "10") Integer limit) {
        List<IdleItemModel> similarItems = recommendationService.getSimilarItems(idleId, limit);
        return ResultVo.success(similarItems);
    }

    /**
     * 更新用户对商品的偏好
     * @param userId 用户ID
     * @param idleId 商品ID
     * @param score 偏好得分（如：购买=5，收藏=3）
     * @return 操作结果
     */
    @GetMapping("/update-preference")
    public ResultVo updateUserPreference(@RequestParam("userId") Long userId,
                                         @RequestParam("idleId") Long idleId,
                                         @RequestParam("score") Integer score) {
        recommendationService.updateUserPreference(userId, idleId, score);
        return ResultVo.success();
    }
}
