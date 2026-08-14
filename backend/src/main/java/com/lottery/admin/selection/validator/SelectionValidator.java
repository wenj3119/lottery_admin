package com.lottery.admin.selection.validator;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.game.dto.GameRuleConfig;
import com.lottery.admin.game.dto.NumberGroupRule;
import com.lottery.admin.selection.dto.SelectionGroupRequest;
import com.lottery.admin.selection.dto.SelectionSetRequest;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
public class SelectionValidator {
    public static final int MAX_SELECTION_SETS = 20;

    public List<SelectionSetRequest> validate(GameRuleConfig config, List<SelectionSetRequest> sets, Integer multiple) {
        if (sets == null || sets.isEmpty()) invalid("selection sets must not be empty");
        if (sets != null && sets.size() > MAX_SELECTION_SETS) {
            throw new BusinessException(ErrorCode.SELECTION_SET_LIMIT_EXCEEDED, "最多只能提交 20 组数字组合");
        }
        if (multiple == null || multiple < 1 || config == null || config.maxMultiple() == null || multiple > config.maxMultiple()) {
            throw new BusinessException(ErrorCode.SELECTION_MULTIPLE_INVALID, "模拟倍数必须在 1 到规则允许的最大倍数之间");
        }
        if (config == null || config.groups() == null || config.groups().isEmpty()) invalid("项目选号规则为空");
        List<SelectionSetRequest> normalized = new ArrayList<>();
        for (SelectionSetRequest set : sets) normalized.add(validateSet(config, set));
        return normalized;
    }

    private SelectionSetRequest validateSet(GameRuleConfig config, SelectionSetRequest set) {
        if (set == null || set.groups() == null || set.groups().isEmpty()) invalid("每组数字组合必须包含分组");
        Set<String> seen = new HashSet<>();
        List<SelectionGroupRequest> normalized = new ArrayList<>();
        for (SelectionGroupRequest selected : set.groups()) {
            if (selected == null || selected.code() == null || selected.code().isBlank()) invalid("分组 code 不能为空");
            if (!seen.add(selected.code())) invalid("分组 code 不得重复: " + selected.code());
            NumberGroupRule rule = config.groups().stream().filter(g -> g != null && selected.code().equals(g.code())).findFirst()
                    .orElseThrow(() -> invalidException("未知分组: " + selected.code()));
            List<Integer> numbers = selected.numbers();
            if (numbers == null || numbers.size() != rule.selectCount()) invalid("分组 " + rule.code() + " 必须选择恰好 " + rule.selectCount() + " 个数字");
            Set<Integer> unique = new HashSet<>();
            for (Integer number : numbers) {
                if (number == null) invalid("分组 " + rule.code() + " 的数字不能为空");
                if (number < rule.min() || number > rule.max()) invalid("分组 " + rule.code() + " 的数字必须在 " + rule.min() + " 到 " + rule.max() + " 之间");
                if (!rule.allowDuplicate() && !unique.add(number)) invalid("分组 " + rule.code() + " 不允许重复数字");
            }
            List<Integer> sorted = new ArrayList<>(numbers);
            sorted.sort(Integer::compareTo);
            normalized.add(new SelectionGroupRequest(rule.code(), sorted));
        }
        for (NumberGroupRule rule : config.groups()) {
            if (rule == null || !seen.contains(rule.code())) invalid("缺少必须分组: " + (rule == null ? "unknown" : rule.code()));
        }
        List<SelectionGroupRequest> ordered = new ArrayList<>();
        for (NumberGroupRule rule : config.groups()) ordered.add(normalized.stream().filter(g -> g.code().equals(rule.code())).findFirst().orElseThrow());
        return new SelectionSetRequest(ordered);
    }

    private void invalid(String message) { throw invalidException(message); }
    private BusinessException invalidException(String message) { return new BusinessException(ErrorCode.SELECTION_RULE_INVALID, message); }
}
