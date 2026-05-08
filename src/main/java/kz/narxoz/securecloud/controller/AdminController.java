package kz.narxoz.securecloud.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminController {

    @GetMapping("/admin/secret")
    @PreAuthorize("hasRole('ADMIN')")
    public String secretPage() {
        return "admin-secret";
    }
}