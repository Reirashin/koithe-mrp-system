package com.koithe.mrp.repository;

import com.koithe.mrp.entity.PhieuDeNghiXuatTP;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PhieuDeNghiXuatTpRepository extends JpaRepository<PhieuDeNghiXuatTP, String> {

    boolean existsByNguoiLapMaNDOrNguoiDuyetMaND(String maNguoiLap, String maNguoiDuyet);

    @Query("SELECT p FROM PhieuDeNghiXuatTP p " +
           "JOIN FETCH p.nguoiLap " +
           "LEFT JOIN FETCH p.nguoiDuyet " +
           "WHERE (:trangThai IS NULL OR p.trangThai = :trangThai) " +
           "ORDER BY p.ngayLap DESC, p.maPdnTp DESC")
    List<PhieuDeNghiXuatTP> locDanhSach(@Param("trangThai") String trangThai);

    @Query("SELECT p FROM PhieuDeNghiXuatTP p " +
           "JOIN FETCH p.nguoiLap " +
           "LEFT JOIN FETCH p.nguoiDuyet " +
           "WHERE p.maPdnTp = :maPdnTp")
    Optional<PhieuDeNghiXuatTP> layChiTietTheoMa(@Param("maPdnTp") String maPdnTp);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM PhieuDeNghiXuatTP p WHERE p.maPdnTp = :maPdnTp")
    Optional<PhieuDeNghiXuatTP> layVaKhoaTheoMa(@Param("maPdnTp") String maPdnTp);

    @Query(value = "SELECT nextval('seq_pdn_tp')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
