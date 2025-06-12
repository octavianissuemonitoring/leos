package eu.europa.ec.leos.web.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Controller
public class UIRedirectController {

    @GetMapping("/ui")
    public String redirectToUI() {
        return "redirect:/ui/";
    }

    @GetMapping("/ui/")
    public String forwardToIndex() {
        return "forward:/ui/index.html";
    }
}
