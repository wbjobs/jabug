package info.xiaomo.order.service;

import info.xiaomo.core.exception.UserNotFoundException;
import info.xiaomo.order.model.OrderModel;

/**
 * @author xiaomo
 */
public interface OrderService {

    /**
     * 根据id查询订单用户
     *
     * @param id id
     * @return OrderModel
     */
    OrderModel findOrderById(Long id);

    /**
     * 封号
     *
     * @param id id
     * @return OrderModel
     * @throws UserNotFoundException UserNotFoundException
     */
    OrderModel forbidOrderById(Long id) throws UserNotFoundException;

}
