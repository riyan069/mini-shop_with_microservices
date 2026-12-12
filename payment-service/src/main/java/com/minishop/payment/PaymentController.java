package com.minishop.payment;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService service;
    private final PaymentRepository repo;

    @PostMapping
    public Payment pay(@RequestBody PaymentRequest req) {
        return service.process(req.orderId(), req.amount());
    }

    @GetMapping
    public List<Payment> all() {
        return repo.findAll();
    }
}