package com.webme.sticker;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/stickers")
public class StickerController {
    private final StickerService service;
    public StickerController(StickerService s) { this.service = s; }

    @GetMapping("/packs")
    public ResponseEntity<List<StickerPack>> getPacks() { return ResponseEntity.ok(service.getBuiltinPacks()); }

    @GetMapping("/packs/{id}")
    public ResponseEntity<List<Sticker>> getPackStickers(@PathVariable Long id) { return ResponseEntity.ok(service.getPackStickers(id)); }
}
