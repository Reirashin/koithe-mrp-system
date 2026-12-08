package com.koithe.mrp.repository;

import com.koithe.mrp.entity.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, String> {

    Optional<NguoiDung> findByTenDangNhap(String tenDangNhap);

    @Query("SELECT nd FROM NguoiDung nd ORDER BY nd.maND ASC")
    List<NguoiDung> layTatCaSapXep();

    @Query("SELECT nd FROM NguoiDung nd WHERE nd.vaiTro = :vaiTro ORDER BY nd.maND ASC")
    List<NguoiDung> layTheoVaiTro(@Param("vaiTro") String vaiTro);

    boolean existsByTenDangNhapIgnoreCase(String tenDangNhap);

    @Query(value = "SELECT nextval('seq_nd')", nativeQuery = true)
    Long laySoThuTuTiepTheo();
}
