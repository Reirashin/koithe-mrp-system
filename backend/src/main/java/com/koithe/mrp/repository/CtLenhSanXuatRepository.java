package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtLenhSanXuat;
import com.koithe.mrp.entity.CtLenhSanXuatId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CtLenhSanXuatRepository extends JpaRepository<CtLenhSanXuat, CtLenhSanXuatId> {
    boolean existsByIdMaTP(String maTP);
}