// filepath: src/main/java/com/smallworlds/api/controller/UserController.java
package com.smallworlds.api.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    // You can inject existing services or DAOs if they are configured as Spring beans
    @Autowired(required = false) // Use required=false if the bean might not be in this context


    @GetMapping("/status")
    public Map<String, String> getStatus() {
        return Map.of("status", "API is running");
    }
}