package com.test.test.controler;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ByWorldController {

  @GetMapping("/")
  public String helloWorld(){
    return "By world";
  }
}
