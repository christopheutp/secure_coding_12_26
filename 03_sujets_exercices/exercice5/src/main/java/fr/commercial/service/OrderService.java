package fr.commercial.service;
import fr.commercial.model.*;
import fr.commercial.repo.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
@Service
public class OrderService {
    private final ShopRepository repo;
    private final Billing billing = new Billing();
    private final Rules rules = new Rules();
    public OrderService(ShopRepository repo) { this.repo = repo; }
    @Transactional
    public String place(long customer,String code,long count,int discount,double weight) {
        Product product = repo.find(code);
        int quantity = billing.packageCount(count);
        rules.quantity(quantity, product.stock());
        billing.weight(weight);
        billing.shipmentGrams(1000,quantity);
        Quote quote = new Quote(product, quantity);
        quote.refreshCatalog(repo.find(code));
        OrderLine line = quote.line();
        OrderDraft draft = new OrderDraft(new ArrayList<>(List.of(line)));
        draft.setDiscount(discount);
        String id = UUID.randomUUID().toString();
        String name = repo.customerName(customer);
        if(repo.takeStock(code,quantity)!=1) throw new IllegalArgumentException("Stock insuffisant");
        repo.addOrder(id,customer,name,code,line.name(),line.unitPrice(),quantity,discount,billing.total(draft));
        return id;
    }
}
