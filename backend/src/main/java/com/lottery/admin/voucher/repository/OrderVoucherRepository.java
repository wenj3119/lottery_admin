package com.lottery.admin.voucher.repository;
import com.lottery.admin.voucher.entity.OrderVoucherEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface OrderVoucherRepository extends JpaRepository<OrderVoucherEntity, UUID> { Optional<OrderVoucherEntity> findByOrderId(UUID orderId); }
