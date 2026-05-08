package kz.narxoz.securecloud.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserAccount {

    private String username;
    private String password;
    private String role;
}