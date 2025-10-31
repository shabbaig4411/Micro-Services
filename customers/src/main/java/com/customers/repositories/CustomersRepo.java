package com.customers.repositories;

import com.customers.dto.ShopDto;
import com.customers.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface CustomersRepo extends JpaRepository<Customer, Long> {

    @Query(value = "SELECT customersMobile FROM TableName WHERE distributorsMobile=?1",nativeQuery = true)
    List<ShopDto> findAllByMobile(String distributorsMobile);



}
