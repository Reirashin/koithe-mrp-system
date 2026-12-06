package com.koithe.mrp.repository;

import com.koithe.mrp.entity.ThanhPham;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface ThanhPhamRepository extends JpaRepository<ThanhPham, String> {

    @Query("SELECT t FROM ThanhPham t ORDER BY t.maTP ASC")
    List<ThanhPham> layTatCaSapXep();

    @Query("SELECT t FROM ThanhPham t " +
           "WHERE LOWER(t.maTP) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) " +
           "   OR LOWER(t.tenTP) LIKE LOWER(CONCAT('%', :tuKhoa, '%')) " +
           "ORDER BY t.maTP ASC")
    List<ThanhPham> timKiemTheoTuKhoa(@Param("tuKhoa") String tuKhoa);

    @Query("SELECT COUNT(t) > 0 FROM ThanhPham t WHERE LOWER(t.tenTP) = LOWER(:tenTP)")
    boolean tonTaiTenTP(@Param("tenTP") String tenTP);

    @Query("SELECT COUNT(t) > 0 FROM ThanhPham t WHERE LOWER(t.tenTP) = LOWER(:tenTP) AND t.maTP <> :maTP")
    boolean tonTaiTenTPKhacMa(@Param("tenTP") String tenTP, @Param("maTP") String maTP);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT t FROM ThanhPham t WHERE t.maTP IN :danhSachMa ORDER BY t.maTP ASC")
    List<ThanhPham> layVaKhoaTheoDanhSachMa(@Param("danhSachMa") Collection<String> danhSachMa);

    @Query(value = "SELECT nextval('seq_tp')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
