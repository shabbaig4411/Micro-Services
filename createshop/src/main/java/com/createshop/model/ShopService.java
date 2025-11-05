package com.createshop.model;

import com.createshop.dto.ShopDto;
import com.createshop.entity.Shop;
import com.createshop.repository.ShopRepo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

@Service
public class ShopService {

    private ShopRepo shopRepo;

    public ShopService(ShopRepo shopRepo) {
        this.shopRepo = shopRepo;
    }
    public String createNewShop(String userId, ShopDto shopDto) {
        try {
            Shop shop = new Shop();
            shop.setUserId(userId);
            BeanUtils.copyProperties(shopDto, shop);
            shopRepo.save(shop);
            return "Shop created successfully!";
        } catch (Exception e) {
            return "Shop creation failed!";
        }
    }


}
