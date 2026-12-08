package com.canteen.model;

public class FoodItem {
    private int foodId;
    private String foodName;
    private String description;
    private double price;
    private int categoryId;
    private String categoryName;
    private boolean available;
    private String imagePath;
    private int stockQuantity;
    private int lowStockThreshold;

    public FoodItem() { }

    /** For creating a new item (no id yet). */
    public FoodItem(String foodName, String description, double price, int categoryId,
                    boolean available, String imagePath) {
        this(0, foodName, description, price, categoryId, null, available, imagePath, 0, 0);
    }

    /** For items loaded from the database. */
    public FoodItem(int foodId, String foodName, String description, double price, int categoryId,
                    String categoryName, boolean available, String imagePath) {
        this(foodId, foodName, description, price, categoryId, categoryName, available, imagePath, 0, 0);
    }

    public FoodItem(int foodId, String foodName, String description, double price, int categoryId,
                    String categoryName, boolean available, String imagePath, int stockQuantity,
                    int lowStockThreshold) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.description = description;
        this.price = price;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.available = available;
        this.imagePath = imagePath;
        this.stockQuantity = stockQuantity;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getFoodId() { return foodId; }
    public void setFoodId(int foodId) { this.foodId = foodId; }
    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public String getCategoryName() { return categoryName; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public boolean isOrderable() { return available && stockQuantity > 0; }

    @Override public String toString() { return foodName; }
}
