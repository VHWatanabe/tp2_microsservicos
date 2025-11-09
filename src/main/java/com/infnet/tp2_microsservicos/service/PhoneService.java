package com.infnet.tp2_microsservicos.service;

import com.infnet.tp2_microsservicos.model.Phone;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class PhoneService {

    private final Map<Long, Phone> db = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public PhoneService() {
        // seed de exemplo
        create(Phone.builder().brand("Apple").model("iPhone 15").os("iOS").storageGb(128)
                .color("Black").price(new BigDecimal("6999.90")).stock(8).build());
        create(Phone.builder().brand("Samsung").model("Galaxy S24").os("Android").storageGb(256)
                .color("Blue").price(new BigDecimal("5499.00")).stock(12).build());
        create(Phone.builder().brand("Xiaomi").model("Redmi Note 13").os("Android").storageGb(128)
                .color("Gray").price(new BigDecimal("1899.00")).stock(25).build());
    }

    public List<Phone> list(Optional<String> brand, Optional<String> os,
                            Optional<BigDecimal> maxPrice,
                            Optional<Integer> page, Optional<Integer> size,
                            Optional<String> sort) {

        List<Phone> filtered = db.values().stream()
                .filter(p -> brand.map(b -> p.getBrand().equalsIgnoreCase(b)).orElse(true))
                .filter(p -> os.map(o -> p.getOs().equalsIgnoreCase(o)).orElse(true))
                .filter(p -> maxPrice.map(mx -> p.getPrice().compareTo(mx) <= 0).orElse(true))
                .collect(Collectors.toList());

        filtered.sort((a,b) -> {
            String s = sort.orElse("price");
            return switch (s) {
                case "brand" -> a.getBrand().compareToIgnoreCase(b.getBrand());
                case "model" -> a.getModel().compareToIgnoreCase(b.getModel());
                default -> a.getPrice().compareTo(b.getPrice());
            };
        });

        int pg = Math.max(page.orElse(0), 0);
        int sz = Math.max(size.orElse(50), 1);
        int from = Math.min(pg * sz, filtered.size());
        int to = Math.min(from + sz, filtered.size());
        return filtered.subList(from, to);
    }

    public Optional<Phone> get(Long id) {
        return Optional.ofNullable(db.get(id));
    }

    public Phone create(Phone p) {
        long id = seq.incrementAndGet();
        Phone saved = Phone.builder()
                .id(id)
                .brand(p.getBrand())
                .model(p.getModel())
                .os(p.getOs())
                .storageGb(p.getStorageGb())
                .color(p.getColor())
                .price(p.getPrice())
                .stock(Optional.ofNullable(p.getStock()).orElse(0))
                .build();
        db.put(id, saved);
        return saved;
    }

    public Optional<Phone> update(Long id, Phone p) {
        if (!db.containsKey(id)) return Optional.empty();
        Phone upd = Phone.builder()
                .id(id)
                .brand(Optional.ofNullable(p.getBrand()).orElse(db.get(id).getBrand()))
                .model(Optional.ofNullable(p.getModel()).orElse(db.get(id).getModel()))
                .os(Optional.ofNullable(p.getOs()).orElse(db.get(id).getOs()))
                .storageGb(Optional.ofNullable(p.getStorageGb()).orElse(db.get(id).getStorageGb()))
                .color(Optional.ofNullable(p.getColor()).orElse(db.get(id).getColor()))
                .price(Optional.ofNullable(p.getPrice()).orElse(db.get(id).getPrice()))
                .stock(Optional.ofNullable(p.getStock()).orElse(db.get(id).getStock()))
                .build();
        db.put(id, upd);
        return Optional.of(upd);
    }

    public boolean delete(Long id) {
        return db.remove(id) != null;
    }

    public Optional<Phone> adjustStock(Long id, int delta) {
        Phone cur = db.get(id);
        if (cur == null) return Optional.empty();
        int newStock = Math.max(0, cur.getStock() + delta);
        cur.setStock(newStock);
        db.put(id, cur);
        return Optional.of(cur);
    }

    public Map<String, Object> stats() {
        var list = new ArrayList<>(db.values());
        BigDecimal min = list.stream().map(Phone::getPrice).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal max = list.stream().map(Phone::getPrice).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal avg = list.stream().map(Phone::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(new BigDecimal(Math.max(1, list.size())), 2, BigDecimal.ROUND_HALF_UP);
        long totalStock = list.stream().mapToLong(p -> Optional.ofNullable(p.getStock()).orElse(0)).sum();
        return Map.of("count", list.size(), "minPrice", min, "maxPrice", max, "avgPrice", avg, "totalStock", totalStock);
    }
}