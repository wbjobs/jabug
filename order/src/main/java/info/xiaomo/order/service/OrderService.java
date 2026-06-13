package info.xiaomo.order.service;

import info.xiaomo.core.exception.UserNotFoundException;
import info.xiaomo.order.model.OrderModel;

/**
 * @author xiaomo
 */
public interface OrderService {

    /**
     * 根据id查用户
     *
     * @param id id
     * @return model
     */
    OrderModel findById(Long id);

    /**
     * 封号(根据id修改对应帐号状态)
     *
     * @param id id
     * @return model
     * @throws UserNotFoundException UserNotFoundException
     */
    OrderModel forbid(Long id) throws UserNotFoundException;
}
