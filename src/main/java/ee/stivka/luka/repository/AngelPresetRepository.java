package ee.stivka.luka.repository;

import ee.stivka.luka.model.AngelPreset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AngelPresetRepository extends JpaRepository<AngelPreset, Long> {
    interface ContentOnly {
        String getContent();
    }

    List<ContentOnly> findAllByOrderByIdAsc();
}
