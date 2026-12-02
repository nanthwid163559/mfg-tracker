package com.example.mfgtracker.web.spa;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaForwardController {
    @GetMapping({"/", "/board", "/resources", "/orders/{id}"})
    public String forward() {
        return "forward:/index.html";
    }
}
