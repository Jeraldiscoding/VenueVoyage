package com.example.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {

    @GetMapping("/")
    public String redirectToIndex() {
        // forwards root requests to the static index.html
        return "forward:/index.html";
    }
}