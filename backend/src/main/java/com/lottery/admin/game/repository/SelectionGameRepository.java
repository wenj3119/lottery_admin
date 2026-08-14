package com.lottery.admin.game.repository;
import com.lottery.admin.game.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface SelectionGameRepository extends JpaRepository<SelectionGameEntity,UUID>,JpaSpecificationExecutor<SelectionGameEntity>{Optional<SelectionGameEntity> findByCode(String code);}
