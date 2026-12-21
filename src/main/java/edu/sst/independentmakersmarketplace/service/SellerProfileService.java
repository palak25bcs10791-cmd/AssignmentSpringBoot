package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class SellerProfileService {
    private final SellerProfileRepository repository;

    public SellerProfileService(SellerProfileRepository repository) {
        this.repository = repository;
    }

    public SellerProfileResponse create(SellerProfileCreateRequest request) {
        String email = normalize(request.email());
        checkEmail(email, null);
        SellerProfile profile = new SellerProfile();
        profile.setShopName(request.shopName());
        profile.setEmail(email);
        profile.setDescription(request.description());
        profile.setCategories(request.categories());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse findById(Long id) {
        return toResponse(get(id));
    }

    public SellerProfileResponse replace(Long id, SellerProfileReplaceRequest request) {
        SellerProfile profile = get(id);
        String email = normalize(request.email());
        checkEmail(email, id);
        profile.setShopName(request.shopName());
        profile.setEmail(email);
        profile.setDescription(request.description());
        profile.setCategories(request.categories());
        return save(profile);
    }

    public SellerProfileResponse patch(Long id, SellerProfilePatchRequest request) {
        SellerProfile profile = get(id);
        if (request.email() != null) {
            String email = normalize(request.email());
            checkEmail(email, id);
            profile.setEmail(email);
        }
        if (request.shopName() != null) profile.setShopName(request.shopName());
        if (request.description() != null) profile.setDescription(request.description());
        if (request.categories() != null) profile.setCategories(request.categories());
        return save(profile);
    }

    @Transactional(readOnly = true)
    public List<SellerProfileResponse> searchByTag(String tag) {
        if (tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        return repository.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    private SellerProfile get(Long id) {
        return repository.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));
    }

    private String normalize(String email) {
        return email.toLowerCase(Locale.ROOT);
    }

    private void checkEmail(String email, Long currentId) {
        repository.findByEmailIgnoreCase(email)
                .filter(other -> !other.getId().equals(currentId))
                .ifPresent(other -> { throw conflict(); });
    }

    private SellerProfileResponse save(SellerProfile profile) {
        try {
            return toResponse(repository.saveAndFlush(profile));
        } catch (DataIntegrityViolationException e) {
            throw conflict();
        }
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Contact email already in use");
    }

    private SellerProfileResponse toResponse(SellerProfile p) {
        return new SellerProfileResponse(p.getId(), p.getShopName(), p.getEmail(), p.getDescription(),
                new LinkedHashSet<>(p.getCategories()));
    }
}
