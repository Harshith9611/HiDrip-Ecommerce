package com.hidrip.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the recently viewed products in the HTTP session.
 * Tracks product IDs, maintains limits, and avoids duplicates.
 */
public class RecentlyViewedManager implements Serializable {

    private static final long serialVersionUID = 1L;
    private final List<Integer> productIds = new ArrayList<>();

    public synchronized void addProduct(int productId) {
        removeDuplicate(productId);
        productIds.add(0, productId);
        trimToTen();
    }

    public synchronized List<Integer> getRecentlyViewed() {
        return new ArrayList<>(productIds);
    }

    private void removeDuplicate(int productId) {
        productIds.remove(Integer.valueOf(productId));
    }

    public synchronized void removeDuplicate() {
        List<Integer> uniqueList = new ArrayList<>();
        for (Integer id : productIds) {
            if (!uniqueList.contains(id)) {
                uniqueList.add(id);
            }
        }
        productIds.clear();
        productIds.addAll(uniqueList);
    }

    public synchronized void trimToTen() {
        if (productIds.size() > 10) {
            List<Integer> sub = new ArrayList<>(productIds.subList(0, 10));
            productIds.clear();
            productIds.addAll(sub);
        }
    }

    public synchronized void clear() {
        productIds.clear();
    }
}
