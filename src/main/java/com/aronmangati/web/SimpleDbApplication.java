package com.aronmangati.web;

import com.aronmangati.repl.Repl;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class SimpleDbApplication {

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("repl")) {
            Repl.main(args);
        } else {
            SpringApplication.run(SimpleDbApplication.class, args);
        }
    }
}
