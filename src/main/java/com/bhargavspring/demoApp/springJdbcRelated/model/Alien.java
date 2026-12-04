package com.bhargavspring.demoApp.springJdbcRelated.model;


import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;


//Model class
@Component   //Making this java class in to a spring bean, tso the object creation, management and destroying is managed by spring
@Scope("prototype")  // using this we are changing this singleton class in to prototype class. otherwise the singleton class will uodate the same object for multiple requests
                     // the prototype class will create a new object for every request.
public class Alien {

    private int id;
    private String name;
    private String tech;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTech() {
        return tech;
    }

    public void setTech(String tech) {
        this.tech = tech;
    }
}
