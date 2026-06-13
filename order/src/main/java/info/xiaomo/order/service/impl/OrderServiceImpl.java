package info.xiaomo.order.service.impl;

import info.xiaomo.core.exception.UserNotFoundException;
import info.xiaomo.order.dao.OrderDao;
import info.xiaomo.order.model.OrderModel;
import info.xiaomo.order.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author xiaomo
 */
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderDao dao;

    @Autowired
    public OrderServiceImpl(OrderDao dao) {
        this.dao = dao;
    }

    @Override
    public OrderModel findById(Long id) {
        Optional<OrderModel> optionalModel = dao.findById(id);
        return optionalModel.orElse(null);
    }

    @Override
    public OrderModel forbid(Long id) throws UserNotFoundException {
        Optional<OrderModel> optionalModel = dao.findById(id);
        if (!optionalModel.isPresent()) {
            throw new UserNotFoundException();
        }
        OrderModel model = optionalModel.get();
        model.setStatus(2);
        return dao.save(model);
    }
}
