package com.customers.model;

import com.customers.entity.Customer;
import com.customers.repositories.CustomersRepo;
import org.springframework.stereotype.Service;

@Service
public class CustomersService {

    private CustomersRepo customersRepo;

    public CustomersService(CustomersRepo customersRepo) {
        this.customersRepo = customersRepo;
    }

    public String addNewCustomer(String distributorMobile,String customerMobile){

        Customer customer = new Customer();
        customer.setDistributorMobile(distributorMobile);
        customer.setCustomerMobile(customerMobile);
        customersRepo.save(customer);
        return "Added Customer Successfully";
    }


}
