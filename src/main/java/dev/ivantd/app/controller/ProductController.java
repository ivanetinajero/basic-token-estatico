package dev.ivantd.app.controller;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @GetMapping
    public List<String> getAllProducts() {
        return List.of("Laptop", "Mouse", "Teclado", "Monitor");
    }

    @GetMapping("/{id}")
    public String getProduct(@PathVariable int id) {
        return "Producto #" + id;
    }
    
}
