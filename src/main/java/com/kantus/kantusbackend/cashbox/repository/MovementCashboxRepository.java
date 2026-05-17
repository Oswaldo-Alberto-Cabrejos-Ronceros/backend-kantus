package com.kantus.kantusbackend.cashbox.repository;

import com.kantus.kantusbackend.cashbox.entity.MovementCashbox;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovementCashboxRepository extends JpaRepository<MovementCashbox, Integer> {
    List<MovementCashbox> findByCashBoxId(Integer cashBoxId);
    Page<MovementCashbox> findByCashBoxId(Integer cashBoxId, Pageable pageable);
}
