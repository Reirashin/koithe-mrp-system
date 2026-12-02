package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuNhapKhoNvl;
import com.koithe.mrp.entity.CtPhieuNhapKhoNvlId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CtPhieuNhapKhoNvlRepository extends JpaRepository<CtPhieuNhapKhoNvl, CtPhieuNhapKhoNvlId> {
    boolean existsByIdMaNVL(String maNVL);
}