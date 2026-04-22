package kdg.be.com.integration4.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorController {

    @GetMapping("/banned")
    public String bannedPage() {
        return "exception/banned";
    }

}
