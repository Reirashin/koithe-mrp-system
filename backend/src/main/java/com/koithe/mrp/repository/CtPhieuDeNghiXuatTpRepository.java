package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtPhieuDeNghiXuatTp;
import com.koithe.mrp.entity.CtPhieuDeNghiXuatTpId;
import com.koithe.mrp.repository.projection.ThongKeTheoMocProjection;
import com.koithe.mrp.repository.projection.TongHopXuatTpProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CtPhieuDeNghiXuatTpRepository extends JpaRepository<CtPhieuDeNghiXuatTp, CtPhieuDeNghiXuatTpId> {

    boolean existsByIdMaTP(String maTP);

    @Query("SELECT ct FROM CtPhieuDeNghiXuatTp ct " +
           "JOIN FETCH ct.thanhPham " +
           "WHERE ct.id.maPdnTp IN :danhSachMaPhieu " +
           "ORDER BY ct.id.maPdnTp ASC, ct.id.maTP ASC")
    List<CtPhieuDeNghiXuatTp> layTheoDanhSachMaPhieu(@Param("danhSachMaPhieu") Collection<String> danhSachMaPhieu);

    @Query(value = "SELECT ct.matp AS maTP, " +
                   "       CAST(COALESCE(SUM(CASE WHEN p.ngayduyet < :denNgay THEN ct.slxuat ELSE 0 END), 0) AS INTEGER) AS slXuatTrongKy, " +
                   "       CAST(COALESCE(SUM(CASE WHEN p.ngayduyet >= :denNgay THEN ct.slxuat ELSE 0 END), 0) AS INTEGER) AS slXuatSauKy " +
                   "FROM ct_phieudenghixuattp ct " +
                   "JOIN phieudenghixuattp p ON ct.mapdn_tp = p.mapdn_tp " +
                   "WHERE p.trangthai = 'DaDuyet' " +
                   "  AND p.ngayduyet >= :tuNgay " +
                   "GROUP BY ct.matp",
           nativeQuery = true)
    List<TongHopXuatTpProjection> tongHopXuatDaDuyetTheoKy(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);

    @Query(value = "SELECT CASE " +
                   "           WHEN :loaiKy = 'THANG' THEN CAST(EXTRACT(MONTH FROM p.ngayduyet) AS INTEGER) " +
                   "           WHEN :loaiKy = 'QUY' THEN CAST(EXTRACT(QUARTER FROM p.ngayduyet) AS INTEGER) " +
                   "           ELSE CAST(EXTRACT(YEAR FROM p.ngayduyet) AS INTEGER) " +
                   "       END AS mocSo, " +
                   "       COUNT(DISTINCT p.mapdn_tp) AS soChungTu, " +
                   "       CAST(COALESCE(SUM(ct.slxuat), 0) AS NUMERIC(18, 3)) AS tongSoLuong, " +
                   "       CAST(0 AS NUMERIC(18, 2)) AS tongGiaTri " +
                   "FROM ct_phieudenghixuattp ct " +
                   "JOIN phieudenghixuattp p ON ct.mapdn_tp = p.mapdn_tp " +
                   "WHERE p.trangthai = 'DaDuyet' " +
                   "  AND p.ngayduyet >= :tuNgay " +
                   "  AND p.ngayduyet < :denNgay " +
                   "GROUP BY mocSo",
           nativeQuery = true)
    List<ThongKeTheoMocProjection> thongKeXuatTpTheoMoc(
            @Param("loaiKy") String loaiKy,
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);
}
