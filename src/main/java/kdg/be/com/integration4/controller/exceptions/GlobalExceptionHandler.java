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

        model.addAttribute("message", ex.getMessage());
        return "exception/error";
    }

    @ExceptionHandler({
            ResourceNotFoundException.class,
            ValidationException.class,
            UnauthorizedActionException.class,
            DuplicateResourceException.class,
            ExternalServiceException.class
    })
    public String handleApplicationExceptions(
            RuntimeException ex,
            Model model) {

        model.addAttribute("message", ex.getMessage());

        return "exception/error";
    }
}