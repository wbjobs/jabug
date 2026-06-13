package info.xiaomo.order.controller;

import info.xiaomo.core.base.Result;
import info.xiaomo.core.constant.CodeConst;
import info.xiaomo.core.exception.UserNotFoundException;
import info.xiaomo.order.model.OrderModel;
import info.xiaomo.order.service.OrderService;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * @author xiaomo
 */
@RunWith(MockitoJUnitRunner.class)
public class OrderControllerTest {

    @Mock
    private OrderService service;

    @InjectMocks
    private OrderController controller;

    /**
     * 正常路径: 用户存在时, 调用封号方法并返回更新后的模型(status=2)
     */
    @Test
    public void forbidExistingUserReturnsModel() throws UserNotFoundException {
        Long id = 1L;
        OrderModel existing = new OrderModel();
        existing.setUserName("zhangsan");
        existing.setStatus(1);

        OrderModel forbidden = new OrderModel();
        forbidden.setUserName("zhangsan");
        forbidden.setStatus(2);

        when(service.findById(id)).thenReturn(existing);
        when(service.forbid(id)).thenReturn(forbidden);

        Result result = controller.forbid(id);

        assertEquals(CodeConst.SUCCESS.getResultCode(), result.getResultCode());
        assertSame(forbidden, result.getData());
        assertEquals(2, ((OrderModel) result.getData()).getStatus());
        verify(service).findById(id);
        verify(service).forbid(id);
    }

    /**
     * 异常路径: 用户不存在时, 返回 NULL_DATA 错误码且不调用封号方法
     */
    @Test
    public void forbidMissingUserReturnsNullData() throws UserNotFoundException {
        Long id = 999L;
        when(service.findById(id)).thenReturn(null);

        Result result = controller.forbid(id);

        assertEquals(CodeConst.NULL_DATA.getResultCode(), result.getResultCode());
        assertEquals(CodeConst.NULL_DATA.getMessage(), result.getMessage());
        assertNull(result.getData());
        verify(service).findById(id);
        verify(service, never()).forbid(anyLong());
    }
}
