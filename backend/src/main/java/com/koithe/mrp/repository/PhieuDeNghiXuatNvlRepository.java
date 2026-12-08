package com.koithe.mrp.repository;

import com.koithe.mrp.entity.PhieuDeNghiXuatNVL;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PhieuDeNghiXuatNvlRepository extends JpaRepository<PhieuDeNghiXuatNVL, String> {

    boolean existsByLenhSanXuatMaLSXAndTrangThai(String maLSX, String trangThai);

    boolean existsByNguoiLapMaNDOrNguoiDuyetMaND(String maNguoiLap, String maNguoiDuyet);

    @Query("SELECT p FROM PhieuDeNghiXuatNVL p " +
           "JOIN FETCH p.lenhSanXuat " +
           "JOIN FETCH p.nguoiLap " +
           "LEFT JOIN FETCH p.nguoiDuyet " +
           "WHERE (:trangThai IS NULL OR p.trangThai = :trangThai) " +
           "  AND (:maLSX IS NULL OR p.lenhSanXuat.maLSX = :maLSX) " +
           "ORDER BY p.ngayLap DESC, p.maPdnNvl DESC")
    List<PhieuDeNghiXuatNVL> locDanhSach(
            @Param("trangThai") String trangThai,
            @Param("maLSX") String maLSX);

    @Query("SELECT p FROM PhieuDeNghiXuatNVL p " +
           "JOIN FETCH p.lenhSanXuat " +
           "JOIN FETCH p.nguoiLap " +
           "LEFT JOIN FETCH p.nguoiDuyet " +
           "WHERE p.maPdnNvl = :maPdnNvl")
    Optional<PhieuDeNghiXuatNVL> layChiTietTheoMa(@Param("maPdnNvl") String maPdnNvl);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PhieuDeNghiXuatNVL p WHERE p.maPdnNvl = :maPdnNvl")
    Optional<PhieuDeNghiXuatNVL> layVaKhoaTheoMa(@Param("maPdnNvl") String maPdnNvl);

    @Query(value = "SELECT nextval('seq_pdn_nvl')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
