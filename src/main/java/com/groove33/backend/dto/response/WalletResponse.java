package com.groove33.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record WalletResponse(
        BigDecimal balance,
        List<WalletTransactionResponse> transactions
) {
}
