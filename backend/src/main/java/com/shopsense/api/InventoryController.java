package com.shopsense.api;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
@RestController @RequestMapping("/api")
public class InventoryController {
 private final ProductRepository products; private final InventoryService service;
 public InventoryController(ProductRepository products,InventoryService service){this.products=products;this.service=service;}
 @GetMapping("/health") public Map<String,String> health(){return Map.of("status","ok","application","ShopSense API");}
 @GetMapping("/products") public List<Product> all(){return products.findAll();}
 @PostMapping("/products") @ResponseStatus(HttpStatus.CREATED) public Product create(@Valid @RequestBody Product p){p.setId(null);return products.save(p);}
 @PutMapping("/products/{id}") public Product update(@PathVariable Long id,@Valid @RequestBody Product p){if(!products.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found");p.setId(id);return products.save(p);}
 @DeleteMapping("/products/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){if(!products.existsById(id))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found");products.deleteById(id);}
 @GetMapping("/inventory/triage") public List<Map<String,Object>> triage(){return service.triage();}
 @PostMapping("/promotions/generate") public Map<String,Object> promotion(@RequestBody Map<String,Object> body){try{return service.promotion(Long.valueOf(body.get("productId").toString()),Integer.parseInt(body.getOrDefault("discountPercentage",20).toString()),Objects.toString(body.getOrDefault("area","")),Objects.toString(body.getOrDefault("validity","Today only")));}catch(NoSuchElementException e){throw new ResponseStatusException(HttpStatus.NOT_FOUND,e.getMessage());}catch(Exception e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid promotion request");}}
}
