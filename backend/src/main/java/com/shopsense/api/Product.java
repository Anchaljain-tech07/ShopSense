package com.shopsense.api;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
@Entity @Table(name="inventory_products")
public class Product {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @NotBlank private String name; @NotBlank private String category;
 @DecimalMin("0.0") private double price; @Min(0) private int stock; @Min(0) private int minimumStock;
 private LocalDate expiryDate; @Min(0) private int unitsSoldLast7Days;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getCategory(){return category;} public void setCategory(String v){category=v;}
 public double getPrice(){return price;} public void setPrice(double v){price=v;}
 public int getStock(){return stock;} public void setStock(int v){stock=v;}
 public int getMinimumStock(){return minimumStock;} public void setMinimumStock(int v){minimumStock=v;}
 public LocalDate getExpiryDate(){return expiryDate;} public void setExpiryDate(LocalDate v){expiryDate=v;}
 public int getUnitsSoldLast7Days(){return unitsSoldLast7Days;} public void setUnitsSoldLast7Days(int v){unitsSoldLast7Days=v;}
}
