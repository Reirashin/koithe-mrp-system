package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatTp;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatTpId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CtPhieuDeNghiXuatTpRepository extends JpaRepository<CtPhieuDeNghiXuatTp, CtPhieuDeNghiXuatTpId> {
    boolean existsByIdMaTP(String maTP);
}