package com.lottery.admin.game.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record GameRuleConfig(
    @NotEmpty(message = "至少需要一个分组")
    @Size(max = 10, message = "分组数量不能超过 10")
    List<@NotNull(message = "分组不能为空") @Valid NumberGroupRule> groups,
    @NotNull(message = "最大模拟倍数不能为空")
    @Min(value = 1, message = "最大模拟倍数不能小于 1")
    @Max(value = 100, message = "最大模拟倍数不能大于 100")
    Integer maxMultiple
) { }
