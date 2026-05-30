package com.webme.sticker;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StickerRepository extends JpaRepository<Sticker, Long> {

    List<Sticker> findByPackIdOrderBySortOrderAsc(Long packId);
}
