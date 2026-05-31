# OrderAnalytics

Учебный мини-проект для знакомства с MongoDB и YTsaurus на примере ETL-сценария
обработки синтетических заказов.

## Будущий поток данных

```text
Synthetic generator -> MongoDB orders -> YTsaurus raw
                                      -> YTsaurus processed/paid
                                      -> YTsaurus marts/revenue_by_category
```

MongoDB выступает оперативным источником заказов. YTsaurus будет хранить
аналитические слои в static tables:

```text
/orders/raw
/orders/processed/paid
/orders/marts/revenue_by_category
```

## Запуск каркаса

```bash
docker compose up -d mongodb
./gradlew bootRun
```

REST API уже зафиксирован, но пока намеренно возвращает `501 Not Implemented`:

```text
POST /api/orders/generate
POST /api/etl/runs
GET  /api/etl/runs/{runId}
GET  /api/marts/revenue-by-category
```

Пример запроса:

```bash
curl -i -X POST http://localhost:8080/api/orders/generate \
  -H 'Content-Type: application/json' \
  -d '{"count":100}'
```

## Этапы реализации

1. Реализовать MongoDB-адаптер для `OrderRepositoryPort`.
2. Реализовать генератор синтетических заказов.
3. Реализовать ETL-фильтрацию оплаченных заказов и агрегацию выручки.
4. Поднять локальный YTsaurus.
5. Реализовать YTsaurus-адаптер для `AnalyticsStoragePort`.
6. Определить политику повторных запусков ETL и обновления витрины.
