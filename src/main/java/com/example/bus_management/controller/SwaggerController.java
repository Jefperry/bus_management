package com.example.bus_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.view.RedirectView;

/**
 * Controller to handle Swagger UI redirection
 */
@Controller
public class SwaggerController {

    /**
     * Redirects to Swagger UI
     * 
     * @return RedirectView to Swagger UI
     */
    @GetMapping("/swagger")
    public RedirectView redirectToSwaggerUi() {
        return new RedirectView("/swagger-ui/index.html");
    }
}
