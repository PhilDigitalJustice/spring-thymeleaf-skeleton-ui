package uk.gov.laa.skeletonui.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SkeletonController {

    @GetMapping
    public String index(Model model){
        return "index";
    }

    @GetMapping(value = "/components")
    public String components(Model model){
        return "components";
    }


}
