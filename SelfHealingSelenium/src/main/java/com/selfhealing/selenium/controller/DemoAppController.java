package com.selfhealing.selenium.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/demo")
public class DemoAppController {

    @GetMapping("/login")
    public String showTargetLogin() {
        return "demo/target-login";
    }

    @GetMapping("/broken-login")
    public String showTargetBrokenLogin() {
        return "demo/target-broken-login";
    }

    @GetMapping("/dashboard")
    public String showTargetDashboard() {
        return "demo/target-dashboard";
    }

    @GetMapping("/profile")
    public String showTargetProfile() {
        return "demo/target-profile";
    }

    @GetMapping("/settings")
    public String showTargetSettings() {
        return "demo/target-settings";
    }
}
