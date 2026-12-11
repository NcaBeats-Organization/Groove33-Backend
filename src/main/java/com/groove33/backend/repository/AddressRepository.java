package com.groove33.backend.repository;

import com.groove33.backend.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {
    List<Address> findByUserIdOrderByIsDefaultDescCreatedAtDesc(Long userId);
    Optional<Address> findByUserIdAndIsDefaultTrue(Long userId);

    @Modifying
    @Query("update Address a set a.isDefault = false where a.user.id = :userId")
    void clearDefault(@Param("userId") Long userId);

    @Modifying
    @Query("delete from Address a where a.user.id = :userId")
    void deleteByUserId(@Param("userId") Long userId);
}
