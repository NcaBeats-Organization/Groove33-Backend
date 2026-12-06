package com.groove33.backend.mapper;

import com.groove33.backend.dto.response.WalletTransactionResponse;
import com.groove33.backend.entity.WalletTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WalletMapper {

    @Mapping(target = "orderId", source = "order.id")
    WalletTransactionResponse toResponse(WalletTransaction transaction);
}
