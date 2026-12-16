package com.example.investment.security;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
class TestController {

    @GetMapping("/public")
    public String publicEndpoint() {
        return "public";
    }

    @PreAuthorize("hasRole('REQUESTER')")
    @GetMapping("/requester")
    public String requesterEndpoint() {
        return "requester";
    }

    @PreAuthorize("hasRole('APPROVER')")
    @GetMapping("/approver")
    public String approverEndpoint() {
        return "approver";
    }
}
