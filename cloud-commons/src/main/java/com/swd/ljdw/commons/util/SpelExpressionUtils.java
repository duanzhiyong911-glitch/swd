package com.swd.ljdw.commons.util;

import org.springframework.expression.Expression;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

public class SpelExpressionUtils {

    public static String evaluateKeyExpression(String keyTemplate, Object[] args) {
        ExpressionParser parser = new SpelExpressionParser();
        StandardEvaluationContext context = new StandardEvaluationContext();
        // 将方法参数作为变量添加到上下文中
        // 假设参数名分别为 param0, param1, ...
        for (int i = 0; i < args.length; i++) {
            context.setVariable("param" + i, args[i]);
        }

        // 如果keyTemplate包含SpEL表达式，则解析它
        if (keyTemplate.startsWith("#")) {
            // 去掉开头的#
            keyTemplate = keyTemplate.substring(1);
            try {
                Expression exp = parser.parseExpression(keyTemplate);
                return (String) exp.getValue(context);
            } catch (Exception e) {
                // 处理SpEL表达式解析异常，例如返回空字符串或原始keyTemplate
                // 这里选择返回原始keyTemplate作为回退
                return keyTemplate;
            }
        }
        // 如果keyTemplate不包含SpEL表达式，则直接返回
        return keyTemplate;
    }
}
