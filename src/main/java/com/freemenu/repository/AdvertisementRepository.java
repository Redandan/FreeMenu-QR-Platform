package com.freemenu.repository;

import com.freemenu.entity.Advertisement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {
    List<Advertisement> findByStatus(Advertisement.AdStatus status);
    List<Advertisement> findByRegionAndStatus(String region, Advertisement.AdStatus status);
    List<Advertisement> findByCategoryAndStatus(String category, Advertisement.AdStatus status);
}
