package com.webme.sticker;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StickerService {
    private final StickerPackRepository packRepo;
    private final StickerRepository stickerRepo;

    public StickerService(StickerPackRepository p, StickerRepository s) { packRepo = p; stickerRepo = s; }
    public List<StickerPack> getBuiltinPacks() { return packRepo.findByBuiltinTrue(); }
    public List<Sticker> getPackStickers(Long packId) { return stickerRepo.findByPackIdOrderBySortOrderAsc(packId); }
}
