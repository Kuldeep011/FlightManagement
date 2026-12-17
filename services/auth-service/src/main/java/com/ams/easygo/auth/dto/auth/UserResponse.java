package com.ams.easygo.auth.dto.auth;

import com.ams.easygo.auth.entity.User;
import com.ams.easygo.auth.entity.enums.CustomerCategory;
import com.ams.easygo.auth.entity.enums.Role;
import java.time.LocalDate;

public record UserResponse(
    Long userId,
    String userName,
    Role role,
    CustomerCategory customerCategory,
    Long phone,
    String emailId,
    String address1,
    String address2,
    String city,
    String state,
    String country,
    Long zipCode,
    LocalDate dob,
    boolean isLogined
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getUserId(),
            user.getUserName(),
            user.getRole(),
            user.getCustomerCategory(),
            user.getPhone(),
            user.getEmailId(),
            user.getAddress1(),
            user.getAddress2(),
            user.getCity(),
            user.getState(),
            user.getCountry(),
            user.getZipCode(),
            user.getDob(),
            user.isLogined()
        );
    }
}
