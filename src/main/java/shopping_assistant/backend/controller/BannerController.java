package shopping_assistant.backend.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import shopping_assistant.backend.model.Banner;
import shopping_assistant.backend.service.BannerService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/banners")
@CrossOrigin(origins = "*")
public class BannerController {

    private final BannerService bannerService;

    public BannerController(BannerService bannerService) {
        this.bannerService = bannerService;
    }

    // GET - Get all banners (for admin)
    @GetMapping
    public ResponseEntity<List<Banner>> getAllBanners() {
        List<Banner> banners = bannerService.getAllBanners();
        return ResponseEntity.ok(banners);
    }

    // GET - Get active banners (for public display)
    @GetMapping("/active")
    public ResponseEntity<List<Banner>> getActiveBanners() {
        List<Banner> banners = bannerService.getActiveBanners();
        return ResponseEntity.ok(banners);
    }

    // GET - Get one banner
    @GetMapping("/{id}")
    public ResponseEntity<?> getBannerById(@PathVariable Long id) {
        try {
            return bannerService.getBannerById(id)
                    .<ResponseEntity<?>>map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "Banner not found")));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch banner"));
        }
    }

    // POST - Create
    @PostMapping
    public ResponseEntity<?> createBanner(@RequestBody BannerRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Banner title is required"));
        }

        try {
            Banner banner = bannerService.createBanner(
                    request.getTitle().trim(),
                    request.getDescription(),
                    request.getImageUrl(),
                    request.getLinkUrl(),
                    request.getOrder(),
                    request.getIsActive() != null ? request.getIsActive() : true
            );
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(Map.of(
                            "message", "Banner created successfully",
                            "banner", banner
                    ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // PUT - Update
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBanner(@PathVariable Long id, @RequestBody BannerRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Banner title is required"));
        }

        try {
            Banner banner = bannerService.updateBanner(
                    id,
                    request.getTitle().trim(),
                    request.getDescription(),
                    request.getImageUrl(),
                    request.getLinkUrl(),
                    request.getOrder(),
                    request.getIsActive()
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Banner updated successfully",
                    "banner", banner
            ));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // DELETE - Delete
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBanner(@PathVariable Long id) {
        try {
            bannerService.deleteBanner(id);
            return ResponseEntity.ok(Map.of("message", "Banner deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    // Inner class for request body
    public static class BannerRequest {
        private String title;
        private String description;
        private String imageUrl;
        private String linkUrl;
        private Integer order;
        private Boolean isActive;

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getImageUrl() { return imageUrl; }
        public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

        public String getLinkUrl() { return linkUrl; }
        public void setLinkUrl(String linkUrl) { this.linkUrl = linkUrl; }

        public Integer getOrder() { return order; }
        public void setOrder(Integer order) { this.order = order; }

        public Boolean getIsActive() { return isActive; }
        public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    }
}

