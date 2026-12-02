package com.koithe.mrp.repository;

import com.koithe.mrp.entity.PhieuNhapKhoNVL;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhieuNhapKhoNvlRepository extends JpaRepository<PhieuNhapKhoNVL, String> {
    boolean existsByNhaCungCapMaNCC(String maNCC);
}