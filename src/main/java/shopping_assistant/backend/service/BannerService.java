package shopping_assistant.backend.service;

import org.springframework.stereotype.Service;
import shopping_assistant.backend.model.Banner;
import shopping_assistant.backend.repository.BannerRepository;

import java.util.List;
import java.util.Optional;

@Service
public class BannerService {

    private final BannerRepository bannerRepository;

    public BannerService(BannerRepository bannerRepository) {
        this.bannerRepository = bannerRepository;
    }

    // Create
    public Banner createBanner(String title, String description, String imageUrl, String linkUrl, Integer order, Boolean isActive) {
        Banner banner = new Banner(title, description, imageUrl, linkUrl, order, isActive);
        return bannerRepository.save(banner);
    }

    // Read
    public List<Banner> getAllBanners() {
        return bannerRepository.findAll();
    }

    public List<Banner> getActiveBanners() {
        return bannerRepository.findByIsActiveTrueOrderByOrderAsc();
    }

    public Optional<Banner> getBannerById(Long id) {
        return bannerRepository.findById(id);
    }

    // Update
    public Banner updateBanner(Long id, String title, String description, String imageUrl, String linkUrl, Integer order, Boolean isActive) {
        Optional<Banner> bannerOpt = bannerRepository.findById(id);
        if (bannerOpt.isEmpty()) {
            throw new RuntimeException("Banner not found");
        }

        Banner banner = bannerOpt.get();
        banner.setTitle(title);
        banner.setDescription(description);
        banner.setImageUrl(imageUrl);
        banner.setLinkUrl(linkUrl);
        if (order != null) {
            banner.setOrder(order);
        }
        if (isActive != null) {
            banner.setIsActive(isActive);
        }
        
        return bannerRepository.save(banner);
    }

    // Delete
    public void deleteBanner(Long id) {
        if (!bannerRepository.existsById(id)) {
            throw new RuntimeException("Banner not found");
        }
        bannerRepository.deleteById(id);
    }
}

