package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvl;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatNvlId;
import com.koithe.mrp.repository.projection.ThongKeTheoMocProjection;
import com.koithe.mrp.repository.projection.TongHopXuatNvlProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CtPhieuDeNghiXuatNvlRepository extends JpaRepository<CtPhieuDeNghiXuatNvl, CtPhieuDeNghiXuatNvlId> {

    boolean existsByIdMaNVL(String maNVL);

    @Query("SELECT ct FROM CtPhieuDeNghiXuatNvl ct " +
           "JOIN FETCH ct.nguyenVatLieu " +
           "WHERE ct.id.maPdnNvl IN :danhSachMaPhieu " +
           "ORDER BY ct.id.maPdnNvl ASC, ct.id.maNVL ASC")
    List<CtPhieuDeNghiXuatNvl> layTheoDanhSachMaPhieu(@Param("danhSachMaPhieu") Collection<String> danhSachMaPhieu);

    @Query(value = "SELECT ct.manvl AS maNVL, " +
                   "       COALESCE(SUM(CASE WHEN p.ngayduyet < :denNgay THEN ct.slxuat ELSE 0 END), 0) AS slXuatTrongKy, " +
                   "       COALESCE(SUM(CASE WHEN p.ngayduyet >= :denNgay THEN ct.slxuat ELSE 0 END), 0) AS slXuatSauKy " +
                   "FROM ct_phieudenghixuatnvl ct " +
                   "JOIN phieudenghixuatnvl p ON ct.mapdn_nvl = p.mapdn_nvl " +
                   "WHERE p.trangthai = 'DaDuyet' " +
                   "  AND p.ngayduyet >= :tuNgay " +
                   "GROUP BY ct.manvl",
           nativeQuery = true)
    List<TongHopXuatNvlProjection> tongHopXuatDaDuyetTheoKy(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);

    @Query(value = "SELECT CASE " +
                   "           WHEN :loaiKy = 'THANG' THEN CAST(EXTRACT(MONTH FROM p.ngayduyet) AS INTEGER) " +
                   "           WHEN :loaiKy = 'QUY' THEN CAST(EXTRACT(QUARTER FROM p.ngayduyet) AS INTEGER) " +
                   "           ELSE CAST(EXTRACT(YEAR FROM p.ngayduyet) AS INTEGER) " +
                   "       END AS mocSo, " +
                   "       COUNT(DISTINCT p.mapdn_nvl) AS soChungTu, " +
                   "       CAST(COALESCE(SUM(ct.slxuat), 0) AS NUMERIC(18, 3)) AS tongSoLuong, " +
                   "       CAST(0 AS NUMERIC(18, 2)) AS tongGiaTri " +
                   "FROM ct_phieudenghixuatnvl ct " +
                   "JOIN phieudenghixuatnvl p ON ct.mapdn_nvl = p.mapdn_nvl " +
                   "WHERE p.trangthai = 'DaDuyet' " +
                   "  AND p.ngayduyet >= :tuNgay " +
                   "  AND p.ngayduyet < :denNgay " +
                   "GROUP BY mocSo",
           nativeQuery = true)
    List<ThongKeTheoMocProjection> thongKeXuatNvlTheoMoc(
            @Param("loaiKy") String loaiKy,
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);
}
