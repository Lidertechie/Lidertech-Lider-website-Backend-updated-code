package com.website.lider.technologies.repository;

import com.website.lider.technologies.entity.SiteContent;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface SiteContentRepository extends JpaRepository<SiteContent, Long> {
  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select c from SiteContent c where c.id=:id")
  Optional<SiteContent> lockById(@Param("id") Long id);
}
