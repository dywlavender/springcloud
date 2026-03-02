package com.baidu.cloudsecurity.service;

import com.baidu.cloudsecurity.entity.Payment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SortTest {

    public static void main(String[] args) {
        ArrayList<Payment> paymentArrayList = new ArrayList<Payment>();
        Payment payment = new Payment();
        payment.setLoanAmt("1.0");
        payment.setPaymentDate("12");
        Payment payment1 = new Payment();
        payment1.setLoanAmt("2.0");
        payment1.setPaymentDate("12");
        Payment payment2 = new Payment();
        payment2.setLoanAmt("2.00");
        payment2.setPaymentDate("12");
        Payment payment3 = new Payment();
        payment3.setLoanAmt("12.00");
        payment3.setPaymentDate("12");
        paymentArrayList.add(payment);
        paymentArrayList.add(payment1);
        paymentArrayList.add(payment2);
        paymentArrayList.add(payment3);

        List<Payment> collect = paymentArrayList.stream()
                .filter(x -> "12".equalsIgnoreCase(x.getPaymentDate()))
                .sorted(Comparator.comparing((Payment t) -> {
                    try {
                        return new BigDecimal(t.getLoanAmt().trim());
                    } catch (Exception e) {
                        return BigDecimal.ZERO;
                    }
                }).reversed()).collect(Collectors.toList());

        System.out.println(collect);
    }
}
