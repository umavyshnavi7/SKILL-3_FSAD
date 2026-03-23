package com.inventory.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.inventory.Product;
import com.inventory.ProductDao;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.*;

@WebServlet("/api/products/*")
public class ProductServlet extends HttpServlet {

    private final ProductDao dao = new ProductDao();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        setCors(res);
        res.setStatus(204);
    }

    // GET /api/products
    // GET /api/products/sort?by=price&order=asc|desc
    // GET /api/products/sort?by=quantity
    // GET /api/products/page?page=1|2
    // GET /api/products/stats
    // GET /api/products/filter?minPrice=&maxPrice=
    // GET /api/products/search?type=starts|ends|contains|length&value=
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        res.setContentType("application/json");
        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();

        Object result;
        switch (path) {
            case "/sort" -> {
                String by = req.getParameter("by");
                String order = req.getParameter("order");
                if ("quantity".equals(by)) {
                    result = dao.getProductsSortedByQuantityDesc();
                } else if ("desc".equalsIgnoreCase(order)) {
                    result = dao.getProductsSortedByPriceDesc();
                } else {
                    result = dao.getProductsSortedByPriceAsc();
                }
            }
            case "/page" -> {
                String page = req.getParameter("page");
                result = "2".equals(page) ? dao.getSecondPage() : dao.getFirstPage();
            }
            case "/stats" -> {
                Object[] minMax = dao.getMinMaxPrice();
                List<Map<String, Object>> groups = new ArrayList<>();
                for (Object[] row : dao.groupByDescription()) {
                    Map<String, Object> g = new LinkedHashMap<>();
                    g.put("description", row[0]);
                    g.put("count", row[1]);
                    g.put("avgPrice", row[2]);
                    groups.add(g);
                }
                List<Map<String, Object>> countByDesc = new ArrayList<>();
                for (Object[] row : dao.countByDescription()) {
                    Map<String, Object> g = new LinkedHashMap<>();
                    g.put("description", row[0]);
                    g.put("count", row[1]);
                    countByDesc.add(g);
                }
                Map<String, Object> stats = new LinkedHashMap<>();
                stats.put("totalCount", dao.countAllProducts());
                stats.put("inStockCount", dao.countInStockProducts());
                stats.put("minPrice", minMax[0]);
                stats.put("maxPrice", minMax[1]);
                stats.put("groupByDescription", groups);
                stats.put("countByDescription", countByDesc);
                result = stats;
            }
            case "/filter" -> {
                double min = Double.parseDouble(req.getParameter("minPrice"));
                double max = Double.parseDouble(req.getParameter("maxPrice"));
                result = dao.getProductsByPriceRange(min, max);
            }
            case "/search" -> {
                String type = req.getParameter("type");
                String value = req.getParameter("value");
                result = switch (type) {
                    case "ends"     -> dao.getProductsNameEndsWith(value);
                    case "contains" -> dao.getProductsNameContains(value);
                    case "length"   -> dao.getProductsNameByLength(Integer.parseInt(value));
                    default         -> dao.getProductsNameStartsWith(value);
                };
            }
            default -> result = dao.getAllProducts();
        }

        res.getWriter().write(mapper.writeValueAsString(result));
    }

    // POST /api/products  body: { name, description, price, quantity }
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        res.setContentType("application/json");
        Product p = mapper.readValue(req.getInputStream(), Product.class);
        dao.addProduct(p);
        res.setStatus(201);
        res.getWriter().write(mapper.writeValueAsString(p));
    }

    // DELETE /api/products/{id}
    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String path = req.getPathInfo();
        if (path != null && path.length() > 1) {
            int id = Integer.parseInt(path.substring(1));
            dao.deleteProduct(id);
            res.setStatus(204);
        } else {
            res.setStatus(400);
        }
    }

    private void setCors(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin", "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }
}
