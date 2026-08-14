package com.lottery.admin.selection.validator;

import com.lottery.admin.common.exception.BusinessException;
import com.lottery.admin.common.exception.ErrorCode;
import com.lottery.admin.game.dto.GameRuleConfig;
import com.lottery.admin.game.dto.NumberGroupRule;
import com.lottery.admin.selection.dto.SelectionGroupRequest;
import com.lottery.admin.selection.dto.SelectionSetRequest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SelectionValidatorTest {
    private final SelectionValidator validator = new SelectionValidator();
    private final GameRuleConfig config = new GameRuleConfig(List.of(new NumberGroupRule("A", "主组", 1, 20, 5, false), new NumberGroupRule("B", "副组", 1, 9, 2, true)), 5);
    private SelectionSetRequest set(String code, List<Integer> numbers) { return new SelectionSetRequest(List.of(new SelectionGroupRequest(code, numbers), new SelectionGroupRequest("B", List.of(1, 1)))); }
    private void invalid(SelectionSetRequest set, ErrorCode code) { assertThatThrownBy(() -> validator.validate(config, List.of(set), 1)).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(code)); }

    @Test void validSelectionIsSortedAndRuleOrdered() { var result = validator.validate(config, List.of(new SelectionSetRequest(List.of(new SelectionGroupRequest("B", List.of(3, 2)), new SelectionGroupRequest("A", List.of(5, 2, 4, 1, 3))))), 1); assertThat(result.getFirst().groups().getFirst().code()).isEqualTo("A"); assertThat(result.getFirst().groups().getFirst().numbers()).containsExactly(1, 2, 3, 4, 5); }
    @Test void missingGroupIsRejected() { invalid(new SelectionSetRequest(List.of(new SelectionGroupRequest("A", List.of(1, 2, 3, 4, 5)))), ErrorCode.SELECTION_RULE_INVALID); }
    @Test void unknownGroupIsRejected() { invalid(new SelectionSetRequest(List.of(new SelectionGroupRequest("C", List.of(1)), new SelectionGroupRequest("B", List.of(1, 2)))), ErrorCode.SELECTION_RULE_INVALID); }
    @Test void wrongCountAndRangeAreRejected() { invalid(set("A", List.of(1, 2, 3, 4)), ErrorCode.SELECTION_RULE_INVALID); invalid(set("A", List.of(0, 2, 3, 4, 5)), ErrorCode.SELECTION_RULE_INVALID); }
    @Test void duplicateForbiddenButAllowedDuplicatePasses() { invalid(set("A", List.of(1, 1, 2, 3, 4)), ErrorCode.SELECTION_RULE_INVALID); assertThat(validator.validate(config, List.of(set("A", List.of(1, 2, 3, 4, 5))), 1)).hasSize(1); }
    @Test void multipleAndSetLimitAreValidated() { assertThatThrownBy(() -> validator.validate(config, List.of(set("A", List.of(1, 2, 3, 4, 5))), 6)).isInstanceOfSatisfying(BusinessException.class, e -> assertThat(e.getCode()).isEqualTo(ErrorCode.SELECTION_MULTIPLE_INVALID)); }
}
