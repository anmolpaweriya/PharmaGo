package com.pharmago.service;

import com.pharmago.model.CartItem;
import com.pharmago.model.Medicine;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * In-memory shopping cart for billing.
 */
public class CartService {

    private final List<CartItem> items = new ArrayList<>();

    public void addToCart(Medicine medicine, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (quantity > medicine.getStockQty()) {
            throw new IllegalArgumentException(
                    "Not enough stock. Available: " + medicine.getStockQty());
        }

        Optional<CartItem> existing = items.stream()
                .filter(c -> c.getMedicine().getMedicineId() == medicine.getMedicineId())
                .findFirst();

        if (existing.isPresent()) {
            CartItem cartItem = existing.get();
            int newQty = cartItem.getQuantity() + quantity;
            if (newQty > medicine.getStockQty()) {
                throw new IllegalArgumentException(
                        "Not enough stock. Available: " + medicine.getStockQty());
            }
            cartItem.setQuantity(newQty);
        } else {
            items.add(new CartItem(medicine, quantity));
        }
    }

    public void removeAt(int index) {
        if (index >= 0 && index < items.size()) {
            items.remove(index);
        }
    }

    public void clear() {
        items.clear();
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public BigDecimal getCartTotal() {
        return items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
