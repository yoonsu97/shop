package com.furniture.shop.product.service;

import com.furniture.shop.category.entity.Category;
//import com.furniture.shop.category.entity.CategoryProduct;
import com.furniture.shop.category.repository.CategoryRepository;
import com.furniture.shop.category.service.CategoryService;
import com.furniture.shop.global.common.FileUtil;
import com.furniture.shop.global.security.util.SecurityUtil;
import com.furniture.shop.product.dto.request.InventoryCreateRequest;
import com.furniture.shop.product.dto.request.ProductCreateRequest;
import com.furniture.shop.product.dto.request.ProductSearchCondition;
import com.furniture.shop.product.dto.response.ProductListResponse;
import com.furniture.shop.product.dto.response.ProductResponse;
import com.furniture.shop.product.entity.Inventory;
import com.furniture.shop.product.entity.Product;
import com.furniture.shop.product.mapper.ProductMapper;
import com.furniture.shop.product.repository.ProductRepository;
import com.furniture.shop.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;
    private final SecurityUtil securityUtil;
    private final FileUtil fileUtil;

    //상품개별조회
    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        Product product = productRepository.findDetailById(id)
                .orElseThrow(() -> new RuntimeException("상품이 존재하지 않습니다."));
        System.out.println("\n=== [ENTITY] INVENTORIES ===");
        for (Inventory inv : product.getInventories()) {
            System.out.println(
                    "Inventory Entity => id=" + inv.getId() +
                            ", name=" + inv.getOptionName() +
                            ", qty=" + inv.getOptQuantity()
            );
        }

        ProductResponse dto = productMapper.toProductResponse(product);

        System.out.println("\n=== [DTO] INVENTORIES ===");
        if (dto.getInventories() == null) {
            System.out.println("DTO inventories = null");
        } else {
            dto.getInventories().forEach(inv ->
                    System.out.println(
                            "DTO Inventory => id=" + inv.getId() +
                                    ", name=" + inv.getOptionName() +
                                    ", qty=" + inv.getOptQuantity()
                    )
            );
        }

        return dto;
    }

    //상품리스트조회 - 필터/페이징/정렬/검색 기능 추가시 인자 추가
    @Transactional(readOnly = true)
    public Page<ProductListResponse> getAllProducts(@AuthenticationPrincipal CustomUserDetails customUserDetails, ProductSearchCondition condition, Pageable pageable){
//        Sort sortByCreatedAtDesc = Sort.by(Sort.Direction.DESC, "createdAt"); //등록일 역순
        //Page<Product> products = productRepository.search(customUserDetails, condition, pageable); // Repository 호출(삭제된 상품 제외)
//        List<Product> products = productRepository.findAllByDeletedAtIsNull(sortByCreatedAtDesc); // Repository 호출(삭제된 상품 제외)

        boolean isAdmin = false;
        if (customUserDetails != null) {
            isAdmin = securityUtil.isAdmin(customUserDetails.getAuthorities());
        }

        if (!isAdmin) {

            // 단일 categoryId
            if (condition.getCategoryId() != null) {
                Category c = categoryService.getCategory(condition.getCategoryId());
                if (!c.isVisible()) {
                    // 숨김 카테고리면 검색 자체를 무효 처리 → 상품 출력 안됨
                    condition.setCategoryId(null);
                    condition.setCategoryIds(List.of());
                }
            }

            // 다중 categoryIds
            if (condition.getCategoryIds() != null && !condition.getCategoryIds().isEmpty()) {
                List<Long> visibleIds = condition.getCategoryIds().stream()
                        .filter(id -> categoryService.getCategory(id).isVisible()) // visible인 것만
                        .toList();

                condition.setCategoryIds(visibleIds);
            }
        }

        Page<Product> products = null;
        products = productRepository.search(customUserDetails, condition, pageable);
        return productMapper.toProductListResponses(products);
    }

    //상세보기
    @Transactional
    public ProductResponse getProductEntity(@AuthenticationPrincipal CustomUserDetails customUserDetails, Long id) {
        // boolean isAdmin = securityUtil.isAdmin(customUserDetails.getAuthorities());

        boolean isAdmin = false;
        if (customUserDetails != null) {
            isAdmin = securityUtil.isAdmin(customUserDetails.getAuthorities());
        }
        Product p;
        if(isAdmin) {
            p = productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));
        } else {
            p = productRepository.findByIdAndDeletedAtIsNullAndIsVisibleIsTrue(id)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));
        }

        // 조회수 증가
        p.increaseViewCount();

        ProductResponse pr = productMapper.toProductResponse(p);

        return pr;
        //return productMapper.toProductResponse(productRepository.findById(id).orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다.")));

        /*
        if(isAdmin){
            return productRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));
        }else{
            return productRepository.findByIdAndDeletedAtIsNullAndIsVisibleIsTrue(id)
                    .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));
        }
         */
    }



    //상품등록
    @Transactional
    public ProductResponse createProduct(MultipartFile image, ProductCreateRequest request){
        String imgUrl = null;
        try {
            imgUrl = fileUtil.saveFile(image);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Category category = categoryRepository
                .findByParentNameAndName(
                        request.getParentCategory().getName(), // String으로 변환
                        request.getCategory().getName()        // String으로 변환
                )
                .orElseThrow(() -> new RuntimeException("존재하지 않는 카테고리입니다."));
        categoryRepository.findByName(category.getName());


        //Product 엔티티 객체 생성 - ProductCreateRequest DTO에서 받은 데이터를 기반
        Product product = Product.builder()
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .totalQuantity(0)
                .imageUrl(imgUrl)
                .isVisible(request.getIsVisible())
                .category(request.getCategory())
                .build();

        // 옵션 추가
        if (request.getOptions() != null) {
            request.getOptions().forEach(opt -> {
                Inventory inventory = new Inventory(product, opt.getOptionName(), opt.getOptQuantity());
                product.addInventory(inventory);  // ← 여기서 옵션(Inventory)을 Product에 추가
            });
        }
//
//        // 이미지 추가
//        List<String> urls = request.getImageUrls();
//        for (int i = 0; i < urls.size(); i++) {
//            String url = urls.get(i);
//            ProductImage img = new ProductImage(url, i);
////            img.setProduct(product);
//            product.addProductImage(img);
//        }

        Product savedProduct = productRepository.save(product);
        System.out.println("------------22"+savedProduct);
        return productMapper.toProductResponse(savedProduct);
    }


    //상품수정
    @Transactional
    public ProductResponse updateProduct(Long productId, MultipartFile image, ProductCreateRequest request) {
//        String imgUrl = null;
//        try {
//            imgUrl = fileUtil.saveFile(image);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

        // 기존 상품 조회
        Product existingProduct = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));

//        File file = new File(existingProduct.getImageUrl());
//        if(file.exists()) {
//            file.deleteOnExit();
//        }
        String newImgUrl = existingProduct.getImageUrl(); // ★ 기본적으로 기존 URL로 초기화

        // 2. 새 이미지 파일 처리
        // MultipartFile이 비어있는지 (새 파일이 첨부되지 않았는지) 확인
        if (image != null && !image.isEmpty()) {
            try {
                // 새 파일이 있다면, 기존 이미지를 삭제할지 결정
                // 기존 이미지 삭제
                if (existingProduct.getImageUrl() != null) {
                    fileUtil.deleteFile(existingProduct.getImageUrl()); // 기존 파일 삭제 함수 호출
                }

                // 새 파일을 저장하고 URL을 얻습니다.
                newImgUrl = fileUtil.saveFile(image);

            } catch (IOException e) {
                throw new RuntimeException("파일 저장 중 오류 발생", e);
            }
        }

        // 카테고리 조회 (단일 카테고리 기준으로 수정)
        Category category = categoryRepository.findById(request.getCategory().getId())
                .orElseThrow(() -> new RuntimeException("카테고리 없음"));
        existingProduct.setCategory(category);

        updateInventories(existingProduct, request);

        // 4. 이미지 업데이트
//        updateImages(existingProduct, request);

        // 5. 기본 상품 정보 수정
        existingProduct.updateBasicInfo(
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getIsVisible(),
                newImgUrl
        );

        existingProduct.recalculateTotalQuantity();
        return productMapper.toProductResponse(existingProduct);
    }
    //재고업데이트
    private void updateInventories(Product product, ProductCreateRequest request) {

        List<Inventory> existingInventories = product.getInventories();
        List<InventoryCreateRequest> reqInventories = request.getOptions();

        // 기존 옵션 수정
        int minSize = Math.min(existingInventories.size(), reqInventories.size());

        for (int i = 0; i < minSize; i++) {
            Inventory existing = existingInventories.get(i);
            InventoryCreateRequest req = reqInventories.get(i);

            existing.update(req.getOptionName(), req.getOptQuantity());
        }

        // 추가 옵션
        if (reqInventories.size() > existingInventories.size()) {
            for (int i = existingInventories.size(); i < reqInventories.size(); i++) {
                InventoryCreateRequest req = reqInventories.get(i);
                product.addInventory(new Inventory(product, req.getOptionName(), req.getOptQuantity()));
            }
        }

        // 옵션 삭제
        while (existingInventories.size() > reqInventories.size()) {
            existingInventories.remove(existingInventories.size() - 1);
        }
    }
    //이미지 업데이트
//    private void updateImages(Product product, ProductCreateRequest request) {
//        product.clearImages(); // 기존 이미지 제거
//
//        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
//            for (int i = 0; i < request.getImageUrls().size(); i++) {
//                String url = request.getImageUrls().get(i);
//                product.addImage(new ProductImage(url, i));
//            }
//        }
//    }


    //상품삭제
    @Transactional  //-- 질문 : 등록처럼 여러단계가 아닌데 transaction 필요??
    public void deleteProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));

        product.delete();
    }

    //삭제상품 복구
    @Transactional
    public void restoreProduct(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("존재하지 않는 상품입니다."));
        product.restoreProduct();
        System.out.println("DEBUG: Product restored, deletedAt set to NULL: " + product.getDeletedAt());

    }

    @Transactional(readOnly = true)
    public List<ProductListResponse> findBestProducts(int limit) {
        return productMapper.toProductListResponses(
                productRepository.findBestProducts(limit)
        );
    }

    @Transactional(readOnly = true)
    public List<ProductListResponse> findNewProducts(int limit) {
        return productMapper.toProductListResponses(
                productRepository.findNewProducts(limit)
        );
    }
}
