package com.lottery.admin.game.rule;
public record GameRuleValidationResult(boolean valid,String message) { public static GameRuleValidationResult ok(){return new GameRuleValidationResult(true,null);} public static GameRuleValidationResult invalid(String m){return new GameRuleValidationResult(false,m);} }
