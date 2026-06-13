package info.xiaomo.order.controller;

import info.xiaomo.core.base.Result;
import info.xiaomo.core.constant.CodeConst;
import info.xiaomo.core.exception.UserNotFoundException;
import info.xiaomo.order.model.OrderModel;
import info.xiaomo.order.service.OrderService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * @author xiaomo
 */
@RunWith(MockitoJUnitRunner.class)
public class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private OrderModel existingOrder;

    @Before
    public void setUp() {
        existingOrder = new OrderModel();
        existingOrder.setId(1L);
        existingOrder.setUserName("testUser");
        existingOrder.setStatus(1);
    }

    @Test
    public void forbid_existingUser_returnsForbiddenUser() throws UserNotFoundException {
        // Given: user exists
        when(orderService.findOrderById(1L)).thenReturn(existingOrder);

        OrderModel forbiddenOrder = new OrderModel();
        forbiddenOrder.setId(1L);
        forbiddenOrder.setUserName("testUser");
        forbiddenOrder.setStatus(2);
        when(orderService.forbidOrderById(1L)).thenReturn(forbiddenOrder);

        // When
        Result result = orderController.forbid(1L);

        // Then
        assertNotNull(result);
        assertEquals(200, result.getResultCode());
        assertNotNull(result.getData());
        OrderModel resultModel = (OrderModel) result.getData();
        assertEquals(2, resultModel.getStatus());

        verify(orderService).findOrderById(1L);
        verify(orderService).forbidOrderById(1L);
    }

    @Test
    public void forbid_nonExistingUser_returnsNullDataError() throws UserNotFoundException {
        // Given: user does not exist
        when(orderService.findOrderById(999L)).thenReturn(null);

        // When
        Result result = orderController.forbid(999L);

        // Then
        assertNotNull(result);
        assertEquals(CodeConst.NULL_DATA.getResultCode(), result.getResultCode());
        assertEquals(CodeConst.NULL_DATA.getMessage(), result.getMessage());
        assertNull(result.getData());

        verify(orderService).findOrderById(999L);
        verify(orderService, never()).forbidOrderById(anyLong());
    }

}
