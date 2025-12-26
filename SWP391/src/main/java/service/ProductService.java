package service;

import dao.ProductDAO;
import model.Product;
import model.ProductAttributeValue;
import model.ProductImage;
import model.SpecField;
import model.SpecGroup;
import service.SpecTemplateService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProductService {
    private static final long DEFAULT_CATEGORY_ID = 1L;
    private final ProductDAO productDAO;
    private final SpecTemplateService specTemplateService;

    public ProductService() {
        this.productDAO = new ProductDAO();
        this.specTemplateService = new SpecTemplateService();
    }

    public long createProduct(Product product, List<ProductImage> images, List<ProductAttributeValue> attributes) throws SQLException {
        return productDAO.create(product, images, attributes);
    }

    public void updateProduct(Product product, List<ProductImage> images, List<ProductAttributeValue> attributes) throws SQLException {
        productDAO.update(product, images, attributes, null, null);
    }

    /**
     * Toggle Product Availability
     * Status has only two values:
     * - 1 (Active): product can be purchased
     * - 0 (Inactive): product cannot be purchased but is still visible
     * Availability logic must be handled independently from Update Product.
     */
    public void toggleAvailability(long productId) {
        productDAO.toggleAvailability(productId);
    }
    
    /**
     * @deprecated Use toggleAvailability instead
     */
    @Deprecated
    public void publish(long productId) {
        productDAO.updateStatus(productId, true);
    }

    /**
     * @deprecated Use toggleAvailability instead
     */
    @Deprecated
    public void unpublish(long productId) {
        productDAO.updateStatus(productId, false);
    }

    public List<Product> search(String keyword, Long categoryId, Integer status) {
        return productDAO.search(keyword, categoryId, status);
    }

    public Optional<Product> findById(long id) {
        return productDAO.findById(id);
    }

    public List<ProductImage> getImages(long productId) {
        return productDAO.findImages(productId);
    }

    public List<ProductAttributeValue> getAttributes(long productId) {
        return productDAO.findAttributes(productId);
    }

    /**
     * @deprecated Products are never physically deleted. Use toggleAvailability to set status to Inactive instead.
     */
    @Deprecated
    public void deleteProduct(long productId) throws SQLException {
        // Products are never physically deleted
        throw new UnsupportedOperationException("Product deletion is not allowed. Use toggleAvailability to set status to Inactive instead.");
    }

    /**
     * @deprecated Products are never physically deleted. Use toggleAvailability to set status to Inactive instead.
     */
    @Deprecated
    public Map<String, Object> deleteProductWithFallback(long productId) {
        // Products are never physically deleted
        throw new UnsupportedOperationException("Product deletion is not allowed. Use toggleAvailability to set status to Inactive instead.");
    }

    /**
     * Lấy dữ liệu để hiển thị form (cho create hoặc edit)
     * @param product Product hiện tại (null nếu tạo mới)
     * @param categoryId Category ID từ request (có thể null)
     * @return Map chứa các dữ liệu cần thiết cho form
     */
    public Map<String, Object> getFormData(Product product, Long categoryId) {
        Map<String, Object> formData = new HashMap<>();
        
        // Xác định categoryId
        Long finalCategoryId = categoryId;
        if (finalCategoryId == null && product != null) {
            finalCategoryId = product.getCategoryId();
        }
        if (finalCategoryId == null) {
            finalCategoryId = DEFAULT_CATEGORY_ID;
        }
        
        // Lấy spec groups
        List<SpecGroup> specGroups = specTemplateService.getSpecGroupsByCategory(finalCategoryId);
        
        // Lấy spec values và images nếu đang edit
        Map<String, ProductAttributeValue> specValues = new HashMap<>();
        List<ProductImage> images = new ArrayList<>();
        if (product != null) {
            List<ProductAttributeValue> attrs = productDAO.findAttributes(product.getId());
            specValues = attrs.stream()
                    .collect(java.util.stream.Collectors.toMap(ProductAttributeValue::getAttributeCode, v -> v));
            images = productDAO.findImages(product.getId());
        }
        
        formData.put("product", product);
        formData.put("selectedCategoryId", finalCategoryId);
        formData.put("specGroups", specGroups);
        formData.put("specValues", specValues);
        formData.put("images", images);
        
        return formData;
    }

    public static Long parseLongOrNull(String value) {
        try {
            return value == null || value.trim().isEmpty() ? null : Long.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Integer parseIntOrNull(String value) {
        try {
            return value == null || value.trim().isEmpty() ? null : Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /**
     * Xử lý upload nhiều ảnh từ request
     * @param request HttpServletRequest chứa multipart data
     * @param productId ID sản phẩm (có thể null khi tạo mới)
     * @param uploadBasePath Đường dẫn thư mục upload (từ ServletContext)
     * @return Danh sách ProductImage đã upload thành công
     */
    public List<ProductImage> saveImages(HttpServletRequest request, Long productId, String uploadBasePath) throws IOException, ServletException {
        List<ProductImage> images = new ArrayList<>();
        Collection<Part> parts = request.getParts();
        int order = 0;
        
        System.out.println("=== DEBUG: Total parts received: " + parts.size());
        // Xử lý tất cả các file có name="images" (hỗ trợ multiple files)
        for (Part part : parts) {
            String partName = part.getName();
            System.out.println("=== DEBUG: Part name: " + partName + ", size: " + part.getSize() + ", content-type: " + part.getContentType());
            // Chỉ xử lý các Part có name="images"
            if (!"images".equals(partName)) {
                continue;
            }
            // Bỏ qua nếu file rỗng
            if (part.getSize() == 0) {
                System.out.println("=== DEBUG: Skipping empty part");
                continue;
            }
            // Kiểm tra Content-Type để đảm bảo là file ảnh
            String contentType = part.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                System.out.println("=== DEBUG: Skipping non-image part: " + contentType);
                continue;
            }
            // Lấy tên file từ Content-Disposition header hoặc getSubmittedFileName
            String submittedFileName = part.getSubmittedFileName();
            // Nếu không có tên file từ getSubmittedFileName, thử parse từ Content-Disposition
            if (submittedFileName == null || submittedFileName.trim().isEmpty()) {
                String contentDisposition = part.getHeader("content-disposition");
                System.out.println("=== DEBUG: Content-Disposition: " + contentDisposition);
                if (contentDisposition != null) {
                    // Parse filename từ Content-Disposition: form-data; name="images"; filename="image.jpg"
                    int filenameIndex = contentDisposition.indexOf("filename=");
                    if (filenameIndex != -1) {
                        submittedFileName = contentDisposition.substring(filenameIndex + 10);
                        submittedFileName = submittedFileName.replace("\"", "").trim();
                    }
                }
            }
            
            if (submittedFileName == null || submittedFileName.trim().isEmpty()) {
                System.out.println("=== DEBUG: Skipping part without filename");
                continue;
            }
            
            String fileName = Paths.get(submittedFileName).getFileName().toString();
            if (fileName == null || fileName.trim().isEmpty()) {
                System.out.println("=== DEBUG: Invalid filename after parsing");
                continue;
            }
            System.out.println("=== DEBUG: Processing file: " + fileName + " (size: " + part.getSize() + " bytes)");
            String uploadDir = uploadBasePath;
            if (uploadDir == null) {
                uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "products";
            }
            File dir = new File(uploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (!created) {
                    System.err.println("Cannot create upload directory: " + uploadDir);
                    continue;
                }
            }
            String fileExtension = "";
            int lastDot = fileName.lastIndexOf('.');
            if (lastDot > 0) {
                fileExtension = fileName.substring(lastDot);
            }
            String storedName = System.currentTimeMillis() + "_" + order + fileExtension;
            File filePath = new File(dir, storedName);
            
            try {
                // Lưu file
                part.write(filePath.getAbsolutePath());
                if (!filePath.exists() || filePath.length() == 0) {
                    System.err.println("File upload failed: " + filePath.getAbsolutePath());
                    continue;
                }
                ProductImage img = new ProductImage();
                img.setProductId(productId);
                String imageUrl = "/uploads/products/" + storedName;
                if (!imageUrl.startsWith("/")) {
                    imageUrl = "/" + imageUrl;
                }
                img.setImageUrl(imageUrl);
                img.setIsThumbnail(productId == null && order == 0);
                img.setSortOrder(order);
                images.add(img);
                order++;
                System.out.println("Uploaded image: " + storedName + " (order: " + img.getSortOrder() + ", thumbnail: " + img.getIsThumbnail() + ")");
            } catch (IOException e) {
                System.err.println("Error saving image: " + e.getMessage());
                e.printStackTrace();
                continue;
            }
        }
        System.out.println("Total images uploaded: " + images.size());
        return images;
    }

    /**
     * Xử lý tạo sản phẩm mới từ request
     * Bao gồm: parse request, upload ảnh, build attributes, tạo sản phẩm
     * Tự động lấy đường dẫn upload từ ServletContext
     */
    public long createProductFromRequest(HttpServletRequest request) throws SQLException, IOException, ServletException {
        String uploadBasePath = getUploadPath(request);
        // Build Product từ request
        Product product = buildProductFromRequest(request, null);
        
        // Validation: Kiểm tra các trường bắt buộc
        validateProductData(product, request);
        
        // Lấy spec fields theo category
        List<SpecField> specFields = specTemplateService.getSpecGroupsByCategory(product.getCategoryId())
                .stream()
                .flatMap(g -> g.getFields().stream())
                .collect(java.util.stream.Collectors.toList());
        List<ProductAttributeValue> attrs = buildAttributes(request, product.getCategoryId(), specFields, null);
        
        // Validation: Kiểm tra các thông số kỹ thuật bắt buộc
        validateRequiredSpecs(specFields, attrs);
        
        List<ProductImage> images = saveImages(request, null, uploadBasePath);
        
        // Validation: Sản phẩm phải có ít nhất 1 ảnh
        if (images == null || images.isEmpty()) {
            throw new IllegalArgumentException("Product must have at least 1 image. Please select at least 1 image.");
        }
        
        long newId = productDAO.create(product, images, attrs);
        for (ProductImage img : images) {
            img.setProductId(newId);
        }
        return newId;
    }
    /**
     * Xử lý cập nhật sản phẩm từ request
     * Bao gồm: parse request, upload ảnh mới (nếu có), build attributes, cập nhật sản phẩm
     * Tự động lấy đường dẫn upload từ ServletContext
     * @throws IllegalArgumentException nếu productId không tồn tại
     */
    public void updateProductFromRequest(HttpServletRequest request, Long productId) throws SQLException, IOException, ServletException {
        if (productId == null) {
            throw new IllegalArgumentException("Product ID is required");
        }
        Product existing = productDAO.findById(productId).orElse(null);
        if (existing == null) {
            throw new IllegalArgumentException("Product not found: " + productId);
        }
        String uploadBasePath = getUploadPath(request);
        // Build Product từ request
        Product product = buildProductFromRequest(request, existing);
        
        // Validation: Kiểm tra các trường bắt buộc
        validateProductData(product, request);
        
        // Lấy spec fields theo category
        List<SpecField> specFields = specTemplateService.getSpecGroupsByCategory(product.getCategoryId())
                .stream()
                .flatMap(g -> g.getFields().stream())
                .collect(java.util.stream.Collectors.toList());
        // Build attributes từ request
        List<ProductAttributeValue> attrs = buildAttributes(request, product.getCategoryId(), specFields, productId);
        
        // Validation: Kiểm tra các thông số kỹ thuật bắt buộc
        validateRequiredSpecs(specFields, attrs);
        
        // Xử lý ảnh: lấy ảnh hiện có, xóa ảnh đã chọn xóa, thêm ảnh mới, đặt thumbnail
        Map<String, Object> imageData = processImagesForUpdate(request, productId, uploadBasePath);
        List<ProductImage> newImages = (List<ProductImage>) imageData.get("newImages");
        List<Long> deletedImageIds = (List<Long>) imageData.get("deletedImageIds");
        Long thumbnailImageId = (Long) imageData.get("thumbnailImageId");
        Long originalThumbnailId = (Long) imageData.get("originalThumbnailId");
        
        // Validation: Sản phẩm phải có ít nhất 1 ảnh (ảnh cũ còn lại hoặc ảnh mới)
        List<ProductImage> existingImages = productDAO.findImages(productId);
        int remainingExistingImages = existingImages.size() - (deletedImageIds != null ? deletedImageIds.size() : 0);
        int totalImages = remainingExistingImages + (newImages != null ? newImages.size() : 0);
        
        if (totalImages == 0) {
            throw new IllegalArgumentException("Product must have at least 1 image. Please add new images or keep at least 1 existing image.");
        }
        
        // Validation: Nếu thumbnail hiện tại bị xóa, phải có thumbnail mới được chọn
        if (originalThumbnailId != null && deletedImageIds != null && deletedImageIds.contains(originalThumbnailId)) {
            boolean hasNewThumbnail = false;
            // Kiểm tra có thumbnail từ ảnh cũ khác được chọn
            if (thumbnailImageId != null && !deletedImageIds.contains(thumbnailImageId)) {
                hasNewThumbnail = true;
            }
            
            // Kiểm tra có thumbnail từ ảnh mới được chọn
            if (!hasNewThumbnail && newImages != null) {
                for (ProductImage img : newImages) {
                    if (Boolean.TRUE.equals(img.getIsThumbnail())) {
                        hasNewThumbnail = true;
                        break;
                    }
                }
            }
            
            if (!hasNewThumbnail) {
                throw new IllegalArgumentException("Current thumbnail has been deleted. Please select another image as thumbnail before saving.");
            }
        }
        
        productDAO.update(product, newImages, attrs, deletedImageIds, thumbnailImageId);
    }
    
    /**
     * Xử lý ảnh khi cập nhật sản phẩm:
     * - Lấy ảnh hiện có
     * - Xác định ảnh đã được đánh dấu xóa
     * - Upload ảnh mới (nếu có)
     * - Xác định thumbnail được chọn
     * @return Map chứa: newImages, deletedImageIds, thumbnailImageId
     */
    private Map<String, Object> processImagesForUpdate(HttpServletRequest request, Long productId, String uploadBasePath) throws IOException, ServletException {
        Map<String, Object> result = new HashMap<>();
        List<ProductImage> existingImages = productDAO.findImages(productId);
        String deletedIdsParam = request.getParameter("deletedImageIds");
        List<Long> deletedIds = new ArrayList<>();
        if (deletedIdsParam != null && !deletedIdsParam.trim().isEmpty()) {
            String[] ids = deletedIdsParam.split(",");
            for (String idStr : ids) {
                try {
                    deletedIds.add(Long.parseLong(idStr.trim()));
                } catch (NumberFormatException e) {
                    // Ignore invalid IDs
                }
            }
        }
        
        // Lọc bỏ ảnh đã bị xóa và lưu trạng thái thumbnail gốc
        List<ProductImage> keptImages = new ArrayList<>();
        Long originalThumbnailId = null;
        for (ProductImage img : existingImages) {
            if (!deletedIds.contains(img.getId())) {
                if (Boolean.TRUE.equals(img.getIsThumbnail())) {
                    originalThumbnailId = img.getId();
                }
                keptImages.add(img);
            }
        }
        
        // Upload ảnh mới (nếu có)
        List<ProductImage> newImages = saveImages(request, productId, uploadBasePath);
        
        // Xác định thumbnail ID từ request
        String thumbnailIdParam = request.getParameter("thumbnailImageId");
        Long selectedThumbnailId = null;
        int newThumbnailIndex = -1;
        
        if (thumbnailIdParam != null && !thumbnailIdParam.trim().isEmpty()) {
            if (thumbnailIdParam.startsWith("new_")) {
                try {
                    newThumbnailIndex = Integer.parseInt(thumbnailIdParam.substring(4));
                } catch (NumberFormatException e) {
                }
            } else {
                try {
                    selectedThumbnailId = Long.parseLong(thumbnailIdParam.trim());
                } catch (NumberFormatException e) {
                }
            }
        }
        
        Long finalThumbnailId = null;
        boolean hasNewThumbnail = false;
        
        if (selectedThumbnailId != null) {
            finalThumbnailId = selectedThumbnailId;
        } else if (newThumbnailIndex >= 0 && newThumbnailIndex < newImages.size()) {
            // Thumbnail là ảnh mới được chọn - đánh dấu trong newImages
            newImages.get(newThumbnailIndex).setIsThumbnail(true);
            hasNewThumbnail = true;
        } else if (originalThumbnailId != null && !deletedIds.contains(originalThumbnailId)) {
            // Giữ nguyên thumbnail cũ nếu không chọn thumbnail mới
            finalThumbnailId = originalThumbnailId;
            System.out.println("INFO: Keeping original thumbnail (ID: " + originalThumbnailId + ") because no new thumbnail was selected");
        } else {
            if (newImages.size() > 0 && originalThumbnailId == null) {
                newImages.get(0).setIsThumbnail(true);
                hasNewThumbnail = true;
                System.out.println("WARNING: No old thumbnail, automatically set first new image as thumbnail");
            } else if (keptImages.size() > 0) {
                finalThumbnailId = keptImages.get(0).getId();
                System.out.println("INFO: Set first old image as thumbnail (fallback)");
            }
        }
        
        // Đảm bảo chỉ có 1 thumbnail trong newImages
        ensureSingleThumbnail(newImages);
        
        // Nếu có ảnh mới được chọn làm thumbnail, không set finalThumbnailId (để tránh conflict)
        if (hasNewThumbnail) {
            finalThumbnailId = null;
        }
        
        result.put("newImages", newImages);
        result.put("deletedImageIds", deletedIds);
        result.put("thumbnailImageId", finalThumbnailId);
        result.put("originalThumbnailId", originalThumbnailId);
        
        return result;
    }
    
    /**
     * Đảm bảo chỉ có 1 thumbnail trong danh sách ảnh
     * Nếu có nhiều thumbnail, chỉ giữ lại thumbnail đầu tiên
     */
    private void ensureSingleThumbnail(List<ProductImage> images) {
        boolean foundFirst = false;
        for (ProductImage img : images) {
            if (Boolean.TRUE.equals(img.getIsThumbnail())) {
                if (foundFirst) {
                    img.setIsThumbnail(false);
                } else {
                    foundFirst = true;
                }
            }
        }
    }

    /**
     * Validation: Kiểm tra các trường bắt buộc của Product
     */
    private void validateProductData(Product product, HttpServletRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Kiểm tra tên sản phẩm
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            errors.add("Product name is required");
        }
        
        // Kiểm tra Category
        if (product.getCategoryId() == null) {
            errors.add("Category is required");
        }
        
        // Kiểm tra Giá gốc
        if (product.getBasePrice() == null || product.getBasePrice().compareTo(BigDecimal.ZERO) < 0) {
            errors.add("Base price is required and must be >= 0");
        }
        
        // Kiểm tra Sale Price: nếu có thì phải >= 0 và <= base price
        if (product.getSalePrice() != null) {
            if (product.getSalePrice().compareTo(BigDecimal.ZERO) < 0) {
                errors.add("Sale price must be >= 0");
            }
            if (product.getBasePrice() != null && product.getSalePrice().compareTo(product.getBasePrice()) > 0) {
                errors.add("Sale price cannot be greater than base price");
            }
        }
        // Kiểm tra Quantity: phải >= 0
        if (product.getQuantity() != null && product.getQuantity() < 0) {
            errors.add("Quantity must be >= 0");
        }
        
        String brandIdParam = request.getParameter("brandId");
        if (brandIdParam == null || brandIdParam.trim().isEmpty()) {
            errors.add("Brand is required");
        } else {
            if ("__NEW__".equals(brandIdParam.trim())) {
                String newBrandName = request.getParameter("newBrandName");
                if (newBrandName == null || newBrandName.trim().isEmpty()) {
                    errors.add("Please enter new brand name");
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }
    }
    
    /**
     * Validation: Kiểm tra các thông số kỹ thuật bắt buộc
     */
    private void validateRequiredSpecs(List<SpecField> specFields, List<ProductAttributeValue> attrs) {
        List<String> errors = new ArrayList<>();
        
        // Tạo map để dễ tìm attribute
        Map<String, ProductAttributeValue> attrMap = new HashMap<>();
        for (ProductAttributeValue attr : attrs) {
            attrMap.put(attr.getAttributeCode(), attr);
        }
        
        // Kiểm tra từng field bắt buộc
        for (SpecField field : specFields) {
            if (field.isRequired()) {
                ProductAttributeValue attr = attrMap.get(field.getCode());
                boolean isEmpty = false;
                
                if (attr == null) {
                    isEmpty = true;
                } else {
                    if (attr.getValueText() != null && !attr.getValueText().trim().isEmpty()) {
                        isEmpty = false;
                    } else if (attr.getValueNumber() != null) {
                        isEmpty = false;
                    } else if (attr.getValueBool() != null) {
                        isEmpty = false;
                    } else {
                        isEmpty = true;
                    }
                }
                
                if (isEmpty) {
                    errors.add("Specification \"" + field.getName() + "\" is required");
                }
            }
        }
        
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }
    }
    
    /**
     * Build Product object từ HttpServletRequest
     */
    private Product buildProductFromRequest(HttpServletRequest request, Product existing) {
        Product p = existing != null ? existing : new Product();
        String name = request.getParameter("name");
        Long categoryId = ProductService.parseLongOrNull(request.getParameter("categoryId"));
        if (categoryId == null) {
            categoryId = DEFAULT_CATEGORY_ID;
        }
        p.setName(name);
        p.setCategoryId(categoryId);
        
        // Xử lý brandId: có thể là ID có sẵn hoặc tạo brand mới
        String brandIdParam = request.getParameter("brandId");
        String newBrandName = request.getParameter("newBrandName");
        Long brandId = null;
        
        if (brandIdParam != null && !brandIdParam.trim().isEmpty()) {
            if ("__NEW__".equals(brandIdParam.trim())) {
                if (newBrandName != null && !newBrandName.trim().isEmpty()) {
                    try {
                        dao.BrandDAO brandDAO = new dao.BrandDAO();
                        brandId = brandDAO.create(newBrandName.trim());
                    } catch (SQLException e) {
                        e.printStackTrace();
                        throw new IllegalArgumentException("Cannot create new brand: " + e.getMessage());
                    }
                }
            } else {
                try {
                    brandId = Long.parseLong(brandIdParam.trim());
                } catch (NumberFormatException e) {
                }
            }
        }
        
        p.setBrandId(brandId);
        p.setShortDesc(request.getParameter("shortDesc"));
        p.setDescription(request.getParameter("description"));
        p.setBasePrice(parseBigDecimal(request.getParameter("basePrice"), BigDecimal.ZERO));
        p.setSalePrice(parseBigDecimal(request.getParameter("salePrice"), null));
        Integer quantity = ProductService.parseIntOrNull(request.getParameter("quantity"));
        p.setQuantity(quantity == null ? 0 : quantity);
        
        if (existing == null) {
            p.setStatus(1);
        } else {
        }
        return p;
    }

    /**
     * Build danh sách ProductAttributeValue từ request parameters
     */
    private List<ProductAttributeValue> buildAttributes(HttpServletRequest request, Long categoryId, List<SpecField> specFields, Long productId) {
        List<ProductAttributeValue> attrs = new ArrayList<>();
        for (SpecField field : specFields) {
            String param = request.getParameter("spec_" + field.getCode());
            if (param == null || param.trim().isEmpty()) {
                if (field.isRequired()) {
                    ProductAttributeValue v = new ProductAttributeValue(productId, categoryId, field.getCode(), "", null, null);
                    attrs.add(v);
                }
                continue;
            }
            ProductAttributeValue v = new ProductAttributeValue();
            v.setProductId(productId);
            v.setCategoryId(categoryId);
            v.setAttributeCode(field.getCode());

            // Xử lý dataType case-insensitive và trim
            String dataType = field.getDataType() != null ? field.getDataType().toLowerCase().trim() : "text";
            System.out.println("DEBUG buildAttributes: attribute_code=" + field.getCode() + ", dataType=" + field.getDataType() + " -> normalized=" + dataType + ", param=" + param);
            
            switch (dataType) {
                case "number":
                case "numeric":
                    // Parse số từ param (có thể có unit như "8 GB", "6.72 inch", "500 mAh")
                    String numStr = param.trim();
                    numStr = numStr.replaceAll("[^0-9.,\\-]", "").replace(",", ".");
                    BigDecimal numValue = parseBigDecimal(numStr, null);
                    if (numValue != null) {
                        v.setValueNumber(numValue);
                        v.setValueText(null);
                        v.setValueBool(null);
                        System.out.println("DEBUG: Attribute " + field.getCode() + " (number) = " + numValue);
                    } else {
                        v.setValueText(param.trim());
                        v.setValueNumber(null);
                        v.setValueBool(null);
                        System.out.println("DEBUG: Attribute " + field.getCode() + " (number parse failed) = " + param);
                    }
                    break;
                case "bool":
                case "boolean":
                    Boolean boolValue = "on".equalsIgnoreCase(param) || "true".equalsIgnoreCase(param) || "1".equals(param.trim()) || "yes".equalsIgnoreCase(param);
                    v.setValueBool(boolValue);
                    v.setValueText(null);
                    v.setValueNumber(null);
                    System.out.println("DEBUG: Attribute " + field.getCode() + " (bool) = " + boolValue);
                    break;
                default:
                    v.setValueText(param.trim());
                    v.setValueNumber(null);
                    v.setValueBool(null);
                    System.out.println("DEBUG: Attribute " + field.getCode() + " (text) = " + param.trim() + ", dataType=" + dataType);
                    break;
            }
            attrs.add(v);
        }
        return attrs;
    }


    /**
     * Utility: Parse String thành BigDecimal, trả về defaultValue nếu không parse được
     */
    private BigDecimal parseBigDecimal(String value, BigDecimal defaultValue) {
        try {
            return value == null || value.trim().isEmpty() ? defaultValue : new BigDecimal(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    /**
     * Lấy đường dẫn thư mục upload từ ServletContext
     * Xử lý nghiệp vụ: xác định nơi lưu file upload
     */
    private String getUploadPath(HttpServletRequest request) {
        String uploadDir = request.getServletContext().getRealPath("/uploads/products");
        if (uploadDir == null) {
            String webappPath = request.getServletContext().getRealPath("/");
            if (webappPath != null) {
                uploadDir = webappPath + "uploads" + File.separator + "products";
            } else {
                uploadDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "products";
            }
        }
        return uploadDir;
    }
}

