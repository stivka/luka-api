package ee.stivka.luka.repository;

import ee.stivka.luka.model.AngelPreset;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import java.util.List;

public interface AngelPresetRepository extends Repository<AngelPreset, Long> {
    @Query("select p.content from AngelPreset p order by p.id")
    List<String> contents();
}
