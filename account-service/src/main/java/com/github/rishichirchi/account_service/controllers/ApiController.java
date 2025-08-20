package com.github.rishichirchi.account_service.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/api")
public class ApiController {
    
    @PostMapping("/accounts")
    public String postMethodName(@RequestBody String entity) {
        return entity;
    }
    

    @GetMapping("/accounts/{id}")
    public String getMethodName(@PathVariable String id) {
        return new String("Hi whats up, vance i am coming for you");
    }
    
}
