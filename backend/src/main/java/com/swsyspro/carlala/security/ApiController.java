package com.swsyspro.carlala.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Deprecated
@RestController
@RequestMapping("/api")
public class ApiController {
    @GetMapping("/protected")
    public ResponseEntity<?> securedEndpoint(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                String user = new JwtUtil().extractUsername(token); // oder @Autowired
                return ResponseEntity.ok("Hello " + user + ", you are authenticated!");
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("unvalid token");
            }
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("token missing");
    }

}