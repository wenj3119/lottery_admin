package com.lottery.admin.game.dto;
import java.util.List;
public record GameRuleConfig(List<NumberGroupRule> groups,Integer maxMultiple) { }
