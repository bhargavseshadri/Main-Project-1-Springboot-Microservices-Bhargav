package com.bhargavspring.demoApp.initialDemo;

import org.springframework.stereotype.Component;

@Component
public class Desktop implements Computer {
    public void compile() {

        System.out.println("Printing From Desktop Class");
    }
}
