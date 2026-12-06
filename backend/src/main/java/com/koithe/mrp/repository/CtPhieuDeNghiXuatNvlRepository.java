package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvl;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvlId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CtPhieuDeNghiXuatNvlRepository extends JpaRepository<CtPhieuDeNghiXuatNvl, CtPhieuDeNghiXuatNvlId> {

    boolean existsByIdMaNVL(String maNVL);

    @Query("SELECT ct FROM CtPhieuDeNghiXuatNvl ct " +
           "JOIN FETCH ct.nguyenVatLieu " +
           "WHERE ct.id.maPdnNvl IN :danhSachMaPhieu " +
           "ORDER BY ct.id.maPdnNvl ASC, ct.id.maNVL ASC")
    List<CtPhieuDeNghiXuatNvl> layTheoDanhSachMaPhieu(@Param("danhSachMaPhieu") Collection<String> danhSachMaPhieu);
}
