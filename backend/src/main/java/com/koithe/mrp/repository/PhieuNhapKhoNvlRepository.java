package com.koithe.mrp.repository;

import com.koithe.mrp.entity.PhieuNhapKhoNVL;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PhieuNhapKhoNvlRepository extends JpaRepository<PhieuNhapKhoNVL, String> {

    boolean existsByNhaCungCapMaNCC(String maNCC);

    boolean existsByNguoiLapMaND(String maND);

    @Query("SELECT p FROM PhieuNhapKhoNVL p " +
           "JOIN FETCH p.nhaCungCap " +
           "JOIN FETCH p.nguoiLap " +
           "ORDER BY p.ngayLap DESC, p.maPN DESC")
    List<PhieuNhapKhoNVL> layTatCaKemThongTin();

    @Query("SELECT p FROM PhieuNhapKhoNVL p " +
           "JOIN FETCH p.nhaCungCap " +
           "JOIN FETCH p.nguoiLap " +
           "WHERE p.maPN = :maPN")
    Optional<PhieuNhapKhoNVL> layChiTietTheoMa(@Param("maPN") String maPN);

    @Query(value = "SELECT nextval('seq_pn')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
