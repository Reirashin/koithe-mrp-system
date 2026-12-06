package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatTp;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatTpId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CtPhieuDeNghiXuatTpRepository extends JpaRepository<CtPhieuDeNghiXuatTp, CtPhieuDeNghiXuatTpId> {

    boolean existsByIdMaTP(String maTP);

    @Query("SELECT ct FROM CtPhieuDeNghiXuatTp ct " +
           "JOIN FETCH ct.thanhPham " +
           "WHERE ct.id.maPdnTp IN :danhSachMaPhieu " +
           "ORDER BY ct.id.maPdnTp ASC, ct.id.maTP ASC")
    List<CtPhieuDeNghiXuatTp> layTheoDanhSachMaPhieu(@Param("danhSachMaPhieu") Collection<String> danhSachMaPhieu);
}
