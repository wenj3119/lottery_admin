package com.lottery.admin.game.dto;
import com.lottery.admin.game.entity.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.util.UUID;
public final class GameRequests { private GameRequests(){}
 public record Create(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=40) @Pattern(regexp="^[A-Za-z0-9_-]+$") String code,@Size(max=2000) String description,@NotNull(message="规则类型不能为空") GameRuleType ruleType,@NotNull @Valid GameRuleConfig ruleConfig,@NotNull @DecimalMin(value="0.01") @Digits(integer=10,fraction=2) BigDecimal unitPrice){}
 public record Update(@NotBlank @Size(max=120) String name,@Size(max=2000) String description,@NotNull(message="规则类型不能为空") GameRuleType ruleType,@NotNull @Valid GameRuleConfig ruleConfig,@NotNull @DecimalMin(value="0.01") @Digits(integer=10,fraction=2) BigDecimal unitPrice){}
 public record Status(@NotNull GameStatus status){}
 public record Bind(@NotNull UUID gameId){}
}
