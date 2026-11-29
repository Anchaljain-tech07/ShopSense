package com.shopsense.api;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
@Service
public class InventoryService {
 private final ProductRepository repo; public InventoryService(ProductRepository repo){this.repo=repo;}
 public List<Map<String,Object>> triage(){return repo.findAll().stream().map(this::assess).filter(m->!"HEALTHY".equals(m.get("status"))).sorted(Comparator.comparing(m->(String)m.get("priority"))).toList();}
 public Map<String,Object> assess(Product p){long days=p.getExpiryDate()==null?99999:ChronoUnit.DAYS.between(LocalDate.now(),p.getExpiryDate());String status="HEALTHY",priority="3",reason="Stock is within configured levels.",action="Continue monitoring";
  if(p.getStock()==0){status="CRITICAL";priority="0";reason="No units are available.";action="Restock immediately";}
  else if(days<=1){status="CRITICAL";priority="0";reason="Product expires within one day or is overdue.";action="Create an urgent markdown promotion";}
  else if(days<=3){status="NEAR_EXPIRY";priority="1";reason="Product expires within three days.";action="Promote before expiry";}
  else if(p.getStock()<=p.getMinimumStock()){status="LOW_STOCK";priority="2";reason="Quantity is at or below minimum stock level.";action="Plan replenishment";}
  else if(p.getStock()>=40&&p.getUnitsSoldLast7Days()<=5){status="SLOW_MOVING";priority="2";reason="High stock with low recent sales.";action="Bundle or feature in a local offer";}
  Map<String,Object> m=new LinkedHashMap<>();m.put("product",p);m.put("status",status);m.put("priority",priority);m.put("daysToExpiry",days);m.put("reason",reason);m.put("recommendedAction",action);return m; }
 public Map<String,Object> promotion(Long id,int discount,String area,String validity){Product p=repo.findById(id).orElseThrow(()->new NoSuchElementException("Product not found"));int pct=Math.max(1,Math.min(80,discount));double offer=Math.round(p.getPrice()*(1-pct/100.0)*100.0)/100.0;String urgency=p.getExpiryDate()!=null&&!p.getExpiryDate().isAfter(LocalDate.now().plusDays(3))?"Best before "+p.getExpiryDate()+".":"Available while stocks last.";String message=pct+"% OFF "+p.getName()+"! Now ₹"+offer+" (was ₹"+p.getPrice()+"). "+urgency+" "+validity+". "+(area==null||area.isBlank()?"Visit your neighbourhood store today.":"Visit us in "+area+".");return Map.of("productId",id,"discountPercentage",pct,"originalPrice",p.getPrice(),"offerPrice",offer,"message",message);}
}
