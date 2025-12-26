package service;

import java.util.List;

import dao.CartDAO;
import dao.ProductDAO;
import model.CartItem;
import model.Product;

public class CartService {

    CartDAO dao = new CartDAO();
    ProductDAO pdao = new ProductDAO();

    public boolean add(long customerId, long productId, int quantity) {
        try {
            Product p = pdao.findById(productId).orElse(null);

            if (p == null) {
                return false;
            }

            // ⭐ Check status - Sản phẩm phải active
            if (p.getStatus() != 1) {
                return false;
            }

            // ⭐ Check tồn kho
            int stock = p.getQuantity();
            if (stock <= 0) {
                return false;
            }

            // ⭐ Không cho mua vượt số lượng
            if (quantity > stock) {
                quantity = stock;
            }

            double price = (p.getSalePrice() != null)
                    ? p.getSalePrice().doubleValue()
                    : p.getBasePrice().doubleValue();

            return dao.add(customerId, productId, quantity, price);

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<CartItem> list(long customerId) {
        return dao.list(customerId);
    }

    public boolean update(long customerId, long productId, int quantity) {
        try {
            // Fetch current product price to update unit_price
            Product p = pdao.findById(productId).orElse(null);
            if (p == null) {
                return false;
            }

            // ⭐ Check status - Sản phẩm phải active
            if (p.getStatus() != 1) {
                return false;
            }

            // Calculate current price (sale_price or base_price)
            double price = (p.getSalePrice() != null)
                    ? p.getSalePrice().doubleValue()
                    : p.getBasePrice().doubleValue();

            return dao.update(customerId, productId, quantity, price);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(long customerId, long productId) {
        return dao.delete(customerId, productId);
    }

    public boolean clear(long customerId) {
        return dao.clear(customerId);
    }

    public int getQuantity(long customerId, long productId) {
        return dao.getQuantity(customerId, productId);
    }

    public int getTotalQuantity(long customerId) {
        return dao.getTotalQuantity(customerId);
    }

}
