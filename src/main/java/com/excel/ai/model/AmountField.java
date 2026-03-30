package com.excel.ai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 金额字段特殊配置
 * 用于标记金额字段的性质（支出/收入/平衡）和分析维度
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AmountField {

    /** 字段名 */
    private String fieldName;

    /** 金额类型 */
    private AmountType amountType;

    /** 关联的用户维度字段（用于按用户统计） */
    private String userDimensionField;

    /** 关联的操作员维度字段（用于按操作员统计） */
    private String operatorDimensionField;

    /** 关联的分类字段（用于按分类统计） */
    private String categoryField;

    /** 是否需要支收平衡分析 */
    private boolean needsBalanceAnalysis = false;

    /**
     * 金额类型枚举
     */
    public enum AmountType {
        /** 收入 */
        INCOME("income", "收入", "green"),

        /** 支出 */
        EXPENSE("expense", "支出", "red"),

        /** 平衡（收支） */
        BALANCE("balance", "收支平衡", "blue"),

        /** 未分类 */
        UNCLASSIFIED("unclassified", "未分类金额", "gray");

        private final String code;
        private final String name;
        private final String color;

        AmountType(String code, String name, String color) {
            this.code = code;
            this.name = name;
            this.color = color;
        }

        /**
         * 根据字段名自动识别金额类型
         */
        public static AmountType detect(String fieldName) {
            String lower = fieldName.toLowerCase();

            if (lower.contains("income") || lower.contains("收入") || lower.contains("revenue") || lower.contains("入账")) {
                return INCOME;
            } else if (lower.contains("expense") || lower.contains("支出") || lower.contains("cost")
                    || lower.contains("出账")) {
                return EXPENSE;
            } else if (lower.contains("balance") || lower.contains("平衡") || lower.contains("net")) {
                return BALANCE;
            } else {
                return UNCLASSIFIED;
            }
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getColor() {
            return color;
        }
    }
}
