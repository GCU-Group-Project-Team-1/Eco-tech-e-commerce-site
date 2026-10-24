import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Eco-Tech Java web server. Uses JDK HttpServer and MariaDB JDBC; no Node.js. */
public class EcoTechServer {
    private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("ECOTECH_PORT", "3000"));
    private static final Path ROOT = Paths.get(".").toAbsolutePath().normalize();
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) throws Exception {
        DBManager.getConnection().close();
        migrateDatabase();
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", EcoTechServer::handle);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        server.start();
        System.out.println("Eco-Tech Java server running at http://localhost:" + PORT);
        System.out.println("Database: MariaDB / phone_data");
    }

    private static void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
            if (path.startsWith("/api/")) {
                api(ex, method, path);
            } else {
                serveStatic(ex, path);
            }
        } catch (ApiError e) {
            sendJson(ex, e.status, Map.of("error", e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            sendJson(ex, 500, Map.of("error", "The server could not complete the request. Check the Java console and MariaDB connection."));
        }
    }

    private static void api(HttpExchange ex, String method, String path) throws Exception {
        Map<String,Object> body = readJsonObject(ex);
        if (path.equals("/api/health") && method.equals("GET")) {
            sendJson(ex, 200, Map.of("ok", true, "database", "MariaDB phone_data via Java JDBC")); return;
        }
        if (path.equals("/api/auth/signup") && method.equals("POST")) { signup(ex, body); return; }
        if (path.equals("/api/auth/login") && method.equals("POST")) { login(ex, body); return; }
        if (path.equals("/api/marketplace/listings") && method.equals("GET")) { sendJson(ex, 200, marketplaceListings(null)); return; }
        if (path.matches("/api/marketplace/listings/\\d+") && method.equals("GET")) {
            long id = Long.parseLong(path.substring(path.lastIndexOf('/') + 1));
            List<Map<String,Object>> rows = marketplaceListings(id);
            if (rows.isEmpty()) throw new ApiError(404, "Active listing not found.");
            sendJson(ex, 200, rows.get(0)); return;
        }
        if (path.equals("/api/condition-grades") && method.equals("GET")) {
            sendJson(ex, 200, query("SELECT grade_id AS id,name,points FROM condition_grades ORDER BY points DESC")); return;
        }
        if (path.equals("/api/marketplace/brands") && method.equals("GET")) {
            List<Map<String,Object>> rows = query("SELECT DISTINCT brand FROM phone_model ORDER BY brand");
            List<Object> brands = new ArrayList<>(); for (Map<String,Object> row : rows) brands.add(row.get("brand"));
            sendJson(ex, 200, brands); return;
        }
        if (path.equals("/api/phone-models") && method.equals("GET")) {
            String brand = queryParam(ex, "brand");
            if (brand.isBlank()) sendJson(ex, 200, query("SELECT model_id AS id,brand,model_name AS model FROM phone_model ORDER BY brand,model_name"));
            else sendJson(ex, 200, query("SELECT model_id AS id,brand,model_name AS model FROM phone_model WHERE brand=? ORDER BY model_name", brand));
            return;
        }
        if (path.equals("/api/marketplace/listings") && method.equals("POST")) { createListing(ex, body); return; }
        if (path.equals("/api/account") && method.equals("GET")) { sendJson(ex, 200, currentUser(ex)); return; }
        if (path.equals("/api/account") && method.equals("PUT")) { updateAccount(ex, body); return; }
        if (path.equals("/api/listings") && method.equals("GET")) { sendJson(ex, 200, accountListings(ex)); return; }
        if (path.matches("/api/listings/\\d+") && method.equals("DELETE")) { deleteAccountListing(ex, path); return; }
        if (path.matches("/api/listings/\\d+") && method.equals("PATCH")) { updateAccountListingStatus(ex, path, body); return; }
        if (path.equals("/api/bids") && method.equals("GET")) { sendJson(ex, 200, accountBids(ex)); return; }
        if (path.equals("/api/orders") && method.equals("GET")) { sendJson(ex, 200, accountOrders(ex)); return; }
        if (path.equals("/api/orders") && method.equals("POST")) { createOrder(ex, body); return; }
        if (path.equals("/api/sustainability/grade") && method.equals("POST")) {
            Double repairability = number(body.get("repairability"));
            Double recycled = number(body.get("recycledContent"));
            if (repairability == null || recycled == null || repairability < 0 || repairability > 10 || recycled < 0 || recycled > 100)
                throw new ApiError(400, "Provide repairability (0–10) and recycled content (0–100%).");
            String grade = grade(repairability, recycled);
            Map<String,Object> out = new LinkedHashMap<>(); out.put("grade", grade); out.put("repairability", repairability); out.put("recycledContent", recycled); out.put("carbonFootprint", body.get("carbonFootprint"));
            sendJson(ex, 200, out); return;
        }
        throw new ApiError(404, "API endpoint not found.");
    }

    private static void signup(HttpExchange ex, Map<String,Object> body) throws Exception {
        String name = str(body.get("name")).trim(), email = str(body.get("email")).trim().toLowerCase(Locale.ROOT), password = str(body.get("password"));
        if (name.isBlank() || !email.matches("^\\S+@\\S+\\.\\S+$") || password.length() < 8) throw new ApiError(400, "Enter a name, valid email and password of at least 8 characters.");
        if (!query("SELECT user_id FROM users WHERE lower(email)=?", email).isEmpty()) throw new ApiError(409, "An account with this email already exists.");
        try (Connection c = DBManager.getConnection(); PreparedStatement p = c.prepareStatement("INSERT INTO users(email,display_name,password_hash,account_type) VALUES(?,?,?,'personal')", Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1,email); p.setString(2,name); p.setString(3,hashPassword(password)); p.executeUpdate();
            try (ResultSet rs = p.getGeneratedKeys()) { if (rs.next()) { Map<String,Object> user = userById(rs.getLong(1)); sendJson(ex,201,Map.of("user",user)); return; } }
        }
        throw new ApiError(500, "Could not create account.");
    }

    private static void login(HttpExchange ex, Map<String,Object> body) throws Exception {
        String email = str(body.get("email")).trim().toLowerCase(Locale.ROOT), password = str(body.get("password"));
        List<Map<String,Object>> rows = query("SELECT user_id,email,display_name,password_hash FROM users WHERE lower(email)=?", email);
        if (rows.isEmpty() || !verifyPassword(password, str(rows.get(0).get("password_hash")))) throw new ApiError(401,"No matching account found. If this is an account from the supplied SQL sample, create a new account to set a Java-compatible password.");
        sendJson(ex,200,Map.of("user",userById(((Number)rows.get(0).get("user_id")).longValue())));
    }

    private static List<Map<String,Object>> marketplaceListings(Long id) throws SQLException {
        String sql = "SELECT l.listing_id AS id,m.brand,m.model_name AS model,CONCAT(m.brand,' ',m.model_name) AS phone,l.price,l.status,0 AS views,CONCAT(l.storage_gb,'GB') AS storage,l.colour,COALESCE(l.notes,'') AS description,g.points AS conditionScore,g.name AS conditionLabel,l.battery_health_pct AS batteryHealth,COALESCE(l.listing_type,'Buy now') AS listingType,'' AS assemblyCountry,COALESCE(l.component_origin,'') AS componentOrigin,COALESCE(s.total_pts,0) AS ecoScore,l.image_url AS imageUrl,l.country_of_manufacture AS countryOfManufacture,l.is_refurbished AS isRefurbished,l.carbon_footprint AS carbonFootprint,l.recycled_content_pct AS recycledContent,COALESCE(l.repairability_score,m.repairability_index) AS repairability,l.sustainability_grade AS sustainabilityGrade,l.start_price AS startPrice,l.buy_now_price AS buyNowPrice,l.end_date AS endDate,u.display_name AS seller FROM phone_listing l JOIN phone_model m ON m.model_id=l.model_id JOIN condition_grades g ON g.grade_id=l.grade_id JOIN users u ON u.user_id=l.seller_id LEFT JOIN listing_scores s ON s.listing_id=l.listing_id WHERE l.status='active'";
        if (id != null) return query(sql + " AND l.listing_id=?", id);
        return query(sql + " ORDER BY l.created_at DESC,l.listing_id DESC");
    }

    private static void createListing(HttpExchange ex, Map<String,Object> b) throws Exception {
        Map<String,Object> user = currentUser(ex); long sellerId = ((Number)user.get("id")).longValue();
        String brand = str(b.get("brand")).trim(), model = str(b.get("model")).trim();
        if (brand.isBlank() || model.isBlank()) throw new ApiError(400,"Enter a phone brand and model.");
        double price = requiredNumber(b.get("price"),"Enter a valid price."); if (price <= 0) throw new ApiError(400,"Price must be greater than zero.");
        String condition = str(b.getOrDefault("conditionLabel","Good")).split(" · ")[0].trim(); int gradeId = switch(condition.toLowerCase(Locale.ROOT)) { case "excellent" -> 1; case "very good" -> 2; case "good" -> 3; case "fair" -> 4; default -> 3; };
        int storage = (int) Math.max(1, number(b.get("storage")) == null ? parseStorage(b.get("storage")) : number(b.get("storage")));
        int battery = (int)(number(b.get("batteryHealth")) == null ? 100 : number(b.get("batteryHealth")));
        if (battery < 1 || battery > 100) throw new ApiError(400,"Battery health must be between 1 and 100%.");
        String listingType = "Auction".equalsIgnoreCase(str(b.get("listingType"))) ? "Auction" : "Buy now";
        Double recycled = optionalNumber(b.get("recycledContent")), repairability = optionalNumber(b.get("repairability")), carbon = optionalNumber(b.get("carbonFootprint"));
        if (recycled != null && (recycled < 0 || recycled > 100)) throw new ApiError(400,"Recycled content must be between 0 and 100%.");
        if (repairability != null && (repairability < 0 || repairability > 10)) throw new ApiError(400,"Repairability must be between 0 and 10.");
        if (carbon != null && carbon < 0) throw new ApiError(400,"Carbon footprint must be zero or greater.");
        String sustainability = repairability == null || recycled == null ? null : grade(repairability,recycled);
        String buyNow = str(b.get("buyNowPrice")).trim(); Double buyNowPrice = buyNow.isBlank() ? (listingType.equals("Buy now") ? price : null) : Double.parseDouble(buyNow);
        String endDate = str(b.get("endDate")).trim(); if (endDate.isBlank()) endDate = null;
        long modelId;
        List<Map<String,Object>> modelRows = query("SELECT model_id FROM phone_model WHERE lower(brand)=lower(?) AND lower(model_name)=lower(?)",brand,model);
        if (modelRows.isEmpty()) {
            try (Connection c=DBManager.getConnection(); PreparedStatement p=c.prepareStatement("INSERT INTO phone_model(brand,model_name,release_date) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)) {
                p.setString(1,brand); p.setString(2,model); p.setDate(3,java.sql.Date.valueOf("2000-01-01")); p.executeUpdate(); try(ResultSet rs=p.getGeneratedKeys()){rs.next();modelId=rs.getLong(1);}
            }
        } else modelId = ((Number)modelRows.get(0).get("model_id")).longValue();
        String sql = "INSERT INTO phone_listing(seller_id,model_id,grade_id,price,colour,storage_gb,battery_health_pct,status,notes,listing_type,image_url,country_of_manufacture,is_refurbished,carbon_footprint,recycled_content_pct,repairability_score,sustainability_grade,start_price,buy_now_price,end_date,component_origin) VALUES(?,?,?,?,?,?,?,'active',?,?,?,?,?,?,?,?,?,?,?,?,?)";
        long listingId;
        try(Connection c=DBManager.getConnection(); PreparedStatement p=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            int i=1; p.setLong(i++,sellerId);p.setLong(i++,modelId);p.setInt(i++,gradeId);p.setDouble(i++,price);p.setString(i++,str(b.getOrDefault("colour","Unknown")));p.setInt(i++,storage);p.setInt(i++,battery);p.setString(i++,str(b.get("description")));p.setString(i++,listingType);p.setString(i++,str(b.get("imageUrl")));p.setString(i++,str(b.getOrDefault("countryOfManufacture",b.get("assemblyCountry"))));p.setBoolean(i++,Boolean.parseBoolean(str(b.get("isRefurbished"))));setNullableDouble(p,i++,carbon);setNullableDouble(p,i++,recycled);setNullableDouble(p,i++,repairability);p.setString(i++,sustainability);p.setDouble(i++,price);setNullableDouble(p,i++,buyNowPrice);if(endDate==null)p.setNull(i++,Types.DATE);else p.setDate(i++,java.sql.Date.valueOf(endDate.substring(0,10)));p.setString(i++,str(b.get("componentOrigin")));p.executeUpdate();try(ResultSet rs=p.getGeneratedKeys()){rs.next();listingId=rs.getLong(1);}
        }
        sendJson(ex,201,Map.of("id",listingId,"phone",brand+" "+model,"status","active","price",price,"sustainabilityGrade",sustainability==null?"":sustainability));
    }

    private static Map<String,Object> currentUser(HttpExchange ex) throws Exception {
        String email = ex.getRequestHeaders().getFirst("x-user-email");
        if (email == null || email.isBlank()) throw new ApiError(401,"Please log in to continue.");
        List<Map<String,Object>> rows = query("SELECT user_id AS id,display_name AS name,email,DATE_FORMAT(joined_at,'%M %Y') AS memberSince FROM users WHERE lower(email)=?",email.trim().toLowerCase(Locale.ROOT));
        if(rows.isEmpty()) throw new ApiError(401,"Please log in to continue."); return rows.get(0);
    }
    private static Map<String,Object> userById(long id) throws SQLException { return query("SELECT user_id AS id,display_name AS name,email,DATE_FORMAT(joined_at,'%M %Y') AS memberSince FROM users WHERE user_id=?",id).get(0); }
    private static void updateAccount(HttpExchange ex, Map<String,Object> b) throws Exception {
        Map<String,Object> user=currentUser(ex); String name=str(b.get("name")).trim(), email=str(b.get("email")).trim().toLowerCase(Locale.ROOT);
        if(name.isBlank()||!email.matches("^\\S+@\\S+\\.\\S+$")) throw new ApiError(400,"Enter a valid name and email.");
        try(Connection c=DBManager.getConnection();PreparedStatement p=c.prepareStatement("UPDATE users SET display_name=?,email=? WHERE user_id=?")){p.setString(1,name);p.setString(2,email);p.setObject(3,user.get("id"));p.executeUpdate();}
        sendJson(ex,200,userById(((Number)user.get("id")).longValue()));
    }
    private static List<Map<String,Object>> accountListings(HttpExchange ex) throws Exception {
        Map<String,Object> u=currentUser(ex);
        return query("SELECT l.listing_id AS id,CONCAT(m.brand,' · ',m.model_name,' · ',l.storage_gb,'GB') AS phone,CASE WHEN l.status='active' THEN 'Live' ELSE 'Draft' END AS status,0 AS views,l.price,l.price AS startPrice,m.brand,m.model_name AS model,CONCAT(l.storage_gb,'GB') AS storage,l.colour,l.notes AS description,g.points AS conditionScore,g.name AS conditionLabel,l.battery_health_pct AS batteryHealth,l.listing_type AS listingType,l.country_of_manufacture AS assemblyCountry,l.component_origin AS componentOrigin,s.total_pts AS ecoScore,l.image_url AS imageUrl,l.country_of_manufacture AS countryOfManufacture,l.is_refurbished AS isRefurbished,l.carbon_footprint AS carbonFootprint,l.recycled_content_pct AS recycledContent,l.repairability_score AS repairability,l.sustainability_grade AS sustainabilityGrade,l.buy_now_price AS buyNowPrice,l.end_date AS endDate FROM phone_listing l JOIN phone_model m ON m.model_id=l.model_id JOIN condition_grades g ON g.grade_id=l.grade_id LEFT JOIN listing_scores s ON s.listing_id=l.listing_id WHERE l.seller_id=? ORDER BY l.created_at DESC",u.get("id"));
    }
    private static void deleteAccountListing(HttpExchange ex,String path)throws Exception {Map<String,Object> u=currentUser(ex);long id=Long.parseLong(path.substring(path.lastIndexOf('/')+1));try(Connection c=DBManager.getConnection();PreparedStatement p=c.prepareStatement("DELETE FROM phone_listing WHERE listing_id=? AND seller_id=?")){p.setLong(1,id);p.setObject(2,u.get("id"));p.executeUpdate();}ex.sendResponseHeaders(204,-1);ex.close();}
    private static void updateAccountListingStatus(HttpExchange ex,String path,Map<String,Object>b)throws Exception{Map<String,Object>u=currentUser(ex);String status=str(b.get("status"));String dbStatus="Live".equals(status)?"active":"Draft".equals(status)?"draft":"";if(dbStatus.isBlank())throw new ApiError(400,"Status must be Live or Draft.");long id=Long.parseLong(path.substring(path.lastIndexOf('/')+1));try(Connection c=DBManager.getConnection();PreparedStatement p=c.prepareStatement("UPDATE phone_listing SET status=? WHERE listing_id=? AND seller_id=?")){p.setString(1,dbStatus);p.setLong(2,id);p.setObject(3,u.get("id"));p.executeUpdate();}sendJson(ex,200,Map.of("ok",true));}
    private static List<Map<String,Object>> accountBids(HttpExchange ex)throws Exception{Map<String,Object>u=currentUser(ex);return query("SELECT id,phone,your_bid AS yourBid,current_bid AS currentBid,ends_at AS endsAt FROM web_bids WHERE user_id=? ORDER BY id",u.get("id"));}
    private static List<Map<String,Object>> accountOrders(HttpExchange ex)throws Exception{Map<String,Object>u=currentUser(ex);return query("SELECT id,item,DATE_FORMAT(order_date,'%Y-%m-%d') AS date,total FROM web_orders WHERE user_id=? ORDER BY order_date DESC",u.get("id"));}
    private static void createOrder(HttpExchange ex,Map<String,Object>b)throws Exception{Map<String,Object>u=currentUser(ex);String id=str(b.get("id")),item=str(b.get("item")),date=str(b.get("date"));Double total=number(b.get("total"));if(id.isBlank()||item.isBlank()||date.isBlank()||total==null)throw new ApiError(400,"Order details are incomplete.");try(Connection c=DBManager.getConnection();PreparedStatement p=c.prepareStatement("INSERT INTO web_orders(id,user_id,item,order_date,total) VALUES(?,?,?,?,?)")){p.setString(1,id);p.setObject(2,u.get("id"));p.setString(3,item);p.setDate(4,java.sql.Date.valueOf(date.substring(0,10)));p.setDouble(5,total);p.executeUpdate();}sendJson(ex,201,Map.of("ok",true));}

    private static void migrateDatabase() throws SQLException {
        String[] columns = {
            "listing_type VARCHAR(20) DEFAULT 'Buy now'", "image_url LONGTEXT NULL", "country_of_manufacture VARCHAR(100) NULL", "is_refurbished TINYINT(1) NOT NULL DEFAULT 0", "carbon_footprint DECIMAL(10,2) NULL", "recycled_content_pct DECIMAL(5,2) NULL", "repairability_score DECIMAL(4,2) NULL", "sustainability_grade CHAR(1) NULL", "start_price DECIMAL(10,2) NULL", "buy_now_price DECIMAL(10,2) NULL", "end_date DATE NULL", "component_origin VARCHAR(500) NULL"
        };
        for(String definition:columns){String name=definition.split(" ")[0];try(Connection c=DBManager.getConnection();Statement s=c.createStatement()){try{s.executeUpdate("ALTER TABLE phone_listing ADD COLUMN "+definition);}catch(SQLException e){if(!columnExists(c,"phone_listing",name))throw e;}}}
        try(Connection c=DBManager.getConnection();Statement s=c.createStatement()){
            s.executeUpdate("CREATE TABLE IF NOT EXISTS web_orders (id VARCHAR(100) PRIMARY KEY,user_id INT UNSIGNED NOT NULL,item VARCHAR(500) NOT NULL,order_date DATE NOT NULL,total DECIMAL(10,2) NOT NULL,created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(user_id) REFERENCES users(user_id)) ENGINE=InnoDB");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS web_bids (id BIGINT AUTO_INCREMENT PRIMARY KEY,user_id INT UNSIGNED NOT NULL,phone VARCHAR(255) NOT NULL,your_bid DECIMAL(10,2) NOT NULL,current_bid DECIMAL(10,2) NOT NULL,ends_at DATETIME NULL,FOREIGN KEY(user_id) REFERENCES users(user_id)) ENGINE=InnoDB");
        }
    }
    private static boolean columnExists(Connection c,String table,String column)throws SQLException{try(ResultSet r=c.getMetaData().getColumns(c.getCatalog(),null,table,column)){return r.next();}}

    private static void serveStatic(HttpExchange ex,String rawPath)throws IOException{
        String decoded=URLDecoder.decode(rawPath,StandardCharsets.UTF_8);if(decoded.equals("/"))decoded="/index.html";
        Path target=ROOT.resolve("."+decoded).normalize();if(!target.startsWith(ROOT)||!Files.exists(target)||Files.isDirectory(target)){target=ROOT.resolve("index.html");}
        byte[] bytes=Files.readAllBytes(target);String name=target.getFileName().toString().toLowerCase(Locale.ROOT);String type=name.endsWith(".html")?"text/html; charset=utf-8":name.endsWith(".css")?"text/css; charset=utf-8":name.endsWith(".js")?"application/javascript; charset=utf-8":name.endsWith(".svg")?"image/svg+xml":name.endsWith(".png")?"image/png":name.endsWith(".jpg")||name.endsWith(".jpeg")?"image/jpeg":"application/octet-stream";
        ex.getResponseHeaders().set("Content-Type",type);ex.getResponseHeaders().set("X-Content-Type-Options","nosniff");ex.sendResponseHeaders(200,bytes.length);try(OutputStream out=ex.getResponseBody()){out.write(bytes);}
    }
    private static List<Map<String,Object>> query(String sql,Object...params)throws SQLException{List<Map<String,Object>> rows=new ArrayList<>();try(Connection c=DBManager.getConnection();PreparedStatement p=c.prepareStatement(sql)){for(int i=0;i<params.length;i++)p.setObject(i+1,params[i]);try(ResultSet r=p.executeQuery()){ResultSetMetaData m=r.getMetaData();while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++)row.put(m.getColumnLabel(i),r.getObject(i));rows.add(row);}}}return rows;}
    private static Map<String,Object> readJsonObject(HttpExchange ex)throws IOException{if(!"POST".equalsIgnoreCase(ex.getRequestMethod())&& !"PUT".equalsIgnoreCase(ex.getRequestMethod())&& !"PATCH".equalsIgnoreCase(ex.getRequestMethod()))return new LinkedHashMap<>();byte[] data=ex.getRequestBody().readNBytes(2_000_000);if(data.length==0)return new LinkedHashMap<>();Object parsed=new JsonParser(new String(data,StandardCharsets.UTF_8)).parse();if(parsed instanceof Map<?,?> m){Map<String,Object> out=new LinkedHashMap<>();m.forEach((k,v)->out.put(String.valueOf(k),v));return out;}return new LinkedHashMap<>();}
    private static String queryParam(HttpExchange ex,String key){String q=ex.getRequestURI().getRawQuery();if(q==null)return "";for(String pair:q.split("&")){String[] p=pair.split("=",2);if(URLDecoder.decode(p[0],StandardCharsets.UTF_8).equals(key))return p.length>1?URLDecoder.decode(p[1],StandardCharsets.UTF_8):"";}return "";}
    private static void sendJson(HttpExchange ex,int status,Object data)throws IOException{byte[] bytes=JsonWriter.write(data).getBytes(StandardCharsets.UTF_8);ex.getResponseHeaders().set("Content-Type","application/json; charset=utf-8");ex.getResponseHeaders().set("Cache-Control","no-store");ex.sendResponseHeaders(status,bytes.length);try(OutputStream out=ex.getResponseBody()){out.write(bytes);}}
    private static String str(Object v){return v==null?"":String.valueOf(v);} private static Double number(Object v){if(v instanceof Number n)return n.doubleValue();try{return v==null||String.valueOf(v).isBlank()?null:Double.parseDouble(String.valueOf(v));}catch(Exception e){return null;}} private static Double optionalNumber(Object v){return number(v);} private static double requiredNumber(Object v,String message){Double n=number(v);if(n==null||!Double.isFinite(n))throw new ApiError(400,message);return n;} private static int parseStorage(Object v){String s=str(v).replaceAll("[^0-9]","");try{return Integer.parseInt(s);}catch(Exception e){return 128;}} private static void setNullableDouble(PreparedStatement p,int i,Double v)throws SQLException{if(v==null)p.setNull(i,Types.DECIMAL);else p.setDouble(i,v);} private static String grade(double repairability,double recycled){return repairability>=8&&recycled>=50?"A":repairability>=5?"B":"C";}
    private static String hashPassword(String password)throws Exception{byte[] salt=new byte[16];RANDOM.nextBytes(salt);PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,120000,256);byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();return "PBKDF2$120000$"+Base64.getEncoder().encodeToString(salt)+"$"+Base64.getEncoder().encodeToString(hash);}
    private static boolean verifyPassword(String password,String stored){try{if(!stored.startsWith("PBKDF2$"))return false;String[] p=stored.split("\\$");int rounds=Integer.parseInt(p[1]);byte[] salt=Base64.getDecoder().decode(p[2]), expected=Base64.getDecoder().decode(p[3]);PBEKeySpec spec=new PBEKeySpec(password.toCharArray(),salt,rounds,expected.length*8);byte[] actual=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();return MessageDigest.isEqual(expected,actual);}catch(Exception e){return false;}}
    private static ApiError ignored(int status,String message){return new ApiError(status,message);}
    private static final class ApiError extends RuntimeException{final int status;ApiError(int status,String message){super(message);this.status=status;}}

    // Small JSON parser/writer keeps the Java backend dependency-free apart from JDBC.
    private static final class JsonParser{private final String s;private int i;JsonParser(String s){this.s=s;}Object parse(){skip();Object v=value();skip();return v;}private Object value(){skip();if(i>=s.length())return null;char c=s.charAt(i);if(c=='{')return object();if(c=='[')return array();if(c=='"')return string();if(s.startsWith("true",i)){i+=4;return true;}if(s.startsWith("false",i)){i+=5;return false;}if(s.startsWith("null",i)){i+=4;return null;}int st=i;while(i<s.length()&&"-+0123456789.eE".indexOf(s.charAt(i))>=0)i++;String n=s.substring(st,i);try{return n.contains(".")||n.contains("e")||n.contains("E")?Double.valueOf(n):Long.valueOf(n);}catch(Exception e){return null;}}private Map<String,Object> object(){Map<String,Object> m=new LinkedHashMap<>();i++;skip();while(i<s.length()&&s.charAt(i)!='}'){String k=string();skip();if(i<s.length()&&s.charAt(i)==':')i++;m.put(k,value());skip();if(i<s.length()&&s.charAt(i)==','){i++;skip();}else break;}if(i<s.length())i++;return m;}private List<Object> array(){List<Object>a=new ArrayList<>();i++;skip();while(i<s.length()&&s.charAt(i)!=']'){a.add(value());skip();if(i<s.length()&&s.charAt(i)==','){i++;skip();}else break;}if(i<s.length())i++;return a;}private String string(){if(i<s.length()&&s.charAt(i)=='"')i++;StringBuilder b=new StringBuilder();while(i<s.length()){char c=s.charAt(i++);if(c=='"')break;if(c=='\\'&&i<s.length()){char e=s.charAt(i++);switch(e){case 'n'->b.append('\n');case 'r'->b.append('\r');case 't'->b.append('\t');case 'b'->b.append('\b');case 'f'->b.append('\f');case 'u'->{if(i+4<=s.length()){b.append((char)Integer.parseInt(s.substring(i,i+4),16));i+=4;}}default->b.append(e);}}else b.append(c);}return b.toString();}private void skip(){while(i<s.length()&&Character.isWhitespace(s.charAt(i)))i++;}}
    private static final class JsonWriter{static String write(Object o){if(o==null)return "null";if(o instanceof String||o instanceof Character)return quote(String.valueOf(o));if(o instanceof Number||o instanceof Boolean)return String.valueOf(o);if(o instanceof java.sql.Date||o instanceof java.sql.Timestamp||o instanceof java.util.Date)return quote(String.valueOf(o));if(o instanceof Map<?,?>m){StringJoiner j=new StringJoiner(",","{","}");m.forEach((k,v)->j.add(quote(String.valueOf(k))+":"+write(v)));return j.toString();}if(o instanceof Iterable<?>it){StringJoiner j=new StringJoiner(",","[","]");for(Object v:it)j.add(write(v));return j.toString();}return quote(String.valueOf(o));}private static String quote(String s){StringBuilder b=new StringBuilder("\"");for(char c:s.toCharArray()){switch(c){case '"'->b.append("\\\"");case '\\'->b.append("\\\\");case '\n'->b.append("\\n");case '\r'->b.append("\\r");case '\t'->b.append("\\t");default->{if(c<32)b.append(String.format("\\u%04x",(int)c));else b.append(c);}}}return b.append('"').toString();}}
}
