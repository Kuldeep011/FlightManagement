package com.ams.easygo.booking.client;

import com.ams.easygo.booking.dto.UserSummaryDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "auth-service")
public interface AuthServiceClient {

    @GetMapping("/internal/users/{userId}")
    UserSummaryDto getUserById(@PathVariable("userId") Long userId);
}
