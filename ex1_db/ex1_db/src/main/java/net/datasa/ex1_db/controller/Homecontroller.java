package net.datasa.ex1_db.controller;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class Homecontroller {
    @GetMapping({"", "/"})
	public String home() {
		return "home";
	}
}
