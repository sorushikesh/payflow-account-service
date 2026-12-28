package com.payflow.account.dto;

import java.math.BigDecimal;

public record CreateAccountRequest(String userId, BigDecimal balance) {
}
