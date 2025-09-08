package com.example.bus_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Controller to handle basic navigation and redirections
 */
@Controller
public class IndexController {

    /**
     * Redirect from API root to index.html
     * 
     * @return view name for index page
     */
    @GetMapping("/")
    @Hidden
    public String index() {
        return "redirect:index.html";
    }
}
