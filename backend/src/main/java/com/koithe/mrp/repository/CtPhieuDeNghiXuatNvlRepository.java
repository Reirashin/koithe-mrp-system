package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvl;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvlId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CtPhieuDeNghiXuatNvlRepository extends JpaRepository<CtPhieuDeNghiXuatNvl, CtPhieuDeNghiXuatNvlId> {
    boolean existsByIdMaNVL(String maNVL);
}