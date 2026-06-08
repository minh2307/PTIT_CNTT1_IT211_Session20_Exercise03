package ra.edu.ex3.dto;

import java.util.List;

public class OrderSummaryDTO {
    private double totalSpent;
    private List<String> purchasedItems;

    public OrderSummaryDTO(double totalSpent, List<String> purchasedItems) {
        this.totalSpent = totalSpent;
        this.purchasedItems = purchasedItems;
    }

    public double getTotalSpent() { return totalSpent; }
    public List<String> getPurchasedItems() { return purchasedItems; }
}
