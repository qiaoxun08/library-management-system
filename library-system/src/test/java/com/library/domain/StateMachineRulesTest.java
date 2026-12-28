package com.library.domain;

import com.library.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("StateMachineRules 单元测试")
class StateMachineRulesTest {

    @Test
    @DisplayName("允许当前定义的借阅、预约和座位转换")
    void allowsCurrentTransitions() {
        assertDoesNotThrow(() -> StateMachineRules.requireBorrowingTransition(1, 2));
        assertDoesNotThrow(() -> StateMachineRules.requireReservationTransition(0, 1));
        assertDoesNotThrow(() -> StateMachineRules.requireReservationTransition(1, 3));
        assertDoesNotThrow(() -> StateMachineRules.requireSeatTransition(2, 1));
    }

    @Test
    @DisplayName("拒绝倒退和非法状态转换")
    void rejectsInvalidTransitions() {
        assertThrows(BusinessException.class, () -> StateMachineRules.requireBorrowingTransition(2, 1));
        assertThrows(BusinessException.class, () -> StateMachineRules.requireReservationTransition(3, 1));
        assertThrows(BusinessException.class, () -> StateMachineRules.requireSeatTransition(1, 2));
    }
}
