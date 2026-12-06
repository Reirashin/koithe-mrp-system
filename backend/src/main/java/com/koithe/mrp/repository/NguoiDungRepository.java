package com.koithe.mrp.repository;

import com.koithe.mrp.entity.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NguoiDungRepository extends JpaRepository<NguoiDung, String> {

    @Query("SELECT nd FROM NguoiDung nd ORDER BY nd.maND ASC")
    List<NguoiDung> layTatCaSapXep();

    @Query("SELECT nd FROM NguoiDung nd WHERE nd.vaiTro = :vaiTro ORDER BY nd.maND ASC")
    List<NguoiDung> layTheoVaiTro(@Param("vaiTro") String vaiTro);
}
