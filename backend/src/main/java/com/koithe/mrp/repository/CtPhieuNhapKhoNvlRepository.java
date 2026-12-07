package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuNhapKhoNvl;
import com.koithe.mrp.entity.CtPhieuNhapKhoNvlId;
import com.koithe.mrp.repository.projection.ThongKeTheoMocProjection;
import com.koithe.mrp.repository.projection.TongHopNhapNvlProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CtPhieuNhapKhoNvlRepository extends JpaRepository<CtPhieuNhapKhoNvl, CtPhieuNhapKhoNvlId> {

    boolean existsByIdMaNVL(String maNVL);

    @Query("SELECT ct FROM CtPhieuNhapKhoNvl ct " +
           "JOIN FETCH ct.nguyenVatLieu " +
           "WHERE ct.id.maPN IN :danhSachMaPN " +
           "ORDER BY ct.id.maPN ASC, ct.id.maNVL ASC")
    List<CtPhieuNhapKhoNvl> layTheoDanhSachMaPN(@Param("danhSachMaPN") Collection<String> danhSachMaPN);

    @Query(value = "SELECT ct.manvl AS maNVL, " +
                   "       COALESCE(SUM(CASE WHEN p.ngaylap < :denNgay THEN ct.slnhap ELSE 0 END), 0) AS slNhapTrongKy, " +
                   "       COALESCE(SUM(CASE WHEN p.ngaylap < :denNgay THEN ct.slnhap * ct.dongianhap ELSE 0 END), 0) AS giaTriNhapTrongKy, " +
                   "       COALESCE(SUM(CASE WHEN p.ngaylap >= :denNgay THEN ct.slnhap ELSE 0 END), 0) AS slNhapSauKy " +
                   "FROM ct_phieunhapkhonvl ct " +
                   "JOIN phieunhapkhonvl p ON ct.mapn = p.mapn " +
                   "WHERE p.ngaylap >= :tuNgay " +
                   "GROUP BY ct.manvl",
           nativeQuery = true)
    List<TongHopNhapNvlProjection> tongHopNhapTheoKy(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);

    @Query(value = "SELECT CASE " +
                   "           WHEN :loaiKy = 'THANG' THEN CAST(EXTRACT(MONTH FROM p.ngaylap) AS INTEGER) " +
                   "           WHEN :loaiKy = 'QUY' THEN CAST(EXTRACT(QUARTER FROM p.ngaylap) AS INTEGER) " +
                   "           ELSE CAST(EXTRACT(YEAR FROM p.ngaylap) AS INTEGER) " +
                   "       END AS mocSo, " +
                   "       COUNT(DISTINCT p.mapn) AS soChungTu, " +
                   "       CAST(COALESCE(SUM(ct.slnhap), 0) AS NUMERIC(18, 3)) AS tongSoLuong, " +
                   "       CAST(COALESCE(SUM(ct.slnhap * ct.dongianhap), 0) AS NUMERIC(18, 2)) AS tongGiaTri " +
                   "FROM ct_phieunhapkhonvl ct " +
                   "JOIN phieunhapkhonvl p ON ct.mapn = p.mapn " +
                   "WHERE p.ngaylap >= :tuNgay " +
                   "  AND p.ngaylap < :denNgay " +
                   "GROUP BY mocSo",
           nativeQuery = true)
    List<ThongKeTheoMocProjection> thongKeNhapNvlTheoMoc(
            @Param("loaiKy") String loaiKy,
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);
}
