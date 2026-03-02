package com.baidu.cloudjob3_2orderflow.service;


import com.baidu.cloudjob3_2orderflow.client.InventoryServiceClient;
import com.baidu.cloudjob3_2orderflow.client.OrderServiceClient;
import com.baidu.cloudjob3_2orderflow.client.PointsServiceClient;
import com.baidu.cloudjob3_2orderflow.entity.Inventory;
import com.baidu.cloudjob3_2orderflow.entity.Order;
import com.baidu.cloudjob3_2orderflow.entity.Points;
import com.baidu.cloudjob3_2orderflow.vo.ResponseVO;
import io.seata.spring.annotation.GlobalTransactional;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class AggregationService {
    @Resource
    OrderServiceClient orderServiceClient;
    @Resource
    PointsServiceClient pointsServiceClient;

    @Resource
    InventoryServiceClient inventoryServiceClient;
    /**
     * 在全局事务中处理交易和⽀付的插⼊操作。
     * 使⽤Seata的全局事务注解@GlobalTransactional，确保交易和⽀付操作的原⼦性。
     *
     * @param order 交易信息，待插⼊到交易服务。
     * @param inventory ⽀付信息，待插⼊到⽀付服务。
     */
    @GlobalTransactional(name = "my_test_tx_group", timeoutMills = 300000)
    public void transactionAndPayment(Order order, Inventory inventory, Points points) {
        orderServiceClient.insert(order);
        pointsServiceClient.update(points);
        inventoryServiceClient.update(inventory);
    }

    public ResponseEntity<ResponseVO> queryOrderNumBySku(Order order) {
        return orderServiceClient.queryNumBySku(order);
    }

}
