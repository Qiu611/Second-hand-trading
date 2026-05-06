package com.second.hand.trading.server.service.impl;

import com.second.hand.trading.server.model.FavoriteModel;
import com.second.hand.trading.server.model.IdleItemModel;
import com.second.hand.trading.server.model.OrderModel;
import com.second.hand.trading.server.service.FavoriteService;
import com.second.hand.trading.server.service.IdleItemService;
import com.second.hand.trading.server.service.OrderService;
import com.second.hand.trading.server.service.RecommendationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 推荐服务实现类
 * 基于协同过滤算法实现商品推荐
 */
@Service
public class RecommendationServiceImpl implements RecommendationService {

    @Autowired
    private OrderService orderService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private IdleItemService idleItemService;

    // 评分映射：购买=5，收藏=3
    private static final int SCORE_PURCHASE = 5;
    private static final int SCORE_FAVORITE = 3;

    @Override
    public List<IdleItemModel> getRecommendedItems(Long userId, int limit) {
        // 1. 构建用户-商品评分矩阵
        Map<Long, Map<Long, Integer>> userItemMatrix = buildUserItemMatrix();

        // 2. 计算用户之间的相似度
        Map<Long, Double> userSimilarity = calculateUserSimilarity(userId, userItemMatrix);

        // 3. 生成推荐商品
        List<IdleItemModel> recommendedItems = generateRecommendations(userId, userSimilarity, userItemMatrix, limit);

        return recommendedItems;
    }

    @Override
    public List<IdleItemModel> getSimilarItems(Long idleId, int limit) {
        // 1. 构建用户-商品评分矩阵
        Map<Long, Map<Long, Integer>> userItemMatrix = buildUserItemMatrix();

        // 2. 计算商品之间的相似度
        Map<Long, Double> itemSimilarity = calculateItemSimilarity(idleId, userItemMatrix);

        // 3. 生成相似商品推荐
        List<IdleItemModel> similarItems = generateSimilarItemRecommendations(idleId, itemSimilarity, limit);

        return similarItems;
    }

    @Override
    public void updateUserPreference(Long userId, Long idleId, int score) {
        // 这里可以实现实时更新用户偏好的逻辑
        // 例如，将用户的偏好存储到缓存或数据库中
    }

    /**
     * 构建用户-商品评分矩阵
     * @return 用户-商品评分矩阵
     */
    private Map<Long, Map<Long, Integer>> buildUserItemMatrix() {
        Map<Long, Map<Long, Integer>> userItemMatrix = new HashMap<>();

        // 1. 添加订单数据（购买行为）
        List<OrderModel> allOrders = getAllOrders();
        for (OrderModel order : allOrders) {
            if (order.getPaymentStatus() == 1) { // 已支付的订单
                Long userId = order.getUserId();
                Long idleId = order.getIdleId();
                userItemMatrix.computeIfAbsent(userId, k -> new HashMap<>())
                        .put(idleId, SCORE_PURCHASE);
            }
        }

        // 2. 添加收藏数据（收藏行为）
        List<FavoriteModel> allFavorites = getAllFavorites();
        for (FavoriteModel favorite : allFavorites) {
            Long userId = favorite.getUserId();
            Long idleId = favorite.getIdleId();
            // 如果用户已经购买过该商品，则不覆盖评分
            if (!userItemMatrix.containsKey(userId) || !userItemMatrix.get(userId).containsKey(idleId)) {
                userItemMatrix.computeIfAbsent(userId, k -> new HashMap<>())
                        .put(idleId, SCORE_FAVORITE);
            }
        }

        return userItemMatrix;
    }

    /**
     * 计算用户之间的相似度
     * @param targetUserId 目标用户ID
     * @param userItemMatrix 用户-商品评分矩阵
     * @return 用户相似度映射
     */
    private Map<Long, Double> calculateUserSimilarity(Long targetUserId, Map<Long, Map<Long, Integer>> userItemMatrix) {
        Map<Long, Double> similarityMap = new HashMap<>();

        if (!userItemMatrix.containsKey(targetUserId)) {
            return similarityMap;
        }

        Map<Long, Integer> targetUserScores = userItemMatrix.get(targetUserId);

        for (Long userId : userItemMatrix.keySet()) {
            if (!userId.equals(targetUserId)) {
                Map<Long, Integer> userScores = userItemMatrix.get(userId);
                double similarity = calculateCosineSimilarity(targetUserScores, userScores);
                if (similarity > 0) {
                    similarityMap.put(userId, similarity);
                }
            }
        }

        // 按相似度降序排序
        return similarityMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * 计算商品之间的相似度
     * @param targetIdleId 目标商品ID
     * @param userItemMatrix 用户-商品评分矩阵
     * @return 商品相似度映射
     */
    private Map<Long, Double> calculateItemSimilarity(Long targetIdleId, Map<Long, Map<Long, Integer>> userItemMatrix) {
        Map<Long, Double> similarityMap = new HashMap<>();

        // 构建商品-用户评分矩阵
        Map<Long, Map<Long, Integer>> itemUserMatrix = new HashMap<>();
        for (Map.Entry<Long, Map<Long, Integer>> entry : userItemMatrix.entrySet()) {
            Long userId = entry.getKey();
            Map<Long, Integer> itemScores = entry.getValue();
            for (Map.Entry<Long, Integer> itemEntry : itemScores.entrySet()) {
                Long idleId = itemEntry.getKey();
                Integer score = itemEntry.getValue();
                itemUserMatrix.computeIfAbsent(idleId, k -> new HashMap<>())
                        .put(userId, score);
            }
        }

        if (!itemUserMatrix.containsKey(targetIdleId)) {
            return similarityMap;
        }

        Map<Long, Integer> targetItemScores = itemUserMatrix.get(targetIdleId);

        for (Long idleId : itemUserMatrix.keySet()) {
            if (!idleId.equals(targetIdleId)) {
                Map<Long, Integer> itemScores = itemUserMatrix.get(idleId);
                double similarity = calculateCosineSimilarity(targetItemScores, itemScores);
                if (similarity > 0) {
                    similarityMap.put(idleId, similarity);
                }
            }
        }

        // 按相似度降序排序
        return similarityMap.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    /**
     * 计算余弦相似度
     * @param vector1 向量1
     * @param vector2 向量2
     * @return 余弦相似度
     */
    private double calculateCosineSimilarity(Map<Long, Integer> vector1, Map<Long, Integer> vector2) {
        // 计算交集
        Set<Long> commonKeys = new HashSet<>(vector1.keySet());
        commonKeys.retainAll(vector2.keySet());

        if (commonKeys.isEmpty()) {
            return 0.0;
        }

        // 计算分子
        double dotProduct = 0.0;
        for (Long key : commonKeys) {
            dotProduct += vector1.get(key) * vector2.get(key);
        }

        // 计算分母
        double magnitude1 = 0.0;
        for (Integer value : vector1.values()) {
            magnitude1 += value * value;
        }
        magnitude1 = Math.sqrt(magnitude1);

        double magnitude2 = 0.0;
        for (Integer value : vector2.values()) {
            magnitude2 += value * value;
        }
        magnitude2 = Math.sqrt(magnitude2);

        if (magnitude1 == 0 || magnitude2 == 0) {
            return 0.0;
        }

        return dotProduct / (magnitude1 * magnitude2);
    }

    /**
     * 生成推荐商品
     * @param userId 用户ID
     * @param userSimilarity 用户相似度映射
     * @param userItemMatrix 用户-商品评分矩阵
     * @param limit 推荐商品数量
     * @return 推荐商品列表
     */
    private List<IdleItemModel> generateRecommendations(Long userId, Map<Long, Double> userSimilarity, Map<Long, Map<Long, Integer>> userItemMatrix, int limit) {
        Map<Long, Double> itemScores = new HashMap<>();

        // 获取用户已有的商品
        Set<Long> userItems = new HashSet<>();
        if (userItemMatrix.containsKey(userId)) {
            userItems = userItemMatrix.get(userId).keySet();
        }

        // 基于相似用户的偏好计算商品得分
        for (Map.Entry<Long, Double> entry : userSimilarity.entrySet()) {
            Long similarUserId = entry.getKey();
            double similarity = entry.getValue();
            Map<Long, Integer> similarUserItems = userItemMatrix.get(similarUserId);

            for (Map.Entry<Long, Integer> itemEntry : similarUserItems.entrySet()) {
                Long idleId = itemEntry.getKey();
                if (!userItems.contains(idleId)) {
                    double score = similarity * itemEntry.getValue();
                    itemScores.merge(idleId, score, Double::sum);
                }
            }
        }

        // 按得分降序排序并获取前N个商品
        List<Long> recommendedItemIds = itemScores.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 转换为商品对象
        return recommendedItemIds.stream()
                .map(idleItemService::getIdleItem)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 生成相似商品推荐
     * @param idleId 商品ID
     * @param itemSimilarity 商品相似度映射
     * @param limit 推荐商品数量
     * @return 相似商品列表
     */
    private List<IdleItemModel> generateSimilarItemRecommendations(Long idleId, Map<Long, Double> itemSimilarity, int limit) {
        // 按相似度降序排序并获取前N个商品
        List<Long> similarItemIds = itemSimilarity.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 转换为商品对象
        return similarItemIds.stream()
                .map(idleItemService::getIdleItem)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有订单
     * @return 订单列表
     */
    private List<OrderModel> getAllOrders() {
        return orderService.getAllOrders();
    }

    /**
     * 获取所有收藏
     * @return 收藏列表
     */
    private List<FavoriteModel> getAllFavorites() {
        return favoriteService.getAllFavorites();
    }
}
