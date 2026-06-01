package org.moysha.orderanalytics.repository;

import lombok.RequiredArgsConstructor;
import org.moysha.orderanalytics.domain.Order;
import org.moysha.orderanalytics.domain.RevenueByCategory;
import org.springframework.stereotype.Repository;
import tech.ytsaurus.client.TableReader;
import tech.ytsaurus.client.TableWriter;
import tech.ytsaurus.client.YTsaurusClient;
import tech.ytsaurus.client.request.CreateNode;
import tech.ytsaurus.client.request.ReadTable;
import tech.ytsaurus.client.request.WriteTable;
import tech.ytsaurus.core.cypress.CypressNodeType;
import tech.ytsaurus.core.cypress.YPath;
import tech.ytsaurus.core.tables.ColumnValueType;
import tech.ytsaurus.core.tables.TableSchema;
import tech.ytsaurus.ysontree.YTree;
import tech.ytsaurus.ysontree.YTreeMapNode;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class YTsaurusAnalyticsRepository implements AnalyticsRepository {

    private static final YPath RAW = YPath.simple("//orders/raw");
    private static final YPath PAID = YPath.simple("//orders/processed/paid");
    private static final YPath REVENUE = YPath.simple("//orders/marts/revenue_by_category");

    private final YTsaurusClient client;

    @Override
    public void replaceRaw(List<Order> orders) {
        ensureTable(RAW, orderSchema());
        write(RAW, orders.stream().map(this::toOrderRow).toList(), orderSchema());
    }

    @Override
    public void replacePaid(List<Order> paidOrders) {
        ensureTable(PAID, orderSchema());
        write(PAID, paidOrders.stream().map(this::toOrderRow).toList(), orderSchema());
    }

    @Override
    public void replaceRevenueByCategory(List<RevenueByCategory> rows) {
        ensureTable(REVENUE, revenueSchema());
        write(REVENUE, rows.stream().map(this::toRevenueRow).toList(), revenueSchema());
    }

    @Override
    public List<RevenueByCategory> findRevenueByCategory() {
        ensureTable(REVENUE, revenueSchema());

        TableReader<YTreeMapNode> reader = client
                .readTable(new ReadTable<>(REVENUE, YTreeMapNode.class))
                .join();
        List<RevenueByCategory> rows = new ArrayList<>();

        try {
            while (true) {
                reader.readyEvent().join();
                if (!reader.canRead()) {
                    break;
                }
                rows.addAll(reader.read().stream().map(this::toRevenue).toList());
            }
            return rows;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read " + REVENUE, exception);
        } finally {
            reader.close().join();
        }
    }

    private void write(YPath path, List<YTreeMapNode> rows, TableSchema schema) {
        TableWriter<YTreeMapNode> writer = client
                .writeTable(new WriteTable<>(path, YTreeMapNode.class))
                .join();

        try {
            while (true) {
                writer.readyEvent().join();
                if (writer.write(rows, schema)) {
                    break;
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to write " + path, exception);
        } finally {
            writer.close().join();
        }
    }

    private void ensureTable(YPath path, TableSchema schema) {
        client.createNode(CreateNode.builder()
                        .setPath(path)
                        .setType(CypressNodeType.TABLE)
                        .setRecursive(true)
                        .setIgnoreExisting(true)
                        .addAttribute("schema", schema.toYTree())
                        .build())
                .join();
    }

    private YTreeMapNode toOrderRow(Order order) {
        return YTree.mapBuilder()
                .key("order_id").value(order.getOrderId().toString())
                .key("customer_id").value(order.getCustomerId().toString())
                .key("created_at").value(order.getCreatedAt().toString())
                .key("status").value(order.getStatus().name())
                .key("category").value(order.getCategory().name())
                .key("product_id").value(order.getProductId())
                .key("quantity").value(order.getQuantity())
                .key("unit_price").value(order.getUnitPrice().toPlainString())
                .key("total_amount").value(order.getTotalAmount().toPlainString())
                .buildMap();
    }

    private YTreeMapNode toRevenueRow(RevenueByCategory row) {
        return YTree.mapBuilder()
                .key("category").value(row.getCategory())
                .key("revenue").value(row.getRevenue().toPlainString())
                .key("paid_order_count").value(row.getPaidOrderCount())
                .buildMap();
    }

    private RevenueByCategory toRevenue(YTreeMapNode row) {
        RevenueByCategory revenue = new RevenueByCategory();
        revenue.setCategory(row.getString("category"));
        revenue.setRevenue(new BigDecimal(row.getString("revenue")));
        revenue.setPaidOrderCount(row.getLong("paid_order_count"));
        return revenue;
    }

    private TableSchema orderSchema() {
        return TableSchema.builder()
                .addValue("order_id", ColumnValueType.STRING)
                .addValue("customer_id", ColumnValueType.STRING)
                .addValue("created_at", ColumnValueType.STRING)
                .addValue("status", ColumnValueType.STRING)
                .addValue("category", ColumnValueType.STRING)
                .addValue("product_id", ColumnValueType.STRING)
                .addValue("quantity", ColumnValueType.INT64)
                .addValue("unit_price", ColumnValueType.STRING)
                .addValue("total_amount", ColumnValueType.STRING)
                .build()
                .toWrite();
    }

    private TableSchema revenueSchema() {
        return TableSchema.builder()
                .addValue("category", ColumnValueType.STRING)
                .addValue("revenue", ColumnValueType.STRING)
                .addValue("paid_order_count", ColumnValueType.INT64)
                .build()
                .toWrite();
    }
}
