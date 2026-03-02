package com.baidu.cloudspoon.util;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BranchExtractor {
    // 编译一次，避免重复创建
    private static final Pattern BRANCH_PATTERN =
            Pattern.compile("([^/]*?(支行|分行))");

    /**
     * 从字符串中提取“xxx支行”
     */
    public static Optional<String> extractBranch(String input) {
        if (input == null || input.isBlank()) {
            return Optional.empty();
        }

        Matcher matcher = BRANCH_PATTERN.matcher(input);
        if (matcher.find()) {
            String branch = matcher.group(1).trim();
            return Optional.of(branch);

        }
        return Optional.empty();
    }

    //取第一个 / 之前的所有内容（不含 /）
    //如果没有 /，返回原字符串
    //并且 异常安全
    public static String beforeSlashOrEmpty(String input) {
        //如果是null返回空串
        if (input == null) {
            return "";
        }
        int idx = input.indexOf('/');
        //如果不含/，返回原值，含/，返回/之前的内容
        return idx < 0 ? input : (idx == 0 ? "" : input.substring(0, idx));
    }
    public static void main(String[] args) {
        String[] tests = {
                "xxx支行/xxx",
                "xxx支行xxx/xxx",
                "北京朝阳支行营业部/贷款科",
                "上海浦东支行个人金融部",
                "xxx分行/xxx",
                "",
                null
        };

        for (String t : tests) {
            System.out.println(t + " -> " +
                    BranchExtractor.beforeSlashOrEmpty(t));
        }
    }
}
