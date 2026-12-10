package com.Exchange_application.BarterAndDonation.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserWaitingValidationRepository extends JpaRepository<UserWaitingValidationEntity,Long> {
    Optional<UserWaitingValidationEntity> findByEmail(String email);
}
