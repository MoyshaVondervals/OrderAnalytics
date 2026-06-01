# OrderAnalytics

Проектик пощупать YTsaurus и MongoDB

## Поток данных

```text
Synthetic generator -> MongoDB orders -> YTsaurus raw
                                      -> YTsaurus processed/paid
                                      -> YTsaurus marts/revenue_by_category

/orders/raw
/orders/processed/paid
/orders/marts/revenue_by_category
```

## Гайд на запуск

1. Поднять MongoDB: через докер

2. Поднять локальный YTsaurus:

```bash
mkdir -p ~/yt-local
cd ~/yt-local
curl -s https://raw.githubusercontent.com/ytsaurus/ytsaurus/main/yt/docker/local/run_local_cluster.sh \
  > run_local_cluster.sh
chmod +x run_local_cluster.sh
./run_local_cluster.sh \
  --rpc-proxy-count 1 \
  --rpc-proxy-port 8002
```

3. Запустить приложение

Панель YTsaurus на `http://localhost:8001`.

## REST API

Сгенерировать и сохранить заказы (1-10000) в MongoDB:
```bash
curl -i -X POST http://localhost:8080/api/orders/generate \
  -H 'Content-Type: application/json' \
  -d '{"count":100}' 
```

Запустить ETL из MongoDB в YTsaurus:
```bash
curl -i -X POST http://localhost:8080/api/etl/runs
```

Получить таблицу выручки по категориям:
```bash
curl -i http://localhost:8080/api/marts/revenue-by-category
```


# Картинки

**Главная страница:**
![MainPage.png](imagesForRm/MainPage.png)

**Orders:**
![ordersCatalog.png](imagesForRm/ordersCatalog.png)

**OrdersTable:**
![ordersRaw.png](imagesForRm/ordersRaw.png)

![select.png](imagesForRm/select.png)

**Paid:**
![paid.png](imagesForRm/paid.png)

**Revenue_by_category**
![revenueByCategory.png](imagesForRm/revenueByCategory.png)