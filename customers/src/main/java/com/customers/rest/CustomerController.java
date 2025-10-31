package com.customers.rest;

import com.customers.dto.ShopDto;
import com.customers.entity.Customer;
import com.customers.model.CustomersService;
import com.customers.repositories.CustomersRepo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController("/customers")
public class CustomerController {

    private CustomersService customersService;
    private CustomersRepo customersRepo;

    public CustomerController(CustomersService customersService,  CustomersRepo customersRepo) {
        this.customersService = customersService;
        this.customersRepo = customersRepo;

    }

    // hit api with token, validate token extract adder subject(like mobile) = distributorMobile.
    // if sent number{mobile} with api path is already exists/created shop in shop DB then,
    // add -> adder(mobile)(Distributor)(Unique) && sent number(Customer)(ArrayList<>)  in customers DB.
    // RTn  customerMobile with same Token.
    // if sent number{mobile} is NOT-exists/not-created-shop in shop DB then,
    // RTn  add-Customer with all Detail(like customerMobile, shopName, shopAddress).
    @PostMapping("/add/{mobile}")
    public String addNewCustomer(@PathVariable String customerMobile){
        // extract distributorMobile from token then assign+
        String distributorMobile="";
        String added=customersService.addNewCustomer(distributorMobile,customerMobile);
        return added;
    }


    @GetMapping("/getAllCustomers")
    public ShopDto getAllCustomers(){
        // hit with token extract & validate get subject Id/mobile
        String distributorsMobile="";// extracted mobile
        List<ShopDto> customers=customersRepo.findAllByMobile(distributorsMobile);

        return new ShopDto();
    }



}
