package kdg.be.com.integration4.controller.exceptions;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalStateException.class)
    public String handleIllegalState(IllegalStateException ex, Model model) {

        if ("User is banned".equals(ex.getMessage())) {
            model.addAttribute("message", "You are banned from this platform.");
            return "exception/banned";
        }

        return "error";
    }
}