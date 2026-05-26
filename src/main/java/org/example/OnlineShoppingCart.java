import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class OnlineShoppingCart {

    // ─── ENUMS ───────────────────────────────────────────────────────────────────
    enum Category { ELECTRONICS, CLOTHING, FOOD, BOOKS, SPORTS }
    enum OrderStatus { PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED }
    enum PaymentMethod { CASH, CREDIT_CARD, DEBIT_CARD, UPI }

    // ─── PRODUCT CLASS ───────────────────────────────────────────────────────────
    static class Product {
        private String id;
        private String name;
        private double price;
        private int stock;
        private Category category;
        private double rating;

        public Product(String id, String name, double price, int stock, Category category, double rating) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.stock = stock;
            this.category = category;
            this.rating = rating;
        }

        public String getId()        { return id; }
        public String getName()      { return name; }
        public double getPrice()     { return price; }
        public int getStock()        { return stock; }
        public Category getCategory(){ return category; }
        public double getRating()    { return rating; }

        public void setPrice(double price)   { this.price = price; }
        public void setStock(int stock)      { this.stock = stock; }

        public boolean isAvailable()         { return stock > 0; }

        @Override
        public String toString() {
            return String.format("| %-6s | %-22s | ₹%-9.2f | %-5d | %-12s | %-6.1f ⭐ |",
                    id, name, price, stock, category, rating);
        }
    }

    // ─── CART ITEM CLASS ─────────────────────────────────────────────────────────
    static class CartItem {
        private Product product;
        private int quantity;

        public CartItem(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        public Product getProduct()      { return product; }
        public int getQuantity()         { return quantity; }
        public void setQuantity(int qty) { this.quantity = qty; }
        public double getSubtotal()      { return product.getPrice() * quantity; }

        @Override
        public String toString() {
            return String.format("| %-22s | ₹%-9.2f | %-3d | ₹%-10.2f |",
                    product.getName(), product.getPrice(), quantity, getSubtotal());
        }
    }

    // ─── CUSTOMER CLASS ──────────────────────────────────────────────────────────
    static class Customer {
        private String id;
        private String name;
        private String email;
        private String phone;
        private String address;
        private double walletBalance;
        private List<Order> orderHistory;

        public Customer(String id, String name, String email, String phone, String address) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.phone = phone;
            this.address = address;
            this.walletBalance = 5000.0; // Default wallet
            this.orderHistory = new ArrayList<>();
        }

        public String getId()            { return id; }
        public String getName()          { return name; }
        public String getEmail()         { return email; }
        public String getAddress()       { return address; }
        public double getWalletBalance() { return walletBalance; }
        public List<Order> getOrderHistory() { return orderHistory; }

        public void addOrder(Order o)        { orderHistory.add(o); }
        public void deductWallet(double amt) { walletBalance -= amt; }
        public void addWallet(double amt)    { walletBalance += amt; }
    }

    // ─── ORDER CLASS ─────────────────────────────────────────────────────────────
    static class Order {
        private String orderId;
        private Customer customer;
        private List<CartItem> items;
        private double totalAmount;
        private double discount;
        private double finalAmount;
        private OrderStatus status;
        private PaymentMethod paymentMethod;
        private String orderDate;

        public Order(String orderId, Customer customer, List<CartItem> items,
                     double totalAmount, double discount, PaymentMethod paymentMethod) {
            this.orderId = orderId;
            this.customer = customer;
            this.items = new ArrayList<>(items);
            this.totalAmount = totalAmount;
            this.discount = discount;
            this.finalAmount = totalAmount - discount;
            this.status = OrderStatus.CONFIRMED;
            this.paymentMethod = paymentMethod;
            this.orderDate = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"));
        }

        public String getOrderId()      { return orderId; }
        public OrderStatus getStatus()  { return status; }
        public double getFinalAmount()  { return finalAmount; }
        public void setStatus(OrderStatus s) { this.status = s; }

        public void printReceipt() {
            System.out.println("\n╔══════════════════════════════════════════════╗");
            System.out.println("║              ORDER RECEIPT                   ║");
            System.out.println("╚══════════════════════════════════════════════╝");
            System.out.println("  Order ID     : " + orderId);
            System.out.println("  Customer     : " + customer.getName());
            System.out.println("  Address      : " + customer.getAddress());
            System.out.println("  Date         : " + orderDate);
            System.out.println("  Payment      : " + paymentMethod);
            System.out.println("  Status       : " + status);
            System.out.println("──────────────────────────────────────────────────");
            System.out.println("| Item                   | Price      | Qty | Subtotal    |");
            System.out.println("──────────────────────────────────────────────────");
            for (CartItem item : items) System.out.println(item);
            System.out.println("──────────────────────────────────────────────────");
            System.out.printf("  Total Amount : ₹%.2f%n", totalAmount);
            System.out.printf("  Discount     : ₹%.2f%n", discount);
            System.out.printf("  Final Amount : ₹%.2f%n", finalAmount);
            System.out.println("══════════════════════════════════════════════════");
            System.out.println("     Thank you for shopping with us! 🛍️");
            System.out.println("══════════════════════════════════════════════════");
        }
    }

    // ─── COUPON CLASS ────────────────────────────────────────────────────────────
    static class Coupon {
        private String code;
        private double discountPercent;
        private double minOrderValue;

        public Coupon(String code, double discountPercent, double minOrderValue) {
            this.code = code;
            this.discountPercent = discountPercent;
            this.minOrderValue = minOrderValue;
        }

        public String getCode()            { return code; }
        public double getDiscountPercent() { return discountPercent; }
        public double getMinOrderValue()   { return minOrderValue; }

        public double apply(double total) {
            if (total >= minOrderValue)
                return total * discountPercent / 100;
            return 0;
        }
    }

    // ─── GLOBAL DATA ─────────────────────────────────────────────────────────────
    static Map<String, Product> products       = new LinkedHashMap<>();
    static Map<String, CartItem> cart          = new LinkedHashMap<>();
    static Map<String, Customer> customers     = new HashMap<>();
    static Map<String, Order> orders           = new HashMap<>();
    static Map<String, Coupon> coupons         = new HashMap<>();
    static Customer currentCustomer            = null;
    static Scanner sc                          = new Scanner(System.in);
    static int orderCounter                    = 1000;

    // ─── MAIN ────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        loadSampleData();
        System.out.println("\n🛒 Welcome to ShopEasy - Online Shopping System");

        // Login
        loginMenu();

        int choice;
        do {
            printMainMenu();
            System.out.print("Enter choice: ");
            choice = readInt();
            System.out.println();
            switch (choice) {
                case 1 -> browseProducts();
                case 2 -> searchProduct();
                case 3 -> addToCart();
                case 4 -> viewCart();
                case 5 -> updateCart();
                case 6 -> removeFromCart();
                case 7 -> checkout();
                case 8 -> viewOrderHistory();
                case 9 -> trackOrder();
                case 10 -> viewWallet();
                case 0 -> System.out.println("👋 Thank you for shopping! Goodbye!");
                default -> System.out.println("❌ Invalid choice.");
            }
        } while (choice != 0);
    }

    // ─── LOGIN ───────────────────────────────────────────────────────────────────
    static void loginMenu() {
        System.out.println("\n1. Login\n2. Register");
        System.out.print("Choice: ");
        int ch = readInt();
        if (ch == 2) registerCustomer();
        else {
            System.out.print("Enter Customer ID: ");
            String id = sc.nextLine().trim();
            currentCustomer = customers.get(id);
            if (currentCustomer == null) {
                System.out.println("⚠️  Customer not found. Logging in as Guest.");
                currentCustomer = customers.get("C001"); // default
            }
        }
        System.out.println("✅ Welcome, " + currentCustomer.getName() + "!");
    }

    static void registerCustomer() {
        System.out.println("─── Register New Customer ───");
        String id = "C" + (customers.size() + 100);
        System.out.print("Name    : "); String name = sc.nextLine().trim();
        System.out.print("Email   : "); String email = sc.nextLine().trim();
        System.out.print("Phone   : "); String phone = sc.nextLine().trim();
        System.out.print("Address : "); String address = sc.nextLine().trim();
        Customer c = new Customer(id, name, email, phone, address);
        customers.put(id, c);
        currentCustomer = c;
        System.out.println("✅ Registered! Your ID: " + id);
    }

    // ─── MENU ────────────────────────────────────────────────────────────────────
    static void printMainMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.printf ("║  👤 %-38s║%n", currentCustomer.getName() +
                " | 💰 ₹" + String.format("%.2f", currentCustomer.getWalletBalance()));
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1.  Browse Products                     ║");
        System.out.println("║  2.  Search Product                      ║");
        System.out.println("║  3.  Add to Cart                         ║");
        System.out.println("║  4.  View Cart                           ║");
        System.out.println("║  5.  Update Cart                         ║");
        System.out.println("║  6.  Remove from Cart                    ║");
        System.out.println("║  7.  Checkout                            ║");
        System.out.println("║  8.  Order History                       ║");
        System.out.println("║  9.  Track Order                         ║");
        System.out.println("║  10. My Wallet                           ║");
        System.out.println("║  0.  Exit                                ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ─── 1. BROWSE PRODUCTS ──────────────────────────────────────────────────────
    static void browseProducts() {
        System.out.println("\n─── Browse by Category ───");
        System.out.println("1. All  2. Electronics  3. Clothing  4. Food  5. Books  6. Sports");
        System.out.print("Choice: ");
        int ch = readInt();

        Category filter = null;
        switch (ch) {
            case 2 -> filter = Category.ELECTRONICS;
            case 3 -> filter = Category.CLOTHING;
            case 4 -> filter = Category.FOOD;
            case 5 -> filter = Category.BOOKS;
            case 6 -> filter = Category.SPORTS;
        }

        printProductHeader();
        boolean found = false;
        for (Product p : products.values()) {
            if (filter == null || p.getCategory() == filter) {
                System.out.println(p);
                found = true;
            }
        }
        printProductFooter();
        if (!found) System.out.println("⚠️  No products in this category.");
    }

    // ─── 2. SEARCH PRODUCT ───────────────────────────────────────────────────────
    static void searchProduct() {
        System.out.print("Search: ");
        String keyword = sc.nextLine().trim().toLowerCase();
        printProductHeader();
        boolean found = false;
        for (Product p : products.values()) {
            if (p.getName().toLowerCase().contains(keyword) ||
                    p.getCategory().name().toLowerCase().contains(keyword)) {
                System.out.println(p);
                found = true;
            }
        }
        printProductFooter();
        if (!found) System.out.println("❌ No products found for: " + keyword);
    }

    // ─── 3. ADD TO CART ──────────────────────────────────────────────────────────
    static void addToCart() {
        System.out.print("Enter Product ID: ");
        String pid = sc.nextLine().trim().toUpperCase();
        Product p = products.get(pid);
        if (p == null)           { System.out.println("❌ Product not found."); return; }
        if (!p.isAvailable())    { System.out.println("❌ Out of stock."); return; }

        System.out.print("Enter Quantity: ");
        int qty = readInt();
        if (qty <= 0)            { System.out.println("❌ Invalid quantity."); return; }
        if (qty > p.getStock())  { System.out.println("❌ Only " + p.getStock() + " left in stock."); return; }

        if (cart.containsKey(pid)) {
            CartItem existing = cart.get(pid);
            int newQty = existing.getQuantity() + qty;
            if (newQty > p.getStock()) {
                System.out.println("❌ Total quantity exceeds stock.");
                return;
            }
            existing.setQuantity(newQty);
        } else {
            cart.put(pid, new CartItem(p, qty));
        }
        System.out.printf("✅ %s x%d added to cart!%n", p.getName(), qty);
    }

    // ─── 4. VIEW CART ────────────────────────────────────────────────────────────
    static void viewCart() {
        if (cart.isEmpty()) { System.out.println("🛒 Your cart is empty."); return; }
        System.out.println("\n─── Your Cart ───────────────────────────────────────");
        System.out.println("| Item                   | Price      | Qty | Subtotal    |");
        System.out.println("─────────────────────────────────────────────────────");
        double total = 0;
        for (CartItem item : cart.values()) {
            System.out.println(item);
            total += item.getSubtotal();
        }
        System.out.println("─────────────────────────────────────────────────────");
        System.out.printf("  Cart Total: ₹%.2f  |  Items: %d%n", total, cart.size());
        System.out.println("─────────────────────────────────────────────────────");
    }

    // ─── 5. UPDATE CART ──────────────────────────────────────────────────────────
    static void updateCart() {
        if (cart.isEmpty()) { System.out.println("🛒 Cart is empty."); return; }
        viewCart();
        System.out.print("Enter Product ID to update: ");
        String pid = sc.nextLine().trim().toUpperCase();
        if (!cart.containsKey(pid)) { System.out.println("❌ Item not in cart."); return; }
        System.out.print("New Quantity: ");
        int qty = readInt();
        if (qty <= 0) { cart.remove(pid); System.out.println("✅ Item removed."); return; }
        if (qty > products.get(pid).getStock()) {
            System.out.println("❌ Only " + products.get(pid).getStock() + " available.");
            return;
        }
        cart.get(pid).setQuantity(qty);
        System.out.println("✅ Cart updated!");
    }

    // ─── 6. REMOVE FROM CART ─────────────────────────────────────────────────────
    static void removeFromCart() {
        if (cart.isEmpty()) { System.out.println("🛒 Cart is empty."); return; }
        viewCart();
        System.out.print("Enter Product ID to remove: ");
        String pid = sc.nextLine().trim().toUpperCase();
        if (cart.remove(pid) != null) System.out.println("✅ Item removed from cart.");
        else System.out.println("❌ Item not found in cart.");
    }

    // ─── 7. CHECKOUT ─────────────────────────────────────────────────────────────
    static void checkout() {
        if (cart.isEmpty()) { System.out.println("🛒 Cart is empty."); return; }
        viewCart();

        double total = cart.values().stream().mapToDouble(CartItem::getSubtotal).sum();

        // Coupon
        System.out.print("\nEnter Coupon Code (or press Enter to skip): ");
        String code = sc.nextLine().trim().toUpperCase();
        double discount = 0;
        if (!code.isEmpty() && coupons.containsKey(code)) {
            Coupon c = coupons.get(code);
            discount = c.apply(total);
            if (discount > 0)
                System.out.printf("✅ Coupon applied! You save ₹%.2f%n", discount);
            else
                System.out.printf("⚠️  Minimum order ₹%.2f required for this coupon.%n", c.getMinOrderValue());
        } else if (!code.isEmpty()) {
            System.out.println("❌ Invalid coupon.");
        }

        double finalAmount = total - discount;
        System.out.printf("\n💰 Final Amount: ₹%.2f%n", finalAmount);

        // Payment
        System.out.println("\nSelect Payment Method:");
        System.out.println("1. Cash  2. Credit Card  3. Debit Card  4. UPI");
        System.out.print("Choice: ");
        int pch = readInt();
        PaymentMethod pm = switch (pch) {
            case 2 -> PaymentMethod.CREDIT_CARD;
            case 3 -> PaymentMethod.DEBIT_CARD;
            case 4 -> PaymentMethod.UPI;
            default -> PaymentMethod.CASH;
        };

        // Wallet check
        if (currentCustomer.getWalletBalance() < finalAmount && pm == PaymentMethod.CASH) {
            System.out.println("❌ Insufficient wallet balance.");
            return;
        }

        System.out.print("\nConfirm Order? (yes/no): ");
        String confirm = sc.nextLine().trim().toLowerCase();
        if (!confirm.equals("yes")) { System.out.println("❎ Order cancelled."); return; }

        // Place Order
        String orderId = "ORD" + (++orderCounter);
        Order order = new Order(orderId, currentCustomer,
                new ArrayList<>(cart.values()), total, discount, pm);

        // Deduct stock
        for (CartItem item : cart.values())
            item.getProduct().setStock(item.getProduct().getStock() - item.getQuantity());

        // Deduct wallet if cash
        if (pm == PaymentMethod.CASH)
            currentCustomer.deductWallet(finalAmount);

        orders.put(orderId, order);
        currentCustomer.addOrder(order);
        cart.clear();

        order.printReceipt();
    }

    // ─── 8. ORDER HISTORY ────────────────────────────────────────────────────────
    static void viewOrderHistory() {
        List<Order> history = currentCustomer.getOrderHistory();
        if (history.isEmpty()) { System.out.println("📦 No orders yet."); return; }
        System.out.println("\n─── Order History ───");
        System.out.println("| Order ID   | Amount      | Status     | Payment       |");
        System.out.println("─────────────────────────────────────────────────────────");
        for (Order o : history)
            System.out.printf("| %-10s | ₹%-10.2f | %-10s | %-13s |%n",
                    o.getOrderId(), o.getFinalAmount(), o.getStatus(), "");
        System.out.println("─────────────────────────────────────────────────────────");
    }

    // ─── 9. TRACK ORDER ──────────────────────────────────────────────────────────
    static void trackOrder() {
        System.out.print("Enter Order ID: ");
        String oid = sc.nextLine().trim().toUpperCase();
        Order o = orders.get(oid);
        if (o == null) { System.out.println("❌ Order not found."); return; }

        System.out.println("\n─── Order Tracking ───");
        System.out.println("  Order ID : " + o.getOrderId());
        System.out.println("  Amount   : ₹" + o.getFinalAmount());
        System.out.println("  Status   : " + o.getStatus());
        System.out.println("\n  📦 CONFIRMED → 🚚 SHIPPED → 🏠 DELIVERED");

        // Simulate status update
        System.out.println("\nUpdate Status? (admin only)");
        System.out.println("1. Ship  2. Deliver  3. Cancel  0. Back");
        System.out.print("Choice: ");
        int ch = readInt();
        switch (ch) {
            case 1 -> { o.setStatus(OrderStatus.SHIPPED);   System.out.println("✅ Order Shipped!"); }
            case 2 -> { o.setStatus(OrderStatus.DELIVERED); System.out.println("✅ Order Delivered!"); }
            case 3 -> {
                o.setStatus(OrderStatus.CANCELLED);
                currentCustomer.addWallet(o.getFinalAmount()); // Refund
                System.out.println("✅ Order Cancelled. ₹" + o.getFinalAmount() + " refunded to wallet.");
            }
        }
    }

    // ─── 10. WALLET ──────────────────────────────────────────────────────────────
    static void viewWallet() {
        System.out.println("\n─── My Wallet ───");
        System.out.printf("  Balance: ₹%.2f%n", currentCustomer.getWalletBalance());
        System.out.print("  Add money? (yes/no): ");
        if (sc.nextLine().trim().equalsIgnoreCase("yes")) {
            System.out.print("  Amount to add: ₹");
            double amt = readDouble();
            if (amt > 0) {
                currentCustomer.addWallet(amt);
                System.out.printf("✅ ₹%.2f added! New Balance: ₹%.2f%n",
                        amt, currentCustomer.getWalletBalance());
            }
        }
    }

    // ─── SAMPLE DATA ─────────────────────────────────────────────────────────────
    static void loadSampleData() {
        // Products
        products.put("P001", new Product("P001", "iPhone 15",         79999, 10, Category.ELECTRONICS, 4.8));
        products.put("P002", new Product("P002", "Samsung Galaxy S24", 69999, 15, Category.ELECTRONICS, 4.7));
        products.put("P003", new Product("P003", "Sony Headphones",    4999,  30, Category.ELECTRONICS, 4.5));
        products.put("P004", new Product("P004", "Nike T-Shirt",       1299,  50, Category.CLOTHING,    4.3));
        products.put("P005", new Product("P005", "Levi's Jeans",       2499,  40, Category.CLOTHING,    4.4));
        products.put("P006", new Product("P006", "Basmati Rice 5kg",   450,   100,Category.FOOD,        4.6));
        products.put("P007", new Product("P007", "Clean Code Book",    599,   25, Category.BOOKS,       4.9));
        products.put("P008", new Product("P008", "Java Programming",   499,   20, Category.BOOKS,       4.7));
        products.put("P009", new Product("P009", "Cricket Bat",        1899,  15, Category.SPORTS,      4.5));
        products.put("P010", new Product("P010", "Yoga Mat",           799,   35, Category.SPORTS,      4.6));

        // Customers
        customers.put("C001", new Customer("C001", "Akhil Sharma", "akhil@gmail.com", "9876543210", "Jammu, J&K"));
        customers.put("C002", new Customer("C002", "Priya Singh",  "priya@gmail.com", "9876543211", "Delhi"));

        // Coupons
        coupons.put("SAVE10",  new Coupon("SAVE10",  10, 500));
        coupons.put("FLAT20",  new Coupon("FLAT20",  20, 2000));
        coupons.put("WELCOME", new Coupon("WELCOME", 15, 1000));
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────────
    static void printProductHeader() {
        System.out.println("\n┌────────┬────────────────────────┬────────────┬───────┬──────────────┬──────────┐");
        System.out.println("| ID     | Name                   | Price      | Stock | Category     | Rating   |");
        System.out.println("├────────┼────────────────────────┼────────────┼───────┼──────────────┼──────────┤");
    }

    static void printProductFooter() {
        System.out.println("└────────┴────────────────────────┴────────────┴───────┴──────────────┴──────────┘");
    }

    static int readInt() {
        while (true) {
            try { return Integer.parseInt(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("❌ Enter a valid number: "); }
        }
    }

    static double readDouble() {
        while (true) {
            try { return Double.parseDouble(sc.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.print("❌ Enter a valid amount: "); }
        }
    }
}