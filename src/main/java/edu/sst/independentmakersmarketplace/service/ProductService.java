package edu.sst.independentmakersmarketplace.service;

import edu.sst.independentmakersmarketplace.dto.*;
import edu.sst.independentmakersmarketplace.entity.Product;
import edu.sst.independentmakersmarketplace.entity.SellerProfile;
import edu.sst.independentmakersmarketplace.repository.ProductRepository;
import edu.sst.independentmakersmarketplace.repository.SellerProfileRepository;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class ProductService {
    private final ProductRepository products;
    private final SellerProfileRepository profiles;

    public ProductService(ProductRepository products, SellerProfileRepository profiles) {
        this.products = products;
        this.profiles = profiles;
    }

    public ProductResponse create(ProductCreateRequest request) {
        Product product = new Product();
        product.setOwner(owner(request.sellerId()));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setTags(request.tags());
        return toResponse(products.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return products.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) {
        return toResponse(get(id));
    }

    public ProductResponse replace(Long id, ProductReplaceRequest request) {
        Product product = get(id);
        product.setOwner(owner(request.sellerId()));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setTags(request.tags());
        return toResponse(products.save(product));
    }

    public ProductResponse patch(Long id, ProductPatchRequest request) {
        Product product = get(id);
        if (request.sellerId() != null) product.setOwner(owner(request.sellerId()));
        if (request.name() != null) product.setName(request.name());
        if (request.description() != null) product.setDescription(request.description());
        if (request.tags() != null) product.setTags(request.tags());
        return toResponse(products.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> searchByTag(String tag) {
        if (tag.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "tag must not be blank");
        return products.findDistinctByTag(tag).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> findByOwnerId(Long ownerId) {
        owner(ownerId);
        return products.findByOwner_Id(ownerId).stream().map(this::toResponse).toList();
    }

    private Product get(Long id) {
        return products.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Listing not found"));
    }

    private SellerProfile owner(Long id) {
        return profiles.findById(id).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Owner profile not found"));
    }

    private ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(),
                new LinkedHashSet<>(p.getTags()), p.getOwner().getId());
    }
}
