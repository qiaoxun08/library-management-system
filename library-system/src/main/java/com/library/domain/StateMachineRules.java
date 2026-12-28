package com.library.domain;

import com.library.exception.BusinessException;

import java.util.Set;

/**
 * Central transition rules for aggregate state codes.
 */
public final class StateMachineRules {

    private static final Set<Integer> BORROWING_ACTIVE = Set.of(1);
    private static final Set<Integer> BORROWING_TERMINAL = Set.of(2, 3, 4);
    private static final Set<Integer> RESERVATION_PENDING = Set.of(0);
    private static final Set<Integer> RESERVATION_APPROVED = Set.of(1);
    private static final Set<Integer> RESERVATION_TERMINAL = Set.of(2, 3, 4);

    private StateMachineRules() {
    }

    public static void requireBorrowingTransition(Integer from, int to) {
        boolean valid = BORROWING_ACTIVE.contains(from) && BORROWING_TERMINAL.contains(to);
        if (!valid && !Integer.valueOf(to).equals(from)) {
            throw new BusinessException(409, "借阅状态转换不合法: " + from + " -> " + to);
        }
    }

    public static void requireReservationTransition(Integer from, int to) {
        if (Integer.valueOf(to).equals(from)) {
            return;
        }
        boolean valid = (RESERVATION_PENDING.contains(from) && (to == 1 || RESERVATION_TERMINAL.contains(to)))
                || (RESERVATION_APPROVED.contains(from) && RESERVATION_TERMINAL.contains(to));
        if (!valid) {
            throw new BusinessException(409, "预约状态转换不合法: " + from + " -> " + to);
        }
    }

    public static void requireSeatTransition(Integer from, int to) {
        boolean valid = switch (from == null ? -1 : from) {
            case 0 -> to == 0 || to == 1 || to == 2;
            case 1 -> to == 0;
            case 2 -> to == 0 || to == 1;
            default -> false;
        };
        if (!valid) {
            throw new BusinessException(409, "座位状态转换不合法: " + from + " -> " + to);
        }
    }
}
