package com.baidu.cloudspoon.service;

import com.baidu.cloudspoon.TransferChannel;
import com.baidu.cloudspoon.cache.dto.TransferOrder;
import com.baidu.cloudspoon.cache.dto.TransferRule;
import com.baidu.cloudspoon.config.TransferExecutorFactory;
import com.baidu.cloudspoon.config.TransferResult;
import com.google.gson.JsonObject;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GuaranteeTransferService {


    @Resource
    private ITransferExecutor transferExecutor;

    @Resource
    private TransferExecutorFactory transferExecutorFactory;

    public static void main(String[] args) {

        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("1","1");
        System.out.println(jsonObject);

        GuaranteeTransferService guaranteeTransferService = new GuaranteeTransferService();
        guaranteeTransferService.executeTransfer();
    }

    public void executeTransfer(){

        //先查询数据库
        List<TransferRule>  rules = new ArrayList<>();

        rules.add(TransferRule.builder().orderSeq(3).bizType("2-2").id(4).isInner(false).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(2).bizType("2-2").id(5).isInner(true).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(1).bizType("2-2").id(6).isInner(true).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(2).bizType("3-3").id(7).isInner(true).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(1).bizType("3-3").id(8).isInner(false).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(1).bizType("1-1").id(1).isInner(true).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(2).bizType("1-1").id(2).isInner(true).ratio(1).build());
        rules.add(TransferRule.builder().orderSeq(3).bizType("1-1").id(3).isInner(false).ratio(1).build());
        Map<String, List<TransferRule>> collect = rules.stream().sorted(Comparator.comparing(TransferRule::getOrderSeq))
                .collect(Collectors.groupingBy(TransferRule::getBizType));

        for (Map.Entry<String, List<TransferRule>> stringListEntry : collect.entrySet()) {
            String key = stringListEntry.getKey();
            List<TransferRule> bizRules = collect.get(key);

            //校验是否已经执行过

            //获取转账金额，计算总金额

            //构造划转对象list
            List<TransferOrder> transferOrders = buildTransferDetails(bizRules,new BigDecimal(""));

            for (TransferRule bizRule : bizRules) {

                //插入数据库

                //划转

                //更新结果

                //如果失败了，则终止划转，
                System.out.println(key+ " : " +bizRule);
            }

        }





    }
    private void executeSingleTransfer(TransferOrder order,boolean isInner) {
        TransferResult result = new TransferResult();
        try {
            ITransferExecutor executor = null;
            if (isInner) {
                executor = transferExecutorFactory.getExecutor(TransferChannel.INNER);
            } else {
                executor = transferExecutorFactory.getExecutor(TransferChannel.OUTER);
            }
            boolean transfer = executor.transfer(order);

            result.setStatus("SUCCESS");
            result.setMsg("成功");

        } catch (Exception e) {
            result.setStatus("FAIL");
            result.setMsg(e.getMessage());
            throw e; // 中断后续
        } finally {
//            detailRepository.update(detail);
        }
    }

    private List<TransferOrder> buildTransferDetails(
            List<TransferRule> rules,
            BigDecimal totalAmount) {

        BigDecimal remain = totalAmount;
        List<TransferOrder> details = new ArrayList<>();



        for (TransferRule rule : rules) {
            BigDecimal amount = totalAmount
                        .multiply(new BigDecimal(rule.getRatio()))
                        .setScale(2, RoundingMode.HALF_UP);
            remain = remain.subtract(amount);

            TransferOrder detail = new TransferOrder();
//            detail.setOrderNo(order.getOrderNo());
//            detail.setRuleSeq(rule.getRuleSeq());
//            detail.setFromAccount(resolveAccount(order, rule.getFromAccountType()));
//            detail.setToAccount(resolveAccount(order, rule.getToAccountType()));
//            detail.setAmount(amount.toEngineeringString());
//            detail.setChannelType(rule.getChannelType());
//            detail.setStatus(INIT);

            details.add(detail);
        }

        // 风控校验
        if (remain.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("划转比例配置错误");
        }

        return details;
    }



}
