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

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        res.setContentType("application/json;charset=UTF-8");

        String path = req.getPathInfo() == null ? "/" : req.getPathInfo();
        Object result;

        try {
            if ("/sort".equals(path)) {
                String by    = req.getParameter("by");
                String order = req.getParameter("order");
                if ("quantity".equals(by)) {
                    result = dao.getProductsSortedByQuantityDesc();
                } else if ("desc".equalsIgnoreCase(order)) {
                    result = dao.getProductsSortedByPriceDesc();
                } else {
                    result = dao.getProductsSortedByPriceAsc();
                }

            } else if ("/page".equals(path)) {
                String page = req.getParameter("page");
                result = "2".equals(page) ? dao.getSecondPage() : dao.getFirstPage();

            } else if ("/stats".equals(path)) {
                Object[] minMax = dao.getMinMaxPrice();
                List<Map<String, Object>> groups = new ArrayList<>();
                for (Object[] row : dao.groupByDescription()) {
                    Map<String, Object> g = new LinkedHashMap<>();
                    g.put("description", row[0]);
                    g.put("count",       row[1]);
                    g.put("avgPrice",    row[2]);
                    groups.add(g);
                }
                List<Map<String, Object>> countByDesc = new ArrayList<>();
                for (Object[] row : dao.countByDescription()) {
                    Map<String, Object> g = new LinkedHashMap<>();
                    g.put("description", row[0]);
                    g.put("count",       row[1]);
                    countByDesc.add(g);
                }
                Map<String, Object> stats = new LinkedHashMap<>();
                stats.put("totalCount",        dao.countAllProducts());
                stats.put("inStockCount",       dao.countInStockProducts());
                stats.put("minPrice",           minMax != null ? minMax[0] : null);
                stats.put("maxPrice",           minMax != null ? minMax[1] : null);
                stats.put("groupByDescription", groups);
                stats.put("countByDescription", countByDesc);
                result = stats;

            } else if ("/filter".equals(path)) {
                String minParam = req.getParameter("minPrice");
                String maxParam = req.getParameter("maxPrice");
                if (minParam == null || maxParam == null) {
                    res.setStatus(400);
                    res.getWriter().write("{\"error\":\"minPrice and maxPrice are required\"}");
                    return;
                }
                double min = Double.parseDouble(minParam);
                double max = Double.parseDouble(maxParam);
                result = dao.getProductsByPriceRange(min, max);

            } else if ("/search".equals(path)) {
                String type  = req.getParameter("type");
                String value = req.getParameter("value");
                if (type == null || value == null) {
                    res.setStatus(400);
                    res.getWriter().write("{\"error\":\"type and value are required\"}");
                    return;
                }
                if ("ends".equals(type)) {
                    result = dao.getProductsNameEndsWith(value);
                } else if ("contains".equals(type)) {
                    result = dao.getProductsNameContains(value);
                } else if ("length".equals(type)) {
                    result = dao.getProductsNameByLength(Integer.parseInt(value));
                } else {
                    result = dao.getProductsNameStartsWith(value);
                }

            } else {
                result = dao.getAllProducts();
            }

            res.getWriter().write(mapper.writeValueAsString(result));

        } catch (NumberFormatException e) {
            res.setStatus(400);
            res.getWriter().write("{\"error\":\"Invalid numeric parameter\"}");
        } catch (Exception e) {
            res.setStatus(500);
            res.getWriter().write("{\"error\":\"Internal server error\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        res.setContentType("application/json;charset=UTF-8");
        try {
            Product p = mapper.readValue(req.getInputStream(), Product.class);
            dao.addProduct(p);
            res.setStatus(201);
            res.getWriter().write(mapper.writeValueAsString(p));
        } catch (Exception e) {
            res.setStatus(500);
            res.getWriter().write("{\"error\":\"Failed to add product\"}");
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        setCors(res);
        String path = req.getPathInfo();
        if (path != null && path.length() > 1) {
            try {
                int id = Integer.parseInt(path.substring(1));
                dao.deleteProduct(id);
                res.setStatus(204);
            } catch (NumberFormatException e) {
                res.setStatus(400);
                res.getWriter().write("{\"error\":\"Invalid product id\"}");
            } catch (Exception e) {
                res.setStatus(500);
                res.getWriter().write("{\"error\":\"Failed to delete product\"}");
            }
        } else {
            res.setStatus(400);
        }
    }

    private void setCors(HttpServletResponse res) {
        res.setHeader("Access-Control-Allow-Origin",  "*");
        res.setHeader("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        res.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }
}
