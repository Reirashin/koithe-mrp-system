package com.koithe.mrp.repository;

import com.koithe.mrp.entity.CongThucBom;
import com.koithe.mrp.entity.CongThucBomId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface CongThucBomRepository extends JpaRepository<CongThucBom, CongThucBomId> {
    List<CongThucBom> findByIdMaTP(String maTP);

    @Query("SELECT b FROM CongThucBom b " +
           "JOIN FETCH b.nguyenVatLieu " +
           "WHERE b.id.maTP = :maTP " +
           "ORDER BY b.id.maNVL ASC")
    List<CongThucBom> layCongThucKemNvl(@Param("maTP") String maTP);

    @Query("SELECT b FROM CongThucBom b " +
           "JOIN FETCH b.nguyenVatLieu " +
           "WHERE b.id.maTP IN :danhSachMaTP " +
           "ORDER BY b.id.maTP ASC, b.id.maNVL ASC")
    List<CongThucBom> layCongThucTheoDanhSachMaTP(@Param("danhSachMaTP") Collection<String> danhSachMaTP);

    @Modifying
    @Query("DELETE FROM CongThucBom b WHERE b.id.maTP = :maTP")
    void xoaTatCaTheoMaTP(@Param("maTP") String maTP);

    boolean existsByIdMaNVL(String maNVL);

    boolean existsByIdMaTP(String maTP);
}