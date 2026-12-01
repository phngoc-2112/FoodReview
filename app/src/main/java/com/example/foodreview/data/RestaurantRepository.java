package com.example.foodreview.data;

import android.database.sqlite.SQLiteException;
import android.util.Log;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.concurrent.Executor;

// Slide 37: the repository sends every write to the executor.
public final class RestaurantRepository {
    public interface SaveCallback {
        void onSuccess();
        void onFailure();
    }

    private final RestaurantDao dao;
    private final FoodReviewDatabase database;
    private final Executor ioExecutor;
    private final Executor mainExecutor;

    public RestaurantRepository(FoodReviewDatabase database, Executor ioExecutor,
                                Executor mainExecutor) {
        this.database = database;
        this.dao = database.restaurantDao();
        this.ioExecutor = ioExecutor;
        this.mainExecutor = mainExecutor;
    }

    public LiveData<List<Restaurant>> observeAll() {
        return dao.observeAll();
    }

    public LiveData<List<RestaurantSummary>> observeSummaries() {
        return dao.observeSummaries();
    }

    public LiveData<RestaurantDetails> observeDetails(long restaurantId) {
        return dao.observeDetails(restaurantId);
    }

    public void toggleFavorite(long restaurantId, SaveCallback callback) {
        write(() -> {
            if (dao.toggleFavorite(restaurantId) != 1) {
                throw new SQLiteException("Restaurant no longer exists");
            }
        }, callback);
    }

    public void addReview(Review review, SaveCallback callback) {
        write(() -> dao.insertReview(review), callback);
    }

    // Explicit demo button: no automatic changes to the user's saved restaurants.
    public void addDemo(SaveCallback callback) {
        write(() -> database.runInTransaction(() -> {
            addSample(new Restaurant(0, "Seoul Grill", "230 Trần Hưng Đạo",
                    "028 3923 0107", "Korean", "Quận 5", "16:00 – 23:00", false),
                    new String[]{"Ba chỉ bò nướng", "Canh kimchi", "Cơm trộn bibimbap"},
                    new long[]{220000, 120000, 110000},
                    "Món nướng đậm vị, phần ăn vừa đủ cho hai người.",
                    "Không gian dễ chịu, canh kimchi rất hợp ngày mưa.", 5, 4);
            addSample(new Restaurant(0, "Bếp Nhà Mây", "18 Nguyễn Thị Minh Khai",
                    "", "Món Việt", "Quận 1", "10:00 – 21:00", false),
                    new String[]{"Cơm sườn nướng", "Canh chua cá", "Gỏi cuốn tôm thịt"},
                    new long[]{65000, 85000, 45000},
                    "Cơm nóng, sườn mềm và nước mắm pha vừa miệng.",
                    "Một bữa cơm nhà ấm áp, mình sẽ ghé lại.", 5, 5);
            addSample(new Restaurant(0, "Bún Chả Góc Phố", "42 Võ Văn Tần",
                    "", "Món Việt", "Quận 3", "07:00 – 20:00", false),
                    new String[]{"Bún chả truyền thống", "Nem cua bể", "Trà tắc"},
                    new long[]{55000, 35000, 15000},
                    "Chả nướng thơm, rau tươi và phần bún khá đầy đặn.",
                    "Quán nhỏ nhưng gọn gàng, nước chấm dễ ăn.", 5, 4);
            addSample(new Restaurant(0, "Lặng Cà Phê", "76 Nguyễn Đình Chiểu",
                    "", "Cà phê", "Quận 3", "07:00 – 22:00", false),
                    new String[]{"Cà phê sữa đá", "Bạc xỉu", "Trà đào cam sả"},
                    new long[]{35000, 40000, 45000},
                    "Cà phê thơm, có góc ngồi đọc sách rất yên tĩnh.",
                    "Bạc xỉu vừa ngọt, ánh sáng buổi sáng đẹp.", 5, 5);
            addSample(new Restaurant(0, "Nori Kitchen", "105 Phan Xích Long",
                    "", "Món Nhật", "Phú Nhuận", "11:00 – 22:00", false),
                    new String[]{"Cơm cá hồi teriyaki", "Mì udon", "Salad rong biển"},
                    new long[]{125000, 95000, 55000},
                    "Cơm cá hồi mềm và sốt teriyaki vừa vị.",
                    "Thực đơn dễ chọn, phục vụ thân thiện.", 4, 4);
        }), callback);
    }

    private void addSample(Restaurant restaurant, String[] dishes, long[] prices,
                           String firstComment, String secondComment,
                           int firstRating, int secondRating) {
        // Each sample has its own guard, preserving existing restaurants and reviews.
        if (dao.containsRestaurant(restaurant.name, restaurant.address)) return;
        long id = dao.insert(restaurant);
        for (int index = 0; index < dishes.length; index++) {
            dao.insertDish(new Dish(0, id, dishes[index], prices[index]));
        }
        long now = System.currentTimeMillis();
        dao.insertReview(new Review(0, id, "Minh Anh", firstComment, firstRating,
                now - 86400000L));
        dao.insertReview(new Review(0, id, "Hoàng Nam", secondComment, secondRating,
                now - 172800000L));
    }

    public void add(Restaurant restaurant, SaveCallback callback) {
        write(() -> dao.insert(restaurant), callback);
    }

    private void write(Runnable operation, SaveCallback callback) {
        ioExecutor.execute(() -> {
            try {
                operation.run();
                mainExecutor.execute(callback::onSuccess);
            } catch (SQLiteException exception) {
                Log.e("RestaurantRepository", "Database write failed", exception);
                mainExecutor.execute(callback::onFailure);
            }
        });
    }
}
