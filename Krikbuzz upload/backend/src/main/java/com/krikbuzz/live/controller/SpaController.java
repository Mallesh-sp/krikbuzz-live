package com.krikbuzz.live.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the React app for its page routes, so refreshing or sharing a link works. */
@Controller
public class SpaController {

    @GetMapping({"/login", "/register", "/match/demo", "/admin", "/profile"})
    public String index() {
        return "forward:/index.html";
    }
}
