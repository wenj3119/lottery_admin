package com.lottery.admin.store.repository;
import com.lottery.admin.store.entity.*; import org.springframework.data.jpa.repository.*; import java.util.*;
public interface StoreRepository extends JpaRepository<StoreEntity,UUID>, JpaSpecificationExecutor<StoreEntity> { Optional<StoreEntity> findByCode(String code); }
