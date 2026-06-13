package info.xiaomo.order.dao;

import info.xiaomo.order.model.OrderModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * @author xiaomo
 */
@Repository
public interface OrderDao extends JpaRepository<OrderModel, Long> {

}
