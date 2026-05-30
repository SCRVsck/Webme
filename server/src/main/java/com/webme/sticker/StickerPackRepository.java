package com.webme.sticker;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StickerPackRepository extends JpaRepository<StickerPack, Long> {

    List<StickerPack> findByBuiltin(boolean builtin);
    List<StickerPack> findByBuiltinTrue();
}
