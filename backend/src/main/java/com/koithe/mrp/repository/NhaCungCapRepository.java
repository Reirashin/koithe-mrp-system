package com.koithe.mrp.repository;

import com.koithe.mrp.entity.NhaCungCap;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, String> {

    @Query("SELECT n FROM NhaCungCap n ORDER BY n.maNCC ASC")
    List<NhaCungCap> layTatCaSapXep();

    @Query("SELECT n FROM NhaCungCap n " +
           "WHERE LOWER(n.maNCC) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) " +
           "   OR LOWER(n.tenNCC) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) " +
           "   OR LOWER(COALESCE(n.sdt, '')) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) " +
           "ORDER BY n.maNCC ASC")
    List<NhaCungCap> timKiemTheoTuKhoa(@Param("tuKhoa") String tuKhoa);

    @Query("SELECT COUNT(n) > 0 FROM NhaCungCap n WHERE LOWER(n.tenNCC) = LOWER(:tenNCC)")
    boolean tonTaiTenNCC(@Param("tenNCC") String tenNCC);

    @Query("SELECT COUNT(n) > 0 FROM NhaCungCap n WHERE LOWER(n.tenNCC) = LOWER(:tenNCC) AND n.maNCC <> :maNCC")
    boolean tonTaiTenNCCKhacMa(@Param("tenNCC") String tenNCC, @Param("maNCC") String maNCC);

    @Query(value = "SELECT nextval('seq_ncc')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
