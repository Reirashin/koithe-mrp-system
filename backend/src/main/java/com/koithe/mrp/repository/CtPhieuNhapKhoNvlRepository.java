package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuNhapKhoNvl;
import com.koithe.mrp.entity.CtPhieuNhapKhoNvlId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CtPhieuNhapKhoNvlRepository extends JpaRepository<CtPhieuNhapKhoNvl, CtPhieuNhapKhoNvlId> {

    boolean existsByIdMaNVL(String maNVL);

    @Query("SELECT ct FROM CtPhieuNhapKhoNvl ct " +
           "JOIN FETCH ct.nguyenVatLieu " +
           "WHERE ct.id.maPN IN :danhSachMaPN " +
           "ORDER BY ct.id.maPN ASC, ct.id.maNVL ASC")
    List<CtPhieuNhapKhoNvl> layTheoDanhSachMaPN(@Param("danhSachMaPN") Collection<String> danhSachMaPN);
}
