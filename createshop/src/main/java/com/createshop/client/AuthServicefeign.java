package com.createshop.client;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name="AUTHSERVICE")
public interface AuthServicefeign {




}
