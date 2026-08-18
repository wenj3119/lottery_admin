package com.lottery.admin.game.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NumberGroupRule(
    @NotBlank(message = "分组 Code 不能为空") @Size(max = 30, message = "分组 Code 不能超过 30 个字符") String code,
    @NotBlank(message = "分组名称不能为空") @Size(max = 50, message = "分组名称不能超过 50 个字符") String name,
    @NotNull(message = "最小值不能为空") @Min(value = 0, message = "最小值不能小于 0") Integer min,
    @NotNull(message = "最大值不能为空") @Max(value = 999, message = "最大值不能大于 999") Integer max,
    @NotNull(message = "选择数量不能为空") @Min(value = 1, message = "选择数量不能小于 1") @Max(value = 100, message = "选择数量不能大于 100") Integer selectCount,
    @NotNull(message = "是否允许重复不能为空") Boolean allowDuplicate
) { }
