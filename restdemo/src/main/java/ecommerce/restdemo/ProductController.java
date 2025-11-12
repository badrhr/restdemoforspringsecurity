package ecommerce.restdemo;

import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/products") // base path for all endpoints
public class ProductController {

     private Map<Integer, Product> products = new HashMap<>();

     public ProductController() {
        products.put(1, new Product(1, "Laptop", 1200.0, 10));
        products.put(2, new Product(2, "Phone", 800.0, 25));
        products.put(3, new Product(3, "Headphones", 150.0, 40));
    }

     @GetMapping
    public Collection<Product> getAllProducts() {
        return products.values();
    }

     @GetMapping("/{id}")
    public Object getProductById(@PathVariable int id) {
        Product p = products.get(id);
        if (p == null) {
            return Map.of("message", "Product not found");
        }
        return p;
    }

     @PostMapping
    public Object addProduct(@RequestBody Product product) {
        if (products.containsKey(product.getId())) {
            return Map.of("error", "Product with ID " + product.getId() + " already exists!");
        }
        products.put(product.getId(), product);
        return Map.of("message", "Product added successfully", "product", product);
    }

     @PutMapping("/{id}")
    public Object replaceProduct(@PathVariable int id, @RequestBody Product newProduct) {
        if (!products.containsKey(id)) {
            return Map.of("error", "Product not found");
        }
        newProduct.setId(id); // ensure the ID stays consistent
        products.put(id, newProduct);
        return Map.of("message", "Product replaced", "product", newProduct);
    }

     @PatchMapping("/{id}")
    public Object patchProduct(@PathVariable int id, @RequestBody Map<String, Object> updates) {
        Product p = products.get(id);
        if (p == null) {
            return Map.of("error", "Product not found");
        }

        // Update only provided fields
        if (updates.containsKey("name")) p.setName((String) updates.get("name"));
        if (updates.containsKey("price")) p.setPrice(Double.valueOf(updates.get("price").toString()));
        if (updates.containsKey("stock")) p.setStock(Integer.valueOf(updates.get("stock").toString()));

        return Map.of("message", "Product updated (partial)", "product", p);
    }


    @DeleteMapping("/{id}")
    public Object deleteProduct(@PathVariable int id) {
        Product removed = products.remove(id);
        if (removed == null) {
            return Map.of("error", "Product not found");
        }
        return Map.of("message", "Product deleted successfully", "deletedProduct", removed);
    }


    @GetMapping("/search")
    public List<Product> searchProduct(@RequestParam(required = false, defaultValue = "") String name ) {
        List<Product> result = new ArrayList<>();
        for (Product p : products.values()) {
            if (p.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(p);
            }
        }
        return result;
    }
}