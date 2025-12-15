package com.example.cake4u;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.File;
import java.io.FileOutputStream;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "Cake4U.db";
    // TĂNG VERSION LÊN 11
    private static final int DATABASE_VERSION = 11;
    private final Context context;

    // --- CÁC BẢNG ---
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_PASS = "password";
    public static final String COL_USER_ROLE = "role";

    public static final String TABLE_PRODUCTS = "products";
    public static final String COL_PROD_ID = "id";
    public static final String COL_PROD_NAME = "name";
    public static final String COL_PROD_DESC = "description";
    public static final String COL_PROD_PRICE = "price";
    public static final String COL_PROD_CAT = "category";
    public static final String COL_PROD_IMAGE_URI = "image_uri";

    public static final String TABLE_CART = "cart";
    public static final String COL_CART_ID = "id";
    public static final String COL_CART_USER_ID = "user_id";
    public static final String COL_CART_PROD_ID = "product_id";
    public static final String COL_CART_QTY = "quantity";

    public static final String TABLE_ORDERS = "orders";
    public static final String COL_ORDER_ID = "id";
    public static final String COL_ORDER_USER_ID = "user_id";
    public static final String COL_ORDER_DATE = "date";
    public static final String COL_ORDER_TOTAL = "total";
    public static final String COL_ORDER_ADDRESS = "address";
    public static final String COL_ORDER_PHONE = "phone";
    public static final String COL_ORDER_NOTE = "note";
    public static final String COL_ORDER_STATUS = "status";
    public static final String COL_ORDER_CANCEL_REASON = "cancel_reason";

    public static final String TABLE_CUSTOM = "custom_orders";
    public static final String COL_CUST_ID = "id";
    public static final String COL_CUST_USER_ID = "user_id";
    public static final String COL_CUST_IMAGE = "image_uri";
    public static final String COL_CUST_DESC = "description";
    public static final String COL_CUST_DATE = "date";
    public static final String COL_CUST_STATUS = "status";
    public static final String COL_CUST_ADMIN_PRICE = "admin_price";

    public static final String TABLE_CONFIG = "config";
    public static final String COL_CFG_SHOW_SALE = "show_sale";
    public static final String COL_CFG_SALE_PERCENT = "sale_percent";
    public static final String COL_CFG_SHOW_NEW = "show_new";

    public static final String TABLE_EVENTS = "events";
    public static final String COL_EVENT_NAME = "event_name";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tạo bảng
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (id INTEGER PRIMARY KEY AUTOINCREMENT, email TEXT UNIQUE, password TEXT, role TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_PRODUCTS + " (" + COL_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, description TEXT, price REAL, category TEXT, image_uri TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_ORDERS + " (" + COL_ORDER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_ORDER_USER_ID + " INTEGER, date TEXT, total REAL, address TEXT, phone TEXT, note TEXT, " + COL_ORDER_STATUS + " INTEGER DEFAULT 0, " + COL_ORDER_CANCEL_REASON + " TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_CART + " (" + COL_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_CART_USER_ID + " INTEGER, " + COL_CART_PROD_ID + " INTEGER, quantity INTEGER, FOREIGN KEY(" + COL_CART_PROD_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COL_PROD_ID + "))");
        db.execSQL("CREATE TABLE " + TABLE_CUSTOM + " (" + COL_CUST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " + COL_CUST_USER_ID + " INTEGER, " + COL_CUST_IMAGE + " TEXT, " + COL_CUST_DESC + " TEXT, " + COL_CUST_DATE + " TEXT, " + COL_CUST_STATUS + " INTEGER DEFAULT 0, " + COL_CUST_ADMIN_PRICE + " REAL DEFAULT 0)");
        db.execSQL("CREATE TABLE " + TABLE_CONFIG + " (id INTEGER PRIMARY KEY, show_sale INTEGER, sale_percent INTEGER, show_new INTEGER)");
        db.execSQL("CREATE TABLE " + TABLE_EVENTS + " (id INTEGER PRIMARY KEY, event_name TEXT)");

        // Dữ liệu mặc định
        db.execSQL("INSERT INTO " + TABLE_USERS + " (email, password, role) VALUES ('admin@cake4u.com', 'admin123', 'admin')");
        db.execSQL("INSERT INTO " + TABLE_CONFIG + " VALUES (1, 1, 50, 1)");

        // --- NẠP DỮ LIỆU MẪU (CHỈ CHẠY 1 LẦN KHI CÀI APP) ---

        // Bánh Mousse
        addInitialProduct(db, "Green Bliss - Mousse Bơ",
                "Hương vị: Ngọt bùi tự nhiên – Hương bơ tươi – Béo nhẹ.\nCấu trúc bánh:\n+ Mousse bơ tươi.\n+ Bông lan vị vani.\nPhần trang trí: Bơ, dâu tươi, búp sữa chua.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh",
                535000, "Bánh Mousse", R.drawable.bk1);

        addInitialProduct(db, "Tiralychée – Mouse Vải Mây",
                "Hương vị: Béo nhẹ – Hương thơm vải – Ngọt dịu.\nCấu trúc bánh:\n+ Bánh lady finger nhúng syrup cafe và mứt vải.\n+ Đan xen các lớp mousse tiramisu vải.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh",
                625000, "Bánh Mousse", R.drawable.bk2);

        addInitialProduct(db, "Blueberry Yogurt Mousse",
                "Hương vị: Thanh nhẹ – Hương thơm việt quất tự nhiên.\nCấu trúc bánh:\n+ Bánh lady finger nhúng syrup sữa chua việt quất.\n+ Đan xen các lớp mousse trắng chocolate.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh.",
                380000, "Bánh Mousse", R.drawable.bk3);

        addInitialProduct(db, "Chocolate & Caramel Mousse",
                "Hương vị: Đậm đà quyện ngọt – Hương cacao sâu lắng.\nCấu trúc bánh:\n+ Bánh lady finger nhúng syrup caramel cà phê.\n+ Đan xen các lớp mousse chocolate đen và caramel mặn.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh.",
                420000, "Bánh Mousse", R.drawable.bk4);

        addInitialProduct(db, "Passion Yogurt Mousse",
                "Hương vị: Thanh mát cuốn hút – Hương chanh dây nồng nàn.\nCấu trúc bánh:\n+ Bánh lady finger nhúng syrup chanh dây tươi.\n+ Đan xen các lớp mousse trắng chocolate và sốt chanh dây.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh.",
                420000, "Bánh Mousse", R.drawable.bk5);

        addInitialProduct(db, "Caramel Coconut Mousse",
                "Hương vị: Ngọt ấm quyện béo – Hương dừa thơm nồng.\nCấu trúc bánh:\n+ Bánh lady finger nhúng syrup caramel dừa.\n+ Đan xen các lớp mousse caramel dừa và mousse dừa tươi.\n* Phụ kiện đi kèm: Nến cây + dao cắt bánh.",
                450000, "Bánh Mousse", R.drawable.bk6);

        // Bánh Cung Hoàng Đạo
        addInitialProduct(db, "Bánh Kem Bạch Dương (Aries)",
                "Từ 21/3 Đến 19/4.\n- Bánh kem sữa tươi 3 lớp bông lan và 2 lớp nhân kem.\n- Cốt bánh Socola hoặc Vani. Nhân kem dâu/thơm/việt quất.\n- Lớp bông lan mềm dịu, độ ngọt vừa phải.\n* Phụ kiện: Nến cây + dao cắt bánh.",
                320000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk7);

        addInitialProduct(db, "Bánh Kem Bảo Bình (Aquarius)",
                "Từ 20/1 Đến 18/2.\n- Bánh kem sữa tươi 3 lớp bông lan và 2 lớp nhân kem.\n- Trang trí bắt mắt theo cung hoàng đạo.\n* Phụ kiện: Nến cây + dao cắt bánh.",
                125000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk8);

        addInitialProduct(db, "Bánh Kem Bọ Cạp (Scorpio)",
                "Từ 23/10 Đến 21/11.\n- Bánh kem sữa tươi 3 lớp bông lan và 2 lớp nhân kem.\n- Trang trí bắt mắt theo cung hoàng đạo.\n* Phụ kiện: Nến cây + dao cắt bánh.",
                130000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk9);

        addInitialProduct(db, "Bánh Kem Cự Giải (Cancer)",
                "Từ 21/6 Đến 22/7.\n- Bánh kem sữa tươi 3 lớp bông lan và 2 lớp nhân kem.\n- Trang trí bắt mắt theo cung hoàng đạo.\n* Phụ kiện: Nến cây + dao cắt bánh.",
                160000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk10);

        addInitialProduct(db, "Bánh Kem Kim Ngưu (Taurus)", "Từ 20/4 Đến 20/5.\n* Phụ kiện: Nến cây + dao cắt bánh.", 125000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk11);
        addInitialProduct(db, "Bánh Kem Ma Kết (Capricorn)", "Từ 22/12 Đến 19/1.\n* Phụ kiện: Nến cây + dao cắt bánh.", 130000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk12);
        addInitialProduct(db, "Bánh Kem Nhân Mã (Sagittarius)", "Từ 22/11 Đến 21/12.\n* Phụ kiện: Nến cây + dao cắt bánh.", 160000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk13);
        addInitialProduct(db, "Bánh Kem Xử Nữ (Virgo)", "Từ 23/8 Đến 22/9.\n* Phụ kiện: Nến cây + dao cắt bánh.", 270000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk14);
        addInitialProduct(db, "Bánh Kem Song Tử (Gemini)", "Từ 21/5 Đến 20/6.\n* Phụ kiện: Nến cây + dao cắt bánh.", 420000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk15);
        addInitialProduct(db, "Bánh Kem Song Ngư (Pisces)", "Từ 19/2 Đến 20/3.\n* Phụ kiện: Nến cây + dao cắt bánh.", 420000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk16);
        addInitialProduct(db, "Bánh Kem Sư Tử (Leo)", "Từ 23/7 Đến 22/8.\n* Phụ kiện: Nến cây + dao cắt bánh.", 450000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk17);
        addInitialProduct(db, "Bánh Kem Thiên Bình (Libra)", "Từ 23/9 Đến 22/10.\n* Phụ kiện: Nến cây + dao cắt bánh.", 320000, "Bánh Kem Cung Hoàng Đạo", R.drawable.bk18);

        // Bánh Kem Hoa
        addInitialProduct(db, "Bánh Kem Linh Lan & Tulip",
                "Trang trí hoa tulip + hoa linh lan và các loại hoa lá phụ theo tone màu.\nBánh nhân dứa phủ kem tươi.\n* Phụ kiện: Nến cây + dao cắt bánh.",
                125000, "Bánh Kem Hoa", R.drawable.bk19);

        addInitialProduct(db, "Bánh Kem Hoa Oải Hương", "Trang trí hoa Lavender tím mộng mơ.\n* Phụ kiện: Nến cây + dao cắt bánh.", 130000, "Bánh Kem Hoa", R.drawable.bk20);
        addInitialProduct(db, "Bánh Kem Hoa Sen", "Trang trí hoa sen thanh khiết.\n* Phụ kiện: Nến cây + dao cắt bánh.", 160000, "Bánh Kem Hoa", R.drawable.bk21);
        addInitialProduct(db, "Bánh Kem Hoa Lily", "Trang trí hoa Lily sang trọng.\n* Phụ kiện: Nến cây + dao cắt bánh.", 125000, "Bánh Kem Hoa", R.drawable.bk22);
        addInitialProduct(db, "Bánh Kem Hoa Hồng", "Trang trí hoa hồng lãng mạn.\n* Phụ kiện: Nến cây + dao cắt bánh.", 130000, "Bánh Kem Hoa", R.drawable.bk23);
        addInitialProduct(db, "Bánh Kem Hướng Dương", "Trang trí hoa hướng dương rực rỡ.\n* Phụ kiện: Nến cây + dao cắt bánh.", 160000, "Bánh Kem Hoa", R.drawable.bk24);
        addInitialProduct(db, "Bánh Kem Cẩm Tú Cầu", "Trang trí hoa cẩm tú cầu xanh dương.\n* Phụ kiện: Nến cây + dao cắt bánh.", 270000, "Bánh Kem Hoa", R.drawable.bk25);
        addInitialProduct(db, "Bánh Kem Hoa Nhài", "Trang trí hoa nhài tinh tế (4 mẫu màu).\n* Phụ kiện: Nến cây + dao cắt bánh.", 420000, "Bánh Kem Hoa", R.drawable.bk26);
    }

    // --- HÀM HỖ TRỢ: CHUYỂN DRAWABLE THÀNH FILE & LƯU VÀO DB ---
    private void addInitialProduct(SQLiteDatabase db, String name, String desc, double price, String cat, int resId) {
        // Chuyển đổi ID Drawable -> File Path để Admin có thể xóa/sửa sau này
        String imagePath = resourceToPath(resId);
        ContentValues values = new ContentValues();
        values.put(COL_PROD_NAME, name);
        values.put(COL_PROD_DESC, desc);
        values.put(COL_PROD_PRICE, price);
        values.put(COL_PROD_CAT, cat);
        values.put(COL_PROD_IMAGE_URI, imagePath);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    // Hàm copy ảnh từ Resource ra bộ nhớ máy
    private String resourceToPath(int resId) {
        try {
            Bitmap bitmap = BitmapFactory.decodeResource(context.getResources(), resId);
            File directory = context.getDir("cake_images", Context.MODE_PRIVATE);
            File mypath = new File(directory, "preloaded_" + System.currentTimeMillis() + "_" + resId + ".jpg");
            FileOutputStream fos = new FileOutputStream(mypath);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
            fos.close();
            return mypath.getAbsolutePath();
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PRODUCTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ORDERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONFIG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CUSTOM);
        onCreate(db);
    }

    // --- CÁC HÀM LOGIC (GIỮ NGUYÊN) ---
    public int checkLogin(String e, String p) { SQLiteDatabase db=getReadableDatabase(); Cursor c=db.rawQuery("SELECT id FROM users WHERE email=? AND password=?", new String[]{e,p}); if(c.moveToFirst()){ int id=c.getInt(0); c.close(); return id;} c.close(); return -1; }
    public String getUserRole(int uid) { SQLiteDatabase db=getReadableDatabase(); Cursor c=db.rawQuery("SELECT role FROM users WHERE id=?", new String[]{String.valueOf(uid)}); if(c.moveToFirst()){ String r=c.getString(0); c.close(); return r;} return "user"; }
    public boolean registerUser(String e, String p) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put(COL_USER_EMAIL, e); v.put(COL_USER_PASS, p); v.put(COL_USER_ROLE, "user"); return db.insert(TABLE_USERS, null, v)!=-1; }
    public boolean updatePassword(String e, String p) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put(COL_USER_PASS, p); return db.update(TABLE_USERS, v, "email=?", new String[]{e})>0; }
    public boolean addProduct(String n, String d, double p, String c, String i) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("name", n); v.put("description", d); v.put("price", p); v.put("category", c); v.put("image_uri", i); return db.insert(TABLE_PRODUCTS, null, v)!=-1; }
    public boolean updateProduct(int id, String n, String d, double p, String c, String i) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("name", n); v.put("description", d); v.put("price", p); v.put("category", c); v.put("image_uri", i); return db.update(TABLE_PRODUCTS, v, "id=?", new String[]{String.valueOf(id)})>0; }
    public Cursor getAllProducts() { return this.getReadableDatabase().rawQuery("SELECT * FROM products WHERE category != 'Custom'", null); }
    public void deleteProduct(int id) { this.getWritableDatabase().delete(TABLE_PRODUCTS, "id=?", new String[]{String.valueOf(id)}); }
    public Cursor searchProducts(String k) { return this.getReadableDatabase().rawQuery("SELECT * FROM products WHERE name LIKE ? AND category != 'Custom'", new String[]{"%"+k+"%"}); }
    public Cursor getHotProducts() { return this.getReadableDatabase().rawQuery("SELECT * FROM products WHERE category != 'Custom' ORDER BY id DESC LIMIT 4", null); }
    public Cursor getProductsByCategory(String c) { return this.getReadableDatabase().rawQuery("SELECT * FROM products WHERE category = ?", new String[]{c}); }
    public boolean addToCart(int uid, int pid, int qty) { SQLiteDatabase db=getWritableDatabase(); Cursor c=db.rawQuery("SELECT id, quantity FROM cart WHERE user_id=? AND product_id=?", new String[]{String.valueOf(uid), String.valueOf(pid)}); if(c.moveToFirst()) { int cid=c.getInt(0); int cqty=c.getInt(1); ContentValues v=new ContentValues(); v.put("quantity", cqty+qty); c.close(); return db.update(TABLE_CART, v, "id=?", new String[]{String.valueOf(cid)})>0; } else { c.close(); ContentValues v=new ContentValues(); v.put("user_id", uid); v.put("product_id", pid); v.put("quantity", qty); return db.insert(TABLE_CART, null, v)!=-1; } }
    public Cursor getCartItems(int uid) { return this.getReadableDatabase().rawQuery("SELECT c.id, p.name, p.price, c.quantity, p.image_uri FROM cart c JOIN products p ON c.product_id = p.id WHERE c.user_id = ?", new String[]{String.valueOf(uid)}); }
    public boolean deleteCartItem(int id) { return this.getWritableDatabase().delete(TABLE_CART, "id=?", new String[]{String.valueOf(id)})>0; }
    public void clearCart(int uid) { this.getWritableDatabase().delete(TABLE_CART, "user_id=?", new String[]{String.valueOf(uid)}); }
    public void addOrder(int uid, String d, double t, String a, String p, String n) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("user_id", uid); v.put("date", d); v.put("total", t); v.put("address", a); v.put("phone", p); v.put("note", n); v.put("status", 0); db.insert(TABLE_ORDERS, null, v); }
    public Cursor getAllOrders() { return this.getReadableDatabase().rawQuery("SELECT id AS _id, * FROM orders ORDER BY id DESC", null); }
    public Cursor getUserOrders(int uid) { return this.getReadableDatabase().rawQuery("SELECT id AS _id, * FROM orders WHERE user_id = ? ORDER BY id DESC", new String[]{String.valueOf(uid)}); }
    public boolean updateOrderStatus(int id, int s, String r) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("status", s); if(r!=null) v.put("cancel_reason", r); return db.update(TABLE_ORDERS, v, "id=?", new String[]{String.valueOf(id)})>0; }
    public double getRevenueByDate(String d) { SQLiteDatabase db=this.getReadableDatabase(); Cursor c=db.rawQuery("SELECT SUM(total) FROM orders WHERE date LIKE ? AND status = 3", new String[]{d+"%"}); if(c.moveToFirst()) return c.getDouble(0); return 0; }
    public Cursor getSuccessfulOrders() { return this.getReadableDatabase().rawQuery("SELECT date, total FROM orders WHERE status = 3", null); }
    public Cursor getConfig() { return this.getReadableDatabase().rawQuery("SELECT * FROM config WHERE id = 1", null); }
    public void updateConfig(boolean s, int p, boolean n) { SQLiteDatabase db=this.getWritableDatabase(); ContentValues v=new ContentValues(); v.put("show_sale", s?1:0); v.put("sale_percent", p); v.put("show_new", n?1:0); db.update("config", v, "id=?", new String[]{"1"}); }
    public boolean createCustomRequest(int uid, String img, String d, String date) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put(COL_CUST_USER_ID, uid); v.put(COL_CUST_IMAGE, img); v.put(COL_CUST_DESC, d); v.put(COL_CUST_DATE, date); v.put(COL_CUST_STATUS, 0); return db.insert(TABLE_CUSTOM, null, v)!=-1; }
    public Cursor getAllCustomOrders() { return this.getReadableDatabase().rawQuery("SELECT c.id AS _id, c.id, u.email, c.image_uri, c.description, c.date, c.status, c.admin_price FROM custom_orders c JOIN users u ON c.user_id = u.id ORDER BY c.id DESC", null); }
    public boolean updateCustomOrderPrice(int id, double p) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put(COL_CUST_ADMIN_PRICE, p); v.put(COL_CUST_STATUS, 1); return db.update(TABLE_CUSTOM, v, "id=?", new String[]{String.valueOf(id)})>0; }
    public Cursor getUserCustomOrders(int uid) { return this.getReadableDatabase().rawQuery("SELECT id AS _id, * FROM custom_orders WHERE user_id=? ORDER BY id DESC", new String[]{String.valueOf(uid)}); }
    public boolean confirmCustomOrderToCart(int uid, int cid, String n, String d, double p, String i) { SQLiteDatabase db=getWritableDatabase(); ContentValues v=new ContentValues(); v.put("name", n); v.put("description", d); v.put("price", p); v.put("category", "Custom"); v.put("image_uri", i); long pid=db.insert(TABLE_PRODUCTS, null, v); if(pid!=-1){ addToCart(uid, (int)pid, 1); ContentValues vc=new ContentValues(); vc.put("status", 2); db.update(TABLE_CUSTOM, vc, "id=?", new String[]{String.valueOf(cid)}); return true; } return false; }
}