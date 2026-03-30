package com.excel.ai.service;

import com.excel.ai.model.AnalysisResult;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

/**
 * AI分析服务
 */
@Service
public class AIAnalysisService {

    /**
     * 根据分析结果生成AI洞察和建议
     */
    public void enrichWithAIInsights(AnalysisResult result) {
        // 生成AI洞察
        String insights = generateInsights(result);
        result.setAiInsights(insights);

        // 生成优化建议
        List<String> recommendations = generateRecommendations(result);
        result.setRecommendations(recommendations);
    }

    private String generateInsights(AnalysisResult result) {
        StringBuilder insights = new StringBuilder();

        insights.append("根据数据分析，");

        // 销售趋势分析
        if (result.getMonthOverMonthGrowth() > 0.2) {
            insights.append("本月销售额环比增长超过20%，增长动力强劲。");
        } else if (result.getMonthOverMonthGrowth() < 0) {
            insights.append("本月销售额环比下降，需要采取措施刺激销售。");
        } else {
            insights.append("本月销售延续稳定增长态势。");
        }

        // 用户分析
        if (result.getUserSegmentation() != null) {
            Integer highValue = result.getUserSegmentation().getOrDefault("高价值用户", 0);
            if (highValue > 0 && result.getActiveUsers() > 0) {
                double percentage = (double) highValue / result.getActiveUsers() * 100;
                if (percentage > 30) {
                    insights.append("高价值用户占比达到").append(String.format("%.1f%%", percentage))
                            .append("，用户质量良好。");
                }
            }
        }

        // 地域分析
        if (result.getTopRegion() != null) {
            insights.append(result.getTopRegion()).append("是主要销售地区，建议重点投入资源。");
        }

        // 支付方式
        if (result.getPreferredPaymentMethod() != null) {
            insights.append("用户更偏好使用").append(result.getPreferredPaymentMethod())
                    .append("进行支付，应确保该支付方式的流畅体验。");
        }

        return insights.toString();
    }

    private List<String> generateRecommendations(AnalysisResult result) {
        return Arrays.asList(
                "重点推广销售额最高的商品类别：" + result.getTopCategory() + "，增加目标客户的转化率",
                "针对高价值用户开发VIP权益计划，提高其平均客单价和复购率",
                "加强" + result.getTopRegion() + "等高销售地区的市场投入和服务支持",
                "优化" + result.getPreferredPaymentMethod() + "支付流程，减少结账步骤以提升用户体验",
                "开展会员复购活动，提升用户留存率（当前为" + String.format("%.1f%%", result.getUserRetentionRate() * 100) + "）",
                "分析低价值用户特征，制定针对性的唤醒和升级策略",
                "建立商品推荐系统，基于销售数据和用户行为进行个性化推荐",
                "按地区制定差异化营销策略，抓住地域特征相关的消费需求");
    }
}
