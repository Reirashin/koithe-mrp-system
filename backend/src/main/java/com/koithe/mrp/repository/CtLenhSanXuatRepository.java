package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtLenhSanXuat;
import com.koithe.mrp.entity.CtLenhSanXuatId;
import com.koithe.mrp.repository.projection.ThongKeTheoMocProjection;
import com.koithe.mrp.repository.projection.TongHopSanXuatTpProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

public interface CtLenhSanXuatRepository extends JpaRepository<CtLenhSanXuat, CtLenhSanXuatId> {

    boolean existsByIdMaTP(String maTP);

    @Query("SELECT ct FROM CtLenhSanXuat ct " +
           "JOIN FETCH ct.thanhPham " +
           "WHERE ct.id.maLSX IN :danhSachMaLSX " +
           "ORDER BY ct.id.maLSX ASC, ct.id.maTP ASC")
    List<CtLenhSanXuat> layTheoDanhSachMaLSX(@Param("danhSachMaLSX") Collection<String> danhSachMaLSX);

    @Query(value = "SELECT ct.matp AS maTP, " +
                   "       CAST(COALESCE(SUM(CASE WHEN l.ngayht < :denNgay THEN ct.slcansx ELSE 0 END), 0) AS INTEGER) AS slSanXuatTrongKy, " +
                   "       CAST(COALESCE(SUM(CASE WHEN l.ngayht >= :denNgay THEN ct.slcansx ELSE 0 END), 0) AS INTEGER) AS slSanXuatSauKy " +
                   "FROM ct_lenhsanxuat ct " +
                   "JOIN lenhsanxuat l ON ct.malsx = l.malsx " +
                   "WHERE l.trangthai = 'DaHoanThanh' " +
                   "  AND l.ngayht >= :tuNgay " +
                   "GROUP BY ct.matp",
           nativeQuery = true)
    List<TongHopSanXuatTpProjection> tongHopSanXuatHoanThanhTheoKy(
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);

    @Query(value = "SELECT CASE " +
                   "           WHEN :loaiKy = 'THANG' THEN CAST(EXTRACT(MONTH FROM l.ngayht) AS INTEGER) " +
                   "           WHEN :loaiKy = 'QUY' THEN CAST(EXTRACT(QUARTER FROM l.ngayht) AS INTEGER) " +
                   "           ELSE CAST(EXTRACT(YEAR FROM l.ngayht) AS INTEGER) " +
                   "       END AS mocSo, " +
                   "       COUNT(DISTINCT l.malsx) AS soChungTu, " +
                   "       CAST(COALESCE(SUM(ct.slcansx), 0) AS NUMERIC(18, 3)) AS tongSoLuong, " +
                   "       CAST(0 AS NUMERIC(18, 2)) AS tongGiaTri " +
                   "FROM ct_lenhsanxuat ct " +
                   "JOIN lenhsanxuat l ON ct.malsx = l.malsx " +
                   "WHERE l.trangthai = 'DaHoanThanh' " +
                   "  AND l.ngayht >= :tuNgay " +
                   "  AND l.ngayht < :denNgay " +
                   "GROUP BY mocSo",
           nativeQuery = true)
    List<ThongKeTheoMocProjection> thongKeSanXuatTheoMoc(
            @Param("loaiKy") String loaiKy,
            @Param("tuNgay") LocalDateTime tuNgay,
            @Param("denNgay") LocalDateTime denNgay);
}
