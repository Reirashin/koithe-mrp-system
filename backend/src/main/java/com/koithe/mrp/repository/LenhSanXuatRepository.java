package com.koithe.mrp.repository;

import com.koithe.mrp.entity.LenhSanXuat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LenhSanXuatRepository extends JpaRepository<LenhSanXuat, String> {

    boolean existsByNguoiLapMaNDOrNguoiPhuTrachMaND(String maNguoiLap, String maNguoiPhuTrach);

    @Query("SELECT l FROM LenhSanXuat l " +
           "JOIN FETCH l.nguoiLap " +
           "JOIN FETCH l.nguoiPhuTrach " +
           "WHERE (:trangThai IS NULL OR l.trangThai = :trangThai) " +
           "  AND (:maNguoiPhuTrach IS NULL OR l.nguoiPhuTrach.maND = :maNguoiPhuTrach) " +
           "ORDER BY l.ngayLap DESC, l.maLSX DESC")
    List<LenhSanXuat> locDanhSach(
            @Param("trangThai") String trangThai,
            @Param("maNguoiPhuTrach") String maNguoiPhuTrach);

    @Query("SELECT l FROM LenhSanXuat l " +
           "JOIN FETCH l.nguoiLap " +
           "JOIN FETCH l.nguoiPhuTrach " +
           "WHERE l.maLSX = :maLSX")
    Optional<LenhSanXuat> layChiTietTheoMa(@Param("maLSX") String maLSX);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT l FROM LenhSanXuat l WHERE l.maLSX = :maLSX")
    Optional<LenhSanXuat> layVaKhoaTheoMa(@Param("maLSX") String maLSX);

    @Query(value = "SELECT nextval('seq_lsx')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
