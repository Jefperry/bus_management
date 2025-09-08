package com.example.bus_management.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import io.swagger.v3.oas.annotations.Hidden;

/**
 * Controller to provide manual API documentation
 * This is a workaround for Swagger UI issues
 */
@Controller
public class ApiDocsController {

    /**
     * Returns a simple OpenAPI specification manually
     * 
     * @return API documentation in JSON format
     */
    @GetMapping(value = "/custom-api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    @Hidden
    public ResponseEntity<String> getApiDocs() {
        Map<String, Object> apiDoc = new HashMap<>();
        
        // OpenAPI version
        apiDoc.put("openapi", "3.0.1");
        
        // Info section
        Map<String, Object> info = new HashMap<>();
        info.put("title", "Public Transport Fleet Management System (PTFMS) API");
        info.put("description", "API for managing public transport fleets, drivers, and passenger access");
        info.put("version", "v1.0");
        
        Map<String, Object> contact = new HashMap<>();
        contact.put("name", "Jef Perry");
        contact.put("email", "jef.perry@example.com");
        info.put("contact", contact);
        
        apiDoc.put("info", info);
        
        // Servers section
        Map<String, Object> server = new HashMap<>();
        server.put("url", "http://localhost:8080/api/v1");
        server.put("description", "Local Development Server");
        
        apiDoc.put("servers", new Object[]{ server });
        
        // Paths section
        Map<String, Object> paths = new HashMap<>();
        
        // Health endpoint
        Map<String, Object> healthPath = new HashMap<>();
        Map<String, Object> get = new HashMap<>();
        
        get.put("summary", "Check if the API is running");
        get.put("description", "Returns a 200 OK response if the API is running");
        get.put("operationId", "healthCheck");
        get.put("tags", new String[]{"Health"});
        
        Map<String, Object> responses = new HashMap<>();
        Map<String, Object> ok = new HashMap<>();
        ok.put("description", "API is running");
        
        Map<String, Object> content = new HashMap<>();
        Map<String, Object> textPlain = new HashMap<>();
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "string");
        textPlain.put("schema", schema);
        content.put("text/plain", textPlain);
        ok.put("content", content);
        
        responses.put("200", ok);
        get.put("responses", responses);
        
        healthPath.put("get", get);
        paths.put("/health", healthPath);
        
        apiDoc.put("paths", paths);
        
        // Convert to JSON manually since we don't have ObjectMapper autowired
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            return ResponseEntity.ok(mapper.writeValueAsString(apiDoc));
        } catch (Exception e) {
            return ResponseEntity.status(500).body("{\"error\":\"Failed to generate API docs\"}");
        }
    }

    /**
     * Returns an HTML page with Swagger UI that uses the custom API docs
     * 
     * @return HTML page with Swagger UI
     */
    @GetMapping(value = "/custom-swagger-ui", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    @Hidden
    public ResponseEntity<String> getSwaggerUi() {
        String html = "<!DOCTYPE html>\n" +
                "<html lang=\"en\">\n" +
                "<head>\n" +
                "    <meta charset=\"UTF-8\">\n" +
                "    <title>PTFMS API Documentation</title>\n" +
                "    <link rel=\"stylesheet\" type=\"text/css\" href=\"https://cdn.jsdelivr.net/npm/swagger-ui-dist@4.5.0/swagger-ui.css\" >\n" +
                "    <script src=\"https://cdn.jsdelivr.net/npm/swagger-ui-dist@4.5.0/swagger-ui-bundle.js\"></script>\n" +
                "</head>\n" +
                "<body>\n" +
                "    <div id=\"swagger-ui\"></div>\n" +
                "    <script>\n" +
                "        window.onload = function() {\n" +
                "            const ui = SwaggerUIBundle({\n" +
                "                url: \"" + "/api/v1/custom-api-docs" + "\",\n" +
                "                dom_id: '#swagger-ui',\n" +
                "                deepLinking: true,\n" +
                "                presets: [\n" +
                "                    SwaggerUIBundle.presets.apis,\n" +
                "                    SwaggerUIBundle.SwaggerUIStandalonePreset\n" +
                "                ],\n" +
                "                layout: \"StandaloneLayout\"\n" +
                "            });\n" +
                "            window.ui = ui;\n" +
                "        };\n" +
                "    </script>\n" +
                "</body>\n" +
                "</html>";
        
        return ResponseEntity.ok(html);
    }
}
