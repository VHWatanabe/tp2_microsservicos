package com.infnet.tp2_microsservicos.controller;

import com.infnet.tp2_microsservicos.model.Phone;
import com.infnet.tp2_microsservicos.service.PhoneService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/phones")
public class PhoneController {

    private final PhoneService service;
    public PhoneController(PhoneService service) {
        this.service = service;
    }

    @GetMapping
    public List<Phone> list(@RequestParam Optional<String> brand,
                            @RequestParam Optional<String> os,
                            @RequestParam Optional<BigDecimal> maxPrice,
                            @RequestParam Optional<Integer> page,
                            @RequestParam Optional<Integer> size,
                            @RequestParam Optional<String> sort) {
        return service.list(brand, os, maxPrice, page, size, sort);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Phone> get(@PathVariable Long id) {
        return service.get(id).map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Phone> create(@RequestBody Phone body) {
        return ResponseEntity.ok(service.create(body));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Phone> update(@PathVariable Long id, @RequestBody Phone body) {
        return service.update(id, body)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.delete(id) ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Phone> adjustStock(@PathVariable Long id, @RequestParam int delta) {
        return service.adjustStock(id, delta)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return service.stats();
    }
}