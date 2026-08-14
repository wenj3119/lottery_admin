package com.lottery.admin.game.rule;
import com.lottery.admin.game.dto.*; import org.junit.jupiter.api.Test; import java.util.*; import static org.assertj.core.api.Assertions.*;
class GameRuleValidatorTest {private final GameRuleValidator validator=new GameRuleValidator();private NumberGroupRule group(String code,int min,int max,int count,boolean dup){return new NumberGroupRule(code,code,min,max,count,dup);}
 @Test void validMultipleGroups(){assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,35,5,false),group("B",1,12,2,false)),10)).valid()).isTrue();}
 @Test void rejectsNullEmptyAndDuplicateGroups(){assertThat(validator.validate(null).valid()).isFalse();assertThat(validator.validate(new GameRuleConfig(List.of(),10)).valid()).isFalse();assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,5,1,false),group("A",2,6,1,false)),10)).message()).contains("duplicated");}
 @Test void validatesRangeAndDuplicateSemantics(){assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,3,4,false)),10)).valid()).isFalse();assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,3,4,true)),10)).valid()).isTrue();assertThat(validator.validate(new GameRuleConfig(List.of(group("A",3,3,1,false)),10)).valid()).isFalse();}
 @Test void validatesLimits(){assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,3,1,false)),0)).valid()).isFalse();assertThat(validator.validate(new GameRuleConfig(List.of(group("A",1,3,1,false)),101)).valid()).isFalse();}
}
