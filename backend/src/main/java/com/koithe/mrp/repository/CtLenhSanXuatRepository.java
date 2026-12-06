package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CtLenhSanXuat;
import com.koithe.mrp.entity.CtLenhSanXuatId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CtLenhSanXuatRepository extends JpaRepository<CtLenhSanXuat, CtLenhSanXuatId> {

    boolean existsByIdMaTP(String maTP);

    @Query("SELECT ct FROM CtLenhSanXuat ct " +
           "JOIN FETCH ct.thanhPham " +
           "WHERE ct.id.maLSX IN :danhSachMaLSX " +
           "ORDER BY ct.id.maLSX ASC, ct.id.maTP ASC")
    List<CtLenhSanXuat> layTheoDanhSachMaLSX(@Param("danhSachMaLSX") Collection<String> danhSachMaLSX);
}
