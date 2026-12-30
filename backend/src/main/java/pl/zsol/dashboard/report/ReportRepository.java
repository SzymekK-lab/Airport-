package pl.zsol.dashboard.report;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

interface ReportRepository extends JpaRepository<ReportEntity, UUID> {

    Page<ReportEntity> findByAuthorIdAndTypeInOrderByCreatedAtDescIdAsc(UUID authorId, Collection<ReportType> types,
            Pageable pageable);

    Optional<ReportEntity> findByIdAndAuthorId(UUID id, UUID authorId);
}
