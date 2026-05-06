package com.second.hand.trading.server.service;

import com.second.hand.trading.server.model.IdleItemModel;

import java.util.List;

/**
 * 推荐服务接口
 * 用于实现基于协同过滤的商品推荐功能
 */
public interface RecommendationService {

    /**
     * 根据用户ID获取推荐商品列表
     * @param userId 用户ID
     * @param limit 推荐商品数量
     * @return 推荐商品列表
     */
    List<IdleItemModel> getRecommendedItems(Long userId, int limit);

    /**
     * 根据商品ID获取相似商品列表
     * @param idleId 商品ID
     * @param limit 推荐商品数量
     * @return 相似商品列表
     */
    List<IdleItemModel> getSimilarItems(Long idleId, int limit);

    /**
     * 更新用户对商品的偏好（购买、收藏等行为）
     * @param userId 用户ID
     * @param idleId 商品ID
     * @param score 偏好得分（如：购买=5，收藏=3）
     */
    void updateUserPreference(Long userId, Long idleId, int score);
}
