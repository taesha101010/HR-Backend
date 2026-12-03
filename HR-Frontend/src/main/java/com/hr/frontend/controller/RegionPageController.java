package com.hr.frontend.controller;

import com.hr.frontend.service.RegionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class RegionPageController {

    private final RegionService regionService;

    public RegionPageController(RegionService regionService) {
        this.regionService = regionService;
    }

    @GetMapping("/test/regions")
    public String showRegions(Model model) {

        model.addAttribute(
                "regions",
                regionService.getAllRegions()
        );

        return "regions-test";
    }
}
