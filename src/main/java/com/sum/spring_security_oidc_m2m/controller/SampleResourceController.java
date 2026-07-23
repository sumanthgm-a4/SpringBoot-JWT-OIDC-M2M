package com.sum.spring_security_oidc_m2m.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/resource")
public class SampleResourceController {

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/sample")
    public ResponseEntity<?> sampleResource() {
        return new ResponseEntity<>("Sample Resource", HttpStatus.OK);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/forbidden")
    public ResponseEntity<?> forbiddenResource() {
        return new ResponseEntity<>("Forbidden Resource", HttpStatus.OK);
    }
}
