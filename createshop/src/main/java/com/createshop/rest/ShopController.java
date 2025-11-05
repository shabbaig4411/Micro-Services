package com.createshop.rest;

import com.createshop.dto.ShopDto;
import com.createshop.model.ShopService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/shop/api/v1")
public class ShopController {

    private ShopService shopService;


    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }
    // http://localhost:5555/shop/api/v1/create  [PostMapping+Token+JSON]
    @PostMapping("/create")
    public String createNewShop(@AuthenticationPrincipal String userId, @RequestBody ShopDto shopDto){
       // String userId = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        System.out.println("User ID from token: " + userId);
            String result=shopService.createNewShop(userId, shopDto);
        return result;
    }




}
