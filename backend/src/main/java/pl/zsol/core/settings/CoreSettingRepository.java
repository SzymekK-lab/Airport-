package pl.zsol.core.settings;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface CoreSettingRepository extends JpaRepository<CoreSettingEntity, UUID> {

    Optional<CoreSettingEntity> findByKey(String key);

    List<CoreSettingEntity> findAllByOrderByKey();
}
