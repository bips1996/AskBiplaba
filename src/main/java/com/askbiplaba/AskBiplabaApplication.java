package com.askbiplaba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;


@SpringBootApplication
public class AskBiplabaApplication {

    public static void main(String[] args) {
        DotEnvBootstrap.load();
        SpringApplication.run(AskBiplabaApplication.class, args);
    }
}

