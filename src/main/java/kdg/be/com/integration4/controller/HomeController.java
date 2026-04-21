package kdg.be.com.integration4.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "general/index";
    }

    @GetMapping("/information")
    public String information() {
        return "general/information";
    }
}