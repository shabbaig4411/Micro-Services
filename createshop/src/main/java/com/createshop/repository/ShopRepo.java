package com.createshop.repository;

import com.createshop.entity.Shop;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopRepo extends JpaRepository<Shop,Long> {


}
